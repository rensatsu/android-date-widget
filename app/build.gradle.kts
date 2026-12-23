plugins {
    id("com.android.application")
}

// Set by CI. Android only installs an update if its versionCode is not lower than the installed one.
val buildNumber = providers.environmentVariable("BUILD_NUMBER").orNull?.toInt()
val keystoreFile = providers.environmentVariable("KEYSTORE_FILE").orNull

android {
    namespace = "com.rensatsu.datewidget"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.rensatsu.datewidget"
        minSdk = 31
        targetSdk = 36
        versionCode = buildNumber ?: 1
        versionName = "2.0" + (buildNumber?.let { ".$it" } ?: "")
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

dependencies {
    implementation("com.google.android.material:material:1.14.0")
}
