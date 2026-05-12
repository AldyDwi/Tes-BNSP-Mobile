package ardiansyah.dwinur.aldy.todolist

data class Task(
    val id: Int,
    val title: String,
    val description: String,
    val dueDate: String,
    val category: String,
    var status: Int
)