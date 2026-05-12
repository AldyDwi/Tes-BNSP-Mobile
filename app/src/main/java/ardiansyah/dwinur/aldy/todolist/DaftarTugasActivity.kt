package ardiansyah.dwinur.aldy.todolist

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import ardiansyah.dwinur.aldy.todolist.databinding.ActivityDaftarTugasBinding

class DaftarTugasActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDaftarTugasBinding
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDaftarTugasBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)

        binding.rvTasks.layoutManager = LinearLayoutManager(this)
        loadData()
    }

    private fun loadData() {
        val tasks = dbHelper.getAllTasks()
        val adapter = TaskAdapter(tasks) { task, isChecked ->
            dbHelper.updateTaskStatus(task.id, isChecked)
        }
        binding.rvTasks.adapter = adapter
    }
}