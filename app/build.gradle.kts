import org.gradle.api.DefaultTask
import org.gradle.api.file.DirectoryProperty
import org.gradle.api.tasks.Internal
import org.gradle.api.tasks.OutputDirectory
import org.gradle.api.tasks.TaskAction
import java.io.File
import java.net.URI
import java.security.MessageDigest
import java.util.zip.GZIPInputStream
import java.util.zip.ZipFile

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
}

data class PinnedMithiArtifact(
    val url: String,
    val cacheRelPath: String,
    val assetRelPath: String,
    val expectedSize: Long,
    val expectedSha256: String
)

abstract class PrepareMithiAssetsTask : DefaultTask() {
    @get:OutputDirectory
    abstract val outputAssetsDir: DirectoryProperty

    @get:Internal
    abstract val downloadCacheDir: DirectoryProperty

    @TaskAction
    fun prepare() {
        val modelRev = "b56ed156bbcbd059bc70985542c01c16ed1d06ef"
        val demoRev = "3638bcfb4a32ba0c0953e0fae7bfbfcb48b8c587"
        val hfModelBase = "https://huggingface.co/Oomni/mithi-tiny/resolve/$modelRev"
        val hfDemoBase = "https://huggingface.co/spaces/Oomni/mithi-tiny-demo/resolve/$demoRev"

        val pinnedArtifacts = listOf(
            PinnedMithiArtifact("$hfModelBase/LICENSE", "LICENSE", "LICENSE", 11357L, "c71d239df91726fc519c6eb72d318ec65820627232b2f796219e87dcf35d0ab4"),
            PinnedMithiArtifact("$hfModelBase/chars.json", "chars.json", "chars.json", 4317L, "8ef3b7ecd5e440f9daffa1c160fc2980aae5c8d12524e66776aaa9a6128e8ee6"),
            PinnedMithiArtifact("$hfModelBase/config.json", "config.json", "config.json", 3775L, "289b6b49595d7620f3666b2b827fd627997ac4c0349cd32c6c2741bafee40b38"),
            PinnedMithiArtifact("$hfModelBase/onnx/files.json", "onnx/files.json", "onnx/files.json", 233L, "9904a728352484b0331c346b7ecfc94f1d296bc596b1232868233ae61a1f60c3"),
            PinnedMithiArtifact("$hfModelBase/onnx/mithi.json", "mithi.json", "onnx/mithi.json", 5118L, "7d488d209a04528f19cd3e3d1dc410dcee12b87e8b9f37195415213c55836a59"),
            PinnedMithiArtifact("$hfModelBase/onnx/voices.json", "voices.json", "onnx/voices.json", 5373L, "5c7e1b11c6df8a28ef07040177d9213c16a2a46e2e5f4783c2175e54e7fc7090"),
            PinnedMithiArtifact("$hfModelBase/onnx/depth.json", "depth.json", "onnx/depth.json", 8596L, "b3bdd65a8544a6abb143df1013857df71dcaa89c0767620c591dbd8c6d22f337"),
            PinnedMithiArtifact("$hfModelBase/onnx/depth.bin.gz", "depth.bin.gz", "onnx/depth.bin.gz", 615166L, "1b0ed26b1077b841014246949f5aeae2b26cb72facf6a67f563585ca4e64b84b"),
            PinnedMithiArtifact("$hfModelBase/onnx/word_encoder.onnx.gz", "word_encoder.onnx.gz", "onnx/word_encoder.onnx.gz", 494120L, "04ef0bb28cf4b7167e6df0d52285636ce296df4934de245b86c69bf3beb7cd64"),
            PinnedMithiArtifact("$hfModelBase/onnx/reader.onnx.gz", "reader.onnx.gz", "onnx/reader.onnx.gz", 934318L, "bc7ecf52d343fb3a1fcc484c0124fd8de9cc4d49e44becf3c8d54c5b61680a17"),
            PinnedMithiArtifact("$hfModelBase/onnx/writer_mem.onnx.gz", "writer_mem.onnx.gz", "onnx/writer_mem.onnx.gz", 147445L, "2e69eb098a6de135f2351459189183961f55d9b2e7fc6994a32972561bfc9767"),
            PinnedMithiArtifact("$hfModelBase/onnx/writer_kv.onnx.gz", "writer_kv.onnx.gz", "onnx/writer_kv.onnx.gz", 1168452L, "df96fd864b7fb721538f5caf4d01c783e6d8e67e0ac2f120b0fc4af496b86229"),
            PinnedMithiArtifact("$hfModelBase/onnx/decoder.onnx.gz", "decoder.onnx.gz", "onnx/decoder.onnx.gz", 6915215L, "79c4778baf7ba5fe7eb6e866302b7bd8ee40293e64d2816fa10ff107b3ae8d12")
        )

        val enZipArtifact = PinnedMithiArtifact(
            "$hfDemoBase/mithi_en.zip",
            "demo/mithi_en.zip",
            "",
            1425823L,
            "a3d205b89d8ab5abaace1767b0c3fcd62ac2c031fe215f138e635c90c80f0cc9"
        )
        val pyZipArtifact = PinnedMithiArtifact(
            "$hfDemoBase/mithi_py.zip",
            "demo/mithi_py.zip",
            "",
            135234L,
            "31372ac7e714a9acc65cc2401cef6da96f0e8f8e78371bb41637c65e4479ef1b"
        )

        fun sha256(bytes: ByteArray): String =
            MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

        val cacheDir = downloadCacheDir.get().asFile.apply { mkdirs() }
        val localTempMirror = File("/tmp/mithi_verify")

        fun ensureVerified(art: PinnedMithiArtifact): ByteArray {
            val cached = File(cacheDir, art.cacheRelPath)
            cached.parentFile?.mkdirs()

            if (!cached.exists() && localTempMirror.isDirectory) {
                val mirrorFile = File(localTempMirror, art.cacheRelPath)
                if (mirrorFile.isFile) {
                    val b = mirrorFile.readBytes()
                    if (b.size.toLong() == art.expectedSize && sha256(b) == art.expectedSha256) {
                        cached.writeBytes(b)
                        return b
                    }
                }
            }

            if (cached.exists()) {
                val existing = cached.readBytes()
                if (existing.size.toLong() == art.expectedSize && sha256(existing) == art.expectedSha256) {
                    return existing
                }
            }

            val conn = URI(art.url).toURL().openConnection()
            conn.connectTimeout = 30_000
            conn.readTimeout = 60_000
            val downloaded = conn.getInputStream().use { it.readBytes() }
            val actualSha = sha256(downloaded)
            check(downloaded.size.toLong() == art.expectedSize) {
                "Size mismatch for ${art.url}: expected ${art.expectedSize}, got ${downloaded.size}"
            }
            check(actualSha == art.expectedSha256) {
                "SHA-256 mismatch for ${art.url}: expected ${art.expectedSha256}, got $actualSha"
            }
            cached.writeBytes(downloaded)
            return downloaded
        }

        val assetRoot = File(outputAssetsDir.get().asFile, "voice/mithi-tiny").apply {
            deleteRecursively()
            mkdirs()
        }
        val verifiedRecords = mutableListOf<String>()

        for (art in pinnedArtifacts) {
            val bytes = ensureVerified(art)
            if (art.assetRelPath.endsWith(".gz")) {
                val unpackedBytes = GZIPInputStream(bytes.inputStream()).use { it.readBytes() }
                val outRelPath = art.assetRelPath.removeSuffix(".gz")
                val target = File(assetRoot, outRelPath)
                target.parentFile?.mkdirs()
                target.writeBytes(unpackedBytes)
                verifiedRecords.add(
                    """{"assetPath":"voice/mithi-tiny/$outRelPath","sizeBytes":${unpackedBytes.size},"sha256":"${sha256(unpackedBytes)}"}"""
                )
            } else {
                val target = File(assetRoot, art.assetRelPath)
                target.parentFile?.mkdirs()
                target.writeBytes(bytes)
                verifiedRecords.add(
                    """{"assetPath":"voice/mithi-tiny/${art.assetRelPath}","sizeBytes":${bytes.size},"sha256":"${art.expectedSha256}"}"""
                )
            }
        }

        val enZipBytes = ensureVerified(enZipArtifact)
        val enZipFile = File(cacheDir, enZipArtifact.cacheRelPath)
        val frontendDir = File(assetRoot, "frontend").apply { mkdirs() }
        ZipFile(enZipFile).use { zip ->
            for (name in listOf("mithi_tts/misaki/data/us_gold.json", "mithi_tts/misaki/data/us_silver.json")) {
                val entry = zip.getEntry(name) ?: error("Missing $name in mithi_en.zip")
                val raw = zip.getInputStream(entry).use { it.readBytes() }
                val outName = name.substringAfterLast('/')
                val outFile = File(frontendDir, outName)
                outFile.writeBytes(raw)
                verifiedRecords.add(
                    """{"assetPath":"voice/mithi-tiny/frontend/$outName","sizeBytes":${raw.size},"sha256":"${sha256(raw)}"}"""
                )
            }
        }
        check(enZipBytes.isNotEmpty())

        ensureVerified(pyZipArtifact)
        val pyZipFile = File(cacheDir, pyZipArtifact.cacheRelPath)
        ZipFile(pyZipFile).use { zip ->
            for (name in listOf("mithi_tts/vocab.json", "mithi_tts/en_tok.json", "mithi_tts/en_tags.json")) {
                val entry = zip.getEntry(name) ?: error("Missing $name in mithi_py.zip")
                val raw = zip.getInputStream(entry).use { it.readBytes() }
                val outName = name.substringAfterLast('/')
                val outFile = File(frontendDir, outName)
                outFile.writeBytes(raw)
                verifiedRecords.add(
                    """{"assetPath":"voice/mithi-tiny/frontend/$outName","sizeBytes":${raw.size},"sha256":"${sha256(raw)}"}"""
                )
            }
        }

        File(assetRoot, "NOTICE.txt").writeText(
            """
            |MARK 37 JARVIS — Temporary Main Assistant Voice Notices
            |
            |1. Oomni/mithi-tiny (Acoustic & Prosody ONNX Weights + Config + Voices)
            |   - Repository: https://huggingface.co/Oomni/mithi-tiny
            |   - Immutable Revision: $modelRev
            |   - Active Voice: satvik (Voice ID: MITHI-TINY-SATVIK, 24000 Hz mono)
            |   - License: Apache License 2.0 (see bundled LICENSE)
            |
            |2. Oomni/mithi-tiny-demo Frontend Assets (en_tok.json, en_tags.json, vocab.json, us_gold.json, us_silver.json)
            |   - Repository: https://huggingface.co/spaces/Oomni/mithi-tiny-demo
            |   - Immutable Revision: $demoRev
            |   - Misaki English G2P Dictionaries & Maya Text Normalization Rules: Apache License 2.0
            |   - Native Kotlin Hindi/Hinglish G2P frontend implemented independently (no GPL espeak-ng binary bundled).
            |
            |3. Microsoft ONNX Runtime Android (com.microsoft.onnxruntime:onnxruntime-android:1.32.0)
            |   - License: MIT License
            """.trimMargin() + "\n",
            Charsets.UTF_8
        )

        File(assetRoot, "manifest.verified.json").writeText(
            """
            |{
            |  "modelRepository": "Oomni/mithi-tiny",
            |  "revision": "$modelRev",
            |  "demoRepository": "Oomni/mithi-tiny-demo",
            |  "demoRevision": "$demoRev",
            |  "license": "Apache-2.0",
            |  "selectedSpeaker": "satvik",
            |  "voiceAssetId": "MITHI-TINY-SATVIK",
            |  "sampleRateHz": 24000,
            |  "channels": 1,
            |  "runtime": "onnxruntime-android:1.32.0 (CPU)",
            |  "fallbackAllowed": false,
            |  "unpackedVerification": {
            |    "depth.bin": {"sizeBytes": 661124, "sha256": "70376a487f170637c47d70c538079952735525269f5777e550b747cb1492e1a5"},
            |    "word_encoder.onnx": {"sizeBytes": 940844, "sha256": "acf63146cbfe43715a2dd871c4e8f90333dad17c9de40427b4f17f33a99f5c1a"},
            |    "reader.onnx": {"sizeBytes": 1029260, "sha256": "3470ae620ec7475d59f8a37b48b1d8504169f49ef94bcc5e2d592b76cdac595f"},
            |    "writer_mem.onnx": {"sizeBytes": 159494, "sha256": "0f0009d88b8dd21cbde445bd63308aa330326dcb10f29e4c8e6777bb859b0e89"},
            |    "writer_kv.onnx": {"sizeBytes": 1289148, "sha256": "a9556089134375be78b42b5b615638d12ccf389152e3310cf9cb57c54c4d303a"},
            |    "decoder.onnx": {"sizeBytes": 11111589, "sha256": "6155694c40bf26599ef5dd645e824fc7944be6553b981864f4c0f5fdae4555fc"}
            |  },
            |  "assets": [
            |    ${verifiedRecords.joinToString(",\n    ")}
            |  ]
            |}
            """.trimMargin() + "\n",
            Charsets.UTF_8
        )
    }
}

