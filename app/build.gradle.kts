import com.android.build.gradle.internal.api.BaseVariantOutputImpl
import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.paparazzi)
    alias(libs.plugins.detekt)

    id("dagger.hilt.android.plugin")
    id("com.google.devtools.ksp")
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}

detekt {
    buildUponDefaultConfig = true
    config.setFrom(files("$rootDir/config/detekt/detekt.yml"))
    baseline = file("$rootDir/config/detekt/detekt-baseline.xml")
    disableDefaultRuleSets = true
}

tasks.withType<io.gitlab.arturbosch.detekt.Detekt>().configureEach {
    reports {
        html.required.set(true)
        xml.required.set(true)
    }
}

val mockkAgent by configurations.creating {
    isVisible = false
    isCanBeConsumed = false
    isCanBeResolved = true
}

tasks.withType<Test>().configureEach {
    systemProperty("app.cash.paparazzi.differ", "offbytwo")
    // The goldens were recorded against the English resources. Paparazzi resolves
    // resources from the default configuration, which is res/values (Arabic), so without
    // this every screenshot renders Arabic and the comparison fails on language alone.
    systemProperty("app.cash.paparazzi.defaultLocale", "en")
    systemProperty("paparazzi.maxPercentDifferenceDefault", "5.0")
    jvmArgs("-Djdk.attach.allowAttachSelf=true")
    // Required for MockK / ByteBuddy on JDK 21.
    jvmArgs(
        "--add-opens", "java.base/java.lang=ALL-UNNAMED",
        "--add-opens", "java.base/java.util=ALL-UNNAMED",
        "--add-opens", "java.base/java.time=ALL-UNNAMED"
    )
    jvmArgs("-javaagent:${mockkAgent.files.single { it.name.startsWith("byte-buddy-agent-") }.absolutePath}")
}

fun gitOutput(vararg args: String): String? {
    return runCatching {
        val process =
            ProcessBuilder("git", *args).directory(rootDir).redirectErrorStream(true).start()
        val output = process.inputStream.bufferedReader().readText().trim()
        if (process.waitFor() == 0) output.takeIf { it.isNotBlank() } else null
    }.getOrNull()
}

val versionPropsFile = rootProject.file("version.properties")
val versionProps = Properties().apply {
    if (versionPropsFile.exists()) {
        versionPropsFile.inputStream().use { load(it) }
    }
}

val appVersionName = versionProps.getProperty("VERSION_NAME") ?: "0.0.0-dev"
val appVersionCode = versionProps.getProperty("VERSION_CODE")?.toIntOrNull() ?: 1

