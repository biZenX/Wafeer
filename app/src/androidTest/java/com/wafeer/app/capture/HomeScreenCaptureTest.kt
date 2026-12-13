package com.wafeer.app.capture

import android.graphics.Bitmap
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.wafeer.app.BuildConfig
import com.wafeer.app.data.local.entity.BudgetSettingsEntity
import com.wafeer.app.data.local.entity.CategoryEntity
import com.wafeer.app.data.local.entity.TransactionEntity
import com.wafeer.app.domain.model.FirstLaunchTutorialStage
import dagger.hilt.android.EntryPointAccessors
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.Calendar

/**
 * Captures the real home screen of the installed build for the site, with a normal month of
 * spending already in it.
 *
 * Run with -e lang=<tag> -e name=<file>: it seeds a budget and a month of expenses in that
 * language, puts the app in the state a settled user is in (onboarding and both tours done,
 * changelog already seen), starts the launcher activity, and screenshots the device screen.
 * Nothing here draws a Compose preview; the pixels come from the app.
 */
@RunWith(AndroidJUnit4::class)
class HomeScreenCaptureTest {
    @Test
    fun captureHomeScreen() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val context = instrumentation.targetContext
        val arguments = InstrumentationRegistry.getArguments()
        val language = arguments.getString("lang") ?: "ar"
        val name = arguments.getString("name") ?: "home"
        val arabic = language.startsWith("ar")

        val entry = EntryPointAccessors.fromApplication(context, CaptureEntryPoint::class.java)
        val settings = entry.settings()
        runBlocking {
            settings.setOnboardingCompleted(true)
            settings.setSpotlightTourV2Completed(true)
            settings.setFirstLaunchTutorialStage(FirstLaunchTutorialStage.COMPLETED)
            settings.setAnalyticsTutorialCompleted(true)
            settings.setAnalyticsSpendsTutorialCompleted(true)
            settings.setLastSeenVersionCode(BuildConfig.VERSION_CODE.toLong())
            settings.setLanguage(language)
            seedMonth(
                transactions = entry.transactions(),
                categories = entry.categories(),
                budget = entry.budgetSettings(),
                arabic = arabic,
            )
        }

        val launch = instrumentation.uiAutomation
            .executeShellCommand("am start -n ${context.packageName}/.presentation.MainActivity")
        val launched = java.io.FileInputStream(launch.fileDescriptor).use { it.readBytes().decodeToString() }
        launch.close()
        assertTrue("could not start the launcher activity: $launched", !launched.contains("Error"))

        val shot = waitForHomeScreen(instrumentation.uiAutomation)
        assertNotNull("the device screen was empty", shot)
        File(context.filesDir, "$name.png").outputStream().use {
            shot!!.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }

    /**
     * A month in progress rather than a fresh install: a budget with room left in it, spending
     * spread over the days already lived, and the same categories a person would actually have.
     */
    private suspend fun seedMonth(
        transactions: com.wafeer.app.data.local.dao.TransactionDao,
        categories: com.wafeer.app.data.local.dao.CategoryDao,
        budget: com.wafeer.app.data.local.dao.BudgetSettingsDao,
        arabic: Boolean,
    ) {
        transactions.deleteAll()

        val names = if (arabic) {
            listOf("قهوة", "بقالة", "مواصلات", "مطاعم", "صيدلية", "فواتير")
        } else {
            listOf("Coffee", "Groceries", "Transport", "Eating out", "Pharmacy", "Bills")
        }
        val ids = names.map { name ->
            categories.insertCategory(
                CategoryEntity(
                    name = name,
                    usageCount = 6,
                    lastUsedAt = System.currentTimeMillis(),
                ),
            )
        }

        val calendar = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 9)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val periodStart = calendar.timeInMillis
        val daysInMonth = calendar.getActualMaximum(Calendar.DAY_OF_MONTH)
        val today = Calendar.getInstance().get(Calendar.DAY_OF_MONTH)
        val livedDays = today.coerceAtLeast(2)

        // Amounts and categories in the order a month actually spends: coffee most days, a big
        // grocery shop, a few meals out, transport, a bill.
        val plan = listOf(
            0 to 45, 0 to 45, 1 to 640, 2 to 60, 3 to 320, 0 to 45, 1 to 210, 4 to 95,
            2 to 60, 0 to 50, 5 to 1250, 3 to 280, 1 to 480, 0 to 45, 2 to 65, 4 to 140,
            3 to 190, 1 to 350, 0 to 40, 2 to 60, 4 to 75, 3 to 240, 1 to 520, 0 to 45,
            2 to 55, 5 to 300, 3 to 175, 1 to 430,
        )
        val perDay = (plan.size / livedDays.toFloat()).coerceAtLeast(1f)
        plan.forEachIndexed { index, (categoryIndex, amount) ->
            val day = (index / perDay).toInt().coerceIn(0, livedDays - 1) + 1
            val date = (calendar.clone() as Calendar).apply {
                set(Calendar.DAY_OF_MONTH, day)
                set(Calendar.HOUR_OF_DAY, 8 + (index % 11))
                set(Calendar.MINUTE, (index * 7) % 60)
            }.timeInMillis
            transactions.insert(
                TransactionEntity(
                    amount = "$amount.00",
                    comment = names[categoryIndex],
                    date = date,
                    categoryId = ids[categoryIndex],
                ),
            )
        }

        budget.clear()
        budget.insert(
            BudgetSettingsEntity(
                totalBudget = "12000.00",
                period = "MONTHLY",
                startDate = periodStart,
                currencyCode = "EGP",
                daysInPeriod = daysInMonth,
                splitMode = "DYNAMIC",
            ),
        )
    }

    /** Waits for something that is not a blank screen, so a slow first frame cannot be captured. */
    private fun waitForHomeScreen(uiAutomation: android.app.UiAutomation): Bitmap? {
        var last: Bitmap? = null
        repeat(20) {
            Thread.sleep(1000)
            val shot = uiAutomation.takeScreenshot() ?: return@repeat
            last = shot
            if (!isBlank(shot)) return shot
        }
        return last
    }

    private fun isBlank(bitmap: Bitmap): Boolean {
        val width = bitmap.width
        val height = bitmap.height
        val colours = mutableSetOf<Int>()
        var y = 0
        while (y < height) {
            var x = 0
            while (x < width) {
                colours += bitmap.getPixel(x, y)
                if (colours.size > 12) return false
                x += width / 24
            }
            y += height / 40
        }
        return true
    }
}
