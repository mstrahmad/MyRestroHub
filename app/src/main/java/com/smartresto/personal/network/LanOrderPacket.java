package com.smartresto.personal.network;

import java.util.UUID;

public class LanOrderPacket {

    public String packetId;
    public String restaurantId;
    public String deviceId;
    public String eventType; // KOT_CREATED, KOT_UPDATED, KDS_STATUS_CHANGED, BILL_PAID, TABLE_STATUS_CHANGED
    public String orderId;
    public String kotNo;
    public String tableKey;
    public String orderType;
    public String status; // NEW, COOKING, READY, COMPLETED
    public double totalAmount;
    public long timestampMs;
    public String payloadJson;

    public LanOrderPacket(String restaurantId, String deviceId, String eventType, String orderId, String kotNo, String tableKey, String orderType, String status, double totalAmount, String payloadJson) {
        this.packetId = UUID.randomUUID().toString();
        this.restaurantId = restaurantId != null ? restaurantId : "resto_default";
        this.deviceId = deviceId != null ? deviceId : "device_pos1";
        this.eventType = eventType;
        this.orderId = orderId;
        this.kotNo = kotNo != null ? kotNo : "";
        this.tableKey = tableKey != null ? tableKey : "";
        this.orderType = orderType != null ? orderType : "DINE_IN";
        this.status = status != null ? status : "NEW";
        this.totalAmount = totalAmount;
        this.timestampMs = System.currentTimeMillis();
        this.payloadJson = payloadJson != null ? payloadJson : "";
    }
}