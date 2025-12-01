package com.example.thu_android

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import java.util.*

class AddTaskActivity : AppCompatActivity() {

    private lateinit var edtId: EditText
    private lateinit var edtTitle: EditText
    private lateinit var edtDescription: EditText
    private lateinit var edtDate: EditText
    private lateinit var rgStatus: RadioGroup
    private lateinit var btnSave: Button
    private lateinit var btnBack: ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_task)

        // Ánh xạ
        edtId = findViewById(R.id.edtId)
        edtTitle = findViewById(R.id.edtTitle)
        edtDescription = findViewById(R.id.edtDescription)
        edtDate = findViewById(R.id.edtDate)
        rgStatus = findViewById(R.id.rgStatus)
        btnSave = findViewById(R.id.btnSave)
        btnBack = findViewById(R.id.btnBack)

        val db = TaskDatabaseHelper(this)

        // 👉 Nút back
        btnBack.setOnClickListener { finish() }

        // 👉 Chọn ngày
        edtDate.setOnClickListener { showDatePicker() }

        // 👉 Lưu task
        btnSave.setOnClickListener {
            val id = edtId.text.toString().trim()
            val title = edtTitle.text.toString().trim()
            val description = edtDescription.text.toString().trim()
            val createdAt = edtDate.text.toString().trim()

            if (id.isEmpty() || title.isEmpty() || description.isEmpty() || createdAt.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập đầy đủ!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // 👉 Lấy trạng thái
            val status = if (rgStatus.checkedRadioButtonId == R.id.rbComplete) 1 else 0

            val task = Task(
                id = id.toInt(),
                title = title,
                description = description,
                createdAt = createdAt,
                status = status
            )

            val result = db.addTask(task)

            if (result == -1L) {
                Toast.makeText(this, "ID đã tồn tại!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Thêm task thành công!", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }

    // 👉 Hàm show DatePicker
    private fun showDatePicker() {
        val calendar = Calendar.getInstance()

        val dialog = DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->
                val date = "%02d/%02d/%d".format(dayOfMonth, month + 1, year)
                edtDate.setText(date)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )

        dialog.show()
    }
}
