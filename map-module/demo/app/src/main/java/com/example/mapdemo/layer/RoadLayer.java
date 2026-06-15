package com.example.mapdemo.layer;

import com.amap.api.maps.AMap;
import com.amap.api.maps.model.Polyline;
import com.amap.api.maps.model.PolylineOptions;
import com.example.mapdemo.base.MapOverlayLayer;
import com.example.mapdemo.base.OverlayData;
import com.example.mapdemo.model.RoadSegment;

import java.util.List;

public class RoadLayer extends MapOverlayLayer {

    public RoadLayer(AMap aMap) {
        super(aMap);
    }

    @Override
    public void loadData(byte[] protoData) {
        removeAll();
        List<RoadSegment> roads = parseRoadProto(protoData);

        for (RoadSegment road : roads) {
            Polyline polyline = aMap.addPolyline(new PolylineOptions()
                    .addAll(road.getPoints())
                    .color(0xFFFF8800)
                    .width(road.getWidth() > 0 ? road.getWidth() : 8f));
            overlays.add(polyline);
            bindClick(polyline, new OverlayData(road.getId(), "road", road));
        }

        initialized = true;
    }

    private List<RoadSegment> parseRoadProto(byte[] protoData) {
        // TODO: protobuf parse
        return java.util.Collections.emptyList();
    }
}
