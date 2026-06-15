package com.example.mapdemo.repository;

import com.example.mapdemo.model.ElevatorPoint;
import com.example.mapdemo.model.ParkingSlot;

import java.util.HashMap;
import java.util.Map;

public class ElementDataRepository {

    private static ElementDataRepository instance;

    private Map<String, ParkingSlot> parkingDetailCache = new HashMap<>();
    private Map<String, ElevatorPoint> elevatorCache = new HashMap<>();

    private ElementDataRepository() {}

    public static ElementDataRepository getInstance() {
        if (instance == null) {
            instance = new ElementDataRepository();
        }
        return instance;
    }

    public void cacheParkingDetail(ParkingSlot slot) {
        parkingDetailCache.put(slot.getId(), slot);
    }

    public ParkingSlot getParkingDetail(String id) {
        return parkingDetailCache.get(id);
    }

    public void cacheElevatorPoint(ElevatorPoint point) {
        elevatorCache.put(point.getId(), point);
    }

    public ElevatorPoint getElevatorPoint(String id) {
        return elevatorCache.get(id);
    }

    public void clearAll() {
        parkingDetailCache.clear();
        elevatorCache.clear();
    }
}
