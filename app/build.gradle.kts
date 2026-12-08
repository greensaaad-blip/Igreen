import java.net.URI
import java.security.MessageDigest

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.ksp)
}

android {
    namespace = "app.igreen"
    compileSdk = 35

    defaultConfig {
        applicationId = "app.igreen"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
        ndk { abiFilters += listOf("arm64-v8a") }
    }

    signingConfigs {
        create("release") {
            val ks = System.getenv("IGREEN_KEYSTORE_FILE")
            if (ks != null) {
                storeFile = file(ks)
                storePassword = System.getenv("IGREEN_KEYSTORE_PASS")
                keyAlias = System.getenv("IGREEN_KEY_ALIAS")
                keyPassword = System.getenv("IGREEN_KEY_PASS")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            if (System.getenv("IGREEN_KEYSTORE_FILE") != null) signingConfig = signingConfigs.getByName("release")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    buildFeatures { compose = true }
    testOptions { unitTests.isIncludeAndroidResources = true }
}

// sherpa-onnx (Apache 2.0): offline speech. Downloaded at build time, never committed.
val sherpaVersion = "1.13.8"
val sherpaAar = layout.projectDirectory.file("libs/sherpa-onnx-$sherpaVersion.aar").asFile
val sherpaSha = "633c24321e06b1fe79feafa03ea16cbc0f8a286641e2da3559bac91bdb13bd96"
val espeakUrl = "https://github.com/k2-fsa/sherpa-onnx/releases/download/tts-models/espeak-ng-data.tar.bz2"
val espeakSha = "4135ccf82e1f40613491c0874d4945ae9e9c7840933d8e25a6f9e003d9ebf533"

fun fetchVerified(url: String, dest: File, sha: String) {
    fun hash(f: File) = MessageDigest.getInstance("SHA-256").digest(f.readBytes()).joinToString("") { "%02x".format(it) }
    if (dest.exists() && hash(dest) == sha) return
    dest.parentFile.mkdirs()
    URI(url).toURL().openStream().use { input -> dest.outputStream().use { input.copyTo(it) } }
    check(hash(dest) == sha) { "Checksum mismatch for $url" }
}

val fetchSherpa by tasks.registering {
    outputs.file(sherpaAar)
    doLast { fetchVerified("https://github.com/k2-fsa/sherpa-onnx/releases/download/v$sherpaVersion/sherpa-onnx-$sherpaVersion.aar", sherpaAar, sherpaSha) }
}
tasks.named("preBuild") { dependsOn(fetchSherpa) }

abstract class EspeakAssets : DefaultTask() {
    @get:OutputDirectory abstract val outDir: DirectoryProperty
    @get:Internal abstract val archive: RegularFileProperty
    @get:Inject abstract val fs: FileSystemOperations
    @get:Inject abstract val archives: ArchiveOperations

    @TaskAction fun unpack() {
        fs.sync {
            from(archives.tarTree(archives.bzip2(archive.get().asFile)))
            into(outDir)
        }
    }
}

val espeakArchive = layout.buildDirectory.file("downloads/espeak-ng-data.tar.bz2")
val fetchEspeak by tasks.registering {
    outputs.file(espeakArchive)
    doLast { fetchVerified(espeakUrl, espeakArchive.get().asFile, espeakSha) }
}
val unpackEspeak by tasks.registering(EspeakAssets::class) {
    dependsOn(fetchEspeak)
    archive.set(espeakArchive)
}
androidComponents {
    onVariants { v -> v.sources.assets?.addGeneratedSourceDirectory(unpackEspeak, EspeakAssets::outDir) }
}

kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) } }

dependencies {
    implementation(project(":core"))
    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.material3)
    implementation(libs.compose.icons)
    implementation(libs.compose.tooling.preview)
    implementation(libs.activity.compose)
    implementation(libs.navigation.compose)
    implementation(libs.lifecycle.viewmodel.compose)
    implementation(libs.lifecycle.runtime.compose)
    implementation(libs.coroutines.android)
    implementation(libs.serialization.json)
    implementation(files(sherpaAar))
    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)

    testImplementation(libs.junit4)
    testImplementation(libs.coroutines.test)
}
