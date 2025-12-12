package com.example.daftarmahasiswa

import android.annotation.SuppressLint
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.daftarmahasiswa.model.AppDatabase
import com.example.daftarmahasiswa.model.Student
import com.example.daftarmahasiswa.model.StudentAdapter
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var db: AppDatabase
    private lateinit var studentAdapter: StudentAdapter

    private var isEdit = false
    private var selectedStudent: Student? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val etNama: EditText = findViewById(R.id.etNama)
        val etNim: EditText = findViewById(R.id.etNim)
        val btnSave: Button = findViewById(R.id.btnSave)
        val rvList: RecyclerView = findViewById(R.id.recyclerView)

        db = AppDatabase.getDatabase(this)

        studentAdapter = StudentAdapter(
            arrayListOf(),
            onDelete = { student ->
                lifecycleScope.launch {
                    db.studentDao().deleteStudent(student)
                    loadData()
                }
            },
            onEdit = { student ->
                isEdit = true
                selectedStudent = student
                etNama.setText(student.nama)
                etNim.setText(student.nim)
                btnSave.text = "Update"
            }
        )

        rvList.layoutManager = LinearLayoutManager(this)
        rvList.adapter = studentAdapter

        loadData()

        btnSave.setOnClickListener {
            val nama = etNama.text.toString()
            val nim = etNim.text.toString()

            lifecycleScope.launch {
                if (isEdit) {
                    val updatedStudent = selectedStudent!!.copy(
                        nama = nama,
                        nim = nim
                    )
                    db.studentDao().updateStudent(updatedStudent)

                    btnSave.text = "Simpan"
                    isEdit = false
                    selectedStudent = null

                } else {
                    db.studentDao().insertStudent(Student(nama = nama, nim = nim))
                }

                etNama.text.clear()
                etNim.text.clear()
                loadData()
            }
        }
    }

    private fun loadData() {
        lifecycleScope.launch {
            val students = db.studentDao().getAllStudents()
            studentAdapter.setData(students)
        }
    }
}


