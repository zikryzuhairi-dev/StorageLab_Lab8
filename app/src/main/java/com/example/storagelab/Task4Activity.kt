package com.example.storagelab

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import com.example.storagelab.databinding.ActivityTask4Binding

class Task4Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask4Binding

    private val prefs by lazy {
        getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
    }

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityTask4Binding.inflate(layoutInflater)
        setContentView(b.root)

        // Step 2 & Modify A/D: Save using KTX edit { } (applies asynchronously) + boolean example
        b.btnSave.setOnClickListener {
            val name = b.etName.text.toString()
            val age = b.etAge.text.toString().toIntOrNull() ?: 0
            prefs.edit {
                putString("name", name)
                putInt("age", age)
                putBoolean("dark", true)
            }
            show("Saved (apply): $name, $age, dark=true")
        }

        // Step 5: commit() returns Boolean synchronously
        b.btnCommit.setOnClickListener {
            val ok = prefs.edit()
                .putString("name", b.etName.text.toString())
                .commit()
            show("commit succeeded = $ok")
        }

        // Step 2 & Step 6: Load values and inspect all keys + Java types
        b.btnLoad.setOnClickListener {
            val name = prefs.getString("name", "")
            val age = prefs.getInt("age", 0)
            show("Loaded: name=$name, age=$age")
            prefs.all.forEach { (k, v) ->
                show("$k = $v (${v?.javaClass?.simpleName})")
            }
        }

        // Modify A: Remove a single key or clear all preferences
        b.btnClear.setOnClickListener {
            prefs.edit {
                remove("age")
            }
            show("Removed 'age' key (use clear() if wiping all keys)")
        }
    }
}