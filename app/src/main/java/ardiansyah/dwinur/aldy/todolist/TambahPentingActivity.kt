package ardiansyah.dwinur.aldy.todolist

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import ardiansyah.dwinur.aldy.todolist.databinding.ActivityTambahTugasBinding
import java.util.*

class TambahPentingActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTambahTugasBinding
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Memanggil layout yang kita buat
        binding = ActivityTambahTugasBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)

        // Ubah teks judul untuk kategori ini
        binding.tvJudulHalaman.text = "Tambah Tugas Penting"

        // Setup Date Picker
        binding.etTanggal.setOnClickListener {
            val calendar = Calendar.getInstance()
            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            val datePickerDialog = DatePickerDialog(this, { _, selectedYear, selectedMonth, selectedDay ->
                // Format YYYY-MM-DD
                val formattedDate = "$selectedYear-${selectedMonth + 1}-$selectedDay"
                binding.etTanggal.setText(formattedDate)
            }, year, month, day)

            datePickerDialog.show()
        }

        binding.btnSimpan.setOnClickListener {
            val tanggal = binding.etTanggal.text.toString()
            val judul = binding.etJudulTugas.text.toString()
            val deskripsi = binding.etDeskripsiTugas.text.toString()

            if (tanggal.isEmpty() || judul.isEmpty()) {
                Toast.makeText(this, "Tanggal dan Judul tidak boleh kosong!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Memasukkan data sebagai kategori "penting"
            val success = dbHelper.insertTask(judul, deskripsi, tanggal, "penting")
            if (success) {
                Toast.makeText(this, "Tugas Penting tersimpan!", Toast.LENGTH_SHORT).show()
                finish() // Otomatis kembali ke Dashboard
            } else {
                Toast.makeText(this, "Gagal menyimpan tugas.", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnKembali.setOnClickListener {
            finish()
        }
    }
}