val prepareMithiTinyAssets = tasks.register<PrepareMithiAssetsTask>("prepareMithiTinyAssets") {
    group = "verification"
    description = "Downloads and verifies pinned Oomni/mithi-tiny (b56ed156) & Misaki EN assets with Apache-2.0 notices."
    downloadCacheDir.set(layout.buildDirectory.dir("mithi-download-cache"))
}

android {
    namespace = "com.example"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.aistudio.jarvis.m37kvr"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "0.1.0-alpha"

        vectorDrawables {
            useSupportLibrary = true
        }
    }

    signingConfigs {
        create("debugConfig") {
            storeFile = file("${rootDir}/debug.keystore")
            storePassword = "android"
            keyAlias = "androiddebugkey"
            keyPassword = "android"
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("debugConfig")
        }
        debug {
            signingConfig = signingConfigs.getByName("debugConfig")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }

    testOptions {
        unitTests {
            isIncludeAndroidResources = true
        }
    }
}

androidComponents {
    onVariants { variant ->
        variant.sources.assets?.addGeneratedSourceDirectory(
            prepareMithiTinyAssets,
            PrepareMithiAssetsTask::outputAssetsDir
        )
    }
}

configurations.matching { it.name.endsWith("UnitTestRuntimeClasspath") || it.name.endsWith("UnitTestCompileClasspath") }.configureEach {
    exclude(group = "com.microsoft.onnxruntime", module = "onnxruntime-android")
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.material.icons.extended)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.androidx.documentfile)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.onnxruntime.android)

    debugImplementation(libs.androidx.compose.ui.tooling)
    debugImplementation(libs.androidx.compose.ui.test.manifest)

    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    testImplementation(platform(libs.androidx.compose.bom))
    testImplementation(libs.androidx.compose.ui.test.junit4)
    testImplementation(libs.kotlinx.coroutines.test)
    testImplementation(libs.onnxruntime.jvm)
}
