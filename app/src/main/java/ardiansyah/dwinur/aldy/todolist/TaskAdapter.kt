package ardiansyah.dwinur.aldy.todolist

import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ardiansyah.dwinur.aldy.todolist.databinding.ItemTaskBinding

class TaskAdapter(
    private val taskList: ArrayList<Task>,
    private val onStatusClick: (Task, Boolean) -> Unit
) : RecyclerView.Adapter<TaskAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemTaskBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val task = taskList[position]

        // Penomoran urut mulai dari 1
        holder.binding.tvNumber.text = "${position + 1}."
        holder.binding.tvTitle.text = task.title
        holder.binding.tvDueDate.text = "Jatuh tempo: ${task.dueDate}"

        holder.binding.cbStatus.setOnCheckedChangeListener(null)
        holder.binding.cbStatus.isChecked = task.status == 1

        // Warna panah: Penting = Merah, Biasa = Hijau
        if (task.category == "penting") {
            holder.binding.ivArrow.setColorFilter(Color.parseColor("#DC3545"))
        } else {
            holder.binding.ivArrow.setColorFilter(Color.parseColor("#28A745"))
        }

        holder.binding.cbStatus.setOnCheckedChangeListener { _, isChecked ->
            onStatusClick(task, isChecked)
        }
    }

    override fun getItemCount(): Int = taskList.size
}