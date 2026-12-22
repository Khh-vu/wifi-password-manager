package io.github.wifi_password_manager.ui.screen.setting.components

import android.Manifest
import android.os.Build
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.tooling.preview.PreviewWrapper
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import io.github.wifi_password_manager.R
import io.github.wifi_password_manager.domain.model.PrivilegedMode
import io.github.wifi_password_manager.ui.shared.SwitchListItem
import io.github.wifi_password_manager.ui.theme.ThemeWrapper
import io.github.wifi_password_manager.utils.openAppDetailsSettings
import io.github.wifi_password_manager.utils.permissionGranted
import io.github.wifi_password_manager.utils.toast
import kotlin.random.Random

@Composable
fun BackgroundLastConnectedItem(
    modifier: Modifier = Modifier,
    mode: PrivilegedMode,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val context = LocalContext.current
    val activity = LocalActivity.current

    var backgroundGranted by rememberSaveable {
        mutableStateOf(context.permissionGranted(Manifest.permission.ACCESS_BACKGROUND_LOCATION))
    }

    val needsPermission = !mode.hasPrivilegedAccess && !backgroundGranted

    fun onDenied(permission: String) {
        if (activity?.shouldShowRequestPermissionRationale(permission) == false) {
            context.openAppDetailsSettings()
        }
    }

    val backgroundLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            backgroundGranted = granted
            onCheckedChange(granted)
            if (!granted) {
                onDenied(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
            }
        }

    val foregroundLauncher =
        rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                backgroundLauncher.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
            } else {
                onCheckedChange(false)
                onDenied(Manifest.permission.ACCESS_FINE_LOCATION)
            }
        }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        val granted = context.permissionGranted(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
        if (checked && !mode.hasPrivilegedAccess && backgroundGranted && !granted) {
            context.toast(R.string.background_last_connected_disabled)
            onCheckedChange(false)
        }
        backgroundGranted = granted
    }

    SwitchListItem(
        modifier = modifier,
        checked = checked,
        onCheckedChange = {
            when {
                !needsPermission || !it -> onCheckedChange(it)

                context.permissionGranted(Manifest.permission.ACCESS_FINE_LOCATION) ->
                    backgroundLauncher.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)

                else -> foregroundLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
            }
        },
        supportingContent =
            if (needsPermission) {
                {
                    Text(
                        text =
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                                stringResource(
                                    R.string.background_location_choose_option,
                                    context.packageManager.backgroundPermissionOptionLabel,
                                )
                            } else {
                                stringResource(R.string.background_location_permission_required)
                            },
                        color = if (checked) MaterialTheme.colorScheme.error else Color.Unspecified,
                    )
                }
            } else {
                null
            },
    ) {
        Text(text = stringResource(R.string.background_last_connected_title))
    }
}

@PreviewLightDark
@Composable
@PreviewWrapper(ThemeWrapper::class)
private fun BackgroundLastConnectedItemPreview() {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        PrivilegedMode.entries.forEach {
            BackgroundLastConnectedItem(
                mode = it,
                checked = Random.nextBoolean(),
                onCheckedChange = {},
            )
        }
    }
}
