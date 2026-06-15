package com.example.mapdemo.util;

import android.content.Context;

import com.amap.api.maps.model.BitmapDescriptor;
import com.amap.api.maps.model.BitmapDescriptorFactory;

import java.util.HashMap;
import java.util.Map;

public class IconCache {

    private static Map<Integer, BitmapDescriptor> cache = new HashMap<>();

    public static BitmapDescriptor get(Context ctx, int resId) {
        BitmapDescriptor descriptor = cache.get(resId);
        if (descriptor == null) {
            descriptor = BitmapDescriptorFactory.fromResource(resId);
            cache.put(resId, descriptor);
        }
        return descriptor;
    }

    public static void clear() {
        cache.clear();
    }
}
