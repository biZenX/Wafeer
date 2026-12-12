package com.wafeer.app.presentation.ui.onboarding

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.hilt.navigation.compose.hiltViewModel
import com.wafeer.app.R
import com.wafeer.app.presentation.LocalWindowInsets
import com.wafeer.app.presentation.ui.analytics.Size
import com.wafeer.app.presentation.ui.theme.WafeerTheme
import com.wafeer.app.presentation.ui.theme.IbmPlexSansArabicFamily
import com.wafeer.app.presentation.ui.theme.bodyMediumCondensed
import com.wafeer.app.presentation.ui.theme.component.DescriptionButton
import com.wafeer.app.presentation.ui.theme.component.LocalBottomSheetScrollState
import com.wafeer.app.presentation.util.combineColors
import logcat.logcat

private const val TAG = "OnboardingScreen"

enum class OnboardingStep {
    LANGUAGE,
    WELCOME,
    SURVEY_BUDGET_TYPE,
    SURVEY_ROLE,
    SURVEY_VARIETIES,
}

@Composable
fun OnboardingScreen(
    viewModel: OnboardingViewModel = hiltViewModel(),
    onOnboardingCompleted: () -> Unit = {},
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    logcat(TAG) { "OnboardingScreen composed" }
    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            logcat(TAG) { "OnboardingScreen received effect: $effect" }
            when (effect) {
                OnboardingUiEffect.OnboardingCompleted -> {
                    logcat(TAG) { "OnboardingScreen -> invoking onOnboardingCompleted()" }
                    onOnboardingCompleted()
                }
                is OnboardingUiEffect.OnboardingFailed -> {
                    // Failures are also reflected in [OnboardingUiState.error]
                }
            }
        }
    }

    OnboardingScreenContent(
        onLanguageSelected = { lang ->
            viewModel.setLanguage(lang)
        },
        onSurveyCompleted = { budgetType, role, categoryIds ->
            val categoryTitles = categoryIds.mapNotNull { id ->
                EgyptianHouseholdVarieties.find { it.id == id }?.let { context.getString(it.titleRes) }
            }
            viewModel.processIntent(
                OnboardingUiIntent.OnSurveyCompleted(
                    budgetType = budgetType,
                    role = role,
                    selectedCategoryTitles = categoryTitles,
                )
            )
        },
    )
}

@Composable
internal fun OnboardingScreenContent(
    onLanguageSelected: (String) -> Unit = {},
    onSurveyCompleted: (SurveyBudgetType, SurveyRole, Set<String>) -> Unit = { _, _, _ -> },
) {
    var currentStep by androidx.compose.runtime.saveable.rememberSaveable {
        mutableStateOf(OnboardingStep.LANGUAGE)
    }
    var selectedBudgetType by androidx.compose.runtime.saveable.rememberSaveable {
        mutableStateOf(SurveyBudgetType.HOUSEHOLD)
    }
    var selectedRole by androidx.compose.runtime.saveable.rememberSaveable {
        mutableStateOf(SurveyRole.HEAD_OF_HOUSEHOLD)
    }

    androidx.compose.animation.Crossfade(
        targetState = currentStep,
        animationSpec = tween(300),
        label = "onboardingStepTransition",
    ) { step ->
        when (step) {
            OnboardingStep.LANGUAGE -> {
                LanguageStep(
                    onLanguagePreviewSelected = { lang ->
                        onLanguageSelected(lang)
                    },
                    onLanguageConfirmed = { lang ->
                        currentStep = OnboardingStep.WELCOME
                        onLanguageSelected(lang)
                    }
                )
            }
            OnboardingStep.WELCOME -> {
                WelcomeStep(
                    onContinue = {
                        currentStep = OnboardingStep.SURVEY_BUDGET_TYPE
                    },
                )
            }
            OnboardingStep.SURVEY_BUDGET_TYPE -> {
                SurveyBudgetTypeStep(
                    initialType = selectedBudgetType,
                    onContinue = { chosenType ->
                        selectedBudgetType = chosenType
                        currentStep = OnboardingStep.SURVEY_ROLE
                    }
                )
            }
            OnboardingStep.SURVEY_ROLE -> {
                SurveyRoleStep(
                    initialRole = selectedRole,
                    onContinue = { chosenRole ->
                        selectedRole = chosenRole
                        currentStep = OnboardingStep.SURVEY_VARIETIES
                    }
                )
            }
            OnboardingStep.SURVEY_VARIETIES -> {
                SurveyVarietiesStep(
                    selectedRole = selectedRole,
                    onFinish = { chosenCategoryIds ->
                        onSurveyCompleted(selectedBudgetType, selectedRole, chosenCategoryIds)
                    }
                )
            }
        }
    }
}

