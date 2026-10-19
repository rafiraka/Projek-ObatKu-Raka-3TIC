package com.example.projek_rafiraka.Message

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.projek_rafiraka.databinding.FragmentMessageBinding

class MessageFragment : Fragment() {

    private var _binding: FragmentMessageBinding? = null
    private val binding get() = _binding!!

    // Deklarasi variabel messageList yang memuat data obat
    private val messageList = listOf(
        MessageModel(
            "Aspirin 100mg",
            "8:00 AM - After breakfast • 1 Tablet",
            "https://avatar.iran.liara.run/public/1"
        ),
        MessageModel(
            "Vitamin D",
            "12:00 PM - With lunch • 1 Tablet",
            "https://avatar.iran.liara.run/public/2"
        ),
        MessageModel(
            "Blood Pressure Med",
            "8:00 PM - Before dinner • 1 Tablet",
            "https://avatar.iran.liara.run/public/3"
        ),
        MessageModel(
            "Amoxicillin 500mg",
            "10:00 PM - After meal • 1 Capsule",
            "https://avatar.iran.liara.run/public/4"
        ),
        MessageModel(
            "Paracetamol 500mg",
            "2:00 PM - When needed • 1 Tablet",
            "https://avatar.iran.liara.run/public/5"
        )
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMessageBinding.inflate(
            inflater,
            container,
            false
        )
        return binding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        // Mengatur Toolbar
        (requireActivity() as AppCompatActivity)
            .setSupportActionBar(binding.toolbar)

        (requireActivity() as AppCompatActivity)
            .supportActionBar?.title = "Pesan & Notifikasi"

        // Pasang adapter ke ListView
        val adapter = MessageAdapter(requireContext(), messageList)
        binding.listMessageItems.adapter = adapter
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}