import org.gradle.kotlin.dsl.implementation
import org.jetbrains.kotlin.ir.backend.js.compile
import java.text.SimpleDateFormat
import java.util.Date

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    id("kotlin-parcelize")
    alias(libs.plugins.daggerHiltApp)
    alias(libs.plugins.kotlin.serialization)
    alias(libs.plugins.kotlin.ksp)
    alias(libs.plugins.android.room)
}

room {
    schemaDirectory("$projectDir/schemas")
}

val dateFormat: String = SimpleDateFormat("yyyyMMdd_HHmmss").format(Date())

android {
    namespace = "com.sentuh.dsv2"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.sentuh.dsv2"
        minSdk = 26
        targetSdk = 35
        versionCode = Versioning.MAJOR * 100 + Versioning.MINOR * 10 + Versioning.PATCH
        versionName = "${Versioning.MAJOR}.${Versioning.MINOR}.${Versioning.PATCH}"

        setProperty("archivesBaseName", "DSignageV2" + "_v" + versionName + "_" + dateFormat)

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
        debug {
            isMinifyEnabled = false
            applicationIdSuffix = ".dev"
            versionNameSuffix = "-dev"
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(project(":feature_iot"))
    implementation(files("libs/aspose-slides-25.3-android.via.java.jar"))
    implementation(project(":pptfrag"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.constraintlayout.compose)
    implementation(libs.androidx.appcompat)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)

    implementation(libs.androidx.lifecycle.viewmodel.ktx)
    implementation(libs.androidx.material.icons.extended)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.coroutines.core)
    implementation(libs.accompanist.permissions)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.lifecycle.livedata.ktx)
    implementation(libs.kotlinx.serialization.json)
    implementation(libs.gson)

    implementation(libs.accompanist.systemuicontroller)
    implementation(libs.coil.compose)
    implementation(libs.coil.compose.gift)
    implementation(libs.androidx.hilt.navigation.compose)
    implementation(libs.lottie.compose)
    implementation(libs.hilt)
    ksp(libs.compiler.hilt)

    //datastore
    implementation(libs.datastore)

    //exoplayer
    implementation(libs.androidx.media3.exoplayer)
    implementation(libs.androidx.media3.exoplayer.dash)
    implementation(libs.androidx.media3.ui)
    implementation(libs.androidx.media3.rtmp)
    implementation(libs.androidx.media3.rtsp)

    implementation(libs.compose.webview)
    implementation(libs.lottie.compose)
    implementation(libs.androidx.compose.animation)

    //Room
    implementation(libs.androidx.room.runtime)
    annotationProcessor(libs.androidx.room.compiler)
    // To use Kotlin annotation processing tool (ksp)
    ksp(libs.androidx.room.compiler)
    // optional - Kotlin Extensions and Coroutines support for Room
    implementation(libs.androidx.room.ktx)

    //floating service
    implementation(libs.floating.window)

    //android networking
    implementation(libs.bundles.ktor.client)
    implementation(libs.android.networking)

    //view pager compose
    implementation(libs.androidx.foundation)

    //location
    implementation(libs.play.services.location)

    //work manager
    implementation(libs.androidx.work.runtime.ktx)
    // Hilt
    implementation(libs.androidx.hilt.work)
    ksp(libs.androidx.hilt.compiler)

    //Pusher
    compileOnly(libs.pusher.android)
    implementation(libs.java.websocket)

    //Pdf render
    implementation(libs.bouquet)

    implementation(libs.androidx.fragment.ktx)
    // Compose
    implementation(libs.androidx.fragment.compose)

    //USB Library
    implementation(libs.usb.core)
    implementation(libs.storageprovider)

    //Apache POI
    /*implementation(libs.poi)
    implementation(libs.poi.ooxml)
    implementation(libs.poi.scratchpad)
    implementation(libs.itextpdf)*/
    // Apache POI untuk PPTX (.ppt support via poi-scratchpad)
//    implementation("org.apache.poi:poi-ooxml:5.2.3")
//    implementation("org.apache.poi:poi-scratchpad:5.2.3")
//    // PDFBox untuk membuat PDF
//    implementation("org.apache.pdfbox:pdfbox-android:2.0.27")
//    // POI stripped-down untuk Android (include AWT-stub + POI core)
//    implementation("com.github.SUPERCILEX:poi-android:5.2.3")
//// Untuk gambar (awt -> Android tidak langsung support, tapi bisa diatasi)
//    implementation("org.apache.xmlgraphics:batik-transcoder:1.14")
}

object Versioning {
    const val MAJOR = 1
    const val MINOR = 0
    const val PATCH = 1
}