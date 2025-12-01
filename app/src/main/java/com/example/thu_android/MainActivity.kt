package com.example.thu_android

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private lateinit var db: TaskDatabaseHelper
    private lateinit var recyclerView: RecyclerView
    private lateinit var adapter: TaskAdapter

    private lateinit var edtSearch: EditText
    private lateinit var btnSearch: Button
    private lateinit var btnAdd: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        db = TaskDatabaseHelper(this)

        recyclerView = findViewById(R.id.rcv)
        edtSearch = findViewById(R.id.edtSearch)
        btnSearch = findViewById(R.id.btnSearch)
        btnAdd = findViewById(R.id.btnAdd)

        recyclerView.layoutManager = LinearLayoutManager(this)

        loadAllTasks()

        // 👉 Tìm kiếm task theo ID
        btnSearch.setOnClickListener {
            val keyword = edtSearch.text.toString().trim()

            if (keyword.isEmpty()) {
                loadAllTasks()
                return@setOnClickListener
            }

            val result = db.searchTaskByDescription(keyword)

            if (result.isEmpty()) {
                Toast.makeText(this, "Không tìm thấy mô tả phù hợp!", Toast.LENGTH_SHORT).show()
                adapter.updateList(emptyList())
            } else {
                adapter.updateList(result)
            }
        }


        // 👉 Mở màn hình thêm task
        btnAdd.setOnClickListener {
            val intent = Intent(this, AddTaskActivity::class.java)
            startActivity(intent)
        }
    }

    // Load lại khi trở lại từ AddTaskActivity
    override fun onResume() {
        super.onResume()
        loadAllTasks()
    }

    private fun loadAllTasks() {
        val tasks = db.getAllTasks()
        adapter = TaskAdapter(tasks,{
            db.deleteTask(it.id)
            loadAllTasks()
        })
        recyclerView.adapter = adapter
    }
}
