package com.example.mapdemo;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.amap.api.maps.AMap;
import com.amap.api.maps.MapView;
import com.example.mapdemo.base.MapOverlayLayer;
import com.example.mapdemo.base.OverlayData;
import com.example.mapdemo.layer.ElevatorLayer;
import com.example.mapdemo.layer.FavoriteLayer;
import com.example.mapdemo.layer.ParkingLayer;
import com.example.mapdemo.layer.RoadLayer;
import com.example.mapdemo.manager.LODCameraListener;
import com.example.mapdemo.manager.LayerManager;
import com.example.mapdemo.model.ParkingSlot;
import com.example.mapdemo.repository.ElementDataRepository;

import java.util.List;

public class MapActivity extends AppCompatActivity {

    private MapView mapView;
    private AMap aMap;
    private LayerManager layerManager;
    private LODCameraListener lodListener;
    private ElementDataRepository dataRepo;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_map);

        mapView = findViewById(R.id.map);
        mapView.onCreate(savedInstanceState);
        aMap = mapView.getMap();
        dataRepo = ElementDataRepository.getInstance();

        initLayers();
        setupLOD();
        setupGlobalClickHandler();
        loadInitialData();
    }

    private void initLayers() {
        layerManager = new LayerManager();

        ParkingLayer parkingLayer = new ParkingLayer(aMap);
        ElevatorLayer elevatorLayer = new ElevatorLayer(aMap, this);
        RoadLayer roadLayer = new RoadLayer(aMap);
        FavoriteLayer favoriteLayer = new FavoriteLayer(aMap, this);

        layerManager.registerLayer("parking", parkingLayer);
        layerManager.registerLayer("elevator", elevatorLayer);
        layerManager.registerLayer("road", roadLayer);
        layerManager.registerLayer("favorite", favoriteLayer);
    }

    private void setupLOD() {
        lodListener = new LODCameraListener();
        lodListener.setParkingLayer(layerManager.getLayer("parking"));
        lodListener.setElevatorLayer(layerManager.getLayer("elevator"));
        lodListener.setRoadLayer(layerManager.getLayer("road"));
        aMap.setOnCameraChangeListener(lodListener);
    }

    private void setupGlobalClickHandler() {
        layerManager.setOnElementClickListener(data -> {
            switch (data.type) {
                case "parking":
                    ParkingSlot slot = (ParkingSlot) data.rawData;
                    ParkingSlot cached = dataRepo.getParkingDetail(slot.getId());
                    if (cached != null) {
                        showParkingDetailCard(cached);
                    } else {
                        fetchAndShowParkingDetail(slot.getId());
                    }
                    break;

                case "elevator":
                    Toast.makeText(MapActivity.this,
                            "电梯 #" + data.id, Toast.LENGTH_SHORT).show();
                    break;

                case "road":
                    Toast.makeText(MapActivity.this,
                            "道路 #" + data.id, Toast.LENGTH_SHORT).show();
                    break;

                case "favorite":
                    Toast.makeText(MapActivity.this,
                            "收藏车位 #" + data.id, Toast.LENGTH_SHORT).show();
                    break;
            }
        });
    }

    private void loadInitialData() {
        // 模拟：从云端获取 Proto 数据
        byte[] parkingProto = fetchFromRemote("parking");
        byte[] elevatorProto = fetchFromRemote("elevator");
        byte[] roadProto = fetchFromRemote("road");

        layerManager.reloadLayer("parking", parkingProto);
        layerManager.reloadLayer("elevator", elevatorProto);
        layerManager.reloadLayer("road", roadProto);
    }

    // 收藏车位操作示例
    public void onParkingFavoriteClicked(String parkingId, List<com.example.mapdemo.model.FavoriteSpot> allFavorites) {
        // 1. 请求云端修改收藏状态
        requestToggleFavorite(parkingId, true);
        // 2. 刷新收藏标签图层
        FavoriteLayer favoriteLayer = layerManager.getLayer("favorite");
        if (favoriteLayer != null) {
            favoriteLayer.refresh(allFavorites);
        }
    }

    private void showParkingDetailCard(ParkingSlot slot) {
        String info = "车位 #" + slot.getId()
                + "\n充电车位: " + (slot.isChargingSpot() ? "是" : "否")
                + "\n已收藏: " + (slot.isFavorite() ? "是" : "否")
                + "\n占用: " + (slot.isOccupied() ? "是" : "否");
        Toast.makeText(this, info, Toast.LENGTH_LONG).show();
    }

    private void fetchAndShowParkingDetail(String id) {
        // 模拟网络请求
        Toast.makeText(this, "正在加载车位 " + id + " 详情...", Toast.LENGTH_SHORT).show();
    }

    private byte[] fetchFromRemote(String type) {
        // TODO: 实际网络请求
        return new byte[0];
    }

    private void requestToggleFavorite(String parkingId, boolean favorite) {
        // TODO: 云端请求
    }

    @Override
    protected void onResume() {
        super.onResume();
        mapView.onResume();
    }

    @Override
    protected void onPause() {
        super.onPause();
        mapView.onPause();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (layerManager != null) {
            layerManager.destroy();
        }
        mapView.onDestroy();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        mapView.onSaveInstanceState(outState);
    }
}
