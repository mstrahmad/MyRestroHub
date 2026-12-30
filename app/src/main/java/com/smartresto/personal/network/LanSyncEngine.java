package com.smartresto.personal.network;

import android.content.Context;
import android.util.Log;

import com.smartresto.personal.OrderRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class LanSyncEngine implements LanDeviceManager.OnGatewayDiscoveredListener {

    private static final String TAG = "LanSyncEngine";
    private static LanSyncEngine instance;

    private final ConcurrentLinkedQueue<LanOrderPacket> syncQueue = new ConcurrentLinkedQueue<>();
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private boolean isConnectedToLan = false;

    private LanSyncEngine() {}

    public static synchronized LanSyncEngine getInstance() {
        if (instance == null) {
            instance = new LanSyncEngine();
        }
        return instance;
    }

    public void initialize(Context context) {
        LanDeviceManager.getInstance().registerListener(this);
        LanDeviceManager.getInstance().startDiscovery(context);
    }

    @Override
    public void onGatewayFound(String ipAddress, int port) {
        Log.i(TAG, "Connected to Local Restaurant LAN Gateway at " + ipAddress + ":" + port);
        isConnectedToLan = true;
        flushSyncQueue();
    }

    @Override
    public void onGatewayLost() {
        Log.w(TAG, "Disconnected from Local Restaurant LAN Gateway. Switched to offline queue mode.");
        isConnectedToLan = false;
    }

    public void broadcastKotCreated(Context context, OrderRepository.PosOrder order) {
        if (order == null) return;
        LanOrderPacket packet = new LanOrderPacket(
                "resto_default",
                "device_pos1",
                "KOT_CREATED",
                order.orderId,
                order.kotNo,
                order.tableKey,
                order.orderType,
                order.status,
                order.totalAmount,
                ""
        );
        enqueuePacket(packet);
    }

    public void broadcastKdsStatusChange(Context context, String orderId, String newStatus) {
        LanOrderPacket packet = new LanOrderPacket(
                "resto_default",
                "device_kds1",
                "KDS_STATUS_CHANGED",
                orderId,
                "",
                "",
                "",
                newStatus,
                0.0,
                ""
        );
        enqueuePacket(packet);
    }

    private void enqueuePacket(LanOrderPacket packet) {
        syncQueue.add(packet);
        if (isConnectedToLan) {
            flushSyncQueue();
        }
    }

    private void flushSyncQueue() {
        executor.execute(() -> {
            while (!syncQueue.isEmpty()) {
                LanOrderPacket packet = syncQueue.poll();
                if (packet != null) {
                    try {
                        Log.i(TAG, "Simulated LAN WebSocket broadcast for packet: " + packet.packetId + " (" + packet.eventType + " -> " + packet.status + ")");
                        Thread.sleep(100);
                    } catch (Exception e) {
                        Log.e(TAG, "Error broadcasting LAN packet", e);
                    }
                }
            }
        });
    }

    public boolean isConnectedToLan() {
        return isConnectedToLan;
    }

    public int getPendingQueueSize() {
        return syncQueue.size();
    }
}