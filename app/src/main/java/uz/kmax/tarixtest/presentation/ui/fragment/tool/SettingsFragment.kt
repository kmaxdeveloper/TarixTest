package uz.kmax.tarixtest.presentation.ui.fragment.tool

import android.content.Intent
import android.view.View
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.activityViewModels
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import uz.kmax.base.fragment.BaseFragmentWC
import uz.kmax.tarixtest.MainActivity
import uz.kmax.tarixtest.R
import uz.kmax.tarixtest.data.tools.tools.SharedPref
import uz.kmax.tarixtest.databinding.FragmentSettingsBinding
import uz.kmax.tarixtest.presentation.viewModel.SettingsViewModel
import javax.inject.Inject

@AndroidEntryPoint
class SettingsFragment : BaseFragmentWC<FragmentSettingsBinding>(FragmentSettingsBinding::inflate) {

    @Inject
    lateinit var sharedPref: SharedPref
    private val snowControlViewModel: SettingsViewModel by activityViewModels()

    override fun onViewCreated() {
        sharedPref = SharedPref(requireContext())
        
        setupLanguageUI()
        setupThemeAndSnowUI()
        setTestType()
        setupListeners()
    }

    private fun setupLanguageUI() {
        val language : String = sharedPref.getLanguage().toString()
        when(language){
            "uz" ->{
                binding.langUzSelected.visibility = View.VISIBLE
            }
            "en"->{
                binding.langEnSelected.visibility = View.VISIBLE
            }
        }
    }

    private fun setupThemeAndSnowUI() {
        binding.snowAnimationAble.isChecked = sharedPref.getAnimationStatus()

        val isSystemTheme = sharedPref.getNightMode() == AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        binding.systemThemeSwitch.isChecked = isSystemTheme
        binding.nightModeSwitch.alpha = if (isSystemTheme) 0.5f else 1.0f

        val currentNightMode = resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK
        binding.nightModeSwitch.isChecked = currentNightMode == android.content.res.Configuration.UI_MODE_NIGHT_YES
    }

    private fun setupListeners() {
        binding.snowAnimationAble.setOnCheckedChangeListener { _, isChecked ->
            binding.snowAnimationAble.isChecked = isChecked
            sharedPref.setSnowAnimationStatus(isChecked)
            snowControlViewModel.isSnowing.value = isChecked
        }

        binding.systemThemeSwitch.setOnCheckedChangeListener { _, isChecked ->
            binding.nightModeSwitch.alpha = if (isChecked) 0.5f else 1.0f
            val mode = if (isChecked) {
                AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            } else {
                if (binding.nightModeSwitch.isChecked) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
            }
            sharedPref.setNightMode(mode)
            AppCompatDelegate.setDefaultNightMode(mode)
        }

        binding.nightModeSwitch.setOnTouchListener { view, event ->
            if (binding.systemThemeSwitch.isChecked) {
                if (event.action == android.view.MotionEvent.ACTION_UP) {
                    showCustomSnackBar(binding.root, "Avval Tizim mavzusini o'chiring!")
                }
                true // Consume touch, prevent toggle
            } else {
                false // Allow normal toggle
            }
        }

        binding.nightModeSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (!binding.systemThemeSwitch.isChecked) {
                val mode = if (isChecked) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
                sharedPref.setNightMode(mode)
                AppCompatDelegate.setDefaultNightMode(mode)
            }
        }

        binding.infinityHeartBtn.setOnClickListener {
            sharedPref.setTestType(1)
            setTestType()
            showCustomSnackBar(binding.root, "Test rejimi muvaffaqiyatli o'zgartirildi!")
        }

        binding.costHeartBtn.setOnClickListener {
            sharedPref.setTestType(3)
            setTestType()
            showCustomSnackBar(binding.root, "Test rejimi muvaffaqiyatli o'zgartirildi!")
        }

        binding.langUz.setOnClickListener {
            sharedPref.setLanguage(getString(R.string.lang_uz),requireContext())
            binding.langEnSelected.visibility = View.GONE
            binding.langUzSelected.visibility = View.VISIBLE
            val intent = Intent(requireContext(), MainActivity::class.java)
            startActivity(intent)
        }

        binding.langEng.setOnClickListener {
            sharedPref.setLanguage(getString(R.string.lang_en),requireContext())
            binding.langUzSelected.visibility = View.GONE
            binding.langEnSelected.visibility = View.VISIBLE
            val intent = Intent(requireContext(), MainActivity::class.java)
            startActivity(intent)
        }
    }

    private fun showCustomSnackBar(view: View, message: String){
        Snackbar.make(view, message, Snackbar.LENGTH_SHORT)
            .setBackgroundTint(android.graphics.Color.parseColor("#323232")) // Dark Gray background
            .setTextColor(android.graphics.Color.WHITE) // White text
            .show()
    }

    private fun setTestType(){
        val testType : Int = sharedPref.getTestType()
        when(testType){
            1->{
                binding.testTypeThreeHeart.visibility = View.GONE
                binding.testTypeInfinityHeart.visibility = View.VISIBLE
            }
            3->{
                binding.testTypeThreeHeart.visibility = View.VISIBLE
                binding.testTypeInfinityHeart.visibility = View.GONE
            }
        }
    }
}