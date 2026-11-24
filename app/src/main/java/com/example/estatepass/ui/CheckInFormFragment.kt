package com.example.estatepass.ui

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.estatepass.R
import com.example.estatepass.databinding.FragmentCheckInFormBinding
import com.example.estatepass.viewmodel.VisitorViewModel

class CheckInFormFragment : Fragment() {

    private lateinit var binding: FragmentCheckInFormBinding
    private val viewModel: VisitorViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        binding = FragmentCheckInFormBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnSaveVisitor.setOnClickListener {
            // Lecture 1: when expression to map selected RadioButton
            val visitorType = when (binding.rgVisitorType.checkedRadioButtonId) {
                R.id.rbDelivery -> "Delivery"
                R.id.rbTaxi -> "Taxi"
                else -> "Guest"
            }

            viewModel.checkInVisitor(
                nameInput = binding.etVisitorName.text.toString(),
                plateInput = binding.etIdOrPlate.text.toString(),
                houseInput = binding.etHouseNumber.text.toString(),
                typeInput = visitorType
            )
        }

        viewModel.statusMessage.observe(viewLifecycleOwner) { message ->
            Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
            if (message.startsWith("Checked in")) {
                findNavController().navigateUp()
            }
        }
    }
}