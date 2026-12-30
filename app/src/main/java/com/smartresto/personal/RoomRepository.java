package com.smartresto.personal;

import android.content.Context;
import android.util.Log;

import com.smartresto.personal.database.JsonToRoomMigrator;
import com.smartresto.personal.database.SmartRestoDatabase;
import com.smartresto.personal.database.entity.EventEntity;
import com.smartresto.personal.database.entity.RoomEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class RoomRepository {

    private static final String TAG = "RoomRepository";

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
        JsonToRoomMigrator.migrateIfNecessary(context);

        SmartRestoDatabase db = SmartRestoDatabase.getInstance(context);

        rooms.clear();
        List<RoomEntity> roomEntities = db.roomTableDao().getAllRooms();
        for (RoomEntity re : roomEntities) {
            RoomItem ri = new RoomItem(re.id, re.roomNumber, re.floor, re.roomType, re.pricePerNight);
            ri.gstPercentage = re.gstPercentage;
            ri.status = re.status;
            ri.guestName = re.guestName;
            ri.guestPhone = re.guestPhone;
            ri.checkInDateMs = re.checkInDateMs;
            ri.stayDays = re.stayDays;
            ri.advanceAmount = re.advanceAmount;
            rooms.add(ri);
        }

        events.clear();
        List<EventEntity> evEntities = db.roomTableDao().getAllEvents();
        for (EventEntity ee : evEntities) {
            events.add(new EventItem(ee.id, ee.eventName, ee.customerName, ee.customerPhone, ee.eventDate, ee.guestCount, ee.totalAmount, ee.advancePaid));
        }

        if (rooms.isEmpty()) {
            loadDefaults(context);
        }

        isLoaded = true;
    }

    private void loadDefaults(Context context) {
        SmartRestoDatabase db = SmartRestoDatabase.getInstance(context);
        rooms.clear();
        RoomItem r1 = new RoomItem("room_101", "Room 101", "Ground Floor", "Standard Deluxe", 1200.0);
        rooms.add(r1);
        saveRoomToDb(db, r1);

        RoomItem r2 = new RoomItem("room_102", "Room 102", "Ground Floor", "Super Deluxe AC", 1800.0);
        r2.status = "OCCUPIED";
        r2.guestName = "Raju Kumar";
        r2.guestPhone = "9876543210";
        r2.checkInDateMs = System.currentTimeMillis() - 86400000;
        r2.stayDays = 2;
        r2.advanceAmount = 1000.0;
        rooms.add(r2);
        saveRoomToDb(db, r2);

        events.clear();
        EventItem ev1 = new EventItem("ev_1", "Wedding Reception", "Rohan Sharma", "9876543210", "2026-10-15", 150, 45000.0, 10000.0);
        events.add(ev1);
        db.roomTableDao().insertEvent(new EventEntity(ev1.id, ev1.eventName, ev1.customerName, ev1.customerPhone, ev1.eventDate, ev1.guestCount, ev1.totalAmount, ev1.advancePaid));
    }

    private void saveRoomToDb(SmartRestoDatabase db, RoomItem room) {
        RoomEntity re = new RoomEntity(room.id, room.roomNumber, room.floor, room.roomType, room.pricePerNight);
        re.gstPercentage = room.gstPercentage;
        re.status = room.status;
        re.guestName = room.guestName;
        re.guestPhone = room.guestPhone;
        re.checkInDateMs = room.checkInDateMs;
        re.stayDays = room.stayDays;
        re.advanceAmount = room.advanceAmount;
        db.roomTableDao().insertRoom(re);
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
        saveRoomToDb(SmartRestoDatabase.getInstance(context), room);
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
        saveRoomToDb(SmartRestoDatabase.getInstance(context), updatedRoom);
        notifyListeners();
    }

    public synchronized boolean deleteRoom(Context context, String roomId) {
        ensureLoaded(context);
        boolean removed = rooms.removeIf(r -> r.id.equals(roomId));
        if (removed) {
            SmartRestoDatabase.getInstance(context).roomTableDao().deleteRoomById(roomId);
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

                saveRoomToDb(SmartRestoDatabase.getInstance(context), room);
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

                saveRoomToDb(SmartRestoDatabase.getInstance(context), room);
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
                saveRoomToDb(SmartRestoDatabase.getInstance(context), room);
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

        SmartRestoDatabase db = SmartRestoDatabase.getInstance(context);
        db.roomTableDao().insertEvent(new EventEntity(event.id, event.eventName, event.customerName, event.customerPhone, event.eventDate, event.guestCount, event.totalAmount, event.advancePaid));
        notifyListeners();
    }
}