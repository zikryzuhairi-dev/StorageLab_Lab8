package com.example.storagelab

import android.database.SQLException
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteException
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab.databinding.ActivityTask6Binding

class Task6Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask6Binding
    private lateinit var db: SQLiteDatabase

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    private fun openDb(): SQLiteDatabase {
        return openOrCreateDatabase("school", MODE_PRIVATE, null)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityTask6Binding.inflate(layoutInflater)
        setContentView(b.root)

        db = openDb()

        // Step 2 & Make: Create students and courses tables
        b.btnCreate.setOnClickListener {
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS students (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "name TEXT, email TEXT)"
            )
            db.execSQL(
                "CREATE TABLE IF NOT EXISTS courses (" +
                        "code TEXT PRIMARY KEY, " +
                        "title TEXT, credit INTEGER)"
            )
            show("Tables students and courses are ready")
        }

        // Step 3 & Modify B: Insert students and sample courses inside a transaction
        b.btnInsert.setOnClickListener {
            db.beginTransaction()
            try {
                db.execSQL("INSERT INTO students (name, email) VALUES ('Bart', 'bart@fox.com')")
                db.execSQL("INSERT INTO students (name, email) VALUES ('Milhouse', 'milhouse@fox.com')")
                db.execSQL("INSERT INTO students (name, email) VALUES ('Lisa', 'lisa@fox.com')")
                db.execSQL("INSERT INTO students (name, email) VALUES ('Ralph', 'ralph@fox.com')")

                db.execSQL("INSERT OR REPLACE INTO courses (code, title, credit) VALUES ('CSM3123', 'Mobile App Dev', 3)")
                db.execSQL("INSERT OR REPLACE INTO courses (code, title, credit) VALUES ('CSF3101', 'Database Systems', 3)")
                db.execSQL("INSERT OR REPLACE INTO courses (code, title, credit) VALUES ('CSP3201', 'Capstone Project', 4)")

                db.setTransactionSuccessful()
                show("Inserted students and courses (transaction committed)")
            } catch (e: SQLException) {
                show("Insert failed, rolled back: ${e.message}")
            } finally {
                db.endTransaction()
            }
        }

        // Step 4 & Make: Count rows using rawQuery and ? placeholder
        b.btnCount.setOnClickListener {
            if (!db.isOpen) {
                db = openDb()
            }
            try {
                db.rawQuery("SELECT COUNT(*) FROM students", null).use { c ->
                    if (c.moveToFirst()) {
                        show("Student count: ${c.getInt(0)}")
                    }
                }
                db.rawQuery("SELECT COUNT(*) FROM courses WHERE credit = ?", arrayOf("3")).use { c ->
                    if (c.moveToFirst()) {
                        show("3-credit courses: ${c.getInt(0)}")
                    }
                }
            } catch (e: SQLiteException) {
                show("Query error: ${e.message}")
            }
        }

        // Modify A: Deliberately invalid SQL caught as SQLiteException
        b.btnBad.setOnClickListener {
            try {
                db.execSQL("CREAT TABLE X (id INTEGER)")
            } catch (e: SQLiteException) {
                show("SQLiteException caught: ${e.message}")
            }
        }

        // Modify C: Close database cleanly before deleting it
        b.btnDrop.setOnClickListener {
            if (db.isOpen) {
                db.close()
            }
            val deleted = deleteDatabase("school")
            show("deleteDatabase('school') = $deleted")
            db = openDb()
        }
    }

    override fun onDestroy() {
        if (db.isOpen) {
            db.close()
        }
        super.onDestroy()
    }
}