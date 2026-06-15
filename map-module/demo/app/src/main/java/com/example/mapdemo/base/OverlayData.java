package com.example.mapdemo.base;

public class OverlayData {
    public final String id;
    public final String type;
    public final Object rawData;

    public OverlayData(String id, String type, Object rawData) {
        this.id = id;
        this.type = type;
        this.rawData = rawData;
    }
}
