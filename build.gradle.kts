plugins {
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.androidMultiplatformLibrary) apply false
    alias(libs.plugins.composeCompiler) apply false
    alias(libs.plugins.composeMultiplatform) apply false
    alias(libs.plugins.kotlinMultiplatform) apply false
}

val ktlint = configurations.create("ktlint")

dependencies {
    "ktlint"(libs.ktlint.cli) {
        attributes {
            attribute(Bundling.BUNDLING_ATTRIBUTE, objects.named(Bundling.EXTERNAL))
        }
    }
}

val ktlintPatterns = listOf("**/*.kt", "**/*.kts", "!**/build/**", "!**/.gradle/**")

tasks.register<JavaExec>("ktlintCheck") {
    group = "verification"
    description = "Revisa el estilo del código Kotlin."
    classpath = ktlint
    mainClass = "com.pinterest.ktlint.Main"
    args(ktlintPatterns)
}

tasks.register<JavaExec>("ktlintFormat") {
    group = "formatting"
    description = "Corrige el estilo del código Kotlin."
    classpath = ktlint
    mainClass = "com.pinterest.ktlint.Main"
    jvmArgs("--add-opens=java.base/java.lang=ALL-UNNAMED")
    args(listOf("-F") + ktlintPatterns)
}
