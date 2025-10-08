package com.buddingintents.promptgen.fragments

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.buddingintents.promptgen.adapters.HistoryAdapter
import com.buddingintents.promptgen.databinding.FragmentHistoryBinding
import com.buddingintents.promptgen.repository.HistoryRepository
import kotlinx.coroutines.launch

class HistoryFragment : Fragment() {

    private var _binding: FragmentHistoryBinding? = null
    private val binding get() = _binding!!

    private lateinit var historyAdapter: HistoryAdapter
    private lateinit var historyRepository: HistoryRepository

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        setupClickListeners()
        loadHistory()
    }

    private fun setupRecyclerView() {
        historyRepository = HistoryRepository(requireContext())

        historyAdapter = HistoryAdapter(
            onCopyClick = { record ->
                // Copy functionality will be handled in adapter
            },
            onDeleteClick = { record ->
                lifecycleScope.launch {
                    historyRepository.deleteRecord(record)
                    loadHistory() // Refresh the list
                }
            }
        )

        binding.recyclerView.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = historyAdapter
        }
    }

    private fun setupClickListeners() {
        binding.btnClearAll.setOnClickListener {
            lifecycleScope.launch {
                historyRepository.clearAll()
                loadHistory()
            }
        }
    }

    private fun loadHistory() {
        lifecycleScope.launch {
            val records = historyRepository.getAllRecords()
            historyAdapter.updateRecords(records)

            if (records.isEmpty()) {
                binding.tvEmptyState.visibility = View.VISIBLE
                binding.recyclerView.visibility = View.GONE
                binding.btnClearAll.visibility = View.GONE
            } else {
                binding.tvEmptyState.visibility = View.GONE
                binding.recyclerView.visibility = View.VISIBLE
                binding.btnClearAll.visibility = View.VISIBLE
            }
        }
    }

    override fun onResume() {
        super.onResume()
        loadHistory()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
