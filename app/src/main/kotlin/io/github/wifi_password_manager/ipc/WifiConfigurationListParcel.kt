package io.github.wifi_password_manager.ipc

import android.content.pm.ParceledListSlice
import android.os.BadParcelableException
import android.os.Parcel
import android.os.Parcelable
import kotlinx.parcelize.Parceler
import kotlinx.parcelize.Parcelize

@Parcelize
data class WifiConfigurationListParcel(val networks: List<WifiConfigurationParcel>) : Parcelable {
    private companion object : Parceler<WifiConfigurationListParcel> {
        override fun WifiConfigurationListParcel.write(parcel: Parcel, flags: Int) {
            parcel.writeInt(networks.size)
            parcel.writeValue(ParceledListSlice(networks))
        }

        @Suppress("UNCHECKED_CAST")
        override fun create(parcel: Parcel): WifiConfigurationListParcel {
            val size = parcel.readInt()
            val slice =
                parcel.readValue(WifiConfigurationListParcel::class.java.classLoader)
                    as ParceledListSlice<WifiConfigurationParcel>
            if (slice.list.size != size) {
                throw BadParcelableException("Received ${slice.list.size} of $size networks")
            }
            return WifiConfigurationListParcel(slice.list)
        }
    }
}
