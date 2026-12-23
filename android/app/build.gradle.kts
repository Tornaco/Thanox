import tornaco.project.android.thanox.Configs
import tornaco.project.android.thanox.Configs.keyStoreAlias
import tornaco.project.android.thanox.Configs.keyStorePassword
import tornaco.project.android.thanox.Configs.magiskModuleBuildDir
import tornaco.project.android.thanox.aapt
import tornaco.project.android.thanox.log
import kotlin.random.Random

plugins {
    alias(libs.plugins.agp.app)
    alias(libs.plugins.legacy.kapt)
    alias(libs.plugins.ksp)
    alias(libs.plugins.kotlin.parcelize)
    alias(libs.plugins.dagger.hilt.android)
    alias(libs.plugins.compose.compiler)
}

android {
    defaultConfig {
        namespace = "github.tornaco.android.thanos"
        applicationId = Configs.thanoxAppId
        multiDexEnabled = true
    }

    signingConfigs {
        create("release") {
            Configs.KeyStorePath.also {
                storeFile = rootProject.file(it)
                storePassword = keyStorePassword()
                keyAlias = keyStoreAlias()
                keyPassword = keyStorePassword()
            }
        }
    }

    buildTypes {
        val noMinify = project.findProperty("no-minify")?.toString()
            .toBoolean() || project.findProperty("noMinify")?.toString().toBoolean()
        log("noMinify: $noMinify")

        getByName("release") {
            isMinifyEnabled = !noMinify
            isShrinkResources = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
                "proguard-rules-dynamic.pro"
            )
            signingConfig = signingConfigs.getByName("release")
        }

        getByName("debug") {
            isMinifyEnabled = !noMinify
            isShrinkResources = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("release")
        }
    }

    flavorDimensions.add("market")
    productFlavors {
        create("row") {
            dimension = "market"
            versionNameSuffix = "-row"
        }
        create("prc") {
            dimension = "market"
            versionNameSuffix = "-prc"
        }

    }

    buildFeatures {
        compose = true
        buildConfig = true
        aidl = true
        renderScript = false
        resValues = false
        shaders = false
        viewBinding = true
        dataBinding = true
    }

    packaging {
        resources.excludes.add("META-INF/rxjava.properties")
        resources.excludes.add("META-INF/androidx.room_room-runtime.version")
        resources.excludes.add("META-INF/LICENSE-LGPL-2.1.txt")
        resources.excludes.add("META-INF/LICENSE-LGPL-3.txt")
        resources.excludes.add("META-INF/LICENSE-W3C-TEST")
        resources.excludes.add("META-INF/DEPENDENCIES")
        resources.excludes.add("META-INF/base.kotlin_module")
        resources.excludes.add("META-INF/AL2.0")
        resources.excludes.add("META-INF/LGPL2.1")
    }
}

// Compose 1.13 的 AAR metadata compileSdk 门槛检查已在 gradle.properties 全局跳过。
base {
    archivesName.set("thanox_${Configs.thanoxVersionName}(${Configs.thanoxVersionCode})")
}

dependencies {
    implementation(libs.dagger.hilt.android)
    implementation(libs.dagger.hilt.navigation.compose)
    ksp(libs.dagger.hilt.android.compiler)
    implementation(libs.dagger.hilt.android)

    implementation(libs.glide.landscapist)
    implementation(libs.glide)
    kapt(libs.glide.compiler)

    implementation(libs.kotlinx.serialization.json.jvm)
    implementation(libs.kotlin.reflect)

    implementation(libs.navigation.compose)
    implementation(libs.accompanist.placeholder.material)

    implementation(libs.core.splashscreen)
    implementation(libs.androidx.adaptive)
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.core.ktx)
    // Note: Do not upgrade this lib, ComposeOverlay.
    implementation(libs.lifecycle.runtime.ktx)
    implementation(libs.activity.compose)
    implementation(libs.swiperefreshlayout)
    implementation(libs.datastore.preferences)
    implementation(libs.androidx.recyclerview)
    implementation(libs.androidx.interpolator)
    implementation(libs.androidx.preference)
    implementation(libs.androidx.paging.runtime)
    implementation(libs.constraint.layout)
    implementation(libs.browser)
    implementation(libs.androidx.biometric)
    implementation(libs.androidx.lifecycle.common)
    implementation(libs.androidx.lifecycle.extensions)
    implementation(libs.androidx.work.runtime)
    implementation(libs.androidx.work.runtime.ktx)

    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.ui.tooling)
    implementation(libs.compose.ui.viewbinding)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.compose.material3)
    implementation(libs.compose.material)
    implementation(libs.navigation.compose)
    implementation(libs.compose.material.icons.core)
    implementation(libs.compose.material.icons.extended)

    // miuix — liquid glass floating bottom navigation bar
    implementation(libs.miuix.ui)
    implementation(libs.miuix.blur)
    implementation(libs.miuix.glass)
    implementation(libs.miuix.nav)
    implementation(libs.miuix.icons.symbol)

    implementation(libs.orbit.compose)
    implementation(libs.orbit.viewmodel)

    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.okhttp)
    implementation(libs.logging.interceptor)
    implementation(libs.gson)

    releaseImplementation(libs.chucker.no.op)
    debugImplementation(libs.chucker)

    implementation(libs.codeview)

    // https://github.com/LibChecker/LibChecker-Rules-Bundle
    implementation(libs.libchecker.rules.bundle)
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)

    implementation(libs.lottie.compose)
    implementation(libs.lottie)

    implementation(libs.glide.landscapist)

    implementation(libs.accompanist.systemuicontroller)
    implementation(libs.accompanist.pager)
    implementation(libs.accompanist.swiperefresh)
    implementation(libs.accompanist.flowlayout)
    implementation(libs.accompanist.navigation.animation)

    implementation(libs.timber)
    implementation(libs.coil.compose)

    implementation(libs.mpandroidchart)
    implementation(libs.licensesdialog)

    implementation(libs.listenablefuture)

    compileOnly(libs.libxposed.api)
    compileOnly(files("${rootProject.rootDir.path}/android_sdk/xposed-api-82.jar"))
    compileOnly(files("${rootProject.rootDir.path}/internal/Thanox-Internal/android_framework/patchx-entry-100/libs/libxposed100api.jar"))

    implementation(libs.hiddenapibypass)

    implementation(libs.retrofit)
    implementation(libs.retrofit.converter.gson)
    implementation(libs.retrofit.adapter.rxjava2)

    implementation(libs.guava.android)

    implementation(libs.libsu.core)

    implementation(libs.lottie.compose)
    implementation(libs.lottie)

    implementation(project(":third_party:storage"))

    implementation(project(":modules:module_common"))
    implementation(project(":modules:module_filepicker"))
    implementation(project(":modules:module_sub"))
    implementation(project(":modules:module_feature_launcher"))
    implementation(project(":modules:module_bpok"))

    implementation(project(":android_framework:base"))
    implementation(project(":android_framework:res"))
    implementation(project(":android_framework:patch-magisk:patch-framework"))
    implementation(project(":android_framework:services"))
    implementation(project(":android_framework:db"))
    implementation(project(":android_framework:patchx-entry-legacy"))
    implementation(project(":android_framework:patchx-entry-100"))
    implementation(project(":android_framework:patchx-entry-101"))
    implementation(project(":android_framework:utils"))

    implementation(project(":shizuku:ui"))

    implementation(project(":third_party:apkbuilder"))

    implementation(project(":third_party:time-duration-picker"))
    implementation(project(":third_party:dateformatter"))
    implementation(project(":third_party:recyclerview-fastscroll"))
    implementation(project(":third_party:search"))
    implementation(project(":third_party:remix"))
    implementation(project(":third_party:reorderable"))
    implementation(project(":third_party:compose-color-picker"))
    implementation(libs.libxposed.service)
}

