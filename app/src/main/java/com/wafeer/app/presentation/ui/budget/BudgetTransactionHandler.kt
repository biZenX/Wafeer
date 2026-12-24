package com.wafeer.app.presentation.ui.budget

import com.wafeer.app.data.repository.BudgetRepository
import com.wafeer.app.data.repository.SettingsRepository
import com.wafeer.app.domain.calculator.ExpenseSplit
import com.wafeer.app.domain.calculator.SplitOutcome
import com.wafeer.app.domain.calculator.splitExpense
import com.wafeer.app.domain.model.BudgetSettings
import com.wafeer.app.domain.model.RecurrentFrequency
import com.wafeer.app.domain.model.Transaction
import com.wafeer.app.domain.usecase.AddTransactionUseCase
import com.wafeer.app.domain.usecase.DeleteTransactionUseCase
import com.wafeer.app.presentation.notification.NotificationScheduler
import com.wafeer.app.presentation.util.ErrorLogRecorder
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import logcat.logcat
import java.math.BigDecimal
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.UUID
import javax.inject.Inject

sealed interface ApplyTransactionResult {
    data class ShowRecurrentDialog(
        val amount: BigDecimal,
        val normalizedInput: String,
    ) : ApplyTransactionResult

    data class QueuedForNextPeriod(
        val normalizedInput: String,
    ) : ApplyTransactionResult

    data class Added(
        val normalizedInput: String,
        val transactionId: Long = 0L,
        val splitCount: Int = 1,
    ) : ApplyTransactionResult

    data object InvalidInput : ApplyTransactionResult
    data class SplitMismatch(val amounts: Int, val categories: Int) : ApplyTransactionResult
    data object SplitWithRecurrent : ApplyTransactionResult
    data class Failed(val cause: Throwable? = null) : ApplyTransactionResult
}

