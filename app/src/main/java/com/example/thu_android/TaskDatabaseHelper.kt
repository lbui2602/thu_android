package com.example.thu_android

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class TaskDatabaseHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "task_db"
        private const val DATABASE_VERSION = 1

        private const val TABLE_TASK = "tasks"
        private const val COL_ID = "id"
        private const val COL_TITLE = "title"
        private const val COL_DESCRIPTION = "description"
        private const val COL_CREATED_AT = "createdAt"
        private const val COL_STATUS = "status"
    }
    fun searchTaskByDescription(keyword: String): List<Task> {
        val db = readableDatabase

        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_TASK WHERE $COL_DESCRIPTION LIKE ?",
            arrayOf("%$keyword%")
        )

        val result = mutableListOf<Task>()

        if (cursor.moveToFirst()) {
            do {
                result.add(
                    Task(
                        id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                        title = cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE)),
                        description = cursor.getString(cursor.getColumnIndexOrThrow(COL_DESCRIPTION)),
                        createdAt = cursor.getString(cursor.getColumnIndexOrThrow(COL_CREATED_AT)),
                        status = cursor.getInt(cursor.getColumnIndexOrThrow(COL_STATUS))
                    )
                )
            } while (cursor.moveToNext())
        }
        cursor.close()
        return result
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTable = """
            CREATE TABLE $TABLE_TASK (
                $COL_ID INTEGER PRIMARY KEY,
                $COL_TITLE TEXT,
                $COL_DESCRIPTION TEXT,
                $COL_CREATED_AT TEXT,
                $COL_STATUS INTEGER
            )
        """.trimIndent()

        db.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_TASK")
        onCreate(db)
    }

    // -----------------------------
    // 👉 KIỂM TRA ID TRÙNG
    // -----------------------------
    fun isTaskIdExist(id: Int): Boolean {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT $COL_ID FROM $TABLE_TASK WHERE $COL_ID = ?",
            arrayOf(id.toString())
        )
        val exists = cursor.count > 0
        cursor.close()
        return exists
    }

    // -----------------------------
    // 👉 THÊM TASK (có check ID trùng)
    // -----------------------------
    fun addTask(task: Task): Long {
        if (isTaskIdExist(task.id)) {
            return -1 // báo lỗi ID trùng
        }

        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_ID, task.id)
            put(COL_TITLE, task.title)
            put(COL_DESCRIPTION, task.description)
            put(COL_CREATED_AT, task.createdAt)
            put(COL_STATUS, task.status)
        }

        return db.insert(TABLE_TASK, null, values)
    }

    // -----------------------------
    // 👉 LẤY TẤT CẢ TASK
    // -----------------------------
    fun getAllTasks(): List<Task> {
        val taskList = mutableListOf<Task>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_TASK", null)

        if (cursor.moveToFirst()) {
            do {
                val task = Task(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                    title = cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE)),
                    description = cursor.getString(cursor.getColumnIndexOrThrow(COL_DESCRIPTION)),
                    createdAt = cursor.getString(cursor.getColumnIndexOrThrow(COL_CREATED_AT)),
                    status = cursor.getInt(cursor.getColumnIndexOrThrow(COL_STATUS))
                )
                taskList.add(task)
            } while (cursor.moveToNext())
        }
        cursor.close()
        return taskList
    }

    // -----------------------------
    // 👉 CẬP NHẬT TASK
    // -----------------------------
    fun updateTask(task: Task): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_TITLE, task.title)
            put(COL_DESCRIPTION, task.description)
            put(COL_STATUS, task.status)
        }
        return db.update(TABLE_TASK, values, "$COL_ID = ?", arrayOf(task.id.toString()))
    }

    // -----------------------------
    // 👉 XOÁ TASK
    // -----------------------------
    fun deleteTask(taskId: Int): Int {
        val db = writableDatabase
        return db.delete(TABLE_TASK, "$COL_ID = ?", arrayOf(taskId.toString()))
    }
}
