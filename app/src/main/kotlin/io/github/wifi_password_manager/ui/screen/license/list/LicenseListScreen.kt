package io.github.wifi_password_manager.ui.screen.license.list

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import com.mikepenz.aboutlibraries.ui.compose.android.produceLibraries
import io.github.wifi_password_manager.R

@Composable
fun LicenseListScreen() {
    val libs by produceLibraries(R.raw.aboutlibraries)
    LicenseListView(libraries = libs?.libraries)
}
