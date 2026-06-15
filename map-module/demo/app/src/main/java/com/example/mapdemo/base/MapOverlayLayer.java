package com.example.mapdemo.base;

import com.amap.api.maps.AMap;
import com.amap.api.maps.model.Circle;
import com.amap.api.maps.model.Marker;
import com.amap.api.maps.model.Polygon;
import com.amap.api.maps.model.Polyline;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public abstract class MapOverlayLayer {

    protected AMap aMap;
    protected List<Object> overlays = new ArrayList<>();
    protected Map<Object, OverlayData> overlayDataMap = new HashMap<>();
    protected OnElementClickListener listener;
    protected boolean visible = true;
    protected boolean initialized = false;

    public MapOverlayLayer(AMap aMap) {
        this.aMap = aMap;
    }

    public abstract void loadData(byte[] protoData);

    protected <T> T bindClick(T overlay, OverlayData data) {
        overlayDataMap.put(overlay, data);

        if (overlay instanceof Marker) {
            ((Marker) overlay).setObject(data);
            ((Marker) overlay).setOnMarkerClickListener(marker -> {
                dispatchClick(data);
                return true;
            });
        } else if (overlay instanceof Polygon) {
            ((Polygon) overlay).setOnPolygonClickListener(polygon -> {
                dispatchClick(overlayDataMap.get(polygon));
            });
        } else if (overlay instanceof Polyline) {
            ((Polyline) overlay).setOnPolylineClickListener(polyline -> {
                dispatchClick(overlayDataMap.get(polyline));
            });
        } else if (overlay instanceof Circle) {
            ((Circle) overlay).setOnCircleClickListener(circle -> {
                dispatchClick(overlayDataMap.get(circle));
            });
        }

        return overlay;
    }

    private void dispatchClick(OverlayData data) {
        if (data != null && listener != null) {
            listener.onElementClick(data);
        }
    }

    public void removeAll() {
        for (Object o : overlays) {
            if (o instanceof Marker) ((Marker) o).remove();
            else if (o instanceof Polygon) ((Polygon) o).remove();
            else if (o instanceof Polyline) ((Polyline) o).remove();
            else if (o instanceof Circle) ((Circle) o).remove();
        }
        overlays.clear();
        overlayDataMap.clear();
        initialized = false;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
        for (Object o : overlays) {
            if (o instanceof Marker) ((Marker) o).setVisible(visible);
            else if (o instanceof Polygon) ((Polygon) o).setVisible(visible);
            else if (o instanceof Polyline) ((Polyline) o).setVisible(visible);
            else if (o instanceof Circle) ((Circle) o).setVisible(visible);
        }
    }

    public boolean isVisible() {
        return visible;
    }

    public boolean isInitialized() {
        return initialized;
    }

    public void setOnElementClickListener(OnElementClickListener listener) {
        this.listener = listener;
    }
}
