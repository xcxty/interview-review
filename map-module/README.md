# 高德地图多层绘制模块设计方案

## 1. 概述

基于高德地图 SDK，实现**多图层分层绘制**的地图模块。各图层支持独立的数据源、显隐控制、点击交互，且自动跟随地图手势缩放/平移。

### 核心特性

- 各图层独立管理，继承同一抽象基类
- 覆盖物绑定业务数据（id + type + 原始数据）
- 统一点击回调，按 type 分发业务逻辑
- 静态图层（一次加载）+ 动态图层（按需刷新）
- LOD 分级渲染 + 差量更新 + 图标缓存 + 批量添加

---

## 2. 架构总览

```
┌─────────────────────────────────────────────────────────────┐
│                     LayerManager                            │
│  统一管理图层生命周期：add / remove / show / hide / refresh │
└──────────┬──────────┬──────────┬──────────┬────────────────┘
           │          │          │          │
     ┌─────▼──┐ ┌────▼───┐ ┌───▼────┐ ┌──▼────────┐
     │Parking │ │Elevator│ │  Road  │ │ Favorite  │  ← 图层
     │ Layer  │ │ Layer  │ │ Layer  │ │  Layer    │
     └────┬───┘ └───┬────┘ └───┬────┘ └─────┬─────┘
          │         │          │            │
          └─────────┴──────────┴────────────┘
                              │
                    ┌─────────▼─────────┐
                    │  MapOverlayLayer   │  ← 抽象基类
                    │  (抽象基类)        │
                    └─────────┬─────────┘
                              │
                    ┌─────────▼─────────┐
                    │      AMap         │  ← 高德地图
                    └───────────────────┘
```

### 分层交互示意

```
用户手势拖拽/缩放
       │
       ▼
高德地图 CameraPosition 变化
       │
       ▼
LayerManager.onCameraChange()
       │
       ├─ 更新 LOD（控制各层显隐/简化级别）
       ├─ 通知各层更新投影（投影由SDK自动处理，覆盖物无需手动）
       └─ invalidate() 触发地图重绘（SDK自动完成）
```

---

## 3. 核心类设计

### 3.1 MapOverlayLayer（抽象基类）

```java
public abstract class MapOverlayLayer {
    // 高德地图实例
    protected AMap aMap;
    // 当前图层管理的所有覆盖物
    protected List<Object> overlays;
    // 覆盖物 → 业务数据映射（Polygon/Polyline无setObject）
    protected Map<Object, OverlayData> overlayDataMap;
    // 点击回调
    protected OnElementClickListener listener;
    // 可见性
    protected boolean visible;
    // 是否已初始化
    protected boolean initialized;

    // 子类需实现：解析proto数据，创建覆盖物add到地图
    public abstract void loadData(byte[] protoData);

    // 绑定覆盖物点击事件和数据
    protected <T> T bindClick(T overlay, OverlayData data);

    // 移除所有覆盖物（清理地图 + 映射表）
    public void removeAll();

    // 批量控制显隐
    public void setVisible(boolean visible);

    // 设置外部点击回调
    public void setOnElementClickListener(OnElementClickListener l);
}
```

### 3.2 OverlayData（数据载体）

```java
public class OverlayData {
    public final String id;      // 元素唯一标识
    public final String type;    // 元素类型：parking / elevator / road / favorite
    public final Object rawData; // 原始proto数据对象（如ParkingSlot, ElevatorPoint等）
}
```

### 3.3 OnElementClickListener（点击回调接口）

```java
public interface OnElementClickListener {
    void onElementClick(OverlayData data);
}
```

---

## 4. 图层实现

### 4.1 静态图层（页面初始化时加载）

| 图层 | 覆盖物类型 | 数据来源 | 绘制方式 |
|------|-----------|----------|----------|
| ParkingLayer | Polygon | Proto车位数据（4个角坐标） | 填充矩形+描边 |
| ElevatorLayer | Marker | Proto电梯口坐标 | 图标Marker |
| RoadLayer | Polyline | Proto道路点集 | 路径线 |

### 4.2 动态图层（用户操作后刷新）

| 图层 | 覆盖物类型 | 刷新时机 | 更新策略 |
|------|-----------|----------|----------|
| FavoriteLayer | Marker | 收藏/取消收藏后 | 差量更新 |

---

## 5. 元素点击流程

```
        用户点击地图覆盖物
                │
                ▼
    覆盖物点击回调（Marker/Polygon/Polyline）
                │
                ▼
    onElementClick(OverlayData data)
                │
         ┌──────┴──────┐
         ▼              ▼
    data.type     data.rawData
         │              │
         ▼              ▼
    ElementDataRepository 匹配详情
         │
         ▼
    type="parking" → 查询 ParkingSlotDetail
    type="elevator" → 查询 ElevatorPoint
    type="favorite" → 查询 FavoriteSpot
         │
         ▼
    弹出详情卡片
```

### 数据匹配策略

```java
// 云端数据仓库缓存
Map<String, ParkingSlotDetail> parkingDetailCache;  // key = "parking:" + id
Map<String, ElevatorPoint> elevatorCache;            // key = "elevator:" + id

// 点击处理
public void onElementClick(OverlayData data) {
    String key = data.type + ":" + data.id;
    switch (data.type) {
        case "parking":
            ParkingSlotDetail detail = repo.getParkingDetail(data.id);
            if (detail != null) {
                showParkingDetailCard(detail);
            } else {
                fetchRemoteDetail(key).then(this::showParkingDetailCard);
            }
            break;
        case "elevator":
            showElevatorInfo(repo.getElevatorPoint(data.id));
            break;
        case "favorite":
            showFavoriteInfo((FavoriteSpot) data.rawData);
            break;
    }
}
```

