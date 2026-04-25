package com.example.todolistapp.data

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DB_NAME, null, DB_VERSION) {

    companion object {
        private const val DB_NAME = "TodoListApp.db"
        private const val DB_VERSION = 1
        private const val TABLE_TODOS = "todos"
        private const val COL_ID = "id"
        private const val COL_TITLE = "title"
        private const val COL_DESCRIPTION = "description"
        private const val COL_IS_DONE = "is_done"
        private const val COL_ALARM_TIME = "alarm_time"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTableSQL = """
            CREATE TABLE $TABLE_TODOS (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_TITLE TEXT NOT NULL,
                $COL_DESCRIPTION TEXT,
                $COL_IS_DONE INTEGER DEFAULT 0,
                $COL_ALARM_TIME INTEGER
            )
        """.trimIndent()
        db.execSQL(createTableSQL)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_TODOS")
        onCreate(db)
    }

    fun insert(todo: Todo): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_TITLE, todo.title)
            put(COL_DESCRIPTION, todo.description)
            put(COL_IS_DONE, if (todo.isDone) 1 else 0)
            put(COL_ALARM_TIME, todo.alarmTime)
        }
        return db.insert(TABLE_TODOS, null, values)
    }

    fun getAll(): List<Todo> {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_TODOS,
            null,
            null,
            null,
            null,
            null,
            null
        )

        val todos = mutableListOf<Todo>()
        with(cursor) {
            while (moveToNext()) {
                todos.add(
                    Todo(
                        id = getInt(getColumnIndexOrThrow(COL_ID)),
                        title = getString(getColumnIndexOrThrow(COL_TITLE)),
                        description = getString(getColumnIndexOrThrow(COL_DESCRIPTION)),
                        isDone = getInt(getColumnIndexOrThrow(COL_IS_DONE)) == 1,
                        alarmTime = getLong(getColumnIndexOrThrow(COL_ALARM_TIME)).takeIf { it != 0L }
                    )
                )
            }
            close()
        }
        return todos
    }

    fun update(todo: Todo) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_TITLE, todo.title)
            put(COL_DESCRIPTION, todo.description)
            put(COL_IS_DONE, if (todo.isDone) 1 else 0)
            put(COL_ALARM_TIME, todo.alarmTime)
        }
        db.update(TABLE_TODOS, values, "$COL_ID = ?", arrayOf(todo.id.toString()))
    }

    fun delete(id: Int) {
        val db = writableDatabase
        db.delete(TABLE_TODOS, "$COL_ID = ?", arrayOf(id.toString()))
    }

    fun markDone(id: Int, isDone: Boolean) {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_IS_DONE, if (isDone) 1 else 0)
        }
        db.update(TABLE_TODOS, values, "$COL_ID = ?", arrayOf(id.toString()))
    }
}
