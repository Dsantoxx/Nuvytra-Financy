plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false

    // Firebase Google Services
    alias(libs.plugins.google.gms.google.services) apply false

    // Room Database - KSP
    alias(libs.plugins.ksp) apply false
}
