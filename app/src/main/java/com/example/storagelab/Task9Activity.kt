package com.example.storagelab

import android.database.SQLException
import android.database.sqlite.SQLiteDatabase
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab.databinding.ActivityTask9Binding
import java.util.Scanner

class Task9Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask9Binding
    private var db: SQLiteDatabase? = null

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    private fun openDb(): SQLiteDatabase {
        return openOrCreateDatabase("import_demo", MODE_PRIVATE, null).also { db = it }
    }

    private fun importSql(database: SQLiteDatabase, resId: Int): Int {
        var count = 0
        val query = StringBuilder()

        Scanner(resources.openRawResource(resId)).use { scan ->
            while (scan.hasNextLine()) {
                val line = scan.nextLine()
                val trimmed = line.trim()
                if (trimmed.isEmpty() || trimmed.startsWith("--")) {
                    continue
                }
                query.append(line).append("\n")
                if (query.toString().trim().endsWith(";")) {
                    database.execSQL(query.toString())
                    count++
                    query.clear()
                }
            }
        }
        return count
    }

    private fun runSeedImport() {
        val database = db ?: openDb()
        database.beginTransaction()
        try {
            val n1 = importSql(database, R.raw.school_seed)
            val n2 = importSql(database, R.raw.campus_seed)
            database.setTransactionSuccessful()
            show("Imported ${n1 + n2} statements across seed files")
        } catch (e: SQLException) {
            show("Import cancelled: ${e.message}")
        } finally {
            database.endTransaction()
        }
    }

    private fun printRowCounts(database: SQLiteDatabase) {
        listOf("courses", "lecturers", "campus_courses").forEach { table ->
            database.rawQuery("SELECT COUNT(*) FROM $table", null).use { c ->
                if (c.moveToFirst()) {
                    show("Table $table count: ${c.getInt(0)}")
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityTask9Binding.inflate(layoutInflater)
        setContentView(b.root)

        openDb()

        b.btnImport.setOnClickListener {
            runSeedImport()
        }

        b.btnList.setOnClickListener {
            val database = db ?: openDb()
            database.rawQuery("SELECT code, title, credit FROM courses", null).use { c ->
                show("--- ${c.count} courses ---")
                while (c.moveToNext()) {
                    show("${c.getString(0)} | ${c.getString(1)} | ${c.getInt(2)}")
                }
            }
            printRowCounts(database)
        }

        b.btnReset.setOnClickListener {
            db?.close()
            db = null
            val deleted = deleteDatabase("import_demo")
            show("Database reset (deleted=$deleted)")
            openDb()
            runSeedImport()
            printRowCounts(openDb())
        }
    }

    override fun onDestroy() {
        db?.close()
        super.onDestroy()
    }
}