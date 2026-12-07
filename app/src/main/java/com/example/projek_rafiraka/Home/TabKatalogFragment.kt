package com.example.projek_rafiraka

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.projek_rafiraka.databinding.FragmentTabKatalogBinding

class TabKatalogFragment : Fragment() {

    private var _binding: FragmentTabKatalogBinding? = null
    private val binding get() = _binding!!

    // 50 Data Obat & Produk Kesehatan
    private val daftarObat = listOf(
        ObatModel("Paracetamol 500mg", "Rp 12.000", "https://picsum.photos/seed/paracetamol/400/300"),
        ObatModel("Amoxicillin 500mg", "Rp 25.000", "https://picsum.photos/seed/amoxicillin/400/300"),
        ObatModel("Vitamin C 1000mg", "Rp 45.000", "https://picsum.photos/seed/vitaminc/400/300"),
        ObatModel("Multivitamin Daily", "Rp 85.000", "https://picsum.photos/seed/multivit/400/300"),
        ObatModel("Obat Batuk Sirup", "Rp 32.000", "https://picsum.photos/seed/cough/400/300"),
        ObatModel("Salep Anti Bakteri", "Rp 18.000", "https://picsum.photos/seed/ointment/400/300"),
        ObatModel("Antasida Maag", "Rp 15.000", "https://picsum.photos/seed/antacid/400/300"),
        ObatModel("Minyak Kayu Putih", "Rp 28.000", "https://picsum.photos/seed/cajuput/400/300"),
        ObatModel("Plaster Luka (Box)", "Rp 20.000", "https://picsum.photos/seed/plaster/400/300"),
        ObatModel("Thermometer Digital", "Rp 65.000", "https://picsum.photos/seed/thermo/400/300"),
        ObatModel("Ibuprofen 400mg", "Rp 18.500", "https://picsum.photos/seed/ibuprofen/400/300"),
        ObatModel("CTM Anti Alergi", "Rp 8.000", "https://picsum.photos/seed/ctm/400/300"),
        ObatModel("Vitamin D3 1000 IU", "Rp 95.000", "https://picsum.photos/seed/vitamind/400/300"),
        ObatModel("Minyak Angin Aromatherapy", "Rp 16.000", "https://picsum.photos/seed/minyakangin/400/300"),
        ObatModel("Obat Tetes Mata", "Rp 22.000", "https://picsum.photos/seed/eyedrops/400/300"),
        ObatModel("Obat Tetes Telinga", "Rp 27.000", "https://picsum.photos/seed/eardrops/400/300"),
        ObatModel("Kain Kasa Steril", "Rp 14.000", "https://picsum.photos/seed/gauze/400/300"),
        ObatModel("Alkohol 70% 100ml", "Rp 12.500", "https://picsum.photos/seed/alcohol/400/300"),
        ObatModel("Rivanol Pembersih Luka", "Rp 10.000", "https://picsum.photos/seed/rivanol/400/300"),
        ObatModel("Masker Medis 3-Ply (Box)", "Rp 35.000", "https://picsum.photos/seed/masker/400/300"),
        ObatModel("Hand Sanitizer 250ml", "Rp 24.000", "https://picsum.photos/seed/sanitizer/400/300"),
        ObatModel("Vitamin E 400 IU", "Rp 110.000", "https://picsum.photos/seed/vitamine/400/300"),
        ObatModel("Zinc Supplement 50mg", "Rp 55.000", "https://picsum.photos/seed/zinc/400/300"),
        ObatModel("Obat Sariawan Tetes", "Rp 19.000", "https://picsum.photos/seed/sariawan/400/300"),
        ObatModel("Balsem Otot & Sendi", "Rp 21.000", "https://picsum.photos/seed/balm/400/300"),
        ObatModel("Korset Pinggang Kesehatan", "Rp 135.000", "https://picsum.photos/seed/corset/400/300"),
        ObatModel("Tensimeter Digital Arm", "Rp 320.000", "https://picsum.photos/seed/tensi/400/300"),
        ObatModel("Cek Gula Darah Strip", "Rp 95.000", "https://picsum.photos/seed/stripgula/400/300"),
        ObatModel("Omeprazole 20mg", "Rp 30.000", "https://picsum.photos/seed/omeprazole/400/300"),
        ObatModel("Loperamide Anti Diare", "Rp 11.000", "https://picsum.photos/seed/diare/400/300"),
        ObatModel("ORALIT Pengganti Cairan", "Rp 9.000", "https://picsum.photos/seed/oralit/400/300"),
        ObatModel("Suplemen Kalsium Plus", "Rp 78.000", "https://picsum.photos/seed/calcium/400/300"),
        ObatModel("Minyak Ikan Omega 3", "Rp 145.000", "https://picsum.photos/seed/fishoil/400/300"),
        ObatModel("Obat Tetes Hidung", "Rp 42.000", "https://picsum.photos/seed/nasal/400/300"),
        ObatModel("Pembalut Luka Hydrocolloid", "Rp 48.000", "https://picsum.photos/seed/hydrocolloid/400/300"),
        ObatModel("Betadine Antiseptik 60ml", "Rp 26.000", "https://picsum.photos/seed/betadine/400/300"),
        ObatModel("Sabun Antiseptik Medis", "Rp 17.500", "https://picsum.photos/seed/medsoap/400/300"),
        ObatModel("Vitamin B Complex", "Rp 38.000", "https://picsum.photos/seed/vitb/400/300"),
        ObatModel("Asam Mafenamat 500mg", "Rp 16.000", "https://picsum.photos/seed/meferam/400/300"),
        ObatModel("Cetirizine 10mg", "Rp 14.000", "https://picsum.photos/seed/cetirizine/400/300"),
        ObatModel("Salep Hydrocortisone", "Rp 23.000", "https://picsum.photos/seed/hydro/400/300"),
        ObatModel("Obat Kumur Antiseptik", "Rp 31.000", "https://picsum.photos/seed/mouthwash/400/300"),
        ObatModel("Pulse Oximeter Fingertip", "Rp 115.000", "https://picsum.photos/seed/oximeter/400/300"),
        ObatModel("Kompres Demam Gel (Pack)", "Rp 22.000", "https://picsum.photos/seed/feverpack/400/300"),
        ObatModel("Sarung Tangan Latex (Box)", "Rp 65.000", "https://picsum.photos/seed/gloves/400/300"),
        ObatModel("Suplemen Pelancar ASI", "Rp 88.000", "https://picsum.photos/seed/asibooster/400/300"),
        ObatModel("Susu Nutrisi Lansia", "Rp 165.000", "https://picsum.photos/seed/susu/400/300"),
        ObatModel("Minyak Telon Plus 150ml", "Rp 36.000", "https://picsum.photos/seed/telon/400/300"),
        ObatModel("Bedak Salicyl Gatal", "Rp 13.000", "https://picsum.photos/seed/salicyl/400/300"),
        ObatModel("Korset Leher / Neck Collar", "Rp 85.000", "https://picsum.photos/seed/neckcollar/400/300")
    )

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTabKatalogBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val gridLayoutManager = GridLayoutManager(requireContext(), 2)

        val adapterObat = KatalogObatAdapter(daftarObat) { selectedItem ->
            Toast.makeText(
                requireContext(),
                "Anda memilih obat: ${selectedItem.name}",
                Toast.LENGTH_SHORT
            ).show()
        }

        binding.rvKatalogObat.apply {
            layoutManager = gridLayoutManager
            adapter = adapterObat

            // LOGCAT REAL-TIME LISTENER saat di-scroll
            addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    super.onScrolled(recyclerView, dx, dy)

                    val firstVisible = gridLayoutManager.findFirstVisibleItemPosition()
                    val lastVisible = gridLayoutManager.findLastVisibleItemPosition()

                    if (firstVisible != RecyclerView.NO_POSITION && lastVisible != RecyclerView.NO_POSITION) {
                        Log.d("RECYCLER_LOG", "--- Item Terlihat Saat Ini (Posisi $firstVisible s/d $lastVisible) ---")
                        for (i in firstVisible..lastVisible) {
                            if (i in daftarObat.indices) {
                                Log.d("RECYCLER_LOG", "Posisi [$i]: ${daftarObat[i].name}")
                            }
                        }
                    }
                }
            })
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}