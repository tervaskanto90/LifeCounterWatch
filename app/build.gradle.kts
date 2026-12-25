plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.compose.compiler)
    alias(libs.plugins.roborazzi)
}

android {
    namespace = "io.github.tervaskanto90.lifecounter"
    compileSdk {
        version = release(37) { minorApiLevel = 2 }
    }

    defaultConfig {
        // Identificador fijo: no cambia aunque cambie el nombre de la app.
        applicationId = "io.github.tervaskanto90.lifecounter"
        minSdk = 33
        targetSdk = 37
        versionName = providers.gradleProperty("vidas.versionName").get()
        versionCode = providers.gradleProperty("vidas.versionCode").get().toInt()
    }

    buildTypes {
        release {
            // Sale sin firmar: la firma la pone GitHub Actions con la clave guardada como secreto.
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    buildFeatures {
        compose = true
    }

    testOptions {
        unitTests.isIncludeAndroidResources = true
    }
}

tasks.withType<Test>().configureEach {
    maxParallelForks = (Runtime.getRuntime().availableProcessors() / 2).coerceAtLeast(1)
    // Las capturas son parte del resultado: así vuelven también cuando Gradle reutiliza pruebas ya hechas.
    outputs.dir(layout.buildDirectory.dir("capturas")).withPropertyName("capturas")
}

dependencies {
    implementation(project(":reglas"))
    implementation(platform(libs.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.core)
    implementation(libs.androidx.wear.ongoing)
    implementation(libs.wear.compose.foundation)
    implementation(libs.wear.compose.material3)

    debugImplementation(libs.compose.ui.test.manifest)

    testImplementation(platform(libs.compose.bom))
    testImplementation(libs.compose.ui.test.junit4)
    testImplementation(libs.coroutines.test)
    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
}
