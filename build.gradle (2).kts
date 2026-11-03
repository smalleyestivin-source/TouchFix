plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}
android {
    namespace = "com.smalley.touchfix"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.smalley.touchfix"
        minSdk = 24
        targetSdk = 35
        versionCode = 2
        versionName = "1.1"
    }
}
