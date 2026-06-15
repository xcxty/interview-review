package com.example.mapdemo.layer;

import android.content.Context;

import com.amap.api.maps.AMap;
import com.amap.api.maps.model.BitmapDescriptorFactory;
import com.amap.api.maps.model.Marker;
import com.amap.api.maps.model.MarkerOptions;
import com.example.mapdemo.base.MapOverlayLayer;
import com.example.mapdemo.base.OverlayData;
import com.example.mapdemo.model.FavoriteSpot;
import com.example.mapdemo.util.IconCache;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class FavoriteLayer extends MapOverlayLayer {

    private Context context;

    private Map<String, Marker> markerCache = new HashMap<>();

    public FavoriteLayer(AMap aMap, Context context) {
        super(aMap);
        this.context = context;
    }

    @Override
    public void loadData(byte[] protoData) {
        // 如果是全量加载走此处
    }

    public void refresh(List<FavoriteSpot> newData) {
        Set<String> newIds = new HashSet<>();
        for (FavoriteSpot spot : newData) {
            newIds.add(spot.getId());
        }

        // 删除已取消收藏的 marker
        Iterator<Map.Entry<String, Marker>> it = markerCache.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, Marker> entry = it.next();
            if (!newIds.contains(entry.getKey())) {
                entry.getValue().remove();
                it.remove();
                overlays.remove(entry.getValue());
            }
        }

        // 新增收藏的 marker
        for (FavoriteSpot spot : newData) {
            if (!markerCache.containsKey(spot.getId())) {
                Marker marker = aMap.addMarker(new MarkerOptions()
                        .position(spot.getCenter())
                        .icon(IconCache.get(context, R.drawable.ic_favorite))
                        .anchor(0.5f, 0.5f));
                markerCache.put(spot.getId(), marker);
                overlays.add(marker);
                bindClick(marker, new OverlayData(spot.getId(), "favorite", spot));
            }
        }

        initialized = true;
    }

    @Override
    public void removeAll() {
        super.removeAll();
        markerCache.clear();
    }
}
