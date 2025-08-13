package edu.fadhlan.uasandro.registration

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.viewModels
import com.google.android.material.snackbar.Snackbar
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import edu.fadhlan.uasandro.R
import edu.fadhlan.uasandro.databinding.ActivityRegistrationBinding
import com.google.android.material.appbar.MaterialToolbar

class RegistrationActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegistrationBinding
    private val viewModel: RegistrationViewModel by viewModels {
        RegistrationViewModel.factory(applicationContext)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityRegistrationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Toolbar back
        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        toolbar?.setNavigationIcon(R.drawable.ic_arrow_back)
        toolbar?.setNavigationOnClickListener { finish() }
        toolbar?.let { tb ->
            ViewCompat.setOnApplyWindowInsetsListener(tb) { v, insets ->
                val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
                v.setPadding(v.paddingLeft, systemBars.top, v.paddingRight, v.paddingBottom)
                insets
            }
        }
        // Extra bottom padding to avoid accidental status bar overlap on some devices
        binding.root.setPadding(binding.root.paddingLeft, binding.root.paddingTop, binding.root.paddingRight, 12)

        fun validate(): Boolean {
            var ok = true
            val nama = binding.inputNama.editText?.text?.toString().orEmpty()
            val nik = binding.inputNik.editText?.text?.toString().orEmpty()
            val nim = binding.inputNim.editText?.text?.toString().orEmpty()
            val ipkText = binding.inputIpk.editText?.text?.toString().orEmpty()
            val ipkVal = ipkText.toDoubleOrNull()

            binding.inputNama.error = if (nama.isBlank()) "Nama wajib diisi" else null
            binding.inputNik.error = if (nik.length != 16) "NIK harus 16 digit" else null
            binding.inputNim.error = if (nim.isBlank()) "NIM wajib diisi" else null
            binding.inputIpk.error = if (ipkVal == null || ipkVal < 0.0 || ipkVal > 4.0) "IPK 0.00 - 4.00" else null

            ok = ok && binding.inputNama.error == null
            ok = ok && binding.inputNik.error == null
            ok = ok && binding.inputNim.error == null
            ok = ok && binding.inputIpk.error == null
            return ok
        }

        binding.btnSubmit.setOnClickListener {
            if (!validate()) return@setOnClickListener
            val nama = binding.inputNama.editText?.text?.toString().orEmpty()
            val nik = binding.inputNik.editText?.text?.toString().orEmpty()
            val nim = binding.inputNim.editText?.text?.toString().orEmpty()
            val ipk = binding.inputIpk.editText?.text?.toString()?.toDoubleOrNull() ?: 0.0
            viewModel.submitRegistration(nama, nik, nim, ipk)
        }

        viewModel.snackbarMessage.observe(this) { msg ->
            if (!msg.isNullOrBlank()) {
                Snackbar.make(binding.root, msg, Snackbar.LENGTH_LONG).show()
            }
        }

        viewModel.loading.observe(this) { isLoading ->
            binding.progress.visibility = if (isLoading) android.view.View.VISIBLE else android.view.View.GONE
            binding.btnSubmit.isEnabled = !isLoading
        }
    }
}


