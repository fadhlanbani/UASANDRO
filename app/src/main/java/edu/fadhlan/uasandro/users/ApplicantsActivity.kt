package edu.fadhlan.uasandro.users

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.appbar.MaterialToolbar
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import edu.fadhlan.uasandro.R
import edu.fadhlan.uasandro.databinding.ActivityApplicantsBinding

class ApplicantsActivity : AppCompatActivity() {
    private lateinit var binding: ActivityApplicantsBinding
    private val viewModel: ApplicantsViewModel by viewModels {
        ApplicantsViewModel.factory(applicationContext)
    }
    private lateinit var adapter: ApplicantsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityApplicantsBinding.inflate(layoutInflater)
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

        adapter = ApplicantsAdapter { selectedNik ->
            // Return NIK to caller if started for result
            setResult(RESULT_OK, android.content.Intent().putExtra("selected_nik", selectedNik))
            finish()
        }
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter

        viewModel.applicants.observe(this) { items ->
            adapter.submitList(items)
            binding.emptyView.visibility = if (items.isNullOrEmpty()) android.view.View.VISIBLE else android.view.View.GONE
        }
    }
}


