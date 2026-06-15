package com.example.mapdemo.model;

import com.amap.api.maps.model.LatLng;

public class ElevatorPoint {
    private String id;
    private LatLng position;
    private String floor;
    private boolean isAccessible;

    public ElevatorPoint(String id, LatLng position) {
        this.id = id;
        this.position = position;
    }

    public String getId() { return id; }
    public LatLng getPosition() { return position; }
    public String getFloor() { return floor; }
    public void setFloor(String floor) { this.floor = floor; }
    public boolean isAccessible() { return isAccessible; }
    public void setAccessible(boolean accessible) { isAccessible = accessible; }
}
