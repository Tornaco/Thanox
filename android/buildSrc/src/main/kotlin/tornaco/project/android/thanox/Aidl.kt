package tornaco.project.android.thanox

import org.gradle.api.Project
import org.gradle.api.tasks.SourceSetContainer
import org.gradle.kotlin.dsl.get
import org.gradle.kotlin.dsl.the
import java.io.File


fun Project.aidlBuildDir(): File {
    return File(layout.buildDirectory.asFile.get(), "generated/sources/aidl")
}

fun Project.addAidlTask() {
    tasks.register("idlGen") {
        group = "idl"
        doLast {
            val projectPrebuiltAndroidSdkDir = File(rootProject.projectDir, "android_sdk")
            val javaSrcDirs = project.the<SourceSetContainer>()["main"].java.srcDirs
            println("aidlTask, javaSrcDirs: $javaSrcDirs")

            println("aidl executable file: ${aidl()}, is it exists? ${File(aidl()).exists()}")

            val outDir = aidlBuildDir()

            javaSrcDirs.forEach { srcDir ->
                val tree = fileTree(srcDir)
                tree.forEach { file ->
                    if (file.name.endsWith(".aidl")) {
                        val aidlPath = file.path
                        val command = arrayOf(
                            aidl(),
                            "-I$srcDir",
                            "--out=$outDir",
                            "-p$projectPrebuiltAndroidSdkDir/framework.aidl",
                            "-p$projectPrebuiltAndroidSdkDir/thanos.aidl",
                            aidlPath
                        )
                        println("Command: ${command.joinToString(" ")}")
                        val process = ProcessBuilder(*command)
                            .directory(project.projectDir)
                            .inheritIO()
                            .start()
                        val exitCode = process.waitFor()
                        check(exitCode == 0) { "AIDL failed for $aidlPath with exit code $exitCode" }
                    }
                }
            }
        }
    }

    tasks.named("compileJava") {
        dependsOn("idlGen")
    }
    tasks.named("compileKotlin") {
        dependsOn("idlGen")
        if (tasks.findByName("generateProto") != null) {
            dependsOn("generateProto")
        }
    }
    tasks.named("build") {
        dependsOn("idlGen")
    }
}

private fun Project.aidl() = buildTools("aidl")