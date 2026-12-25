/*
 * TEMPLATE ONLY — do not apply until the Android app module exists and
 * the current AGP/Kotlin/Gradle versions have been compatibility-checked.
 *
 * Add this plugin version declaration to the ROOT build.gradle.kts plugins block:
 *
 * plugins {
 *     id("com.chaquo.python") version "17.2.0" apply false
 * }
 *
 * Then add the plugin to exactly ONE Android app/library module:
 */
plugins {
    id("com.chaquo.python")
}

/*
 * Merge the following settings into the app module's existing android block.
 * Do not replace existing sdk/ABI configuration without reviewing it.
 */
android {
    defaultConfig {
        minSdk = 24
        ndk {
            // Candidate only. Verify the handset and emulator ABIs first.
            abiFilters += listOf("arm64-v8a", "x86_64")
        }
    }
}

/*
 * Add to the module-level Gradle file. Chaquopy's default source directory is
 * src/main/python. Copy the reviewed pack source there or configure an
 * explicitly verified relative source path after the app module is created.
 */
chaquopy {
    defaultConfig {
        version = "3.13"
        // Keep pip block absent while requirements-android.lock is empty.
        // External package additions require separate license/ABI/SBOM approval.
    }
}
