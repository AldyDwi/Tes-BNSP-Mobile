package ardiansyah.dwinur.aldy.todolist

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import ardiansyah.dwinur.aldy.todolist.databinding.ActivityDashboardBinding
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import java.text.SimpleDateFormat
import java.util.*

class DashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDashboardBinding
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)

        // Memanggil username dari login
        val username = intent.getStringExtra("USERNAME") ?: "User"
        binding.tvGreeting.text = "Halo, $username!"

        // Menampilkan tanggal
        val currentDate = SimpleDateFormat("dd MMMM yyyy", Locale("id", "ID")).format(Date())
        binding.tvDate.text = currentDate

        // Button Navigasi ke halaman lain
        binding.btnTambahPenting.setOnClickListener {
            startActivity(Intent(this, TambahPentingActivity::class.java))
        }

        binding.btnTambahBiasa.setOnClickListener {
            startActivity(Intent(this, TambahBiasaActivity::class.java))
        }

        binding.btnDaftarTugas.setOnClickListener {
            startActivity(Intent(this, DaftarTugasActivity::class.java))
        }

        binding.btnPengaturan.setOnClickListener {
            val intentPengaturan = Intent(this, PengaturanActivity::class.java)
            intentPengaturan.putExtra("USERNAME", username)
            startActivity(intentPengaturan)
        }
    }

    override fun onResume() {
        super.onResume()
        updateTaskCounts()
        setupChart()
    }

    private fun updateTaskCounts() {
        val countSelesai = dbHelper.getTaskCountByStatus(1)
        val countBelum = dbHelper.getTaskCountByStatus(0)

        binding.tvTugasSelesai.text = countSelesai.toString()
        binding.tvTugasBelum.text = countBelum.toString()
    }

    private fun setupChart() {
        val chartData = dbHelper.getCompletedTasksPerDay()

        // Jika data kosong, hapus grafik
        if (chartData.isEmpty()) {
            binding.barChart.clear()
            return
        }

        val entries = ArrayList<BarEntry>()
        val labels = ArrayList<String>()

        // Format data SQLite ke format MPAndroidChart
        chartData.forEachIndexed { index, data ->
            // Menambahkan data (Posisi X, Nilai Y)
            entries.add(BarEntry(index.toFloat(), data.count.toFloat()))
            // Mengambil tanggalnya saja (misal "2026-05-09" jadi "05-09")
            labels.add(data.date.substringAfter("-"))
        }

        val dataSet = BarDataSet(entries, "Tugas Selesai")

        // warna
        dataSet.color = android.graphics.Color.parseColor("#F2A154") // Aksen Emas/Oranye
        dataSet.valueTextColor = android.graphics.Color.parseColor("#FFFFFF") // Teks angka putih
        dataSet.valueTextSize = 12f

        // Menghilangkan desimal pada angka di atas balok
        dataSet.valueFormatter = object : com.github.mikephil.charting.formatter.ValueFormatter() {
            override fun getFormattedValue(value: Float): String {
                return value.toInt().toString()
            }
        }

        val barData = BarData(dataSet)
        // Memperkecil lebar balok
        barData.barWidth = 0.5f

        binding.barChart.data = barData

        // KUSTOMISASI TAMPILAN
        binding.barChart.apply {
            description.isEnabled = false // Hapus teks deskripsi di pojok kanan bawah
            legend.isEnabled = false // Hapus legenda warna (karena hanya 1 warna)
            setDrawGridBackground(false)
            setDrawBorders(false)

            // Pengaturan Sumbu X (Bawah)
            xAxis.apply {
                position = XAxis.XAxisPosition.BOTTOM
                valueFormatter = IndexAxisValueFormatter(labels)
                setDrawGridLines(false) // Hapus garis vertikal latar
                setDrawAxisLine(true)

                // --- WARNA SUMBU X ---
                axisLineColor = android.graphics.Color.parseColor("#8A9BA8") // Garis abu-abu
                textColor = android.graphics.Color.parseColor("#8A9BA8") // Teks abu-abu
                granularity = 1f
            }

            // Pengaturan Sumbu Y Kiri
            axisLeft.apply {
                setDrawGridLines(true) // Biarkan garis horizontal tipis sebagai panduan

                // --- WARNA SUMBU Y ---
                gridColor = android.graphics.Color.parseColor("#4A5B66") // Garis grid gelap agar samar
                setDrawAxisLine(false)
                textColor = android.graphics.Color.parseColor("#8A9BA8") // Teks abu-abu
                axisMinimum = 0f // Mulai grafik dari angka 0
            }

            // Matikan Sumbu Y Kanan
            axisRight.isEnabled = false

            // Berikan animasi saat grafik muncul (durasi 1000 milidetik / 1 detik)
            animateY(1000)
            invalidate() // Refresh chart
        }
    }
}