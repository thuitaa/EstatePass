package com.example.estatepass.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.estatepass.databinding.FragmentLogDetailsBinding
import com.example.estatepass.viewmodel.VisitorViewModel

class LogDetailsFragment : Fragment() {

    private lateinit var binding: FragmentLogDetailsBinding
    private val viewModel: VisitorViewModel by activityViewModels()
    private var currentHostPhone: String = ""

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = FragmentLogDetailsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.selectedVisitor.observe(viewLifecycleOwner) { visitor ->
            if (visitor != null) {
                val outStatus = visitor.timeOut ?: "Active on Premises"
                binding.tvDetailSummary.text = """
                    Visitor: ${visitor.visitorName}
                    Type: ${visitor.visitorType}
                    ID / Plate: ${visitor.idOrPlate}
                    Visiting House: ${visitor.hostHouseNumber}
                    Time In: ${visitor.timeIn}
                    Time Out: $outStatus
                """.trimIndent()
            }
        }

        viewModel.hostPhone.observe(viewLifecycleOwner) { phone ->
            currentHostPhone = phone
        }

        binding.btnCallHost.setOnClickListener {
            if (currentHostPhone.isNotEmpty()) {
                val dialIntent = Intent(Intent.ACTION_DIAL)
                dialIntent.data = Uri.parse("tel:$currentHostPhone")
                startActivity(dialIntent)
            } else {
                Toast.makeText(requireContext(), "Host phone not available", Toast.LENGTH_SHORT).show()
            }
        }

        binding.btnCheckOut.setOnClickListener {
            viewModel.markVisitorCheckedOut()
        }

        binding.btnDeleteLog.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Delete log entry")
                .setMessage("This will permanently remove this visitor record. Continue?")
                .setPositiveButton("Delete") { _, _ ->
                    viewModel.deleteSelectedVisitor()
                    findNavController().popBackStack()
                }
                .setNegativeButton("Cancel", null)
                .show()
        }
    }
}