package io.github.wifi_password_manager;

import android.net.wifi.IActionListener;
import io.github.wifi_password_manager.ipc.WifiConfigurationListParcel;
import io.github.wifi_password_manager.ipc.WifiConfigurationParcel;
import io.github.wifi_password_manager.ipc.WifiInfoParcel;

interface IWifiRootService {
    WifiConfigurationListParcel getPrivilegedConfiguredNetworks();

    int addOrUpdateNetwork(in WifiConfigurationParcel config);

    boolean removeNetwork(int netId);

    boolean enableNetwork(int netId, boolean disableOthers);

    boolean reconnect();

    void forget(int netId, in IActionListener listener);

    WifiInfoParcel getConnectionInfo();

    boolean disconnect();

    void connect(in WifiConfigurationParcel config, int netId, in IActionListener listener);

    void save(in WifiConfigurationParcel config, in IActionListener listener);

    void allowAutojoin(int netId, boolean choice);

    void refreshMacRandomization(int netId);
}

