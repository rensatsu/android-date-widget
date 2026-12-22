plugins {
    id("com.android.application")
}

// Set by CI. Android only installs an update if its versionCode is not lower than the installed one.
val buildNumber = providers.environmentVariable("BUILD_NUMBER").orNull?.toInt()
val keystoreFile = providers.environmentVariable("KEYSTORE_FILE").orNull

android {
    namespace = "io.github.rensatsu.datewidget"
    compileSdk = 36

    defaultConfig {
        applicationId = "io.github.rensatsu.datewidget"
        minSdk = 31
        targetSdk = 36
        versionCode = buildNumber ?: 1
        versionName = "1.1" + (buildNumber?.let { ".$it" } ?: "")
    }

    signingConfigs {
        if (keystoreFile != null) {
            create("release") {
                storeFile = file(keystoreFile)
                storePassword = providers.environmentVariable("KEYSTORE_PASSWORD").get()
                keyAlias = "date-widget"
                keyPassword = storePassword
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
            signingConfig = signingConfigs.findByName("release")
        }
    }
}
