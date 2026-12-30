import org.gradle.api.tasks.testing.logging.TestExceptionFormat
import javax.xml.parsers.DocumentBuilderFactory

plugins {
    alias(libs.plugins.androidApplication) apply false
    alias(libs.plugins.androidMultiplatformLibrary) apply false
    alias(libs.plugins.androidxRoom) apply false
    alias(libs.plugins.composeCompiler) apply false
    alias(libs.plugins.composeMultiplatform) apply false
    alias(libs.plugins.kotlinMultiplatform) apply false
    alias(libs.plugins.kotlinSerialization) apply false
    alias(libs.plugins.ksp) apply false
}

subprojects {
    tasks.withType<AbstractTestTask>().configureEach {
        // Sin esto, el CI oculta el motivo de los fallos.
        testLogging { exceptionFormat = TestExceptionFormat.FULL }
    }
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

// Textos que deben existir, con los mismos parámetros, en todos los idiomas.
val translationBase = layout.projectDirectory.dir("shared/src/commonMain/composeResources")

tasks.register("checkTranslations") {
    group = "verification"
    description = "Revisa que todos los idiomas tengan los mismos textos y parámetros."
    val resources = translationBase.asFile
    inputs.dir(resources)
    doLast {
        fun read(file: File): Map<String, List<String>> {
            val document = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file)
            val strings = document.getElementsByTagName("string")
            return (0 until strings.length).associate { index ->
                val node = strings.item(index)
                val name = node.attributes.getNamedItem("name").nodeValue
                check(node.textContent.isNotBlank()) { "El texto '$name' está vacío en $file" }
                name to
                    Regex("""%\d+\$[a-z]""")
                        .findAll(node.textContent)
                        .map { it.value }
                        .sorted()
                        .toList()
            }
        }

        val base = read(resources.resolve("values/strings.xml"))
        val translations = resources.listFiles().orEmpty().filter { it.name.startsWith("values-") }
        check(translations.isNotEmpty()) { "No hay traducciones en $resources" }
        val problems =
            translations.flatMap { directory ->
                val translated = read(directory.resolve("strings.xml"))
                (base.keys - translated.keys).map { "${directory.name}: falta '$it'" } +
                    (translated.keys - base.keys).map { "${directory.name}: sobra '$it'" } +
                    base.keys
                        .intersect(translated.keys)
                        .filter { base[it] != translated[it] }
                        .map { "${directory.name}: los parámetros de '$it' no coinciden" }
            }
        check(problems.isEmpty()) { problems.joinToString("\n") }
    }
}
