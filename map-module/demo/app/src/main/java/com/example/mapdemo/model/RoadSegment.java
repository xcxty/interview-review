package com.example.mapdemo.model;

import com.amap.api.maps.model.LatLng;

import java.util.List;

public class RoadSegment {
    private String id;
    private List<LatLng> points;
    private String roadName;
    private int width;

    public RoadSegment(String id, List<LatLng> points) {
        this.id = id;
        this.points = points;
    }

    public String getId() { return id; }
    public List<LatLng> getPoints() { return points; }
    public String getRoadName() { return roadName; }
    public void setRoadName(String roadName) { this.roadName = roadName; }
    public int getWidth() { return width; }
    public void setWidth(int width) { this.width = width; }
}
