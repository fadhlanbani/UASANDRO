package edu.fadhlan.uasandro.tracking

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.RecyclerView
import edu.fadhlan.uasandro.databinding.ActivityTrackingBinding
import edu.fadhlan.uasandro.R
import com.google.android.material.appbar.MaterialToolbar
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.snackbar.Snackbar

class TrackingActivity : AppCompatActivity() {
    private lateinit var binding: ActivityTrackingBinding
    private val viewModel: TrackingViewModel by viewModels {
        TrackingViewModel.factory(applicationContext)
    }
    private lateinit var adapter: TrackingAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityTrackingBinding.inflate(layoutInflater)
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
        // Extra padding at top of content container to ensure touch target is below status bar area
        binding.recyclerView.setPadding(
            binding.recyclerView.paddingLeft,
            binding.recyclerView.paddingTop + 8,
            binding.recyclerView.paddingRight,
            binding.recyclerView.paddingBottom
        )

        adapter = TrackingAdapter()
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter

        // Swipe: LEFT = tandai selesai, RIGHT = hapus
        val swipe = object : ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val item = adapter.currentList.getOrNull(viewHolder.bindingAdapterPosition) ?: return
                if (direction == ItemTouchHelper.RIGHT) {
                    viewModel.deleteContract(item)
                    Snackbar.make(binding.root, "Kontrak dihapus", Snackbar.LENGTH_SHORT).show()
                } else {
                    viewModel.completeContract(item)
                    Snackbar.make(binding.root, "Ditandai selesai", Snackbar.LENGTH_SHORT).show()
                }
            }
        }
        ItemTouchHelper(swipe).attachToRecyclerView(binding.recyclerView)

        viewModel.contracts.observe(this) { items ->
            adapter.submitList(items)
            binding.emptyView.visibility = if (items.isNullOrEmpty()) android.view.View.VISIBLE else android.view.View.GONE
        }

        binding.btnAddContract.setOnClickListener {
            startActivity(android.content.Intent(this, ContractFormActivity::class.java))
        }

        binding.btnOpenApplicants.setOnClickListener {
            startActivity(android.content.Intent(this, edu.fadhlan.uasandro.users.ApplicantsActivity::class.java))
        }
    }
}