android {
    namespace = "com.wafeer.app"
    compileSdk {
        version = release(36)
    }

    val keystorePropsFile = rootProject.file("keystore.properties")
    val keystoreProps = Properties().apply {
        if (keystorePropsFile.exists()) {
            keystorePropsFile.inputStream().use { stream -> load(stream) }
        }
    }

    val rawReleaseStoreFile = System.getenv("RELEASE_STORE_FILE")?.takeIf { it.isNotBlank() }
        ?: keystoreProps.getProperty("storeFile")?.takeIf { it.isNotBlank() }
    val releaseStoreFile = rawReleaseStoreFile?.let { path ->
        val f = File(path)
        if (f.isAbsolute) f.absolutePath else rootProject.file(path).absolutePath
    }
    val releaseStorePassword = System.getenv("RELEASE_STORE_PASSWORD")?.takeIf { it.isNotBlank() }
        ?: keystoreProps.getProperty("storePassword")?.takeIf { it.isNotBlank() }
    val releaseKeyAlias = System.getenv("RELEASE_KEY_ALIAS")?.takeIf { it.isNotBlank() }
        ?: keystoreProps.getProperty("keyAlias")?.takeIf { it.isNotBlank() }
    val releaseKeyPassword = System.getenv("RELEASE_KEY_PASSWORD")?.takeIf { it.isNotBlank() }
        ?: keystoreProps.getProperty("keyPassword")?.takeIf { it.isNotBlank() }
    val hasReleaseSigningConfig = listOf(
        releaseStoreFile,
        releaseStorePassword,
        releaseKeyAlias,
        releaseKeyPassword,
    ).all { v -> !v.isNullOrBlank() } && releaseStoreFile?.let { File(it).exists() } == true

    // A release build must never fall back to debug signing or to a key nobody configured.
    val verifyReleaseSigning = tasks.register("verifyReleaseSigning") {
        doLast {
            check(hasReleaseSigningConfig) {
                "Release signing is not configured. Provide RELEASE_STORE_FILE, RELEASE_STORE_PASSWORD, " +
                    "RELEASE_KEY_ALIAS and RELEASE_KEY_PASSWORD, or a keystore.properties file."
            }
        }
    }
    tasks.configureEach {
        if ((name.startsWith("assemble") || name.startsWith("bundle")) && name.endsWith("Release")) {
            dependsOn(verifyReleaseSigning)
        }
    }

    defaultConfig {
        applicationId = "com.wafeer.app"
        minSdk = 27
        targetSdk = 36
        versionCode = appVersionCode
        versionName = appVersionName

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    flavorDimensions += "distribution"
    productFlavors {
        create("foss") {
            dimension = "distribution"
        }
        create("wear") {
            dimension = "distribution"
        }
    }

    signingConfigs {
        if (hasReleaseSigningConfig) {
            create("release") {
                storeFile = File(releaseStoreFile!!)
                storePassword = releaseStorePassword!!
                keyAlias = releaseKeyAlias
                keyPassword = releaseKeyPassword!!
                enableV1Signing = true
                enableV2Signing = true
            }
        }
    }

    buildTypes {
        debug {
            buildConfigField("Boolean", "SHOW_LOGS", "true")
            buildConfigField("Boolean", "DEBUG_FEATURES", "true")
            isMinifyEnabled = false
        }

        release {
            buildConfigField("Boolean", "SHOW_LOGS", "false")
            buildConfigField("Boolean", "DEBUG_FEATURES", "false")
            isMinifyEnabled = true
            isShrinkResources = true

            if (hasReleaseSigningConfig) {
                signingConfig = signingConfigs.getByName("release")
            }
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlin {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        }
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }

    lint {
        checkReleaseBuilds = false
        abortOnError = false
    }

    splits {
        abi {
            isEnable = gradle.startParameter.taskNames.any {
                it.contains("assemble", ignoreCase = true) && it.contains("Release", ignoreCase = true)
            }
            reset()
            include("arm64-v8a", "armeabi-v7a", "x86_64")
            isUniversalApk = true
        }
    }

    applicationVariants.all {
        outputs.all {
            val output = this as? BaseVariantOutputImpl
            if (output != null) {
                val flavorName = name.replaceFirstChar { it.titlecase() }
                val abiSuffix = output.getFilter("ABI")?.let { "-$it" }.orEmpty()
                output.outputFileName = if (flavorName.contains("wear", ignoreCase = true)) {
                    "Wafeer-WearOS-v$appVersionName$abiSuffix.apk"
                } else {
                    "Wafeer-v$appVersionName$abiSuffix.apk"
                }
            }
        }
    }

    sourceSets {
        getByName("main") {
            kotlin.srcDir(layout.buildDirectory.dir("generated/source/changelog"))
        }
        getByName("androidTest") {
            assets.srcDir(files("$projectDir/schemas"))
        }
    }

    packaging {
        resources.excludes += "/META-INF/AL2.0"
        resources.excludes += "/META-INF/LGPL2.1"
        resources.excludes += "/META-INF/LICENSE.md"
        resources.excludes += "/META-INF/LICENSE-notice.md"
    }
    namespace = "com.wafeer.app"

    dependenciesInfo {
        includeInApk = false
        // Disables dependency metadata when building Android App Bundles (for Google Play)
        includeInBundle = false
    }

    androidResources{
        // disable PNG crunching for RB (the aaptOptions.cruncherEnabled = false is deprecated)
        noCompress += listOf("png", "webp")
    }
}

tasks.named("preBuild").configure {
    dependsOn(generateChangelogKotlin)
}

dependencies {
    implementation(project(":sync-contract"))

    constraints {
        implementation("org.jetbrains.kotlin:kotlin-stdlib:2.2.20") {
            because("stdlib pulled in transitively at 2.4.0 by Compose/KSP, compiler on 2.2.x")
        }
        implementation("org.jetbrains.kotlin:kotlin-reflect:2.2.20") {
            because("keep kotlin-reflect aligned with stdlib + compiler")
        }
    }

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.biometric)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.process)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.runtime)
    implementation("androidx.compose.runtime:runtime-saveable")
    implementation(libs.androidx.compose.material)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.wear.compose.material)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.compose.foundation.layout)
    implementation(libs.androidx.foundation)
    implementation(libs.androidx.ui)
    testImplementation(libs.junit)
    testImplementation(libs.touchrobot.core)
    testImplementation(libs.touchrobot.paparazzi)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.turbine)
    testImplementation(libs.google.truth)
    testImplementation(libs.mockk)
    "mockkAgent"(libs.byte.buddy.agent)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.google.truth)
    androidTestImplementation(libs.mockk.android)
    androidTestImplementation(libs.androidx.room.testing)
    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.androidx.compose.foundation.old)
    implementation(libs.androidx.compose.foundation.layout.old)
    implementation(libs.androidx.compose.ui.util)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material3.windowsize)
    implementation(libs.androidx.compose.animation)
    implementation(libs.androidx.compose.ui.tooling.preview.v106)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    implementation(libs.androidx.room.paging)
    implementation(libs.androidx.hilt.navigationcompose)
    implementation(libs.androidx.navigationcompose)
    "wearImplementation"(libs.play.services.wearable)
    "wearImplementation"(libs.kotlinx.coroutines.playservices)
    implementation(libs.androidx.lifecycle.viewmodelcompose)
    implementation(libs.androidx.glance.appwidget)
    implementation(libs.androidx.glance.appwidget.preview)
    implementation(libs.androidx.glance.preview)
    implementation(libs.androidx.glance.material3)
    implementation(libs.androidx.core.splashscreen)
    implementation(libs.dagger)
    implementation(libs.hilt.android)
    implementation(libs.commons.csv)
    implementation(libs.coil.compose)
    implementation(libs.coil.gif)
    implementation(libs.tesseract4android)
    implementation(libs.zxing.core)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.view)
    ksp(libs.androidx.room.compiler)
    ksp(libs.androidx.hilt.compiler)
    ksp(libs.dagger.compiler)
    ksp(libs.hilt.androidcompiler)

    // WorkManager for notifications
    implementation(libs.androidx.work.runtime.ktx)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.androidx.hilt.work)

    // Logcat from Square
    implementation(libs.logcat)

    debugImplementation(libs.androidx.compose.ui.tooling.v106)
    debugImplementation(libs.androidx.compose.ui.testmanifest.v183)
}

