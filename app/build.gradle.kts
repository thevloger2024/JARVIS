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

        fun ensureVerified(art: PinnedMithiArtifact): ByteArray {
            val cached = File(cacheDir, art.cacheRelPath)
            cached.parentFile?.mkdirs()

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

abstract class PrepareMithiEdgeAssetsTask : DefaultTask() {
    @get:OutputDirectory
    abstract val outputAssetsDir: DirectoryProperty

    @get:Internal
    abstract val downloadCacheDir: DirectoryProperty

    @TaskAction
    fun prepare() {
        val modelRev = "7daa03162a35644293950c8db367d9690e9552ee"
        val demoRev = "dcdf741ae787846167245e7b6e78cc39735f689f"
        val hfModelBase = "https://huggingface.co/Oomni/mithi-v1-edge/resolve/$modelRev"

        val pinnedArtifacts = listOf(
            PinnedMithiArtifact("$hfModelBase/LICENSE", "LICENSE", "LICENSE", 11357L, "c71d239df91726fc519c6eb72d318ec65820627232b2f796219e87dcf35d0ab4"),
            PinnedMithiArtifact("$hfModelBase/config.json", "config.json", "config.json", 3787L, "7454ea366ab9e58a5d671a64f063df28657206199c493fc8c90c5d662ab90dcf"),
            PinnedMithiArtifact("$hfModelBase/onnx/mithi.json", "onnx/mithi.json", "onnx/mithi.json", 832L, "912c4e690a6c85e68ac2ccc934e282e7162a373ee765707f6618cd39dd76f276"),
            PinnedMithiArtifact("$hfModelBase/onnx/voices.json", "onnx/voices.json", "onnx/voices.json", 26751L, "9511b76a336483848a0ea1964c8d02610f685805b3b0edf27eac398690812c08"),
            PinnedMithiArtifact("$hfModelBase/onnx/depth.json", "onnx/depth.json", "onnx/depth.json", 8616L, "c60daf21acbe9c3ba2f6fa6288d1aa763eaf82354e6dcec79a4a0f21afbee4ca"),
            PinnedMithiArtifact("$hfModelBase/onnx/bert.onnx.gz", "onnx/bert.onnx.gz", "onnx/bert.onnx.gzbin", 10513200L, "163c4b569cfa1c28bcd04a6a1f97a03906292c2f1d7781936b4b9334f7d9f35c"),
            PinnedMithiArtifact("$hfModelBase/onnx/reader.onnx.gz", "onnx/reader.onnx.gz", "onnx/reader.onnx.gzbin", 2474726L, "27d8b298d8cf781d1b408bcd92a124819d41b07be5d1b1aed7a730b8a022035a"),
            PinnedMithiArtifact("$hfModelBase/onnx/writer_mem.onnx.gz", "onnx/writer_mem.onnx.gz", "onnx/writer_mem.onnx.gzbin", 384181L, "f293561b49c6fac73cdf08e83397fc4d6b00a8a05b1d84104a7dac00f8c5416d"),
            PinnedMithiArtifact("$hfModelBase/onnx/writer_kv.onnx.gz", "onnx/writer_kv.onnx.gz", "onnx/writer_kv.onnx.gzbin", 2824544L, "224023d18da48907ab1198b827798de31d442da1a8e1d05db78c012a0fe6cb8f"),
            PinnedMithiArtifact("$hfModelBase/onnx/decoder.onnx.gz", "onnx/decoder.onnx.gz", "onnx/decoder.onnx.gzbin", 17829547L, "d6639c04b9a9c960d5b8af1158987bf3899d08ab99614b65ec7db81496e8d7b8"),
            PinnedMithiArtifact("$hfModelBase/onnx/depth.bin.gz", "onnx/depth.bin.gz", "onnx/depth.bin.gzbin", 1032156L, "64553d52166a79379f9f09f34f6536277bef0bbe9cf72607f7c699ce92a19a66"),
            PinnedMithiArtifact("$hfModelBase/onnx/spiece.model.gz", "onnx/spiece.model.gz", "onnx/spiece.model.gzbin", 2238533L, "9c56eb78e7e3e7a1a6e9158b201538adc01b8805ed8441b1abfe2943daa95081"),
            PinnedMithiArtifact("$hfModelBase/onnx/old2new.npy.gz", "onnx/old2new.npy.gz", "onnx/old2new.npy.gzbin", 247546L, "6f4f5b925eecd742de74571f608ff9a3390c89cae0af30aa378190b04d317855")
        )

        fun sha256(bytes: ByteArray): String =
            MessageDigest.getInstance("SHA-256").digest(bytes).joinToString("") { "%02x".format(it) }

        val cacheDir = downloadCacheDir.get().asFile.apply { mkdirs() }
        val assetRoot = File(outputAssetsDir.get().asFile, "voice/mithi-v1-edge").apply {
            deleteRecursively()
            mkdirs()
        }
        val verifiedRecords = mutableListOf<String>()

        for (art in pinnedArtifacts) {
            val cached = File(cacheDir, art.cacheRelPath)
            cached.parentFile?.mkdirs()
            val bytes = if (cached.exists()) {
                val existing = cached.readBytes()
                if (existing.size.toLong() == art.expectedSize && sha256(existing) == art.expectedSha256) {
                    existing
                } else {
                    null
                }
            } else null

            val verifiedBytes = bytes ?: run {
                val conn = URI(art.url).toURL().openConnection()
                conn.connectTimeout = 30_000
                conn.readTimeout = 90_000
                val downloaded = conn.getInputStream().use { it.readBytes() }
                check(downloaded.size.toLong() == art.expectedSize) {
                    "Edge size mismatch for ${art.url}: expected ${art.expectedSize}, got ${downloaded.size}"
                }
                val actualSha = sha256(downloaded)
                check(actualSha == art.expectedSha256) {
                    "Edge SHA-256 mismatch for ${art.url}: expected ${art.expectedSha256}, got $actualSha"
                }
                cached.writeBytes(downloaded)
                downloaded
            }

            // Store .gz binaries compressed in APK assets; extract lazily on first Edge use.
            val target = File(assetRoot, art.assetRelPath)
            target.parentFile?.mkdirs()
            target.writeBytes(verifiedBytes)
            verifiedRecords.add(
                """{"assetPath":"voice/mithi-v1-edge/${art.assetRelPath}","sizeBytes":${verifiedBytes.size},"sha256":"${art.expectedSha256}"}"""
            )
        }

        File(assetRoot, "NOTICE.txt").writeText(
            """
            |MARK 37 JARVIS — Mithi v1 Edge Optional Upgraded Hindi/English Voice Notices
            |
            |1. Oomni/mithi-v1-edge (47.6M parameters, 10 voices: 5F + 5M, 24 kHz mono)
            |   - Repository: https://huggingface.co/Oomni/mithi-v1-edge
            |   - Immutable Revision: $modelRev
            |   - License: Apache License 2.0 (see bundled LICENSE)
            |   - Built on Maya2-native (Apache-2.0), Kokoro-82M (Apache-2.0), indic-bert (MIT).
            |   - Zero GPL espeak-ng binary bundled; uses JARVIS native Kotlin G2P + pure-Kotlin SentencePieceUnigram.
            |
            |2. Demo reference revision: https://huggingface.co/spaces/Oomni/mithi-v1-edge-demo/tree/$demoRev (Apache-2.0)
            """.trimMargin() + "\n",
            Charsets.UTF_8
        )

        File(assetRoot, "manifest.verified.json").writeText(
            """
            |{
            |  "modelRepository": "Oomni/mithi-v1-edge",
            |  "revision": "$modelRev",
            |  "demoRepository": "Oomni/mithi-v1-edge-demo",
            |  "demoRevision": "$demoRev",
            |  "license": "Apache-2.0",
            |  "defaultSpeaker": "ahana",
            |  "defaultVoiceAssetId": "MITHI-EDGE-AHANA",
            |  "sampleRateHz": 24000,
            |  "channels": 1,
            |  "runtime": "onnxruntime-android:1.32.0 (CPU · IndicBERT 47.6M)",
            |  "fallbackAllowed": false,
            |  "unpackedVerification": {
            |    "bert.onnx": {"sizeBytes": 12247666, "sha256": "5b62cd0b3a2d211e6d5a47e8febca67c008fdf0bebeb2b99e7ac42de9a232085"},
            |    "reader.onnx": {"sizeBytes": 2731825, "sha256": "74b3faf4d586660462c4474cbb6ff578ea1ee07b42e57f14c3b00677c8405f7f"},
            |    "writer_mem.onnx": {"sizeBytes": 414079, "sha256": "66631946cd858df2f10133b32bdc43e8591a20e0b9c5b7e773f246f3d1248cd9"},
            |    "writer_kv.onnx": {"sizeBytes": 3123826, "sha256": "b6381fee1ba6b6239c5662cca14931a59ec78702435248ecc3938b4f3a2db613"},
            |    "decoder.onnx": {"sizeBytes": 20046176, "sha256": "a32d9722bfc590b0f59f7f2d32eb9efb07293e517de8ca0474d809339ef01b0e"},
            |    "depth.bin": {"sizeBytes": 1120708, "sha256": "6032e9f7c04a56c6a034384ed2d19fc9ca728c43967016c311a8ad70ce2113bf"},
            |    "spiece.model": {"sizeBytes": 5646064, "sha256": "3a1173c2b6e144a02c001e289a05b5dbefddf247c50d4dcf42633158b2968fcb"},
            |    "old2new.npy": {"sizeBytes": 1600128, "sha256": "5aafbba764e27ff63fad04dbb5a297cc00fb01cb63b29a0efcd4a532a8d3aa54"}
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

val prepareMithiEdgeAssets = tasks.register<PrepareMithiEdgeAssetsTask>("prepareMithiEdgeAssets") {
    group = "verification"
    description = "Downloads and verifies pinned Oomni/mithi-v1-edge (7daa0316, 10 voices, 35.8 MB .gz) with Apache-2.0 notices."
    downloadCacheDir.set(layout.buildDirectory.dir("mithi-edge-download-cache"))
}

android {
    namespace = "com.example"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.aistudio.jarvis.m37kvr"
        minSdk = 24
        targetSdk = 36
        versionCode = 4
        versionName = "0.4.0-prototype4"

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
            // Release signing intentionally unassigned until an owner-controlled release keystore is configured.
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

    androidResources {
        noCompress += listOf("gzbin")
    }
}

androidComponents {
    onVariants { variant ->
        variant.sources.assets?.addGeneratedSourceDirectory(
            prepareMithiTinyAssets,
            PrepareMithiAssetsTask::outputAssetsDir
        )
        variant.sources.assets?.addGeneratedSourceDirectory(
            prepareMithiEdgeAssets,
            PrepareMithiEdgeAssetsTask::outputAssetsDir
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
