@file:Suppress("UnstableApiUsage")

rootProject.name = "Thanox"

pluginManagement {
    repositories {
        maven(url = "https://maven.aliyun.com/repository/gradle-plugin")
        maven(url = "https://maven.aliyun.com/repository/google")
        maven(url = "https://maven.aliyun.com/repository/public")
        gradlePluginPortal()
        google()
        mavenCentral()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.PREFER_SETTINGS)
    repositories {
        // 国内镜像前置：dl.google.com 在部分网络下 TLS 握手会被中断。
        maven(url = "https://maven.aliyun.com/repository/google")
        maven(url = "https://maven.aliyun.com/repository/public/")
        google()
        mavenCentral()
        mavenLocal()

        maven(url = "https://jitpack.io")
        maven(url = "https://oss.sonatype.org/content/repositories/snapshots")
        maven(url = "https://jcenter.bintray.com")
    }
}



include(":app")
// include(":app_shizuku")
include(":shortcut_stub")

include(":annotation_processors:xposed_hook_annotation")
include(":annotation_processors:xposed_hook_compiler")

// Modules.
include(":modules:module_common")
include(":modules:module_filepicker")

include(":third_party:dateformatter")
include(":third_party:recyclerview-fastscroll")
include(":third_party:search")
include(":third_party:apkbuilder")
include(":third_party:time-duration-picker")
include(":third_party:remix")
include(":third_party:compose-color-picker")
include(":third_party:reorderable")
include(":third_party:storage")
include(":third_party:storage-compose")

include(":android_framework:base")
include(":android_framework:res")
include(":android_framework:patchx-lib")
include(":android_framework:hidden-api")
include(":android_framework:dex-maker")
include(":android_framework:patch-common")

include(":android_framework:patch-magisk:module")
include(":android_framework:patch-magisk:bridge")
include(":android_framework:patch-magisk:bridge-dex-app")
include(":android_framework:patch-magisk:patch-framework")

//
//include(":shortcut_stub")

val internalProjects = listOf(
    ":modules:module_sub",
    ":modules:module_feature_launcher",
    ":modules:module_bpok",
    ":third_party:sec_net",
    ":android_framework:tests",
    ":android_framework:db",
    ":android_framework:services",
    ":android_framework:services-28",
    ":android_framework:services-29",
    ":android_framework:services-30",
    ":android_framework:services-31",
    ":android_framework:services-32",
    ":android_framework:services-33",
    ":android_framework:services-34",
    ":android_framework:services-35",
    ":android_framework:patchx-entry-legacy",
    ":android_framework:patchx-entry-100",
    ":android_framework:patchx-entry-101",
    ":android_framework:patchx-entry",
    ":android_framework:patchx",
    ":android_framework:patchx-29",
    ":android_framework:patchx-30",
    ":android_framework:patchx-31",
    ":android_framework:utils",
    // Shizuku
    ":shizuku:core",
    ":shizuku:services",
    ":shizuku:ui",
    ":shizuku:app",
)

internalProjects.forEach {
    val dir = file("internal/Thanox-Internal${it.replace(":", File.separator)}")
    // Gradle 9 requires every included project to have an existing directory.
    if (!dir.exists()) {
        println("internalProject skipped (missing dir): $it")
        return@forEach
    }
    println("internalProject: $it")
    include(it)
    project(it).projectDir = dir

}