// Locale coverage guard.
//
// res/values is the source of truth. Every string there that is not marked
// translatable="false" must also exist in each enforced locale, otherwise the screen falls
// back to the default (Arabic) text for that key and nobody notices until a user does.
//
// Only locales that are already complete are enforced, because the older translations are
// still partial; add a locale here once it reaches 100% coverage. Override the list with
// -Pwafeer.enforcedLocales=en,fa,... (an empty value disables the check).
val enforcedLocales =
    (providers.gradleProperty("wafeer.enforcedLocales").orNull ?: "en,fa")
        .split(',')
        .map { it.trim() }
        .filter { it.isNotEmpty() }

val verifyLocaleStrings by tasks.registering {
    group = "verification"
    description =
        "Fails when a translatable string in res/values is missing from an enforced locale."

    val resRoot = layout.projectDirectory.dir("src/main/res")
    inputs.files(fileTree(resRoot) { include("values*/strings.xml") })
        .withPropertyName("stringResources")
        .withPathSensitivity(PathSensitivity.RELATIVE)
    inputs.property("enforcedLocales", enforcedLocales)

    doLast {
        fun keysOf(file: File): Set<String> {
            val document =
                javax.xml.parsers.DocumentBuilderFactory.newInstance()
                    .newDocumentBuilder()
                    .parse(file)
            val nodes = document.getElementsByTagName("*")
            val keys = sortedSetOf<String>()
            for (i in 0 until nodes.length) {
                val element = nodes.item(i) as? org.w3c.dom.Element ?: continue
                if (element.tagName !in setOf("string", "plurals", "string-array")) continue
                if (element.getAttribute("translatable") == "false") continue
                val name = element.getAttribute("name")
                if (name.isNotEmpty()) keys.add(name)
            }
            return keys
        }

        val defaultFile = resRoot.file("values/strings.xml").asFile
        if (!defaultFile.isFile) throw GradleException("Missing default strings file: $defaultFile")
        val defaultKeys = keysOf(defaultFile)
        val failures = mutableListOf<String>()
        enforcedLocales.forEach { locale ->
            val file = resRoot.file("values-$locale/strings.xml").asFile
            if (!file.isFile) {
                failures.add("values-$locale: strings.xml not found at $file")
                return@forEach
            }
            val missing = (defaultKeys - keysOf(file)).sorted()
            if (missing.isNotEmpty()) {
                val shown = missing.take(40).joinToString(", ")
                val more = if (missing.size > 40) ", … and ${missing.size - 40} more" else ""
                failures.add(
                    "values-$locale is missing ${missing.size} string(s) that values defines: " +
                        shown + more
                )
            }
        }
        if (failures.isNotEmpty()) {
            throw GradleException(
                "Locale strings are incomplete. Translate the missing keys, mark them " +
                    "translatable=\"false\", or narrow the enforced locales with " +
                    "-Pwafeer.enforcedLocales=<comma-separated>.\n" +
                    failures.joinToString("\n")
            )
        }
        logger.lifecycle(
            "verifyLocaleStrings: ${enforcedLocales.joinToString()} cover all " +
                "${defaultKeys.size} translatable keys in res/values."
        )
    }
}

