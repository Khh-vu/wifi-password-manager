package io.github.wifi_password_manager.ui.screen.license.detail

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import com.mikepenz.aboutlibraries.ui.compose.android.produceLibraries
import io.github.wifi_password_manager.R
import io.github.wifi_password_manager.navigation.LocalNavBackStack
import io.github.wifi_password_manager.navigation.Route

@Composable
fun LicenseDetailScreen(uniqueId: String) {
    val navBackStack = LocalNavBackStack.current
    val libs by produceLibraries(R.raw.aboutlibraries)
    val library = libs?.libraries?.find { it.uniqueId == uniqueId }

    LaunchedEffect(libs, library) {
        if (libs != null && library == null) {
            navBackStack.remove(Route.LicenseDetailScreen(uniqueId))
        }
    }

    LicenseDetailView(library = library)
}
