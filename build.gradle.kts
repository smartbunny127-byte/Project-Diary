// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
  alias(libs.plugins.android.application) apply false
  alias(libs.plugins.kotlin.compose) apply false
  alias(libs.plugins.google.devtools.ksp) apply false
  alias(libs.plugins.secrets) apply false
  alias(libs.plugins.google.services) apply false
}

val debugApkFile = layout.projectDirectory.file("app/build/outputs/apk/debug/app-debug.apk")
val artifactsDir = layout.projectDirectory.dir("artifacts")
val releaseDir = layout.projectDirectory.dir("release")

val copyDebugApkToArtifacts by tasks.registering(Copy::class) {
  from(debugApkFile)
  into(artifactsDir)
}

val copyDebugApkToRelease by tasks.registering(Copy::class) {
  from(debugApkFile)
  into(releaseDir)
}

val packageFullReleaseZip by tasks.registering(Zip::class) {
  dependsOn(copyDebugApkToArtifacts, copyDebugApkToRelease)
  archiveFileName.set("Project-Diary-v1.0.0-Full-Package.zip")
  destinationDirectory.set(releaseDir)

  into("Project-Diary/android-project") {
    from(layout.projectDirectory) {
      exclude(
        ".git/**",
        ".gradle/**",
        ".kotlin/**",
        ".idea/**",
        "build/**",
        "app/build/**",
        ".build-outputs/**",
        "artifacts/**",
        "release/**",
        "website/**",
        "debug.keystore",
        ".env",
        "local.properties",
        "*-debug.log",
        "node_modules/**",
        "*.zip",
      )
    }
  }

  into("Project-Diary/artifacts") {
    from(debugApkFile)
    from(layout.projectDirectory.file("artifacts/README-INSTALLATION.md"))
    from(layout.projectDirectory.file("artifacts/BUILD-INFO.txt"))
  }

  into("Project-Diary/release") {
    from(layout.projectDirectory.file("release/RELEASE-NOTES.md"))
    from(layout.projectDirectory.file("release/CHANGELOG.md"))
    from(layout.projectDirectory.file("release/VERSION.txt"))
  }
}

tasks.register("packageFullRelease") {
  dependsOn(packageFullReleaseZip)
  val artifactsApk = layout.projectDirectory.file("artifacts/app-debug.apk").asFile
  val releaseApk = layout.projectDirectory.file("release/app-debug.apk").asFile
  val zipFile = layout.projectDirectory.file("release/Project-Diary-v1.0.0-Full-Package.zip").asFile
  doLast {
    check(artifactsApk.exists() && artifactsApk.length() > 0L) { "artifacts/app-debug.apk missing or empty" }
    check(releaseApk.exists() && releaseApk.length() > 0L) { "release/app-debug.apk missing or empty" }
    check(zipFile.exists() && zipFile.length() > 0L) { "Project-Diary-v1.0.0-Full-Package.zip missing or empty" }
    java.util.zip.ZipFile(zipFile).use { zf ->
      val apkEntry = zf.getEntry("Project-Diary/artifacts/app-debug.apk")
      check(apkEntry != null && apkEntry.size > 0L) {
        "Project-Diary/artifacts/app-debug.apk missing or empty inside ZIP"
      }
      println("VERIFIED artifacts/app-debug.apk: ${artifactsApk.length()} bytes")
      println("VERIFIED release/app-debug.apk: ${releaseApk.length()} bytes")
      println("VERIFIED release/Project-Diary-v1.0.0-Full-Package.zip: ${zipFile.length()} bytes (${zf.size()} entries, APK entry=${apkEntry.size} bytes)")
    }
  }
}