tasks.matching { it.name == "check" }.configureEach { dependsOn(verifyLocaleStrings) }

val prepareReleaseNotes by tasks.registering {
    group = "wafeer"
    description =
        "Generate fastlane/metadata/android/en-US/changelogs/<versionCode>.txt from git log between tags, then regenerate the compiled-in GeneratedChangelog.kt."

    doLast {
        val versionTag = normalizedVersionTag(versionTagFromEnvOrProperty())
            ?: normalizedVersionTag(gitOutput("describe", "--tags", "--exact-match"))
            ?: normalizedVersionTag(gitOutput("describe", "--tags", "--abbrev=0"))
            ?: throw GradleException(
                "No version tag found. Set VERSION_TAG env var (e.g. VERSION_TAG=v1.3.0) " +
                    "or create a git tag before running this task."
            )

        val versionCode = versionCodeFrom(versionTag.removePrefix("v"))

        val endRef =
            if (gitOutput("rev-parse", "--verify", "--quiet", "$versionTag^{commit}") != null) {
                versionTag
            } else {
                "HEAD"
            }

        val previousTag =
            gitOutput("describe", "--tags", "--abbrev=0", "$versionTag^") ?: gitOutput(
                "describe", "--tags", "--abbrev=0"
            ) ?: ""

        val commits = if (previousTag.isNotBlank()) {
            gitOutput("log", "$previousTag..$endRef", "--pretty=format:- %s")
                ?: "- Initial release."
        } else {
            gitOutput("log", endRef, "--pretty=format:- %s") ?: "- Initial release."
        }

        val changelogContent =
            if (commits.isBlank()) "- Minor improvements and bug fixes." else commits

        val changelogDir = file("$rootDir/fastlane/metadata/android/en-US/changelogs")
        changelogDir.mkdirs()
        val txtFile = File(changelogDir, "$versionCode.txt")
        txtFile.writeText(changelogContent + "\n", Charsets.UTF_8)
        logger.lifecycle(
            "Wrote ${txtFile.path} (${
                commits.lines().count()
            } bullet(s), " + "versionTag=$versionTag, range=$previousTag..$endRef)"
        )

    }

    finalizedBy("generateChangelogKotlin")
}