---

## 6. 动态图层刷新流程（以收藏为例）

```
用户点击收藏按钮
       │
       ▼
request: 修改云端数据库（isFavorite = true）
       │
       ▼
request: 获取所有收藏车位
       │
       ▼
response: 收藏车位列表（含4角坐标）
       │
       ▼
FavoriteLayer.refresh()
       │
       ├─ 差量对比：删除已取消的 marker
       ├─ 差量对比：新增收藏的 marker
       └─ 计算中心点 → 创建收藏标签 Marker
```

### 差量更新实现

```java
public void refresh(List<FavoriteSpot> newData) {
    Set<String> newIds = newData.stream()
        .map(s -> s.getId()).collect(Collectors.toSet());

    // 删除已取消的
    for (Iterator<Map.Entry<String, Marker>> it = markerCache.entrySet().iterator();
         it.hasNext();) {
        Map.Entry<String, Marker> e = it.next();
        if (!newIds.contains(e.getKey())) {
            e.getValue().remove();
            it.remove();
            overlays.remove(e.getValue());
        }
    }

    // 新增收藏的
    for (FavoriteSpot spot : newData) {
        if (!markerCache.containsKey(spot.getId())) {
            Marker m = createFavoriteMarker(spot);
            markerCache.put(spot.getId(), m);
            overlays.add(m);
        }
    }
}
```

---

## 7. 性能优化（LOD + 差量更新 + 图标缓存 + 批量添加）

### 7.1 LOD 分级渲染

```java
aMap.setOnCameraChangeListener(new AMap.OnCameraChangeListener() {
    @Override public void onCameraChangeFinish(CameraPosition pos) {
        float zoom = pos.zoom;
        parkingLayer.setVisible(zoom >= 16);       // 16级以下不显示车位
        parkingLayer.setSimplified(zoom < 18);     // 16~18级简化绘制
        elevatorLayer.setVisible(zoom >= 15);
        roadLayer.setVisible(zoom >= 14);
        favoriteLayer.setAlwaysVisible();           // 收藏标签始终显示
    }
});
```

### 7.2 差量更新

仅对变更的覆盖物执行 add/remove，避免全量 removeAll() 重建。

### 7.3 图标缓存

```java
public class IconCache {
    private static Map<Integer, BitmapDescriptor> cache = new HashMap<>();

    public static BitmapDescriptor get(Context ctx, int resId) {
        return cache.computeIfAbsent(resId,
            id -> BitmapDescriptorFactory.fromResource(id));
    }
}
```

### 7.4 批量添加

```java
// 批量添加同类型 Polygon / Polyline，减少 JNI 调用
aMap.addPolygons(polygonOptionsList);  // 如果 SDK 支持
```

---

## 8. LayerManager（可选统一管理器）

```java
public class LayerManager {
    private Map<String, MapOverlayLayer> layers = new HashMap<>();

    public void registerLayer(String name, MapOverlayLayer layer);
    public void unregisterLayer(String name);
    public <T extends MapOverlayLayer> T getLayer(String name);
    public void showLayer(String name);
    public void hideLayer(String name);
    public void showAll();
    public void hideAll();
    public void refreshLayer(String name);        // 动态层刷新
    public void reloadLayer(String name, byte[] data);  // 静态层重载
    public void destroy();  // 释放所有图层资源
}
```

---

## 9. 数据流总图

```
┌──────────────┐    Proto/JSON     ┌──────────────────┐
│  云端服务器   │ ◄──────────────► │  ElementDataRepo  │
└──────────────┘                   └────────┬─────────┘
                                            │
                    ┌───────────────────────┼───────────────────────┐
                    │                       │                       │
              ┌─────▼─────┐         ┌───────▼───────┐     ┌────────▼────────┐
              │ ParkingLayer│         │ FavoriteLayer │     │ ElevatorLayer   │
              │ (静态)     │         │  (动态)       │     │ (静态)          │
              └─────┬─────┘         └───────┬───────┘     └────────┬────────┘
                    │                       │                       │
                    └───────────────────────┼───────────────────────┘
                                            │
                                     ┌──────▼──────┐
                                     │  AMap (高德) │
                                     └─────────────┘
```

---

## 10. 注意事项

1. **Polygon 数量控制** — <500 直接用 Polygon，>1000 需降级或 TileOverlay
2. **内存泄漏** — removeAll() 必须同时清理 overlayDataMap 和 markerCache
3. **并发** — refresh() 和 loadData() 应在主线程调用（高德 SDK 要求）
4. **Proto 解析** — 建议在子线程解析，解析完毕切回主线程 add 覆盖物
5. **图标资源** — BitmapDescriptor 全局缓存，避免多次 fromResource

---

## 11. 扩展性

新增一个图层的步骤：

1. 继承 `MapOverlayLayer`，实现 `loadData()`
2. 在 `loadData()` 中解析 proto，创建覆盖物，调用 `bindClick()`
3. 在 `ElementDataRepository` 中增加对应的详情查询接口
4. 在 `OnElementClickListener` 的 switch 中增加 type 分支
5. 通过 `LayerManager.registerLayer()` 注册

无需修改任何已有代码即可扩展。
