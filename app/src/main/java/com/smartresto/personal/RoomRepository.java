package com.smartresto.personal;

import android.content.Context;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class RoomRepository {

    private static final String TAG = "RoomRepository";
    private static final String FILE_NAME = "room_store.json";

    public interface OnRoomChangeListener {
        void onRoomsChanged();
    }

    public static class RoomItem {
        public String id;
        public String roomNumber;
        public String floor;
        public String roomType;
        public double pricePerNight;
        public double gstPercentage;
        public String status; // AVAILABLE, RESERVED, OCCUPIED, CLEANING
        public String guestName;
        public String guestPhone;
        public long checkInDateMs;
        public int stayDays;
        public double advanceAmount;

        public RoomItem(String id, String roomNumber, String floor, String roomType, double pricePerNight) {
            this.id = id;
            this.roomNumber = roomNumber;
            this.floor = floor != null ? floor : "Ground Floor";
            this.roomType = roomType != null ? roomType : "Deluxe AC";
            this.pricePerNight = pricePerNight;
            this.gstPercentage = 5.0;
            this.status = "AVAILABLE";
            this.guestName = "";
            this.guestPhone = "";
            this.checkInDateMs = 0;
            this.stayDays = 1;
            this.advanceAmount = 0;
        }
    }

    public static class EventItem {
        public String id;
        public String eventName;
        public String customerName;
        public String customerPhone;
        public String eventDate;
        public int guestCount;
        public double totalAmount;
        public double advancePaid;

        public EventItem(String id, String eventName, String customerName, String customerPhone, String eventDate, int guestCount, double totalAmount, double advancePaid) {
            this.id = id != null ? id : UUID.randomUUID().toString();
            this.eventName = eventName;
            this.customerName = customerName;
            this.customerPhone = customerPhone;
            this.eventDate = eventDate;
            this.guestCount = guestCount;
            this.totalAmount = totalAmount;
            this.advancePaid = advancePaid;
        }
    }

    private static RoomRepository instance;
    private final List<OnRoomChangeListener> listeners = new ArrayList<>();
    private final List<RoomItem> rooms = new ArrayList<>();
    private final List<EventItem> events = new ArrayList<>();
    private boolean isLoaded = false;

    private RoomRepository() {}

    public static synchronized RoomRepository getInstance() {
        if (instance == null) {
            instance = new RoomRepository();
        }
        return instance;
    }

    public synchronized void registerListener(OnRoomChangeListener listener) {
        if (listener != null && !listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    public synchronized void unregisterListener(OnRoomChangeListener listener) {
        if (listener != null) {
            listeners.remove(listener);
        }
    }

    private void notifyListeners() {
        for (OnRoomChangeListener listener : new ArrayList<>(listeners)) {
            try {
                listener.onRoomsChanged();
            } catch (Exception e) {
                Log.e(TAG, "Listener notification failed", e);
            }
        }
    }

    private synchronized void ensureLoaded(Context context) {
        if (isLoaded) return;

        File file = new File(context.getFilesDir(), FILE_NAME);
        if (!file.exists()) {
            loadDefaults(context);
            saveToFile(context);
            isLoaded = true;
            return;
        }

        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] buffer = new byte[(int) file.length()];
            int read = fis.read(buffer);
            if (read > 0) {
                String jsonStr = new String(buffer, StandardCharsets.UTF_8);
                JSONObject root = new JSONObject(jsonStr);

                rooms.clear();
                JSONArray array = root.optJSONArray("rooms");
                if (array != null) {
                    for (int i = 0; i < array.length(); i++) {
                        JSONObject obj = array.getJSONObject(i);
                        RoomItem item = new RoomItem(
                                obj.optString("id", UUID.randomUUID().toString()),
                                obj.optString("roomNumber", "Room 101"),
                                obj.optString("floor", "Ground Floor"),
                                obj.optString("roomType", "Deluxe AC"),
                                obj.optDouble("pricePerNight", 1200.0)
                        );
                        item.gstPercentage = obj.optDouble("gstPercentage", 5.0);
                        item.status = obj.optString("status", "AVAILABLE");
                        item.guestName = obj.optString("guestName", "");
                        item.guestPhone = obj.optString("guestPhone", "");
                        item.checkInDateMs = obj.optLong("checkInDateMs", 0);
                        item.stayDays = obj.optInt("stayDays", 1);
                        item.advanceAmount = obj.optDouble("advanceAmount", 0.0);
                        rooms.add(item);
                    }
                }

                events.clear();
                JSONArray evArray = root.optJSONArray("events");
                if (evArray != null) {
                    for (int i = 0; i < evArray.length(); i++) {
                        JSONObject obj = evArray.getJSONObject(i);
                        events.add(new EventItem(
                                obj.optString("id", UUID.randomUUID().toString()),
                                obj.optString("eventName", "Wedding"),
                                obj.optString("customerName", "Guest"),
                                obj.optString("customerPhone", ""),
                                obj.optString("eventDate", "2026-10-15"),
                                obj.optInt("guestCount", 100),
                                obj.optDouble("totalAmount", 25000.0),
                                obj.optDouble("advancePaid", 5000.0)
                        ));
                    }
                }
            }
        } catch (Exception e) {
            Log.e(TAG, "Error loading room_store.json, resetting to defaults", e);
            loadDefaults(context);
            saveToFile(context);
        }

        if (rooms.isEmpty()) {
            loadDefaults(context);
            saveToFile(context);
        }

        isLoaded = true;
    }

    private void loadDefaults(Context context) {
        rooms.clear();
        RoomItem r1 = new RoomItem("room_101", "Room 101", "Ground Floor", "Standard Deluxe", 1200.0);
        rooms.add(r1);

        RoomItem r2 = new RoomItem("room_102", "Room 102", "Ground Floor", "Super Deluxe AC", 1800.0);
        r2.status = "OCCUPIED";
        r2.guestName = "Raju Kumar";
        r2.guestPhone = "9876543210";
        r2.checkInDateMs = System.currentTimeMillis() - 86400000;
        r2.stayDays = 2;
        r2.advanceAmount = 1000.0;
        rooms.add(r2);

        RoomItem r3 = new RoomItem("room_201", "Room 201", "1st Floor", "Executive Suite", 2500.0);
        r3.status = "RESERVED";
        r3.guestName = "Priya Sharma";
        rooms.add(r3);

        RoomItem r4 = new RoomItem("room_202", "Room 202", "1st Floor", "Deluxe AC", 1500.0);
        r4.status = "CLEANING";
        rooms.add(r4);

        events.clear();
        events.add(new EventItem("ev_1", "Wedding Reception", "Rohan Sharma", "9876543210", "2026-10-15", 150, 45000.0, 10000.0));
    }

    private synchronized void saveToFile(Context context) {
        try {
            JSONObject root = new JSONObject();
            JSONArray array = new JSONArray();

            for (RoomItem item : rooms) {
                JSONObject obj = new JSONObject();
                obj.put("id", item.id);
                obj.put("roomNumber", item.roomNumber);
                obj.put("floor", item.floor);
                obj.put("roomType", item.roomType);
                obj.put("pricePerNight", item.pricePerNight);
                obj.put("gstPercentage", item.gstPercentage);
                obj.put("status", item.status);
                obj.put("guestName", item.guestName);
                obj.put("guestPhone", item.guestPhone);
                obj.put("checkInDateMs", item.checkInDateMs);
                obj.put("stayDays", item.stayDays);
                obj.put("advanceAmount", item.advanceAmount);
                array.put(obj);
            }
            root.put("rooms", array);

            JSONArray evArray = new JSONArray();
            for (EventItem ev : events) {
                JSONObject obj = new JSONObject();
                obj.put("id", ev.id);
                obj.put("eventName", ev.eventName);
                obj.put("customerName", ev.customerName);
                obj.put("customerPhone", ev.customerPhone);
                obj.put("eventDate", ev.eventDate);
                obj.put("guestCount", ev.guestCount);
                obj.put("totalAmount", ev.totalAmount);
                obj.put("advancePaid", ev.advancePaid);
                evArray.put(obj);
            }
            root.put("events", evArray);

            File file = new File(context.getFilesDir(), FILE_NAME);
            try (FileOutputStream fos = new FileOutputStream(file)) {
                fos.write(root.toString().getBytes(StandardCharsets.UTF_8));
            }
        } catch (Exception e) {
            Log.e(TAG, "Error saving room_store.json", e);
        }
    }

    public synchronized List<RoomItem> getRooms(Context context) {
        ensureLoaded(context);
        return new ArrayList<>(rooms);
    }

    public synchronized List<String> getFloors(Context context) {
        ensureLoaded(context);
        List<String> floors = new ArrayList<>();
        floors.add("All");
        for (RoomItem room : rooms) {
            if (!floors.contains(room.floor)) {
                floors.add(room.floor);
            }
        }
        return floors;
    }

    public synchronized void addRoom(Context context, RoomItem room) {
        ensureLoaded(context);
        if (room.id == null || room.id.isEmpty()) {
            room.id = UUID.randomUUID().toString();
        }
        rooms.add(room);
        saveToFile(context);
        notifyListeners();
    }

    public synchronized void updateRoom(Context context, RoomItem updatedRoom) {
        ensureLoaded(context);
        for (int i = 0; i < rooms.size(); i++) {
            if (rooms.get(i).id.equals(updatedRoom.id)) {
                rooms.set(i, updatedRoom);
                break;
            }
        }
        saveToFile(context);
        notifyListeners();
    }

    public synchronized boolean deleteRoom(Context context, String roomId) {
        ensureLoaded(context);
        boolean removed = rooms.removeIf(r -> r.id.equals(roomId));
        if (removed) {
            saveToFile(context);
            notifyListeners();
        }
        return removed;
    }

    public synchronized void checkInGuest(Context context, String roomId, String guestName, String guestPhone, int stayDays, double advance) {
        ensureLoaded(context);
        for (RoomItem room : rooms) {
            if (room.id.equals(roomId)) {
                room.status = "OCCUPIED";
                room.guestName = guestName;
                room.guestPhone = guestPhone;
                room.stayDays = stayDays;
                room.advanceAmount = advance;
                room.checkInDateMs = System.currentTimeMillis();
                saveToFile(context);
                notifyListeners();
                break;
            }
        }
    }

    public synchronized void checkOutGuest(Context context, String roomId) {
        ensureLoaded(context);
        for (RoomItem room : rooms) {
            if (room.id.equals(roomId)) {
                room.status = "AVAILABLE";
                room.guestName = "";
                room.guestPhone = "";
                room.stayDays = 1;
                room.advanceAmount = 0.0;
                room.checkInDateMs = 0;
                saveToFile(context);
                notifyListeners();
                break;
            }
        }
    }

    public synchronized void updateRoomStatus(Context context, String roomId, String newStatus) {
        ensureLoaded(context);
        for (RoomItem room : rooms) {
            if (room.id.equals(roomId)) {
                room.status = newStatus;
                saveToFile(context);
                notifyListeners();
                break;
            }
        }
    }

    public synchronized List<EventItem> getEvents(Context context) {
        ensureLoaded(context);
        return new ArrayList<>(events);
    }

    public synchronized void addEvent(Context context, EventItem event) {
        ensureLoaded(context);
        if (event.id == null || event.id.isEmpty()) {
            event.id = UUID.randomUUID().toString();
        }
        events.add(0, event);
        saveToFile(context);
        notifyListeners();
    }
}