val generateProguardRules by tasks.registering {
    doLast {
        val ruleFile = file("proguard-rules-dynamic.pro")
        ruleFile.writeText("")

        ruleFile.apply {
            appendText("-repackageclasses ${generateRandomPackageName()}")
            appendText(System.lineSeparator())
        }

        ruleFile.appendText(System.lineSeparator())
        ruleFile.appendText(
            """
            -obfuscationdictionary proguard_dict.txt
            -classobfuscationdictionary proguard_dict.txt
            -packageobfuscationdictionary proguard_dict.txt
        """.trimIndent()
        )
    }
}

fun generateRandomPackageName(): String {
    val packageParts = mutableListOf<String>()
    val partCount = Random.nextInt(2, 5)

    for (i in 1..partCount) {
        val partLength = Random.nextInt(3, 8)
        val part = (1..partLength)
            .map { ('a'..'z').random() } // 随机生成小写字母
            .joinToString("")
        packageParts.add(part)
    }

    return packageParts.joinToString(".")
}

tasks.named("preBuild") {
    dependsOn(generateProguardRules)
}

typealias Properties = java.util.Properties
typealias UUID = java.util.UUID
typealias Date = java.util.Date

typealias GoogleFiles = com.google.common.io.Files
androidComponents {
    onVariants { variant ->
        // Package magisk mods.
        val variantCapped = variant.name.replaceFirstChar { it.uppercase() }
        log("variantCapped=${variantCapped}")
        val processResTaskName = "process${variantCapped}Resources"
        log("processResTaskName=${processResTaskName}")
        tasks.matching { it.name == processResTaskName }.configureEach {
            doLast {
                packageMagiskRes(processResTaskName)
            }
        }
    }
}

fun Project.packageMagiskRes(processResTaskName: String) {
    tasks.getByPath(processResTaskName).outputs.files.forEach { output ->
        output.listFiles()?.forEach { resFile ->
            log("$processResTaskName output res file: ${resFile.absolutePath}")
            val isResources = resFile.name.contains("resources-")
            if (isResources) {

                log(
                    """
                            
                             __  __    _    ____ ___ ____  _  __
                            |  \/  |  / \  / ___|_ _/ ___|| |/ /
                            | |\/| | / _ \| |  _ | |\___ \| ' /
                            | |  | |/ ___ \ |_| || | ___) | . \
                            |_|  |_/_/   \_\____|___|____/|_|\_\
                            
                        """.trimIndent()
                )

                log("Will add mod files into: $resFile")
                val aapt = aapt()

                val modFiles =
                    GoogleFiles.fileTraverser()
                        .depthFirstPostOrder(magiskModuleBuildDir)
                        .filter { it.isFile }
                        // Ignore .xxx files.
                        .filter { !it.name.startsWith(".") }
                        .map { it.relativeTo(magiskModuleBuildDir) }

                copy {
                    from(magiskModuleBuildDir)
                    into(resFile.parentFile)
                }

                modFiles.forEach { modFile ->
                    val process = ProcessBuilder(
                        aapt,
                        "add -v",
                        resFile.name,
                        modFile.path
                    )
                        .directory(resFile.parentFile)
                        .inheritIO()
                        .start()
                    val exitCode = process.waitFor()
                    check(exitCode == 0) {
                        "aapt add failed for ${modFile.path} with exit code $exitCode"
                    }
                }
            }
        }
    }
}
