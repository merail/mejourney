
import com.android.build.gradle.internal.cxx.configure.gradleLocalProperties
import org.gradle.kotlin.dsl.android
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.android.app)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.google.services)
    alias(libs.plugins.firebase.crashlytics)
    alias(libs.plugins.dagger.hilt)
    alias(libs.plugins.devtools.ksp)
    alias(libs.plugins.androidx.baselineprofile)
}

android {
    namespace = "merail.life.mejourney"
    compileSdk = 36

    defaultConfig {
        applicationId = "merail.life.mejourney"

        minSdk = 30
        targetSdk = 36
        versionCode = (project.findProperty("VERSION_CODE") as String?)?.toIntOrNull() ?: 1
        versionName = project.findProperty("VERSION_NAME") as String? ?: "1.0"

        testInstrumentationRunner = "merail.life.mejourney.HiltTestRunner"
    }

    signingConfigs {
        create("release") {
            val keystorePath = System.getenv("RELEASE_KEYSTORE_FILE")

            if (keystorePath != null) {
                storeFile = file(keystorePath)
                storePassword = System.getenv("RELEASE_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("RELEASE_KEY_ALIAS")
                keyPassword = System.getenv("RELEASE_KEY_PASSWORD")
            } else {
                val localProperties = gradleLocalProperties(rootDir, providers)

                storeFile = file("keystore.keystore")
                storePassword = localProperties.getProperty("releaseKeystorePassword")
                keyAlias = localProperties.getProperty("releaseKeystoreAlias")
                keyPassword = localProperties.getProperty("releaseKeyPassword")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true

            signingConfig = signingConfigs.getByName("release")

            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro",
            )
        }

        debug {
            applicationIdSuffix = ".debug"
            versionNameSuffix = "-debug"
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    kotlinOptions {
        jvmTarget = JvmTarget.JVM_17.target
    }

    buildFeatures {
        compose = true
    }

    packaging {
        resources {
            excludes += "/META-INF/{LICENSE.md,LICENSE-notice.md}"
        }
    }

    lint {
        disable += arrayOf(
            "NullSafeMutableLiveData",
            "RememberInComposition",
            "FrequentlyChangingValue",
            "AutoboxingStateCreation",
        )
    }
}

baselineProfile {
    filter {
        include("merail.life.mejourney.**")
    }
}

androidComponents {
    onVariants { variant ->
        if (variant.name == "nonMinifiedRelease" || variant.name == "benchmarkRelease") {
            variant.applicationId.set("merail.life.mejourney.profile")
        }
    }
}

val publishedApplicationId = "merail.life.mejourney"

tasks.configureEach {
    val taskName = name
    val wouldTouchPublishedApp = taskName in setOf(
        "installRelease",
        "uninstallRelease",
        "uninstallAll",
        "connectedReleaseAndroidTest",
    )
    if (wouldTouchPublishedApp) {
        doFirst {
            throw GradleException(
                "Task '$taskName' is disabled for safety: it would install or uninstall the " +
                    "published Mejourney app ('$publishedApplicationId') and could delete it together " +
                    "with its local data. Use the debug variant ('.debug') for local installs and " +
                    "instrumented tests instead.",
            )
        }
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)

    androidTestImplementation(libs.mockk.android)
    androidTestImplementation(libs.androidx.runner)
    androidTestImplementation(libs.androidx.ui.test.junit4)
    androidTestImplementation(libs.androidx.uiautomator)
    androidTestImplementation(libs.hilt.android.testing)
    androidTestImplementation(projects.data.test)

    implementation(libs.androidx.activity.compose)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.material3)

    implementation(libs.androidx.core.splashscreen)

    implementation(libs.androidx.profileinstaller)

    implementation(platform(libs.firebase.bom))
    implementation(libs.firebase.crashlytics)
    implementation(libs.firebase.analytics)
    implementation(libs.firebase.messaging)

    implementation(libs.androidx.navigation.compose)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)

    implementation(libs.coil.compose)

    implementation(libs.request.permissions.tool)

    implementation(projects.core)
    implementation(projects.domain)
    implementation(projects.design)
    implementation(projects.auth.api)
    implementation(projects.auth.impl)
    implementation(projects.data.api)
    implementation(projects.data.impl)
    implementation(projects.home)
    implementation(projects.error)

    baselineProfile(projects.profiling)
}