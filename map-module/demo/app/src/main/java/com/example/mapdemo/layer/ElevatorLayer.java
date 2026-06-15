package com.example.mapdemo.layer;

import android.content.Context;

import com.amap.api.maps.AMap;
import com.amap.api.maps.model.BitmapDescriptorFactory;
import com.amap.api.maps.model.Marker;
import com.amap.api.maps.model.MarkerOptions;
import com.example.mapdemo.base.MapOverlayLayer;
import com.example.mapdemo.base.OverlayData;
import com.example.mapdemo.model.ElevatorPoint;
import com.example.mapdemo.util.IconCache;

import java.util.List;

public class ElevatorLayer extends MapOverlayLayer {

    private Context context;

    public ElevatorLayer(AMap aMap, Context context) {
        super(aMap);
        this.context = context;
    }

    @Override
    public void loadData(byte[] protoData) {
        removeAll();
        List<ElevatorPoint> points = parseElevatorProto(protoData);

        for (ElevatorPoint point : points) {
            Marker marker = aMap.addMarker(new MarkerOptions()
                    .position(point.getPosition())
                    .icon(IconCache.get(context, R.drawable.ic_elevator))
                    .anchor(0.5f, 0.5f));
            overlays.add(marker);
            bindClick(marker, new OverlayData(point.getId(), "elevator", point));
        }

        initialized = true;
    }

    private List<ElevatorPoint> parseElevatorProto(byte[] protoData) {
        // TODO: protobuf parse
        return java.util.Collections.emptyList();
    }
}
