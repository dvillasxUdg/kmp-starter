package com.dvx.kmpstarter.books.local

import androidx.room3.Room
import androidx.sqlite.driver.AndroidSQLiteDriver
import androidx.sqlite.execSQL
import com.dvx.kmpstarter.UiTest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Test
import org.robolectric.RuntimeEnvironment
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Abre con la app actual una base creada con cada esquema publicado y revisa los datos del usuario. */
class MigrationTest : UiTest() {
    @Test
    fun everyVersionKeepsTheLibrary() {
        val schemas =
            File("schemas/${AppDatabase::class.qualifiedName}").listFiles { file -> file.extension == "json" }.orEmpty()
        assertTrue(schemas.isNotEmpty(), "No hay esquemas guardados")

        schemas.sortedBy { it.nameWithoutExtension.toInt() }.forEach { schema -> checkLibraryIsKept(schema) }
    }

    private fun checkLibraryIsKept(schema: File) =
        runTest {
            val context = RuntimeEnvironment.getApplication()
            val file = File(context.cacheDir, "migration-${schema.nameWithoutExtension}.db")
            createDatabase(
                file,
                Json
                    .parseToJsonElement(schema.readText())
                    .jsonObject
                    .getValue("database")
                    .jsonObject,
            )

            val database =
                Room
                    .databaseBuilder<AppDatabase>(context, file.absolutePath)
                    .setDriver(AndroidSQLiteDriver())
                    .build()
            val details = database.booksDao().observeBook("OL1W").first()
            database.close()

            assertEquals("Quijote", details?.book?.title, "Esquema ${schema.name}")
            assertEquals(true, details?.isFavorite, "Esquema ${schema.name}")
            assertEquals("Mi nota", details?.note, "Esquema ${schema.name}")
        }

    private fun createDatabase(
        file: File,
        schema: JsonObject,
    ) {
        val connection = AndroidSQLiteDriver().open(file.absolutePath)
        schema.getValue("entities").jsonArray.map { it.jsonObject }.forEach { entity ->
            val table = entity.text("tableName")
            val indices = entity["indices"]?.jsonArray.orEmpty().map { it.jsonObject }
            (listOf(entity) + indices).forEach {
                connection.execSQL(it.text("createSql").replace("\${TABLE_NAME}", table))
            }
        }
        schema.getValue("setupQueries").jsonArray.forEach { connection.execSQL(it.jsonPrimitive.content) }
        connection.execSQL("INSERT INTO books (id, title, authors) VALUES ('OL1W', 'Quijote', '[]')")
        connection.execSQL(
            "INSERT INTO library (bookId, isFavorite, note, updatedAt) VALUES ('OL1W', 1, 'Mi nota', 1)",
        )
        connection.execSQL("PRAGMA user_version = ${schema.text("version")}")
        connection.close()
    }

    private fun JsonObject.text(key: String) = getValue(key).jsonPrimitive.content
}
