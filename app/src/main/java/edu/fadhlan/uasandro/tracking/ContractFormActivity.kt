package edu.fadhlan.uasandro.tracking

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.snackbar.Snackbar
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import edu.fadhlan.uasandro.R
import edu.fadhlan.uasandro.databinding.ActivityContractFormBinding
import edu.fadhlan.uasandro.users.ApplicantsActivity
import java.util.Calendar

class ContractFormActivity : AppCompatActivity() {
    private lateinit var binding: ActivityContractFormBinding
    private val viewModel: ContractFormViewModel by viewModels { ContractFormViewModel.factory(applicationContext) }

    private val pickApplicantLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { res ->
        if (res.resultCode == RESULT_OK) {
            val nik = res.data?.getStringExtra("selected_nik").orEmpty()
            if (nik.isNotBlank()) binding.inputNik.editText?.setText(nik)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityContractFormBinding.inflate(layoutInflater)
        setContentView(binding.root)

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
        // Ensure first inputs are not too close to status bar on devices with tall cutouts
        binding.root.setPadding(
            binding.root.paddingLeft,
            binding.root.paddingTop + 8,
            binding.root.paddingRight,
            binding.root.paddingBottom
        )

        binding.btnPickApplicant.setOnClickListener {
            pickApplicantLauncher.launch(Intent(this, ApplicantsActivity::class.java))
        }

        val cal = Calendar.getInstance()
        binding.inputStartDate.editText?.setOnClickListener {
            val c = cal.clone() as Calendar
            DatePickerDialog(this, { _, y, m, d ->
                binding.inputStartDate.editText?.setText(String.format("%02d/%02d/%04d", d, m + 1, y))
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }
        binding.inputEndDate.editText?.setOnClickListener {
            val c = cal.clone() as Calendar
            DatePickerDialog(this, { _, y, m, d ->
                binding.inputEndDate.editText?.setText(String.format("%02d/%02d/%04d", d, m + 1, y))
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }

        binding.btnVerifyNim.setOnClickListener {
            val nim = binding.inputNim.editText?.text?.toString().orEmpty()
            viewModel.verifyNim(nim)
        }

        binding.btnSave.setOnClickListener {
            if (!validate()) return@setOnClickListener
            viewModel.saveContract(
                nik = binding.inputNik.editText?.text?.toString().orEmpty(),
                institution = binding.inputInstitution.editText?.text?.toString().orEmpty(),
                startDateText = binding.inputStartDate.editText?.text?.toString().orEmpty(),
                endDateText = binding.inputEndDate.editText?.text?.toString().orEmpty()
            )
        }

        viewModel.snackbarMessage.observe(this) { msg ->
            if (!msg.isNullOrBlank()) Snackbar.make(binding.root, msg, Snackbar.LENGTH_LONG).show()
        }
    }

    private fun validate(): Boolean {
        var ok = true
        val nik = binding.inputNik.editText?.text?.toString().orEmpty()
        val institution = binding.inputInstitution.editText?.text?.toString().orEmpty()
        val start = binding.inputStartDate.editText?.text?.toString().orEmpty()
        val end = binding.inputEndDate.editText?.text?.toString().orEmpty()

        binding.inputNik.error = if (nik.length != 16) "NIK harus 16 digit" else null
        binding.inputInstitution.error = if (institution.isBlank()) "Instansi wajib" else null
        binding.inputStartDate.error = if (start.isBlank()) "Tanggal mulai wajib" else null
        binding.inputEndDate.error = if (end.isBlank()) "Tanggal akhir wajib" else null

        ok = ok && binding.inputNik.error == null
        ok = ok && binding.inputInstitution.error == null
        ok = ok && binding.inputStartDate.error == null
        ok = ok && binding.inputEndDate.error == null
        return ok
    }
}


