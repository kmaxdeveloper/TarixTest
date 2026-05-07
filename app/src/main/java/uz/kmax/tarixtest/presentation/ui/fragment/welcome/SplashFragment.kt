package uz.kmax.tarixtest.presentation.ui.fragment.welcome

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.CountDownTimer
import android.util.Log
import android.widget.Toast
import androidx.fragment.app.FragmentActivity
import dagger.hilt.android.AndroidEntryPoint
import uz.kmax.base.fragment.BaseFragmentWC
import uz.kmax.tarixtest.data.tools.firebase.FirebaseManager
import uz.kmax.tarixtest.data.tools.manager.ConnectionManager
import uz.kmax.tarixtest.data.tools.manager.NetworkMonitor
import uz.kmax.tarixtest.data.tools.tools.SharedPref
import uz.kmax.tarixtest.data.tools.tools.getAppVersion
import uz.kmax.tarixtest.domain.models.tool.CheckUpdateData
import uz.kmax.tarixtest.databinding.FragmentSplashBinding
import uz.kmax.tarixtest.presentation.ui.dialog.DialogConnection
import uz.kmax.tarixtest.presentation.ui.dialog.DialogUpdate
import uz.kmax.tarixtest.presentation.ui.fragment.main.MenuFragment
import uz.kmax.tarixtest.data.tools.manager.UpdateManager
import javax.inject.Inject

@AndroidEntryPoint
class SplashFragment : BaseFragmentWC<FragmentSplashBinding>(FragmentSplashBinding::inflate) {
    private var connectionDialog = DialogConnection()
    private lateinit var shared: SharedPref
    private var updateDialog = DialogUpdate()
    private lateinit var networkMonitor: NetworkMonitor
    private lateinit var firebaseManager: FirebaseManager
    private lateinit var updateManager: UpdateManager
    private var updateInfo: Boolean = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // 1. Initialize Pro UpdateManager
        updateManager = UpdateManager(requireContext())
        updateManager.registerLauncher(this)
        
        // When Google Play has NO update, move to Firebase check
        updateManager.setOnNoUpdateAvailableListener {
            Log.d("SplashFragment", "Google Play: No update. Switching to Firebase...")
            checkFirebaseUpdate()
        }
        
        // When Google Play check fails, also move to Firebase check
        updateManager.setOnUpdateFailedListener { e ->
            Log.e("SplashFragment", "Google Play Check Failed: ${e.message}. Switching to Firebase...")
            checkFirebaseUpdate()
        }
    }

    override fun onViewCreated() {
        firebaseManager = FirebaseManager()
        shared = SharedPref(requireContext())

        updateDialog.setOnUpdateNowListener {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                data = Uri.parse("https://play.google.com/store/apps/details?id=uz.kmax.tarixtest")
                setPackage("com.android.vending")
            }
            startActivity(intent)
            activity?.finish()
        }

        updateDialog.setOnExitListener { activity?.finish() }
        
        startProgress()
    }

    private fun startProgress() {
        if (ConnectionManager().check(requireContext())) {
            // STEP 1: Check Google Play first
            updateManager.checkUpdate()
        } else {
            showNoConnectionDialog()
        }
    }

    /**
     * STEP 2: Custom Firebase Update Check (Fallback)
     */
    private fun checkFirebaseUpdate() {
        firebaseManager.observeList("Update/AppUpdate", CheckUpdateData::class.java) { list ->
            if (!list.isNullOrEmpty()) {
                val currentAppVersion: Long = getAppVersion(requireContext())?.versionNumber ?: 0
                var foundUpdate = false
                
                for (update in list) {
                    if (currentAppVersion < update.versionCode) {
                        if (update.updateLevel >= 4) {
                            foundUpdate = true
                            updateInfo = false
                            updateDialog.show(requireContext())
                            break
                        } else {
                            shared.setUpdateStatus(true)
                        }
                    }
                }
                
                if (!foundUpdate && updateInfo) {
                    startApp()
                }
            } else {
                startApp()
            }
        }
    }

    private fun showNoConnectionDialog() {
        Toast.makeText(requireContext(), "No connection !", Toast.LENGTH_SHORT).show()
        connectionDialog.show(requireContext())
        connectionDialog.setOnCloseListener { activity?.finish() }
        connectionDialog.setOnTryAgainListener {
            if (ConnectionManager().check(requireContext())) {
                startProgress()
            } else {
                connectionDialog.show(requireContext())
            }
        }
    }

    override fun onResume() {
        super.onResume()
        updateManager.resumeUpdate()
    }

    override fun onDestroy() {
        super.onDestroy()
        // No explicit destroy needed for new UpdateManager, but good to have
    }

    private fun startApp() {
        object : CountDownTimer(2000, 100) {
            override fun onFinish() {
                if (ConnectionManager().check(requireContext())) {
                    startMainFragment(MenuFragment())
                } else {
                    showNoConnectionDialog()
                }
            }
            override fun onTick(p0: Long) {}
        }.start()
    }

    override fun onStart() {
        super.onStart()
        networkMonitor = NetworkMonitor(requireActivity().application)
        networkMonitor.observe(requireActivity()) { isConnected ->
            if (!isConnected) {
                showNoConnectionDialog()
            }
        }
    }
}