val generateChangelogKotlin by tasks.registering {
    group = "wafeer"
    description =
        "Generate app/build/generated/source/changelog/GeneratedChangelog.kt from fastlane/metadata/android/en-US/changelogs/*.txt. The runtime reads the generated Kotlin directly — no assets/changelog.json intermediate."

    val fastlaneRootDir = file("$rootDir/fastlane/metadata/android")
    val fastlaneDir = file("$rootDir/fastlane/metadata/android/en-US/changelogs")
    val outputDir = layout.buildDirectory.dir("generated/source/changelog")

    inputs.dir(fastlaneRootDir).withPropertyName("fastlaneChangelogDir")
    outputs.dir(outputDir).withPropertyName("generatedChangelogDir")

    doLast {
        val outDir = outputDir.get().asFile
        outDir.mkdirs()

        val txtFiles = fastlaneDir.takeIf { it.isDirectory }
            ?.listFiles { f -> f.isFile && f.name.endsWith(".txt") }
            ?.sortedByDescending { changelogVersionCodeFromFileName(it.name) }
            ?: emptyList()

        if (txtFiles.isEmpty()) {
            File(outDir, "GeneratedChangelog.kt").writeText(
                """
                package com.wafeer.app.generated

                import com.wafeer.app.domain.model.changelog.VersionRelease

                object GeneratedChangelog {
                    val releases: List<VersionRelease> = emptyList()
                    fun getReleases(langCode: String): List<VersionRelease> = releases
                }
                """.trimIndent()
            )
            logger.warn("No changelog .txt files at ${fastlaneDir.path}; emitted empty GeneratedChangelog.kt")
            return@doLast
        }

        val localeDirs = mapOf(
            "en" to "en-US",
            "ar" to "ar",
            "fr" to "fr-FR",
            "es" to "es-ES",
            "de" to "de-DE",
            "it" to "it-IT",
            "pt" to "pt-PT",
            "ru" to "ru-RU",
            "zh" to "zh-CN",
            "ja" to "ja-JP",
            "ko" to "ko-KR",
            "hi" to "hi-IN",
            "el" to "el-GR",
            "bg" to "bg-BG",
        )

        val releaseDates = mutableMapOf<Int, String>()
        for (txt in txtFiles) {
            val code = changelogVersionCodeFromFileName(txt.name)
            if (code > 0) {
                releaseDates[code] = changelogResolveReleaseDate(changelogVersionCodeToName(code))
            }
        }

        val sb = StringBuilder()
        sb.appendLine("// AUTO-GENERATED by :app:generateChangelogKotlin — do not edit by hand.")
        sb.appendLine("// Source of truth: fastlane/metadata/android/<locale>/changelogs/*.txt")
        sb.appendLine("// Regenerate via: ./gradlew :app:generateChangelogKotlin")
        sb.appendLine()
        sb.appendLine("package com.wafeer.app.generated")
        sb.appendLine()
        sb.appendLine("import com.wafeer.app.domain.model.changelog.ChangelogItem")
        sb.appendLine("import com.wafeer.app.domain.model.changelog.ReleaseType")
        sb.appendLine("import com.wafeer.app.domain.model.changelog.VersionRelease")
        sb.appendLine()
        sb.appendLine("object GeneratedChangelog {")

        for ((langCode, folderName) in localeDirs) {
            val langDir = File(fastlaneRootDir, "$folderName/changelogs")
            sb.appendLine("    private val releases_$langCode: List<VersionRelease> by lazy {")
            sb.appendLine("        listOf(")
            var isFirst = true
            for (enTxt in txtFiles) {
                val versionCode = changelogVersionCodeFromFileName(enTxt.name)
                if (versionCode <= 0) continue
                val versionName = changelogVersionCodeToName(versionCode)
                val releaseDate = releaseDates[versionCode] ?: continue
                val localizedFile = File(langDir, enTxt.name).takeIf { it.isFile } ?: enTxt
                val items = parseChangelogTxtItems(localizedFile.readText())
                if (items.isEmpty()) continue

                if (!isFirst) sb.appendLine(",")
                sb.append("            VersionRelease(")
                sb.append("versionCode = $versionCode, ")
                sb.append("versionName = ${kotlinStringLiteral(versionName)}, ")
                sb.append("releaseDate = ${kotlinStringLiteral(releaseDate)},")
                sb.appendLine()
                sb.appendLine("                items = listOf(")

                for ((idx, item) in items.withIndex()) {
                    sb.append("                    ChangelogItem(")
                    sb.append("title = ${kotlinStringLiteral(item["title"] as String)}, ")
                    sb.append("type = ReleaseType.${item["type"]}")
                    sb.append(")")
                    if (idx < items.lastIndex) sb.append(",")
                    sb.appendLine()
                }

                sb.append("                )")
                sb.append(")")
                isFirst = false
            }
            sb.appendLine()
            sb.appendLine("        )")
            sb.appendLine("    }")
            sb.appendLine()
        }

        sb.appendLine("    val releases: List<VersionRelease> get() = releases_en")
        sb.appendLine()
        sb.appendLine("    fun getReleases(langCode: String): List<VersionRelease> = when (langCode.lowercase().substringBefore('-').substringBefore('_')) {")
        for (langCode in localeDirs.keys) {
            sb.appendLine("        \"$langCode\" -> releases_$langCode")
        }
        sb.appendLine("        else -> releases_en")
        sb.appendLine("    }")
        sb.appendLine("}")

        File(outDir, "GeneratedChangelog.kt").writeText(sb.toString())
        logger.lifecycle("Generated ${txtFiles.size} release(s) across ${localeDirs.size} locales into ${outDir.name}")
    }
}