private data class StepItem(
    val number: Int,
    val titleRes: Int,
    val subtitleRes: Int,
)

private val onboardingSteps = listOf(
    StepItem(1, R.string.onboarding_step_1_title, R.string.onboarding_step_1_subtitle),
    StepItem(2, R.string.onboarding_step_2_title, R.string.onboarding_step_2_subtitle),
    StepItem(3, R.string.onboarding_step_3_title, R.string.onboarding_step_3_subtitle),
    StepItem(4, R.string.onboarding_step_4_title, R.string.onboarding_step_4_subtitle),
    StepItem(5, R.string.onboarding_step_5_title, R.string.onboarding_step_5_subtitle),
    StepItem(6, R.string.onboarding_step_6_title, R.string.onboarding_step_6_subtitle),
)

@Composable
private fun WelcomeStep(
    onContinue: () -> Unit = {},
) {
    val localBottomSheetScrollState = LocalBottomSheetScrollState.current
    val statusBarHeight = LocalWindowInsets.current.calculateTopPadding()
    val navigationBarHeight =
        LocalWindowInsets.current.calculateBottomPadding().coerceAtLeast(16.dp)

    val scrollState = rememberScrollState()
    val localDensity = LocalDensity.current
    var pageSize by remember { mutableStateOf(Size(0.dp, 0.dp)) }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                top = if (localBottomSheetScrollState.topPadding > 0.dp) {
                    localBottomSheetScrollState.topPadding
                } else {
                    statusBarHeight
                }
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .onGloballyPositioned {
                    pageSize = Size(
                        width = with(localDensity) { it.size.width.toDp() },
                        height = with(localDensity) { it.size.height.toDp() }
                    )
                }
        ) {
            WelcomeBackground(scrollState = scrollState, pageSize = pageSize)

            Column(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(scrollState)
                        .padding(horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Spacer(Modifier.height(20.dp))
                    Text(
                        text = stringResource(R.string.onboarding_welcome_title),
                        style = MaterialTheme.typography.headlineLargeEmphasized,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = stringResource(R.string.onboarding_welcome_intro),
                        style = MaterialTheme.typography.bodyMediumCondensed,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    Spacer(Modifier.height(20.dp))
                    StepGrid(steps = onboardingSteps)

                    Spacer(Modifier.height(24.dp))
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = navigationBarHeight),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    DescriptionButton(
                        title = { Text(stringResource(R.string.onboarding_set_budget_button)) },
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 24.dp),
                        onClick = { onContinue() },
                    )
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
private fun WelcomeBackground(
    scrollState: ScrollState,
    pageSize: Size,
) {
    val halfWidth = pageSize.width / 2
    val halfHeight = pageSize.height / 2
    val scroll = with(LocalDensity.current) { scrollState.value.toDp() }

    val starColor = combineColors(
        MaterialTheme.colorScheme.secondaryContainer,
        MaterialTheme.colorScheme.surface,
        0.5f,
    )

    val infiniteTransition = rememberInfiniteTransition(label = "backgroundTransitions")

    val angle1 by infiniteTransition.animateFloat(
        initialValue = -20f,
        targetValue = 20f,
        animationSpec = infiniteRepeatable(tween(10000), RepeatMode.Reverse),
        label = "angle1"
    )

    val angle2 by infiniteTransition.animateFloat(
        initialValue = -50f,
        targetValue = 50f,
        animationSpec = infiniteRepeatable(tween(18000), RepeatMode.Reverse),
        label = "angle2"
    )

    val angle3 by infiniteTransition.animateFloat(
        initialValue = 30f,
        targetValue = -30f,
        animationSpec = infiniteRepeatable(tween(14000), RepeatMode.Reverse),
        label = "angle3"
    )

    val angle4 by infiniteTransition.animateFloat(
        initialValue = 10f,
        targetValue = 170f,
        animationSpec = infiniteRepeatable(tween(25000), RepeatMode.Reverse),
        label = "angle4"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // Shape 1: Top Right
        Icon(
            modifier = Modifier
                .requiredSize(256.dp)
                .absoluteOffset(x = halfWidth * 0.8f, y = -halfHeight * 0.7f + scroll * 0.35f)
                .rotate(angle1)
                .zIndex(-1f),
            painter = painterResource(R.drawable.shape_soft_star_1),
            tint = starColor,
            contentDescription = null,
        )

        // Shape 2: Bottom Left
        Icon(
            modifier = Modifier
                .requiredSize(256.dp)
                .absoluteOffset(x = -halfWidth * 0.8f, y = halfHeight * 0.6f + scroll * 0.6f)
                .rotate(angle2)
                .zIndex(-1f),
            painter = painterResource(R.drawable.shape_soft_star_2),
            tint = starColor,
            contentDescription = null,
        )

        // Shape 3: Center Left
        Icon(
            modifier = Modifier
                .requiredSize(180.dp)
                .absoluteOffset(x = -halfWidth * 0.9f, y = -halfHeight * 0.2f + scroll * 0.45f)
                .rotate(angle3)
                .zIndex(-1f),
            painter = painterResource(R.drawable.shape_soft_star_1),
            tint = starColor,
            contentDescription = null,
        )

        // Shape 4: Bottom Right
        Icon(
            modifier = Modifier
                .requiredSize(220.dp)
                .absoluteOffset(x = halfWidth * 0.6f, y = halfHeight * 0.2f + scroll * 0.25f)
                .rotate(angle4)
                .zIndex(-1f),
            painter = painterResource(R.drawable.shape_soft_star_2),
            tint = starColor,
            contentDescription = null,
        )
    }
}

@Composable
private fun StepGrid(steps: List<StepItem>) {
    val rows = steps.chunked(2)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        rows.forEach { rowSteps ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                rowSteps.forEach { step ->
                    StepCard(
                        modifier = Modifier.weight(1f),
                        number = step.number,
                        title = stringResource(step.titleRes),
                        description = stringResource(step.subtitleRes),
                    )
                }
                if (rowSteps.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun StepCard(
    modifier: Modifier = Modifier,
    number: Int,
    title: String,
    description: String,
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = number.toString(),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

private data class LanguageOption(
    val code: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val title: String,
    val description: String,
    val isArabicText: Boolean = false,
)

@Composable
internal fun LanguageStep(
    onLanguagePreviewSelected: (String) -> Unit = {},
    onLanguageConfirmed: (String) -> Unit,
) {
    val localBottomSheetScrollState = LocalBottomSheetScrollState.current
    val statusBarHeight = LocalWindowInsets.current.calculateTopPadding()
    val navigationBarHeight =
        LocalWindowInsets.current.calculateBottomPadding().coerceAtLeast(16.dp)

    val scrollState = rememberScrollState()
    val localDensity = LocalDensity.current
    var pageSize by remember { mutableStateOf(Size(0.dp, 0.dp)) }

    val initialLang = remember {
        val tags = androidx.appcompat.app.AppCompatDelegate.getApplicationLocales().toLanguageTags()
        when {
            tags.startsWith("ar-EG", ignoreCase = true) -> "ar-EG"
            tags.startsWith("ar", ignoreCase = true) -> "ar"
            tags.startsWith("en", ignoreCase = true) -> "en"
            else -> "en"
        }
    }

    var selectedLanguage by androidx.compose.runtime.saveable.rememberSaveable {
        mutableStateOf(initialLang)
    }

    val isEnSelected = selectedLanguage == "en"
    val options = listOf(
        LanguageOption(
            code = "en",
            icon = androidx.compose.material.icons.Icons.Rounded.Translate,
            title = "English",
            description = "Clean, complete English interface",
            isArabicText = false,
        ),
        LanguageOption(
            code = "ar",
            icon = androidx.compose.material.icons.Icons.Rounded.Language,
            title = "العربية",
            description = "واجهة متكاملة باللغة العربية القياسية",
            isArabicText = true,
        ),
        LanguageOption(
            code = "ar-EG",
            icon = androidx.compose.material.icons.Icons.Rounded.Language,
            title = "مصري",
            description = "واجهة بالعامية المصرية، بأرقام عربية",
            isArabicText = true,
        ),
        LanguageOption(
            code = "system",
            icon = androidx.compose.material.icons.Icons.Rounded.Tune,
            title = if (isEnSelected) "Device Language" else "لغة الجهاز",
            description = if (isEnSelected) "Automatically match your phone's language settings" else "المطابقة التلقائية للغة إعدادات هاتفك",
            isArabicText = !isEnSelected,
        ),
    )

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                top = if (localBottomSheetScrollState.topPadding > 0.dp) {
                    localBottomSheetScrollState.topPadding
                } else {
                    statusBarHeight
                }
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .onGloballyPositioned {
                    pageSize = Size(
                        width = with(localDensity) { it.size.width.toDp() },
                        height = with(localDensity) { it.size.height.toDp() }
                    )
                }
        ) {
            WelcomeBackground(scrollState = scrollState, pageSize = pageSize)

            Column(modifier = Modifier.fillMaxSize()) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(scrollState)
                        .padding(horizontal = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    val headerTitle = when {
                        selectedLanguage.startsWith("ar") -> "اختر لغة التطبيق"
                        selectedLanguage == "en" -> "Choose your language"
                        else -> stringResource(R.string.onboarding_language_title)
                    }
                    val headerSubtitle = when {
                        selectedLanguage.startsWith("ar") -> "حدد اللغة المناسبة لك، ويمكنك تغييرها في أي وقت من الإعدادات."
                        selectedLanguage == "en" -> "Select your preferred language. You can change this anytime in Settings."
                        else -> stringResource(R.string.onboarding_language_subtitle)
                    }
                    Spacer(Modifier.height(24.dp))
                    Text(
                        text = headerTitle,
                        style = MaterialTheme.typography.headlineLargeEmphasized.copy(
                            fontFamily = if (selectedLanguage.startsWith("ar")) IbmPlexSansArabicFamily else null
                        ),
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = headerSubtitle,
                        style = MaterialTheme.typography.bodyMediumCondensed.copy(
                            fontFamily = if (selectedLanguage.startsWith("ar")) IbmPlexSansArabicFamily else null
                        ),
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    Spacer(Modifier.height(28.dp))

                    options.forEach { opt ->
                        val isSelected = selectedLanguage == opt.code
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .clip(MaterialTheme.shapes.large)
                                .clickable {
                                    selectedLanguage = opt.code
                                    onLanguagePreviewSelected(opt.code)
                                },
                            shape = MaterialTheme.shapes.large,
                            color = if (isSelected) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerLow
                            },
                            border = if (isSelected) {
                                androidx.compose.foundation.BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                            } else {
                                androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                                )
                            },
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                                            else MaterialTheme.colorScheme.surfaceContainerHigh
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = opt.icon,
                                        contentDescription = null,
                                        tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }

                                Spacer(Modifier.width(14.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = opt.title,
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = if (opt.isArabicText) IbmPlexSansArabicFamily else null
                                        ),
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Spacer(Modifier.height(2.dp))
                                    Text(
                                        text = opt.description,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = if (opt.isArabicText) IbmPlexSansArabicFamily else null
                                        ),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }

                                Spacer(Modifier.width(8.dp))

                                Box(
                                    modifier = Modifier
                                        .size(24.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (isSelected) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                        ),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(16.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(24.dp))
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = navigationBarHeight),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    val buttonText = when (selectedLanguage) {
                        "en" -> "Continue"
                        "ar-EG" -> "كمّل"
                        "ar" -> "متابعة"
                        else -> if (isEnSelected) "Continue" else "متابعة"
                    }
                    DescriptionButton(
                        title = {
                            Text(
                                text = buttonText,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = if (selectedLanguage.startsWith("ar")) IbmPlexSansArabicFamily else null
                                )
                            )
                        },
                        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 24.dp),
                        onClick = { onLanguageConfirmed(selectedLanguage) },
                    )
                    Spacer(Modifier.height(12.dp))
                }
            }
        }
    }
}

@PreviewLightDark
@Composable
private fun OnboardingScreenPreview() {
    WafeerTheme {
        OnboardingScreenContent()
    }
}
