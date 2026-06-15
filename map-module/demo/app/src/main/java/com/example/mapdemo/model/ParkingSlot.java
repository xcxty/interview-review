package com.example.mapdemo.model;

import com.amap.api.maps.model.LatLng;

import java.util.List;

public class ParkingSlot {
    private String id;
    private List<LatLng> corners;
    private boolean isFavorite;
    private boolean isChargingSpot;
    private boolean isOccupied;

    public ParkingSlot(String id, List<LatLng> corners) {
        this.id = id;
        this.corners = corners;
    }

    public String getId() { return id; }
    public List<LatLng> getCorners() { return corners; }
    public boolean isFavorite() { return isFavorite; }
    public void setFavorite(boolean favorite) { isFavorite = favorite; }
    public boolean isChargingSpot() { return isChargingSpot; }
    public void setChargingSpot(boolean chargingSpot) { isChargingSpot = chargingSpot; }
    public boolean isOccupied() { return isOccupied; }
    public void setOccupied(boolean occupied) { isOccupied = occupied; }
}
