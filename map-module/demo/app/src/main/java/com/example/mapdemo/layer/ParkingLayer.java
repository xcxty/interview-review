package com.example.mapdemo.layer;

import com.amap.api.maps.AMap;
import com.amap.api.maps.model.Polygon;
import com.amap.api.maps.model.PolygonOptions;
import com.example.mapdemo.base.MapOverlayLayer;
import com.example.mapdemo.base.OverlayData;
import com.example.mapdemo.model.ParkingSlot;

import java.util.List;

public class ParkingLayer extends MapOverlayLayer {

    private static final int FILL_COLOR_NORMAL = 0x8044AAFF;
    private static final int STROKE_COLOR_NORMAL = 0xFF2288FF;
    private static final int FILL_COLOR_SIMPLIFIED = 0x00000000;

    private boolean simplified = false;

    public ParkingLayer(AMap aMap) {
        super(aMap);
    }

    @Override
    public void loadData(byte[] protoData) {
        removeAll();
        List<ParkingSlot> slots = parseParkingProto(protoData);

        for (ParkingSlot slot : slots) {
            Polygon polygon = aMap.addPolygon(new PolygonOptions()
                    .addAll(slot.getCorners())
                    .fillColor(simplified ? FILL_COLOR_SIMPLIFIED : FILL_COLOR_NORMAL)
                    .strokeColor(STROKE_COLOR_NORMAL)
                    .strokeWidth(simplified ? 2f : 4f));
            overlays.add(polygon);
            bindClick(polygon, new OverlayData(slot.getId(), "parking", slot));
        }

        initialized = true;
    }

    public void setSimplified(boolean simplified) {
        if (this.simplified == simplified) return;
        this.simplified = simplified;
        for (Object o : overlays) {
            if (o instanceof Polygon) {
                ((Polygon) o).setFillColor(simplified ? FILL_COLOR_SIMPLIFIED : FILL_COLOR_NORMAL);
                ((Polygon) o).setStrokeWidth(simplified ? 2f : 4f);
            }
        }
    }

    private List<ParkingSlot> parseParkingProto(byte[] protoData) {
        // TODO: protobuf parse, return List<ParkingSlot>
        return java.util.Collections.emptyList();
    }
}
