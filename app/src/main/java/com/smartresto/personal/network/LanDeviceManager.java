package com.smartresto.personal.network;

import android.content.Context;
import android.net.nsd.NsdManager;
import android.net.nsd.NsdServiceInfo;
import android.util.Log;

import java.net.InetAddress;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class LanDeviceManager {

    private static final String TAG = "LanDeviceManager";
    private static final String SERVICE_TYPE = "_smartresto-pos._tcp.";

    public interface OnGatewayDiscoveredListener {
        void onGatewayFound(String ipAddress, int port);
        void onGatewayLost();
    }

    public static class DeviceInfo {
        public String deviceId;
        public String deviceName;
        public String deviceType; // POS_TERMINAL, KDS_KITCHEN_SCREEN, WAITER_HANDHELD
        public String ipAddress;
        public boolean isPaired;

        public DeviceInfo(String deviceId, String deviceName, String deviceType, String ipAddress) {
            this.deviceId = deviceId != null ? deviceId : UUID.randomUUID().toString();
            this.deviceName = deviceName;
            this.deviceType = deviceType;
            this.ipAddress = ipAddress;
            this.isPaired = true;
        }
    }

    private static LanDeviceManager instance;
    private NsdManager nsdManager;
    private NsdManager.DiscoveryListener discoveryListener;
    private final List<OnGatewayDiscoveredListener> listeners = new ArrayList<>();

    private String activeGatewayIp = "192.168.1.100"; // Local LAN Gateway default IP
    private int activeGatewayPort = 8085;
    private boolean isConnectedToGateway = false;

    private LanDeviceManager() {}

    public static synchronized LanDeviceManager getInstance() {
        if (instance == null) {
            instance = new LanDeviceManager();
        }
        return instance;
    }

    public synchronized void registerListener(OnGatewayDiscoveredListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public synchronized void unregisterListener(OnGatewayDiscoveredListener listener) {
        if (listener != null) {
            listeners.remove(listener);
        }
    }

    public void startDiscovery(Context context) {
        if (nsdManager != null) return;

        nsdManager = (NsdManager) context.getSystemService(Context.NSD_SERVICE);
        if (nsdManager == null) return;

        discoveryListener = new NsdManager.DiscoveryListener() {
            @Override
            public void onStartDiscoveryFailed(String serviceType, int errorCode) {
                Log.e(TAG, "Discovery failed: Error code " + errorCode);
                stopDiscovery();
            }

            @Override
            public void onStopDiscoveryFailed(String serviceType, int errorCode) {
                Log.e(TAG, "Stop discovery failed: Error code " + errorCode);
            }

            @Override
            public void onDiscoveryStarted(String serviceType) {
                Log.i(TAG, "Local LAN service discovery started for " + serviceType);
            }

            @Override
            public void onDiscoveryStopped(String serviceType) {
                Log.i(TAG, "Local LAN service discovery stopped");
            }

            @Override
            public void onServiceFound(NsdServiceInfo serviceInfo) {
                Log.i(TAG, "LAN Gateway Service Found: " + serviceInfo.getServiceName());
                if (serviceInfo.getServiceType().contains("smartresto")) {
                    nsdManager.resolveService(serviceInfo, new NsdManager.ResolveListener() {
                        @Override
                        public void onResolveFailed(NsdServiceInfo serviceInfo, int errorCode) {
                            Log.e(TAG, "Resolve failed: " + errorCode);
                        }

                        @Override
                        public void onServiceResolved(NsdServiceInfo serviceInfo) {
                            InetAddress host = serviceInfo.getHost();
                            if (host != null) {
                                activeGatewayIp = host.getHostAddress();
                                activeGatewayPort = serviceInfo.getPort();
                                isConnectedToGateway = true;
                                notifyGatewayFound(activeGatewayIp, activeGatewayPort);
                            }
                        }
                    });
                }
            }

            @Override
            public void onServiceLost(NsdServiceInfo serviceInfo) {
                Log.w(TAG, "LAN Gateway Service Lost: " + serviceInfo.getServiceName());
                isConnectedToGateway = false;
                notifyGatewayLost();
            }
        };

        try {
            nsdManager.discoverServices(SERVICE_TYPE, NsdManager.PROTOCOL_DNS_SD, discoveryListener);
        } catch (Exception e) {
            Log.e(TAG, "Error starting NSD discovery", e);
        }
    }

    public void stopDiscovery() {
        if (nsdManager != null && discoveryListener != null) {
            try {
                nsdManager.stopServiceDiscovery(discoveryListener);
            } catch (Exception e) {
                Log.e(TAG, "Error stopping NSD discovery", e);
            }
            discoveryListener = null;
            nsdManager = null;
        }
    }

    private void notifyGatewayFound(String ip, int port) {
        for (OnGatewayDiscoveredListener listener : new ArrayList<>(listeners)) {
            try {
                listener.onGatewayFound(ip, port);
            } catch (Exception e) {
                Log.e(TAG, "Listener error", e);
            }
        }
    }

    private void notifyGatewayLost() {
        for (OnGatewayDiscoveredListener listener : new ArrayList<>(listeners)) {
            try {
                listener.onGatewayLost();
            } catch (Exception e) {
                Log.e(TAG, "Listener error", e);
            }
        }
    }

    public String getActiveGatewayIp() {
        return activeGatewayIp;
    }

    public int getActiveGatewayPort() {
        return activeGatewayPort;
    }

    public boolean isConnectedToGateway() {
        return isConnectedToGateway;
    }
}