package com.example.todolist_for_frida

import android.app.AlertDialog
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private val todoList = ArrayList<String>()
    private lateinit var adapter: ArrayAdapter<String>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val fridaDetector = FridaDetector()
        val rootingDetector = RootingDetector(this)
        val emulatorDetector = EmulatorDetector(this)
        val debuggingDetector = DebuggingDetector(this)
        val tlsPinnerSender = TLSPinnerSender()

        // Frida port detection block.
        // Comment out this block when practicing only another bypass.
//        if (fridaDetector.checkPort()) {
//            showSecurityThreatDialog("Frida Port")
//            return
//        }

        // Frida path detection block.
        // Comment out this block when practicing only another bypass.
//        if (fridaDetector.checkPath()) {
//            showSecurityThreatDialog("Frida Path")
//            return
//        }

        // Frida module detection block.
        // Comment out this block when practicing only another bypass.
        if (fridaDetector.checkModule()) {
            showSecurityThreatDialog("Frida Module")
            return
        }

        // Rooting detection block.
        // Comment out this block when practicing only another bypass.
//        if (rootingDetector.isRooted()) {
//            showSecurityThreatDialog("Rooting")
//            return
//        }

        // Emulator files detection block.
        // Comment out this block when practicing only another bypass.
//        if (emulatorDetector.checkFiles()) {
//            showSecurityThreatDialog("Emulator Files")
//            return
//        }

        // Emulator properties detection block.
        // Comment out this block when practicing only another bypass.
//        if (emulatorDetector.checkProperties()) {
//            showSecurityThreatDialog("Emulator Properties")
//            return
//        }

        // Debugger TracerPid detection block.
        // Comment out this block when practicing only another bypass.
//        if (debuggingDetector.checkProcStatus()) {
//            showSecurityThreatDialog("Debugger TracerPid")
//            return
//        }

        // Debugger path detection block.
        // Comment out this block when practicing only another bypass.
//        if (debuggingDetector.checkPath()) {
//            showSecurityThreatDialog("Debugger Path")
//            return
//        }

        // Debugger property detection block.
        // Comment out this block when practicing only another bypass.
//        if (debuggingDetector.checkProp()) {
//            showSecurityThreatDialog("Debugger Property")
//            return
//        }

        // Basic TLS pinning detection block.
        // Enable only this block when practicing the Basic TLS Pinning bypass.
//        val tlsResponse = tlsPinnerSender.run("https://dreamhack.io/test1")
//        if (tlsResponse == null) {
//            showSecurityThreatDialog("Basic TLS Pinning")
//            return
//        }

        // Enhanced TLS pinning detection block.
        // Enable only this block when practicing the Enhanced TLS Pinning bypass.
//        val enhancedTlsResponse = tlsPinnerSender.enhancedRun("https://dreamhack.io/test1")
//        if (enhancedTlsResponse == null) {
//            showSecurityThreatDialog("Enhanced TLS Pinning")
//            return
//        }

        val todoEditText = findViewById<EditText>(R.id.todoEditText)
        val addButton = findViewById<Button>(R.id.addButton)
        val todoListView = findViewById<ListView>(R.id.todoListView)

        loadTodos()

        adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_1,
            todoList
        )

        todoListView.adapter = adapter

        addButton.setOnClickListener {
            val todo = todoEditText.text.toString().trim()

            if (todo.isNotEmpty()) {
                todoList.add(todo)
                adapter.notifyDataSetChanged()
                saveTodos()
                todoEditText.text.clear()
            } else {
                Toast.makeText(this, "할 일을 입력해주세요.", Toast.LENGTH_SHORT).show()
            }
        }

        todoListView.setOnItemClickListener { _, _, position, _ ->
            AlertDialog.Builder(this)
                .setTitle("삭제")
                .setMessage("할 일을 삭제하시겠습니까?")
                .setPositiveButton("삭제") { _, _ ->
                    todoList.removeAt(position)
                    adapter.notifyDataSetChanged()
                    saveTodos()
                }
                .setNegativeButton("취소", null)
                .show()
        }
    }

    private fun showSecurityThreatDialog(detectedThreat: String) {
        AlertDialog.Builder(this)
            .setTitle("보안 위협 감지")
            .setMessage("$detectedThreat 환경이 감지되었습니다. 앱을 종료합니다.")
            .setCancelable(false)
            .setPositiveButton("확인") { _, _ ->
                finishAffinity()
                System.exit(0)
            }
            .show()
    }

    private fun saveTodos() {
        val prefs = getSharedPreferences("todo_prefs", MODE_PRIVATE)
        prefs.edit()
            .putStringSet("todo_list", todoList.toSet())
            .apply()
    }

    private fun loadTodos() {
        val prefs = getSharedPreferences("todo_prefs", MODE_PRIVATE)
        val savedTodos = prefs.getStringSet("todo_list", emptySet())

        todoList.clear()
        todoList.addAll(savedTodos ?: emptySet())
    }
}
