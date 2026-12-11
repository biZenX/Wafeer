package com.wafeer.app.domain.calculator

import java.math.BigDecimal

data class ExpenseSplit(val category: String, val amount: BigDecimal)

data class SplitPreview(val category: String?, val amount: BigDecimal?)

sealed interface SplitOutcome {
    data object NotSplit : SplitOutcome
    data object InvalidAmount : SplitOutcome
    data class Mismatch(val amounts: Int, val categories: Int) : SplitOutcome
    data class Split(val parts: List<ExpenseSplit>) : SplitOutcome
}

internal fun splitCategories(comment: String): List<String> =
    comment.split('+').map { it.trim() }.filter { it.isNotEmpty() }

internal fun splitExpense(input: String, comment: String): SplitOutcome {
    val categories = splitCategories(comment)
    if (categories.size < 2 || isSignedInput(input)) return SplitOutcome.NotSplit
    val terms = amountTerms(input)
    if (terms.size != categories.size) return SplitOutcome.Mismatch(terms.size, categories.size)
    val amounts = terms.map { positiveAmount(it) ?: return SplitOutcome.InvalidAmount }
    // Relative percentages (for example 100+10%) depend on the preceding total.
    // Never save separate category amounts that add up to a different total.
    val total = evaluateExpression(input)?.toBigDecimalOrNull() ?: return SplitOutcome.InvalidAmount
    if (amounts.sumOf { it }.compareTo(total) != 0) return SplitOutcome.InvalidAmount
    return SplitOutcome.Split(categories.zip(amounts, ::ExpenseSplit))
}

internal fun pickCategory(comment: String, tag: String, input: String): String {
    if (isSignedInput(input)) return tag
    val picked = splitCategories(comment)
    return if (picked.isNotEmpty() && picked.size < amountTerms(input).size) "${picked.joinToString("+")}+$tag" else tag
}

private fun isSignedInput(input: String): Boolean = input.trim().let { it.startsWith("+") || it.startsWith("-") }

private fun positiveAmount(term: String): BigDecimal? =
    evaluateExpression(term)?.toBigDecimalOrNull()?.takeIf { it.signum() > 0 }

// A plus inside parentheses belongs to the calculation, not to the next category.
private fun amountTerms(input: String): List<String> {
    val text = input.trim()
    val terms = mutableListOf<String>()
    var depth = 0
    var start = 0
    text.forEachIndexed { index, char ->
        when (char) {
            '(' -> depth++
            ')' -> if (depth > 0) depth--
            '+' -> if (depth == 0) {
                terms.add(text.substring(start, index))
                start = index + 1
            }
        }
    }
    terms.add(text.substring(start))
    return terms
}

internal fun previewSplit(input: String, comment: String): List<SplitPreview> {
    val categories = splitCategories(comment)
    if (categories.size < 2 || isSignedInput(input)) return emptyList()
    val amounts = if (input.isBlank()) emptyList() else amountTerms(input).map(::positiveAmount)
    return List(maxOf(categories.size, amounts.size)) {
        SplitPreview(categories.getOrNull(it), amounts.getOrNull(it))
    }
}

internal fun removeCategoryAt(comment: String, index: Int): String =
    splitCategories(comment).filterIndexed { i, _ -> i != index }.joinToString("+")

internal fun lastCategoryQuery(text: String): String = text.substringAfterLast('+').trim()

internal fun completeLastCategory(text: String, category: String): String {
    val plus = text.lastIndexOf('+')
    return if (plus < 0) category else text.substring(0, plus + 1) + category
}

internal fun detectedCategoryRanges(text: String, tags: Collection<String>): List<IntRange> =
    Regex("[^+]+").findAll(text).mapNotNull { segment ->
        val name = segment.value.trim()
        if (name !in tags) return@mapNotNull null
        val start = segment.range.first + segment.value.indexOf(name)
        start until start + name.length
    }.toList()

internal fun singlePlus(text: String): String =
    text.replace(Regex("""\+(\s*\+)+"""), "+").replace(Regex("""^\s*\+"""), "")

internal fun pickSuggestion(text: String, category: String, input: String): String {
    val completed = completeLastCategory(text, category)
    val pending = input.isNotBlank() && !isSignedInput(input) &&
        splitCategories(completed).size < amountTerms(input).size
    return if (pending) "$completed+" else completed
}