class BudgetTransactionHandler @Inject constructor(
    internal val budgetRepository: BudgetRepository,
    private val addTransactionUseCase: AddTransactionUseCase,
    private val deleteTransactionUseCase: DeleteTransactionUseCase,
    private val budgetExpressionEvaluator: BudgetExpressionEvaluator,
    private val notificationScheduler: NotificationScheduler,
    private val errorLogRecorder: ErrorLogRecorder,
    private val settingsRepository: SettingsRepository? = null,
) {
    companion object {
        private const val TAG = "BudgetTransactionHandler"
    }

    suspend fun applyTransaction(
        input: String,
        isCalculation: Boolean,
        isRecurrentEnabled: Boolean,
        isCreditEnabled: Boolean,
        comment: String,
        note: String = "",
        budgetSettings: BudgetSettings?,
        resolveActivePeriodId: suspend () -> Long,
        isWalletIncomeEnabled: Boolean = false,
        dateTime: LocalDateTime? = null,
    ): ApplyTransactionResult {
        if ('+' in comment) {
            val split = try {
                if (isExistingCategory(comment)) SplitOutcome.NotSplit else splitExpense(input, comment)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                errorLogRecorder.record("BudgetTransactionHandler.applyTransaction split", e)
                return ApplyTransactionResult.Failed(e)
            }
            when (split) {
                SplitOutcome.NotSplit -> Unit
                SplitOutcome.InvalidAmount -> return ApplyTransactionResult.InvalidInput
                is SplitOutcome.Mismatch -> return ApplyTransactionResult.SplitMismatch(split.amounts, split.categories)
                is SplitOutcome.Split -> return if (isRecurrentEnabled) {
                    ApplyTransactionResult.SplitWithRecurrent
                } else {
                    applySplit(split.parts, isCreditEnabled, note, budgetSettings, resolveActivePeriodId, dateTime)
                }
            }
        }

        var normalizedInput = input

        if (isCalculation && normalizedInput.any { it in "+-×÷" }) {
            val calculated = budgetExpressionEvaluator.evaluate(normalizedInput)
            if (calculated != null) {
                normalizedInput = calculated
            }
        }

        if (!validateNumpadInput(normalizedInput)) return ApplyTransactionResult.InvalidInput

        var amount = try {
            BigDecimal(normalizedInput)
        } catch (_: NumberFormatException) {
            return ApplyTransactionResult.InvalidInput
        }

        // Logic for unary leading operators or wallet income
        amount = when {
            isWalletIncomeEnabled -> amount.abs().negate()
            input.startsWith("+") -> amount.negate()
            input.startsWith("-") -> amount.abs()
            else -> amount
        }

        if (isRecurrentEnabled) {
            return ApplyTransactionResult.ShowRecurrentDialog(
                amount = amount,
                normalizedInput = normalizedInput,
            )
        }

        val isAdjustment = isWalletIncomeEnabled || input.startsWith("+") || input.startsWith("-")
        val isAr = com.wafeer.app.presentation.util.LocaleHelper.isArabic()
        val effectiveComment = if (comment.isBlank() && isWalletIncomeEnabled) (if (isAr) "إيداع محفظة" else "Wallet Deposit") else comment
        val today = LocalDate.now()
        return try {
            val categoryId: Long? = if (effectiveComment.isNotBlank()) {
                budgetRepository.findOrCreateCategory(effectiveComment.trim()).id
            } else {
                null
            }

            val isDemo = settingsRepository?.getSettings()?.demoModeActive == true
            val clientGeneratedId = if (isDemo) {
                "demo_user_${UUID.randomUUID()}"
            } else {
                UUID.randomUUID().toString()
            }

            if (budgetSettings != null && today.isAfter(budgetSettings.getPeriodEndDate())) {
                val pendingTransaction = Transaction.create(
                    amount = amount,
                    comment = effectiveComment,
                    note = note.trim(),
                    date = dateTime ?: LocalDateTime.now(),
                    periodId = 0L,
                    clientGeneratedId = clientGeneratedId,
                    categoryId = categoryId,
                    isCredit = isCreditEnabled,
                    isAdjustment = isAdjustment
                )
                budgetRepository.addQueuedTransaction(pendingTransaction)
                if (isDemo) {
                    settingsRepository?.setDemoMissionCompleted(true)
                }
                return ApplyTransactionResult.QueuedForNextPeriod(normalizedInput = normalizedInput)
            }

            val activePeriodId = resolveActivePeriodId()
            val transaction = Transaction.create(
                amount = amount,
                comment = effectiveComment,
                note = note.trim(),
                date = dateTime ?: LocalDateTime.now(),
                periodId = activePeriodId,
                clientGeneratedId = clientGeneratedId,
                categoryId = categoryId,
                isCredit = isCreditEnabled,
                isAdjustment = isAdjustment
            )
            val transactionId = addTransactionUseCase(transaction)
            if (isDemo) {
                settingsRepository?.setDemoMissionCompleted(true)
            }
            notificationScheduler.cancelDaily75PercentAlert()
            ApplyTransactionResult.Added(
                normalizedInput = normalizedInput,
                transactionId = transactionId,
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            errorLogRecorder.record("BudgetTransactionHandler.applyTransaction", e)
            ApplyTransactionResult.Failed(e)
        }
    }

    private suspend fun isExistingCategory(comment: String): Boolean {
        val name = comment.trim()
        return budgetRepository.getAllCategories().first().any { it.name == name }
    }

    private suspend fun applySplit(
        parts: List<ExpenseSplit>,
        isCreditEnabled: Boolean,
        note: String,
        budgetSettings: BudgetSettings?,
        resolveActivePeriodId: suspend () -> Long,
        dateTime: LocalDateTime? = null,
    ): ApplyTransactionResult = try {
        val now = LocalDateTime.now()
        val isQueued = budgetSettings != null && now.toLocalDate().isAfter(budgetSettings.getPeriodEndDate())
        val periodId = if (isQueued) 0L else resolveActivePeriodId()
        val transactions = parts.map { part ->
            Transaction.create(
                amount = part.amount,
                comment = part.category,
                note = note.trim(),
                date = dateTime ?: now,
                periodId = periodId,
                categoryId = budgetRepository.findOrCreateCategory(part.category).id,
                isCredit = isCreditEnabled,
            )
        }
        if (isQueued) {
            transactions.forEach { budgetRepository.addQueuedTransaction(it) }
            ApplyTransactionResult.QueuedForNextPeriod(normalizedInput = "")
        } else {
            val ids = budgetRepository.addTransactions(transactions)
            ApplyTransactionResult.Added(
                normalizedInput = "",
                transactionId = ids.firstOrNull() ?: 0L,
                splitCount = transactions.size,
            )
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        errorLogRecorder.record("BudgetTransactionHandler.applySplit", e)
        ApplyTransactionResult.Failed(e)
    }

    suspend fun applyRecurrentExpense(
        pendingAmount: BigDecimal?,
        pendingComment: String,
        frequency: RecurrentFrequency,
        endDate: LocalDate,
        subscriptionDay: Int?,
        resolveActivePeriodId: suspend () -> Long,
        isCredit: Boolean = false,
        fallbackComment: String,
    ): Boolean {
        val amount = pendingAmount ?: return false
        val rawComment = pendingComment.trim()
        val now = LocalDateTime.now()

        return try {
            val finalComment = rawComment.ifEmpty { fallbackComment }
            val activePeriodId = resolveActivePeriodId()
            val transactionDate = resolveRecurrentTransactionDate(
                frequency = frequency, subscriptionDay = subscriptionDay, now = now
            )

            if (transactionDate.toLocalDate().isAfter(endDate)) {
                return false
            }

            val categoryId: Long? = if (finalComment.isNotBlank()) {
                budgetRepository.findOrCreateCategory(finalComment.trim()).id
            } else {
                null
            }

            val transaction = Transaction.create(
                amount = amount,
                comment = finalComment,
                date = transactionDate,
                periodId = activePeriodId,
                isRecurrent = true,
                recurrentFrequency = frequency,
                recurrentEndDate = endDate.atTime(now.toLocalTime()),
                subscriptionDay = subscriptionDay,
                categoryId = categoryId,
                isCredit = isCredit,
            )
            addTransactionUseCase(transaction)
            notificationScheduler.rescheduleRecurrentExpenseNotifications()
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            errorLogRecorder.record("BudgetTransactionHandler.applyRecurrentExpense", e)
            false
        }
    }

    private fun resolveRecurrentTransactionDate(
        frequency: RecurrentFrequency,
        subscriptionDay: Int?,
        now: LocalDateTime,
    ): LocalDateTime {
        if (frequency != RecurrentFrequency.MONTHLY || subscriptionDay == null) {
            return now
        }

        val today = now.toLocalDate()
        val targetDayInCurrentMonth = subscriptionDay.coerceIn(1, today.lengthOfMonth())
        val thisMonthDate = today.withDayOfMonth(targetDayInCurrentMonth)
        val firstCharge = if (thisMonthDate.isBefore(today)) {
            val nextMonth = today.plusMonths(1)
            val targetDayInNextMonth = subscriptionDay.coerceIn(1, nextMonth.lengthOfMonth())
            nextMonth.withDayOfMonth(targetDayInNextMonth)
        } else {
            thisMonthDate
        }
        return LocalDateTime.of(firstCharge, now.toLocalTime())
    }

    suspend fun deleteTransaction(transaction: Transaction): Result<Unit> {
        return runCatching {
            // For virtual recurrent occurrences, use sourceTransactionId to delete the real saved transaction
            val realId = transaction.sourceTransactionId ?: transaction.id
            val transactionToDelete = if (transaction.sourceTransactionId != null) {
                transaction.copy(id = realId, sourceTransactionId = null)
            } else {
                transaction
            }
            notificationScheduler.cancelRecurrentExpenseNotification(transactionToDelete)
            deleteTransactionUseCase(transactionToDelete)
            val stillExists = budgetRepository.getTransactionById(realId)
            if (stillExists != null && !stillExists.isDeleted) {
                logcat(TAG) { "deleteTransaction failed: row with id $realId still exists after delete" }
                throw IllegalStateException("Delete operation did not remove the transaction")
            }
        }.onFailure { errorLogRecorder.record("BudgetTransactionHandler.deleteTransaction id=${transaction.id}", it) }
    }

    suspend fun markRecurrentOccurrencePaid(transaction: Transaction, activePeriodId: Long): Result<Unit> {
        return runCatching {
            val realId = transaction.sourceTransactionId ?: transaction.id
            val occurrenceDate = transaction.date?.toLocalDate() ?: LocalDate.now()
            budgetRepository.markRecurrentOccurrencePaid(realId, occurrenceDate)
            val template = budgetRepository.getTransactionById(realId) ?: return@runCatching

            val categoryId: Long? = if (template.comment.isNotBlank()) {
                budgetRepository.findOrCreateCategory(template.comment.trim()).id
            } else {
                null
            }
            val paidTransaction = Transaction.create(
                amount = template.amount,
                comment = template.comment,
                date = LocalDateTime.now(),
                periodId = activePeriodId,
                categoryId = categoryId,
                isCredit = template.isCredit,
            )
            addTransactionUseCase(paidTransaction)

            notificationScheduler.scheduleRecurrentExpenseNotification(template)
        }.onFailure { errorLogRecorder.record("BudgetTransactionHandler.markRecurrentOccurrencePaid id=${transaction.id}", it) }
    }

    suspend fun restoreTransaction(transaction: Transaction): Result<Unit> {
        return runCatching {
            addTransactionUseCase(transaction)
            if (transaction.isRecurrent) {
                notificationScheduler.rescheduleRecurrentExpenseNotifications()
            }
        }.onFailure { errorLogRecorder.record("BudgetTransactionHandler.restoreTransaction id=${transaction.id}", it) }
    }

    suspend fun editTransaction(updatedTransaction: Transaction): Result<Unit> {
        if (updatedTransaction.amount.compareTo(BigDecimal.ZERO) == 0) {
            return Result.failure(IllegalArgumentException("Amount cannot be zero"))
        }

        return runCatching {
            val resolvedTransaction = if (updatedTransaction.comment.isNotBlank()) {
                val categoryId =
                    budgetRepository.findOrCreateCategory(updatedTransaction.comment.trim()).id
                updatedTransaction.copy(categoryId = categoryId)
            } else {
                updatedTransaction.copy(categoryId = null)
            }
            budgetRepository.updateTransaction(resolvedTransaction)
            if (resolvedTransaction.isRecurrent) {
                notificationScheduler.scheduleRecurrentExpenseNotification(resolvedTransaction)
            } else {
                notificationScheduler.cancelRecurrentExpenseNotification(resolvedTransaction)
            }
        }.onFailure { errorLogRecorder.record("BudgetTransactionHandler.editTransaction id=${updatedTransaction.id}", it) }
    }

    private fun validateNumpadInput(input: String): Boolean {
        if (input.isEmpty()) return false
        if (input == ".") return false
        return try {
            val value = BigDecimal(input)
            value.compareTo(BigDecimal.ZERO) != 0
        } catch (_: NumberFormatException) {
            false
        }
    }
}
