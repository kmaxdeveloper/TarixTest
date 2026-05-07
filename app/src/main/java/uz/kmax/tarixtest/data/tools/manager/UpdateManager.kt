package uz.kmax.tarixtest.data.tools.manager

import android.content.Context
import android.util.Log
import androidx.activity.result.ActivityResultCaller
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.FragmentActivity
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.UpdateAvailability
import com.google.android.play.core.ktx.isImmediateUpdateAllowed

/**
 * Pro-level UpdateManager for Google Play In-App Updates
 */
class UpdateManager(private val context: Context) {
    private val TAG = "UpdateManager"
    private val appUpdateManager: AppUpdateManager = AppUpdateManagerFactory.create(context)
    private lateinit var activityResultLauncher: ActivityResultLauncher<IntentSenderRequest>
    
    private var onNoUpdateAvailable: (() -> Unit)? = null
    private var onUpdateFailed: ((Exception) -> Unit)? = null

    /**
     * Callbacks for state management
     */
    fun setOnNoUpdateAvailableListener(listener: () -> Unit) { onNoUpdateAvailable = listener }
    fun setOnUpdateFailedListener(listener: (Exception) -> Unit) { onUpdateFailed = listener }

    /**
     * Must be called in onCreate or onAttach of Activity/Fragment
     */
    fun registerLauncher(caller: androidx.activity.result.ActivityResultCaller) {
        activityResultLauncher = caller.registerForActivityResult(
            ActivityResultContracts.StartIntentSenderForResult()
        ) { result ->
            if (result.resultCode != FragmentActivity.RESULT_OK) {
                Log.e(TAG, "Update flow failed or was cancelled by user. Result code: ${result.resultCode}")
                // If immediate update is cancelled, we might want to close the app or fallback
                onNoUpdateAvailable?.invoke() 
            } else {
                Log.d(TAG, "Update flow completed successfully.")
            }
        }
    }

    /**
     * Starts the update check
     */
    fun checkUpdate(updateType: Int = AppUpdateType.IMMEDIATE) {
        val appUpdateInfoTask = appUpdateManager.appUpdateInfo

        appUpdateInfoTask.addOnSuccessListener { appUpdateInfo ->
            if (appUpdateInfo.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE &&
                appUpdateInfo.isUpdateTypeAllowed(updateType)
            ) {
                Log.d(TAG, "Update available! Starting flow...")
                startUpdateFlow(appUpdateInfo, updateType)
            } else {
                Log.d(TAG, "No update available on Google Play.")
                onNoUpdateAvailable?.invoke()
            }
        }.addOnFailureListener { e ->
            Log.e(TAG, "Failed to check Google Play updates: ${e.message}")
            onUpdateFailed?.invoke(e)
            onNoUpdateAvailable?.invoke() // Fallback to next system
        }
    }

    /**
     * Resumes the update if it's already in progress
     */
    fun resumeUpdate() {
        appUpdateManager.appUpdateInfo.addOnSuccessListener { appUpdateInfo ->
            if (appUpdateInfo.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS) {
                startUpdateFlow(appUpdateInfo, AppUpdateType.IMMEDIATE)
            }
        }
    }

    private fun startUpdateFlow(appUpdateInfo: AppUpdateInfo, updateType: Int) {
        try {
            appUpdateManager.startUpdateFlowForResult(
                appUpdateInfo,
                activityResultLauncher,
                AppUpdateOptions.newBuilder(updateType).build()
            )
        } catch (e: Exception) {
            Log.e(TAG, "Error starting update flow: ${e.message}")
            onUpdateFailed?.invoke(e)
            onNoUpdateAvailable?.invoke()
        }
    }
}
