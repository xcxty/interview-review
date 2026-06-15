package com.example.mapdemo.manager;

import com.amap.api.maps.AMap;
import com.amap.api.maps.model.CameraPosition;
import com.example.mapdemo.layer.ParkingLayer;

public class LODCameraListener implements AMap.OnCameraChangeListener {

    private ParkingLayer parkingLayer;
    private Object elevatorLayer;
    private Object roadLayer;
    private Object favoriteLayer;

    @Override
    public void onCameraChangeFinish(CameraPosition pos) {
        float zoom = pos.zoom;

        if (parkingLayer != null) {
            parkingLayer.setVisible(zoom >= 16f);
            parkingLayer.setSimplified(zoom < 18f);
        }

        if (elevatorLayer != null) {
            ((com.example.mapdemo.base.MapOverlayLayer) elevatorLayer)
                    .setVisible(zoom >= 15f);
        }

        if (roadLayer != null) {
            ((com.example.mapdemo.base.MapOverlayLayer) roadLayer)
                    .setVisible(zoom >= 14f);
        }
    }

    @Override
    public void onCameraChange(CameraPosition pos) {
        // 不处理
    }

    public void setParkingLayer(ParkingLayer layer) { this.parkingLayer = layer; }
    public void setElevatorLayer(Object layer) { this.elevatorLayer = layer; }
    public void setRoadLayer(Object layer) { this.roadLayer = layer; }
    public void setFavoriteLayer(Object layer) { this.favoriteLayer = layer; }
}
