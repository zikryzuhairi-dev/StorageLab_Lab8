package com.example.storagelab

import android.content.ContentValues
import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab.databinding.ActivityTask8Binding

class Task8Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask8Binding
    private val helper by lazy { DbHelper(this) }
    private val db by lazy { helper.writableDatabase }

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    private fun seedIfEmpty() {
        val empty = db.rawQuery("SELECT COUNT(*) FROM students", null).use {
            it.moveToFirst() && it.getInt(0) == 0
        }
        if (!empty) return

        listOf(
            "Bart" to "bart@fox.com",
            "Lisa" to "lisa@fox.com",
            "Milhouse" to "milhouse@fox.com",
            "Ralph" to "ralph@fox.com"
        ).forEach { (n, e) ->
            db.insert("students", null, ContentValues().apply {
                put("name", n)
                put("email", e)
            })
        }
    }

    private fun searchStudents(term: String): List<Student> {
        val list = mutableListOf<Student>()
        helper.readableDatabase.query(
            "students",
            arrayOf("id", "name", "email"),
            "name LIKE ?",
            arrayOf("%$term%"),
            null,
            null,
            "name ASC"
        ).use { c ->
            val iId = c.getColumnIndexOrThrow("id")
            val iName = c.getColumnIndexOrThrow("name")
            val iEmail = c.getColumnIndexOrThrow("email")
            while (c.moveToNext()) {
                list.add(
                    Student(
                        id = c.getInt(iId),
                        name = c.getString(iName),
                        email = c.getString(iEmail)
                    )
                )
            }
        }
        return list
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityTask8Binding.inflate(layoutInflater)
        setContentView(b.root)

        seedIfEmpty()

        // Step 2: Standard Cursor loop
        b.btnLoop.setOnClickListener {
            db.rawQuery("SELECT id, email FROM students", null).use { cr ->
                if (cr.moveToFirst()) {
                    do {
                        val id = cr.getInt(cr.getColumnIndexOrThrow("id"))
                        val email = cr.getString(cr.getColumnIndexOrThrow("email"))
                        show("$id: $email")
                    } while (cr.moveToNext())
                } else {
                    show("No rows")
                }
            }
        }

        // Step 3: Trace Cursor movement and position
        b.btnTrace.setOnClickListener {
            db.rawQuery("SELECT id, email FROM students", null).use { c ->
                show("count=${c.count} pos=${c.position} beforeFirst=${c.isBeforeFirst}")
                show("moveToFirst=${c.moveToFirst()} pos=${c.position} isFirst=${c.isFirst}")
                show("moveToLast=${c.moveToLast()} pos=${c.position} isLast=${c.isLast}")
                show("moveToPosition(2)=${c.moveToPosition(2)} email=${c.getString(1)}")
                show("moveToPosition(99)=${c.moveToPosition(99)} pos=${c.position}")
                show("column 0 name = ${c.getColumnName(0)}")
            }
        }

        // Step 4: Deliberately trigger Cursor errors and inspect exceptions
        b.btnCrash.setOnClickListener {
            db.rawQuery("SELECT id, email FROM students", null).use { c ->
                try {
                    show(c.getString(1))
                } catch (e: Exception) {
                    show("${e.javaClass.simpleName}: ${e.message}")
                }
                try {
                    c.getColumnIndexOrThrow("nama")
                } catch (e: Exception) {
                    show("${e.javaClass.simpleName}: ${e.message}")
                }
            }
        }

        // Make: Search students into Student objects and display in ListView
        b.btnSearch.setOnClickListener {
            val term = b.etSearch.text.toString().trim()
            val results = searchStudents(term)
            show("Search '$term' count: ${results.size}")

            if (results.isEmpty()) {
                b.lvStudents.adapter = ArrayAdapter(
                    this,
                    android.R.layout.simple_list_item_1,
                    listOf("No results")
                )
            } else {
                val labels = results.map { "${it.name} (${it.email})" }
                b.lvStudents.adapter = ArrayAdapter(
                    this,
                    android.R.layout.simple_list_item_1,
                    labels
                )
            }
        }
    }

    override fun onDestroy() {
        helper.close()
        super.onDestroy()
    }
}