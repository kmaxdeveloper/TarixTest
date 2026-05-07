package uz.kmax.tarixtest.presentation.ui.fragment.main.content

import android.icu.text.SimpleDateFormat
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import dagger.hilt.android.AndroidEntryPoint
import uz.kmax.base.fragment.BaseFragmentWC
import uz.kmax.tarixtest.R
import uz.kmax.tarixtest.data.adapter.DayHistoryAdapter
import uz.kmax.tarixtest.data.tools.firebase.FirebaseManager
import uz.kmax.tarixtest.data.tools.tools.SharedPref
import uz.kmax.tarixtest.domain.models.main.DayHistoryData
import uz.kmax.tarixtest.databinding.FragmentDayHistoryBinding
import uz.kmax.tarixtest.presentation.ui.dialog.DialogDatePicker
import uz.kmax.tarixtest.presentation.ui.fragment.main.MenuFragment
import java.util.Date
import javax.inject.Inject

@AndroidEntryPoint
class DayHistoryFragment : BaseFragmentWC<FragmentDayHistoryBinding>(FragmentDayHistoryBinding::inflate){
    private var dialog = DialogDatePicker()
    private var adapter = DayHistoryAdapter()
    private var month: String = ""
    private var day: String = ""
    private var language = "uz"
    private lateinit var firebaseManager: FirebaseManager

    @Inject
    lateinit var sharedPref: SharedPref

    override fun onViewCreated() {
        firebaseManager = FirebaseManager()
        
        // Hozirgi sanani olish
        val sdfMonth = SimpleDateFormat("MM")
        val sdfDay = SimpleDateFormat("dd")
        month = sdfMonth.format(Date())
        day = sdfDay.format(Date())
        
        language = sharedPref.getLanguage().toString()

        // StatusBar rangini sozlash
        val window = requireActivity().window
        // statusBarColor handled by MainActivity

        updateDateDisplay()

        binding.recyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerView.adapter = adapter
        
        getData()

        binding.back.setOnClickListener {
            startMainFragment(MenuFragment())
        }

        dialog.setOnDataPickerDateClickListener { monthM, dayM ->
            month = monthM
            day = dayM
            updateDateDisplay()
            getData()
        }

        binding.setDateBtn.setOnClickListener {
            dialog.show(requireActivity())
        }
    }

    private fun updateDateDisplay() {
        val monthName = when(month) {
            "01" -> "Yanvar"
            "02" -> "Fevral"
            "03" -> "Mart"
            "04" -> "Aprel"
            "05" -> "May"
            "06" -> "Iyun"
            "07" -> "Iyul"
            "08" -> "Avgust"
            "09" -> "Sentyabr"
            "10" -> "Oktyabr"
            "11" -> "Noyabr"
            "12" -> "Dekabr"
            else -> month
        }
        binding.dateDisplay.text = "Sana: $day-$monthName"
    }

    private fun getData(){
        firebaseManager.observeList("Content/$language/KunTarixi/$month/$day/kunTarixi", DayHistoryData::class.java){
            if (it != null) {
                adapter.setItems(it)
            } else {
                adapter.setItems(ArrayList())
            }
        }
    }
}
