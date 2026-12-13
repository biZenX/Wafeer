package com.wafeer.app.presentation.ui.analytics

import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNode
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.wafeer.app.R
import com.wafeer.app.domain.calculator.SavingsPocketStatus
import com.wafeer.app.domain.model.SavingsPocket
import com.wafeer.app.presentation.ui.theme.WafeerTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.math.BigDecimal

/**
 * Drives the pocket card on a device the way a person does: open the dialog, type an amount, save.
 * The unit tests cover the balances; this covers the path from the button to the callback.
 */
@RunWith(AndroidJUnit4::class)
class SavingsPocketsCardDeviceTest {
    @get:Rule
    val compose = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val addMoney = context.getString(R.string.pockets_add_money)
    private val takeOut = context.getString(R.string.pockets_take_out)
    private val save = context.getString(R.string.save)
    private val deletePocket = context.getString(R.string.pockets_delete)
    private val delete = context.getString(R.string.delete)

    private val deposits = mutableListOf<Pair<Long, BigDecimal>>()
    private val withdrawals = mutableListOf<Pair<Long, BigDecimal>>()
    private val deletions = mutableListOf<Long>()
    private var created: Pair<String, BigDecimal?>? = null

    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
    private fun showCard(balance: String) {
        compose.setContent {
            WafeerTheme {
                SavingsPocketsCard(
                    pockets = listOf(
                        SavingsPocketStatus(
                            pocket = SavingsPocket(id = 7L, name = "Umrah"),
                            balance = BigDecimal(balance),
                        ),
                    ),
                    currencyCode = "EGP",
                    canMoveMoney = true,
                    onCreatePocket = { name, target -> created = name to target },
                    onDeposit = { id, amount -> deposits += id to amount },
                    onWithdraw = { id, amount -> withdrawals += id to amount },
                    onDelete = { id -> deletions += id },
                )
            }
        }
    }

    @Test
    fun depositOpensTheDialogAndReportsTheAmount() {
        showCard("120.00")

        compose.onNodeWithText(addMoney).performClick()
        compose.onNode(hasSetTextAction()).performTextInput("25.50")
        compose.onNodeWithText(save).performClick()

        assertEquals(listOf(7L to BigDecimal("25.50")), deposits)
    }

    @Test
    fun withdrawRefusesMoreThanTheBalanceAndThenReportsTheAmount() {
        showCard("120.00")

        compose.onNodeWithText(takeOut).performClick()
        compose.onNode(hasSetTextAction()).performTextInput("500")
        compose.onNodeWithText(save).assertIsNotEnabled()

        compose.onNode(hasSetTextAction()).performTextClearance()
        compose.onNode(hasSetTextAction()).performTextInput("50")
        compose.onNodeWithText(save).performClick()

        assertEquals(listOf(7L to BigDecimal("50")), withdrawals)
        assertEquals(emptyList<Pair<Long, BigDecimal>>(), deposits)
    }

    @Test
    fun anEmptyPocketOffersDeleteAndReportsIt() {
        showCard("0")

        compose.onNodeWithText(deletePocket).performClick()
        compose.onNodeWithText(delete).performClick()

        assertEquals(listOf(7L), deletions)
        assertNull(created)
    }
}
