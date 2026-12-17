package com.michaelflisar.toolbox.app.features.update

import android.app.Activity
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import com.michaelflisar.lumberjack.core.L
import com.michaelflisar.toolbox.ToolboxLogging
import com.michaelflisar.toolbox.app.AppSetup
import com.michaelflisar.toolbox.debug
import com.michaelflisar.toolbox.error
import java.util.WeakHashMap

internal object AndroidInAppUpdate {

    private val initializedActivities = WeakHashMap<ComponentActivity, Unit>()

    fun initialize(activity: ComponentActivity, behavior: InAppUpdate) {
        if (behavior == InAppUpdate.Disabled) return
        if (initializedActivities.put(activity, Unit) != null) return

        val setup = AppSetup.get()
        setup.inAppUpdateInProgress.value = true
        L.debug(ToolboxLogging.Tag.AppUpdate) {
            "Initializing in-app update: behavior=$behavior, appVersionCode=${setup.appData.versionCode}"
        }

        val updateType = when (behavior) {
            InAppUpdate.Disabled -> return
            InAppUpdate.Dialog -> AppUpdateType.FLEXIBLE
            InAppUpdate.Force -> AppUpdateType.IMMEDIATE
        }
        val manager = AppUpdateManagerFactory.create(activity)
        var updateDownloaded = false
        var completingUpdate = false
        fun completeDownloadedUpdateIfResumed(resumed: Boolean = false) {
            if (!updateDownloaded || completingUpdate) return
            val isResumed = resumed ||
                activity.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
            if (!isResumed) return

            completingUpdate = true
            L.debug(ToolboxLogging.Tag.AppUpdate) {
                "Completing downloaded flexible update while activity is resumed"
            }
            manager.completeUpdate().addOnFailureListener { error ->
                completingUpdate = false
                setup.inAppUpdateInProgress.value = false
                L.error(ToolboxLogging.Tag.AppUpdate, t = error) {
                    "Failed to complete the downloaded in-app update"
                }
            }.addOnSuccessListener {
                L.debug(ToolboxLogging.Tag.AppUpdate) {
                    "Downloaded flexible update completed"
                }
            }
        }

        lateinit var launcher: ActivityResultLauncher<IntentSenderRequest>
        launcher = activity.registerForActivityResult(
            ActivityResultContracts.StartIntentSenderForResult()
        ) { result ->
            L.debug(ToolboxLogging.Tag.AppUpdate) {
                "In-app update activity result: resultCode=${result.resultCode}"
            }
            if (result.resultCode != Activity.RESULT_OK) {
                if (behavior == InAppUpdate.Force) {
                    L.error(ToolboxLogging.Tag.AppUpdate) {
                        "Required in-app update flow ended with result ${result.resultCode}; retrying"
                    }
                    checkForUpdate(
                        manager = manager,
                        launcher = launcher,
                        behavior = behavior,
                        updateType = updateType,
                        onNoUpdate = { setup.inAppUpdateInProgress.value = false },
                        onUpdateDownloaded = {
                            updateDownloaded = true
                            completeDownloadedUpdateIfResumed()
                        },
                    )
                } else {
                    L.debug(ToolboxLogging.Tag.AppUpdate) {
                        "Optional in-app update flow ended with result ${result.resultCode}"
                    }
                    setup.inAppUpdateInProgress.value = false
                }
            }
        }

        val installStateListener = if (behavior == InAppUpdate.Dialog) {
            InstallStateUpdatedListener { state ->
                L.debug(ToolboxLogging.Tag.AppUpdate) {
                    "In-app update install status changed: ${state.installStatus()}"
                }
                when (state.installStatus()) {
                    InstallStatus.DOWNLOADED -> {
                        updateDownloaded = true
                        completeDownloadedUpdateIfResumed()
                    }

                    InstallStatus.CANCELED,
                    InstallStatus.FAILED -> {
                        setup.inAppUpdateInProgress.value = false
                    }
                }
            }.also(manager::registerListener)
        } else {
            null
        }

        activity.lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onResume(owner: LifecycleOwner) {
                completeDownloadedUpdateIfResumed(resumed = true)
            }

            override fun onDestroy(owner: LifecycleOwner) {
                installStateListener?.let(manager::unregisterListener)
                activity.lifecycle.removeObserver(this)
            }
        })

        checkForUpdate(
            manager = manager,
            launcher = launcher,
            behavior = behavior,
            updateType = updateType,
            onNoUpdate = { setup.inAppUpdateInProgress.value = false },
            onUpdateDownloaded = {
                updateDownloaded = true
                completeDownloadedUpdateIfResumed()
            },
        )
    }

    private fun checkForUpdate(
        manager: AppUpdateManager,
        launcher: ActivityResultLauncher<IntentSenderRequest>,
        behavior: InAppUpdate,
        updateType: Int,
        onNoUpdate: () -> Unit,
        onUpdateDownloaded: () -> Unit,
    ) {
        manager.appUpdateInfo
            .addOnSuccessListener { info ->
                L.debug(ToolboxLogging.Tag.AppUpdate) {
                    "Play update status: availability=${info.updateAvailability()}, " +
                        "installStatus=${info.installStatus()}, " +
                        "updateTypeAllowed=${info.isUpdateTypeAllowed(updateType)}"
                }
                if (behavior == InAppUpdate.Dialog) {
                    when (info.installStatus()) {
                        InstallStatus.DOWNLOADED -> {
                            onUpdateDownloaded()
                            return@addOnSuccessListener
                        }

                        InstallStatus.PENDING,
                        InstallStatus.DOWNLOADING,
                        InstallStatus.INSTALLING -> return@addOnSuccessListener
                    }
                }

                val availability = info.updateAvailability()
                val isNewUpdateAvailable = availability == UpdateAvailability.UPDATE_AVAILABLE
                val isRequiredUpdateInProgress =
                    behavior == InAppUpdate.Force &&
                        availability == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS

                if (!isNewUpdateAvailable && !isRequiredUpdateInProgress) {
                    onNoUpdate()
                    return@addOnSuccessListener
                }
                if (isNewUpdateAvailable && !info.isUpdateTypeAllowed(updateType)) {
                    val message = "In-app update type $updateType is not allowed for this update"
                    if (behavior == InAppUpdate.Force) {
                        L.error(ToolboxLogging.Tag.AppUpdate) { message }
                    } else {
                        L.debug(ToolboxLogging.Tag.AppUpdate) { message }
                    }
                    onNoUpdate()
                    return@addOnSuccessListener
                }

                val flowStarted = manager.startUpdateFlowForResult(
                    info,
                    launcher,
                    AppUpdateOptions.newBuilder(updateType).build(),
                )
                if (!flowStarted) {
                    L.error(ToolboxLogging.Tag.AppUpdate) {
                        "Google Play did not start the in-app update flow"
                    }
                    onNoUpdate()
                }
            }
            .addOnFailureListener { error ->
                onNoUpdate()
                L.error(ToolboxLogging.Tag.AppUpdate, t = error) {
                    "Failed to check for in-app updates"
                }
            }
    }
}
