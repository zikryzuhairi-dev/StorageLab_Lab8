package com.example.storagelab

import android.os.Bundle
import android.os.Environment
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import com.example.storagelab.databinding.ActivityTask2Binding
import java.io.File
import java.io.FileNotFoundException
import java.util.Scanner

class Task2Activity : AppCompatActivity() {

    private lateinit var b: ActivityTask2Binding

    private fun show(msg: String) {
        b.tvOutput.append(msg + "\n")
        Log.d("LAB", msg)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityTask2Binding.inflate(layoutInflater)
        setContentView(b.root)

        // Write with MODE_PRIVATE + timestamp + newline (Modify A)
        b.btnWrite.setOnClickListener {
            val text = b.etInput.text.toString()
            openFileOutput("note.txt", MODE_PRIVATE).use { out ->
                out.write("${System.currentTimeMillis()}: $text\n".toByteArray())
            }
            show("Written: $text")
        }

        // Read line-by-line with BufferedReader + handle missing file (Run Step 3 & Modify B)
        b.btnRead.setOnClickListener {
            try {
                openFileInput("note.txt").bufferedReader().use { br ->
                    var n = 1
                    br.forEachLine { line ->
                        show("${n++}. $line")
                    }
                }
            } catch (e: FileNotFoundException) {
                show("note.txt does not exist yet")
            }
        }

        // Show paths, existence, and file size (Investigate Step 5)
        b.btnInfo.setOnClickListener {
            val f = File(filesDir, "note.txt")
            show("filesDir = ${filesDir.absolutePath}")
            show("cacheDir = ${cacheDir.absolutePath}")
            show("exists = ${f.exists()}")
            show("length = ${f.length()} bytes")
        }

        // Write to cacheDir (Investigate Step 6)
        b.btnCache.setOnClickListener {
            File(cacheDir, "temp.txt").writeText("temporary data")
            show("Written to cacheDir: ${File(cacheDir, "temp.txt").absolutePath}")
        }

        // Write to external app-specific storage if mounted (Investigate Step 6)
        b.btnExternal.setOnClickListener {
            if (Environment.getExternalStorageState() == Environment.MEDIA_MOUNTED) {
                val dir = getExternalFilesDir(null)
                val outFile = File(dir, "ext.txt")
                outFile.writeText("external app-specific data")
                show("Written to: ${outFile.absolutePath}")
            } else {
                show("External storage is not available")
            }
        }

        // Read res/raw/sample.txt with Scanner (Modify C)
        b.btnRaw.setOnClickListener {
            Scanner(resources.openRawResource(R.raw.sample)).use { sc ->
                while (sc.hasNextLine()) {
                    show(sc.nextLine())
                }
            }
        }
    }
}