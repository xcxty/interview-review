package com.example.mapdemo.manager;

import com.example.mapdemo.base.MapOverlayLayer;
import com.example.mapdemo.base.OnElementClickListener;

import java.util.HashMap;
import java.util.Map;

public class LayerManager {

    private Map<String, MapOverlayLayer> layers = new HashMap<>();
    private OnElementClickListener globalListener;

    public void registerLayer(String name, MapOverlayLayer layer) {
        layers.put(name, layer);
        if (globalListener != null) {
            layer.setOnElementClickListener(globalListener);
        }
    }

    public void unregisterLayer(String name) {
        MapOverlayLayer layer = layers.remove(name);
        if (layer != null) {
            layer.removeAll();
        }
    }

    @SuppressWarnings("unchecked")
    public <T extends MapOverlayLayer> T getLayer(String name) {
        return (T) layers.get(name);
    }

    public void showLayer(String name) {
        MapOverlayLayer layer = layers.get(name);
        if (layer != null) layer.setVisible(true);
    }

    public void hideLayer(String name) {
        MapOverlayLayer layer = layers.get(name);
        if (layer != null) layer.setVisible(false);
    }

    public void showAll() {
        for (MapOverlayLayer layer : layers.values()) {
            layer.setVisible(true);
        }
    }

    public void hideAll() {
        for (MapOverlayLayer layer : layers.values()) {
            layer.setVisible(false);
        }
    }

    public void refreshLayer(String name) {
        MapOverlayLayer layer = layers.get(name);
        if (layer != null) {
            // 动态层可在此触发 refresh
        }
    }

    public void reloadLayer(String name, byte[] data) {
        MapOverlayLayer layer = layers.get(name);
        if (layer != null) {
            layer.loadData(data);
        }
    }

    public void setOnElementClickListener(OnElementClickListener listener) {
        this.globalListener = listener;
        for (MapOverlayLayer layer : layers.values()) {
            layer.setOnElementClickListener(listener);
        }
    }

    public void destroy() {
        for (MapOverlayLayer layer : layers.values()) {
            layer.removeAll();
        }
        layers.clear();
    }
}
