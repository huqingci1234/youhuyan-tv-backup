plugins {
    id("org.jetbrains.kotlin.jvm")
    id("org.jetbrains.compose")
    id("org.jetbrains.kotlin.plugin.compose")
}

dependencies {
    implementation(compose.desktop.currentOs)
    implementation(compose.material3)
}

compose.desktop {
    application {
        mainClass = "com.youhuyan.tv.MainKt"
        nativeDistributions {
            packageName = "YouHuYanTV"
            packageVersion = "0.2.0"
            targetFormats(org.jetbrains.compose.desktop.application.dsl.TargetFormat.Msi)
        }
    }
}
