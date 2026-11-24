package com.example.estatepass.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.estatepass.R
import com.example.estatepass.databinding.FragmentEntryFeedBinding
import com.example.estatepass.viewmodel.VisitorViewModel

class EntryFeedFragment : Fragment() {

    private lateinit var binding: FragmentEntryFeedBinding
    private val viewModel: VisitorViewModel by activityViewModels()
    private lateinit var adapter: VisitorAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = FragmentEntryFeedBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = VisitorAdapter(emptyList()) { selectedVisitor ->
            viewModel.selectVisitor(selectedVisitor)
            findNavController().navigate(R.id.action_feed_to_details)
        }

        binding.rvVisitors.layoutManager = LinearLayoutManager(requireContext())
        binding.rvVisitors.adapter = adapter

        // Lecture 8: Observing LiveData from ViewModel
        viewModel.allVisitors.observe(viewLifecycleOwner) { visitors ->
            val query = binding.etSearchHouse.text.toString()
            adapter.updateData(viewModel.filterByHouse(visitors, query))
        }

        binding.etSearchHouse.addTextChangedListener { text ->
            val filtered = viewModel.filterByHouse(viewModel.allVisitors.value, text.toString())
            adapter.updateData(filtered)
        }

        binding.btnGoToCheckIn.setOnClickListener {
            findNavController().navigate(R.id.action_feed_to_checkIn)
        }
    }
}