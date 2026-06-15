package com.example.mapdemo.model;

import com.amap.api.maps.model.LatLng;

import java.util.List;

public class FavoriteSpot {
    private String id;
    private List<LatLng> corners;
    private LatLng center;
    private long favoritedTime;

    public FavoriteSpot(String id, List<LatLng> corners) {
        this.id = id;
        this.corners = corners;
        this.center = calculateCenter(corners);
    }

    public String getId() { return id; }
    public List<LatLng> getCorners() { return corners; }
    public LatLng getCenter() { return center; }
    public long getFavoritedTime() { return favoritedTime; }
    public void setFavoritedTime(long time) { this.favoritedTime = time; }

    private static LatLng calculateCenter(List<LatLng> corners) {
        double lat = 0, lng = 0;
        for (LatLng c : corners) {
            lat += c.latitude;
            lng += c.longitude;
        }
        int n = corners.size();
        return new LatLng(lat / n, lng / n);
    }
}
