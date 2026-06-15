package com.example.mapdemo;

import com.amap.api.maps.AMap;
import com.amap.api.maps.model.LatLng;
import com.example.mapdemo.layer.ParkingLayer;
import com.example.mapdemo.model.ParkingSlot;
import com.google.protobuf.InvalidProtocolBufferException;

import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;

//
// 1. .proto 定义 (parking.proto)
// ==============================
//   syntax = "proto3";
//   message ParkingData {
//     repeated ParkingSpot spots = 1;
//   }
//   message ParkingSpot {
//     string id = 1;
//     double lat1 = 2; double lng1 = 3;
//     double lat2 = 4; double lng2 = 5;
//     double lat3 = 6; double lng3 = 7;
//     double lat4 = 8; double lng4 = 9;
//   }
//
// 编译: protoc --java_out=. parking.proto
// 生成类: ParkingProto.java (含 ParkingProto.ParkingData, ParkingProto.ParkingSpot)
//

public class DataFlowExample {

    private static final String OBS_URL =
            "https://my-bucket.oss-cn-hangzhou.aliyuncs.com/map/parking_data.proto";

    private ParkingLayer parkingLayer;
    private AMap aMap;

    public DataFlowExample(AMap aMap) {
        this.aMap = aMap;
        this.parkingLayer = new ParkingLayer(aMap);
    }

    /** ① 从 OBS 下载 proto 二进制文件 → ② protobuf 反序列化
     *  → ③ 映射为业务类 ParkingSlot → ④ 传给图层绘制 */
    public void startLoad() {
        Executors.newSingleThreadExecutor().execute(() -> {
            try {
                // ① 从 OBS 下载二进制 proto 数据
                byte[] protoBytes = downloadFromOBS(OBS_URL);

                // ② protobuf 反序列化 (生成的 Java 类)
                ParkingProto.ParkingData parkingData =
                        ParkingProto.ParkingData.parseFrom(protoBytes);

                // ③ 映射成业务数据类 ParkingSlot
                List<ParkingSlot> slotList = mapToBusinessModel(parkingData);

                // ④ 切回主线程 → 传给 ParkingLayer 绘制
                runOnUiThread(() -> parkingLayer.setData(slotList));

            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    // ==================== 具体步骤实现 ====================

    /** ① 从 OBS 下载文件 → byte[] */
    private byte[] downloadFromOBS(String urlStr) throws Exception {
        // 真实场景可接入 OSS SDK (阿里云) / S3 SDK (AWS)
        HttpURLConnection conn = (HttpURLConnection)
                new URL(urlStr).openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(30000);

        try (InputStream in = conn.getInputStream()) {
            return readAllBytes(in);
        } finally {
            conn.disconnect();
        }
    }

    /** ② protobuf 已由 parseFrom() 完成，③ 映射为业务类 */
    private List<ParkingSlot> mapToBusinessModel(
            ParkingProto.ParkingData protoData) {
        List<ParkingSlot> slots = new ArrayList<>();
        for (ParkingProto.ParkingSpot spot : protoData.getSpotsList()) {
            // protobuf 4角坐标 → LatLng
            List<LatLng> corners = new ArrayList<>(4);
            corners.add(new LatLng(spot.getLat1(), spot.getLng1()));
            corners.add(new LatLng(spot.getLat2(), spot.getLng2()));
            corners.add(new LatLng(spot.getLat3(), spot.getLng3()));
            corners.add(new LatLng(spot.getLat4(), spot.getLng4()));

            ParkingSlot slot = new ParkingSlot(spot.getId(), corners);
            // 设置额外属性（可后续从其他 API 补充）
            slots.add(slot);
        }
        return slots;
    }

    // ==================== 工具方法 ====================

    private byte[] readAllBytes(InputStream in) throws Exception {
        java.io.ByteArrayOutputStream buffer = new java.io.ByteArrayOutputStream();
        byte[] tmp = new byte[4096];
        int n;
        while ((n = in.read(tmp)) != -1) {
            buffer.write(tmp, 0, n);
        }
        return buffer.toByteArray();
    }

    private void runOnUiThread(Runnable r) {
        // 用 Handler / Activity.runOnUiThread 实现
        if (aMap != null && aMap.getContext() instanceof android.app.Activity) {
            ((android.app.Activity) aMap.getContext()).runOnUiThread(r);
        }
    }

    // ==================== ParkingLayer 改造 ====================
    // 为了接收 List<ParkingSlot>，ParkingLayer 新增 setData() 方法
    // (替代原 loadData(byte[]) + parseParkingProto 的内部解析)
}

// ==================== ParkingLayer.setData() 补充实现 ====================
// 在 ParkingLayer.java 中增加：
//
//   public void setData(List<ParkingSlot> slots) {
//       removeAll();
//       for (ParkingSlot slot : slots) {
//           Polygon polygon = aMap.addPolygon(new PolygonOptions()
//                   .addAll(slot.getCorners())
//                   .fillColor(FILL_COLOR_NORMAL)
//                   .strokeColor(STROKE_COLOR_NORMAL));
//           overlays.add(polygon);
//           bindClick(polygon, new OverlayData(slot.getId(), "parking", slot));
//       }
//       initialized = true;
//   }
//