fun changelogVersionCodeFromFileName(fileName: String): Int =
    fileName.substringBeforeLast('.').toIntOrNull() ?: 0

// The versionCode is not a version name and must never be read as one: 30102 is v1.1.0, and
// the old arithmetic here turned it into "3.1.2". Every shipped code is listed by hand, and
// anything unknown falls back to the version the build actually carries.
fun changelogVersionCodeToName(code: Int): String {
    if (code == appVersionCode) return appVersionName
    return when (code) {
        30100 -> "1.0.0"
        30101 -> "1.0.1"
        30102 -> "1.1.0"
        30103 -> "1.1.1"
        30107 -> "1.1.2"
        30108 -> "1.2.0"
        30109 -> "1.2.1"
        else -> appVersionName
    }
}

fun parseChangelogTxtItems(text: String): List<Map<String, Any?>> {
    val items = mutableListOf<Map<String, Any?>>()
    val summaryPatterns = listOf(
        Regex("^initial (public )?release\\.?$", RegexOption.IGNORE_CASE),
        Regex("^first (public )?release\\.?$", RegexOption.IGNORE_CASE),
        Regex("^(bug fixes and )?various improvements\\.?$", RegexOption.IGNORE_CASE),
        Regex("^minor improvements( and bug fixes)?\\.?$", RegexOption.IGNORE_CASE),
        Regex("^stability improvements\\.?$", RegexOption.IGNORE_CASE),
        Regex("^chore\\b.*", RegexOption.IGNORE_CASE),
    )

    for (rawLine in text.lines()) {
        val line = rawLine.trim().trimEnd(',', ' ')
        if (line.isEmpty()) continue

        val bulletContent = when {
            line.startsWith("- ") -> line.removePrefix("- ")
            line.startsWith("* ") -> line.removePrefix("* ")
            else -> continue
        }
        val cleaned = bulletContent.trim().trimEnd('.').trim()
        if (cleaned.isEmpty()) continue
        if (summaryPatterns.any { it.matches(cleaned) }) continue

        items.add(
            mapOf(
                "title" to humanizeChangelogTitle(cleaned),
                "type" to classifyChangelogType(cleaned),
            )
        )
    }
    return items
}

