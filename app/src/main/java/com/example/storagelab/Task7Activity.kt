package com.example.storagelab

import android.content.ContentValues
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab.databinding.ActivityTask7Binding

class Task7Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask7Binding
    private val helper by lazy { DbHelper(this) }
    private val db by lazy { helper.writableDatabase }

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    private fun refreshList() {
        b.tvOutput.text = ""
        db.rawQuery("SELECT id, name, email FROM students ORDER BY id", null).use { c ->
            show("--- ${c.count} rows ---")
            while (c.moveToNext()) {
                show("${c.getInt(0)} | ${c.getString(1)} | ${c.getString(2)}")
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityTask7Binding.inflate(layoutInflater)
        setContentView(b.root)

        // Create (with validation & duplicate email check)
        b.btnInsert.setOnClickListener {
            val name = b.etName.text.toString().trim()
            val email = b.etEmail.text.toString().trim()

            if (name.isBlank()) {
                show("Name must not be blank")
                return@setOnClickListener
            }
            if (!email.contains("@")) {
                show("Email must contain '@'")
                return@setOnClickListener
            }

            val exists = db.rawQuery(
                "SELECT id FROM students WHERE email = ?",
                arrayOf(email)
            ).use { c -> c.moveToFirst() }

            if (exists) {
                show("Email already exists: $email")
                return@setOnClickListener
            }

            val cv = ContentValues().apply {
                put("name", name)
                put("email", email)
            }
            val rowId = db.insert("students", null, cv)
            show(if (rowId == -1L) "Insert failed" else "New row, id = $rowId")
            refreshList()
        }

        // Read / List
        b.btnList.setOnClickListener {
            refreshList()
        }

        // Update with ContentValues + ? (plus execSQL example in comment)
        b.btnUpdate.setOnClickListener {
            val id = b.etId.text.toString().trim()
            val email = b.etEmail.text.toString().trim()
            if (id.isBlank()) {
                show("Enter an ID to update")
                return@setOnClickListener
            }
            if (!email.contains("@")) {
                show("Email must contain '@'")
                return@setOnClickListener
            }

            val cv = ContentValues().apply { put("email", email) }
            val n = db.update("students", cv, "id = ?", arrayOf(id))
            show("$n rows updated")

            // Modify C equivalent:
            // db.execSQL("UPDATE students SET email = ? WHERE id = ?", arrayOf(email, id))
            refreshList()
        }

        // Delete with AlertDialog confirmation
        b.btnDelete.setOnClickListener {
            val id = b.etId.text.toString().trim()
            if (id.isBlank()) {
                show("Enter an ID to delete")
                return@setOnClickListener
            }

            AlertDialog.Builder(this)
                .setTitle("Confirm Delete")
                .setMessage("Delete student with ID $id?")
                .setPositiveButton("Delete") { _, _ ->
                    val n = db.delete("students", "id = ?", arrayOf(id))
                    show("$n rows deleted")
                    refreshList()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        // Investigate 3: Unsafe string concatenation search
        b.btnSearchUnsafe.setOnClickListener {
            val q = b.etName.text.toString()
            db.rawQuery("SELECT id, name FROM students WHERE name = '$q'", null).use { c ->
                show("[unsafe] ${c.count} results")
            }
        }

        // Investigate 3: Safe parameterized search
        b.btnSearchSafe.setOnClickListener {
            val q = b.etName.text.toString()
            db.rawQuery("SELECT id, name FROM students WHERE name = ?", arrayOf(q)).use { c ->
                show("[safe] ${c.count} results")
            }
        }
    }

    override fun onDestroy() {
        helper.close()
        super.onDestroy()
    }
}