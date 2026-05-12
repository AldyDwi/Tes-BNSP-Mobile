package ardiansyah.dwinur.aldy.todolist

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import ardiansyah.dwinur.aldy.todolist.databinding.ActivityPengaturanBinding

class PengaturanActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPengaturanBinding
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityPengaturanBinding.inflate(layoutInflater)
        setContentView(binding.root)

        dbHelper = DatabaseHelper(this)

        val activeUsername = intent.getStringExtra("USERNAME") ?: "user"

        binding.btnSimpanPassword.setOnClickListener {
            val passLama = binding.etPasswordLama.text.toString().trim()
            val passBaru = binding.etPasswordBaru.text.toString().trim()

            if (passLama.isEmpty() || passBaru.isEmpty()) {
                Toast.makeText(this, "Isi password lama dan baru!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val isOldPassCorrect = dbHelper.checkUser(activeUsername, passLama)

            if (isOldPassCorrect) {
                val success = dbHelper.updatePassword(activeUsername, passBaru)
                if (success) {
                    Toast.makeText(this, "Password berhasil diubah!", Toast.LENGTH_SHORT).show()
                    finish()
                } else {
                    Toast.makeText(this, "Terjadi kesalahan. Gagal mengubah password.", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(this, "Password saat ini salah!", Toast.LENGTH_SHORT).show()
            }
        }
    }
}