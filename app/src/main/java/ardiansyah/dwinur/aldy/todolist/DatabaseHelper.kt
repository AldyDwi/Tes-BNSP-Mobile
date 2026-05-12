package ardiansyah.dwinur.aldy.todolist

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "AgendaNusantara.db"
        private const val DATABASE_VERSION = 1

        // Tabel User
        const val TABLE_USER = "user"
        const val COLUMN_USER_ID = "id"
        const val COLUMN_USERNAME = "username"
        const val COLUMN_PASSWORD = "password"

        // Tabel Task
        const val TABLE_TASK = "task"
        const val COLUMN_TASK_ID = "id"
        const val COLUMN_TASK_TITLE = "title"
        const val COLUMN_TASK_DESC = "description"
        const val COLUMN_TASK_DUE_DATE = "due_date"
        const val COLUMN_TASK_CATEGORY = "category"
        const val COLUMN_TASK_STATUS = "status"
        const val COLUMN_TASK_COMPLETED_DATE = "completed_date"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createTableUser = """
            CREATE TABLE $TABLE_USER (
                $COLUMN_USER_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_USERNAME TEXT UNIQUE,
                $COLUMN_PASSWORD TEXT
            )
        """.trimIndent()

        val createTableTask = """
            CREATE TABLE $TABLE_TASK (
                $COLUMN_TASK_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_TASK_TITLE TEXT,
                $COLUMN_TASK_DESC TEXT,
                $COLUMN_TASK_DUE_DATE TEXT,
                $COLUMN_TASK_CATEGORY TEXT,
                $COLUMN_TASK_STATUS INTEGER DEFAULT 0,
                $COLUMN_TASK_COMPLETED_DATE TEXT
            )
        """.trimIndent()

        db.execSQL(createTableUser)
        db.execSQL(createTableTask)

        insertDefaultUser(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_USER")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_TASK")
        onCreate(db)
    }

    private fun insertDefaultUser(db: SQLiteDatabase) {
        val values = ContentValues().apply {
            put(COLUMN_USERNAME, "user")
            put(COLUMN_PASSWORD, "user")
        }
        db.insert(TABLE_USER, null, values)
    }

    fun checkUser(username: String, pass: String): Boolean {
        val db = this.readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_USER WHERE $COLUMN_USERNAME = ? AND $COLUMN_PASSWORD = ?",
            arrayOf(username, pass)
        )
        val count = cursor.count
        cursor.close()
        return count > 0
    }

    fun getTaskCountByStatus(status: Int): Int {
        val db = this.readableDatabase
        val cursor = db.rawQuery(
            "SELECT COUNT(*) FROM $TABLE_TASK WHERE $COLUMN_TASK_STATUS = ?",
            arrayOf(status.toString())
        )
        var count = 0
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0)
        }
        cursor.close()
        return count
    }

    fun insertTask(title: String, desc: String, dueDate: String, category: String): Boolean {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_TASK_TITLE, title)
            put(COLUMN_TASK_DESC, desc)
            put(COLUMN_TASK_DUE_DATE, dueDate)
            put(COLUMN_TASK_CATEGORY, category) // kategori "penting" dan "biasa"
            put(COLUMN_TASK_STATUS, 0) // 0 berarti belum selesai
        }

        val result = db.insert(TABLE_TASK, null, values)
        db.close()
        return result != -1L
    }

    fun getAllTasks(): ArrayList<Task> {
        val taskList = ArrayList<Task>()
        val db = this.readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_TASK ORDER BY $COLUMN_TASK_ID DESC", null)

        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_TASK_ID))
                val title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TASK_TITLE))
                val desc = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TASK_DESC))
                val dueDate = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TASK_DUE_DATE))
                val category = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TASK_CATEGORY))
                val status = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_TASK_STATUS))
                taskList.add(Task(id, title, desc, dueDate, category, status))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return taskList
    }

    fun updateTaskStatus(taskId: Int, isCompleted: Boolean) {
        val db = this.writableDatabase
        val values = android.content.ContentValues()

        // Update status (1 = selesai, 0 = belum)
        values.put(COLUMN_TASK_STATUS, if (isCompleted) 1 else 0)

        // Logika mencatat tanggal selesai
        if (isCompleted) {
            // Ambil tanggal hari ini dengan format YYYY-MM-DD
            val currentDate = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
            values.put(COLUMN_TASK_COMPLETED_DATE, currentDate)
        } else {
            // Jika di-uncheck (batal selesai), hapus tanggalnya
            values.putNull(COLUMN_TASK_COMPLETED_DATE)
        }

        db.update(TABLE_TASK, values, "$COLUMN_TASK_ID = ?", arrayOf(taskId.toString()))
        db.close()
    }

    fun updatePassword(username: String, newPass: String): Boolean {
        val db = this.writableDatabase
        val values = android.content.ContentValues()
        values.put(COLUMN_PASSWORD, newPass)

        // Memperbarui data user berdasarkan username
        val result = db.update(TABLE_USER, values, "$COLUMN_USERNAME = ?", arrayOf(username))
        db.close()
        return result > 0
    }

    fun getCompletedTasksPerDay(): List<ChartData> {
        val list = mutableListOf<ChartData>()
        val db = this.readableDatabase

        // Mengelompokkan tugas yang sudah selesai berdasarkan tanggal
        val cursor = db.rawQuery(
            "SELECT $COLUMN_TASK_COMPLETED_DATE, COUNT(*) FROM $TABLE_TASK WHERE $COLUMN_TASK_STATUS = 1 AND $COLUMN_TASK_COMPLETED_DATE IS NOT NULL GROUP BY $COLUMN_TASK_COMPLETED_DATE ORDER BY $COLUMN_TASK_COMPLETED_DATE ASC LIMIT 7", null
        )

        if (cursor.moveToFirst()) {
            do {
                val date = cursor.getString(0)
                val count = cursor.getInt(1)
                list.add(ChartData(date, count))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return list
    }
}

data class ChartData(val date: String, val count: Int)