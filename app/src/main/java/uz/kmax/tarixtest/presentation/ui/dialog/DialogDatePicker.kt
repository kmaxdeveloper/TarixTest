package uz.kmax.tarixtest.presentation.ui.dialog

import android.icu.text.SimpleDateFormat
import androidx.fragment.app.FragmentActivity
import com.google.android.material.datepicker.MaterialDatePicker
import uz.kmax.tarixtest.R
import java.util.Calendar

class DialogDatePicker {

    private var dataPickerDateClickListener: ((month: String, day: String) -> Unit)? = null
    
    fun setOnDataPickerDateClickListener(f: (month: String, day: String) -> Unit) {
        dataPickerDateClickListener = f
    }

    fun show(fragment : FragmentActivity) {
        val dataPicker = MaterialDatePicker.Builder.datePicker()
            .setTitleText("Sanani tanlang")
            .setTheme(R.style.CustomMaterialDatePicker)
            .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
            .build()

        dataPicker.addOnPositiveButtonClickListener { selection ->
            val calendar = Calendar.getInstance()
            calendar.timeInMillis = selection
            
            val sdfMonth = SimpleDateFormat("MM")
            val sdfDay = SimpleDateFormat("dd")
            
            val month = sdfMonth.format(calendar.time)
            val day = sdfDay.format(calendar.time)
            
            dataPickerDateClickListener?.invoke(month, day)
        }

        dataPicker.show(fragment.supportFragmentManager, dataPicker.tag)
    }
}
