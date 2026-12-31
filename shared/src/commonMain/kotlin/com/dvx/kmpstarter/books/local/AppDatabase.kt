package com.dvx.kmpstarter.books.local

import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor

const val DATABASE_FILE = "app.db"

/**
 * Al cambiar una tabla: sube la versión, agrega la migración y sube a Git el nuevo esquema.
 * `MigrationTest` comprueba que los datos del usuario se conserven desde cada versión.
 */
@Database(
    version = 1,
    entities = [
        BookEntity::class,
        DescriptionEntity::class,
        SearchEntity::class,
        SearchResultEntity::class,
        LibraryEntity::class,
    ],
)
@ConstructedBy(AppDatabaseConstructor::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun booksDao(): BooksDao
}

/** Room genera la implementación de cada plataforma. */
@Suppress("KotlinNoActualForExpect")
expect object AppDatabaseConstructor : RoomDatabaseConstructor<AppDatabase> {
    override fun initialize(): AppDatabase
}