fun classifyChangelogType(text: String): String {
    val lower = text.lowercase()
    val prefixType = when {
        lower.startsWith("feat:") || lower.startsWith("feat(") || lower.startsWith("feature:") || lower.startsWith("feature(") -> "FEATURE"
        lower.startsWith("fix:") || lower.startsWith("fix(") || lower.startsWith("bug:") || lower.startsWith(
            "bug("
        ) -> "BUG_FIX"

        lower.startsWith("refactor:") || lower.startsWith("refactor(") || lower.startsWith("perf:") || lower.startsWith(
            "perf("
        ) || lower.startsWith("improve:") || lower.startsWith("improve(") -> "IMPROVEMENT"

        else -> null
    }
    if (prefixType != null) return prefixType

    return when {
        lower.contains("fix") || lower.contains("bug") || lower.contains("crash") || lower.contains(
            "resolve"
        ) || lower.contains("issue") || lower.contains("patch") -> "BUG_FIX"

        else -> "IMPROVEMENT"
    }
}

fun humanizeChangelogTitle(text: String): String {
    var t = text
    val conventionalPrefixes = listOf(
        "feat:", "feat(",
        "feature:", "feature(",
        "fix:", "fix(",
        "bug:", "bug(",
        "refactor:", "refactor(",
        "perf:", "perf(",
        "improve:", "improve(",
    )
    for (prefix in conventionalPrefixes) {
        if (t.lowercase().startsWith(prefix)) {
            val remainder = t.substring(prefix.length)
            t = if (prefix.endsWith("(")) {
                // Conventional Commits `feat(scope): rest` form
                val close = remainder.indexOf("):")
                if (close >= 0) remainder.substring(close + 2) else remainder
            } else {
                remainder
            }
            break
        }
    }
    t = t.trim()
    if (t.isEmpty()) return t
    return t[0].uppercaseChar() + t.substring(1)
}

fun changelogResolveReleaseDate(versionName: String): String {
    // The entry for the build being made is dated today; every older entry keeps the day its
    // own tag shipped, so a released version does not drift with later builds.
    if (versionName == appVersionName) return changelogTodayIsoDate()
    val tag = "v$versionName"
    return gitOutput("log", "-1", "--format=%cs", tag) ?: changelogTodayIsoDate()
}

private fun changelogTodayIsoDate(): String {
    val daysSinceEpoch = System.currentTimeMillis() / 86_400_000L
    val z = daysSinceEpoch + 719468L
    val era = if (z < 0L) (z - 146096L) / 146097L else z / 146097L
    val doe = z - era * 146097L
    val yoe = (doe - doe / 1460L + doe / 36524L - doe / 146096L) / 365L
    val y = yoe + era * 400L
    val doy = doe - (365L * yoe + yoe / 4L - yoe / 100L)
    val mp = (5L * doy + 2L) / 153L
    val d = (doy - (153L * mp + 2L) / 5L + 1L).toInt()
    val m = if (mp < 10L) (mp + 3L).toInt() else (mp - 9L).toInt()
    val year = if (m <= 2) (y + 1L).toInt() else y.toInt()
    return "%04d-%02d-%02d".format(year, m, d)
}

fun kotlinStringLiteral(s: String): String {
    val escaped = s
        .replace("\\", "\\\\")
        .replace("\"", "\\\"")
        .replace("\n", "\\n")
        .replace("\r", "\\r")
        .replace("\t", "\\t")
        .replace("$", "\\$")
    return "\"$escaped\""
}

fun normalizedVersionTag(tag: String?): String? {
    val normalizedTag = tag?.removePrefix("refs/tags/") ?: return null
    return normalizedTag.takeIf { it.matches(Regex("^v?\\d+\\.\\d+\\.\\d+(-[A-Za-z0-9.-]+)?$")) }
}

fun versionTagFromEnvOrProperty(): String? =
    System.getProperty("VERSION_TAG")
        ?: System.getenv("VERSION_TAG")
        ?: System.getenv("GITHUB_REF_NAME")

fun versionCodeFrom(versionName: String): Int {
    val parts = versionName.split("-", limit = 2).first().split(".").map { it.toIntOrNull() ?: 0 }
    val major = parts.getOrElse(0) { 0 }
    val minor = parts.getOrElse(1) { 0 }
    val patch = parts.getOrElse(2) { 0 }

    val code = major * 10_000 + minor * 100 + patch
    return if (code > 0) code else 1
}
