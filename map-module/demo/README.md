# 地图多层绘制 Demo

## 项目结构

```
demo/
└── app/
    └── src/main/java/com/example/mapdemo/
        ├── base/                  # 基类
        │   ├── MapOverlayLayer.java       # 抽象基类
        │   ├── OverlayData.java           # 数据载体
        │   └── OnElementClickListener.java # 点击回调接口
        ├── layer/                 # 各图层实现
        │   ├── ParkingLayer.java          # 车位图层（Polygon）
        │   ├── ElevatorLayer.java         # 电梯口图层（Marker）
        │   ├── RoadLayer.java             # 道路图层（Polyline）
        │   └── FavoriteLayer.java         # 收藏标签图层（Marker，动态）
        ├── model/                 # 数据模型
        │   ├── ParkingSlot.java
        │   ├── ElevatorPoint.java
        │   ├── RoadSegment.java
        │   └── FavoriteSpot.java
        ├── repository/            # 数据仓库
        │   └── ElementDataRepository.java
        ├── manager/               # 管理器
        │   ├── LayerManager.java          # 图层统一管理
        │   └── LODCameraListener.java     # 缩放级别调度
        ├── util/                  # 工具类
        │   └── IconCache.java             # 图标缓存
        └── MapActivity.java               # 使用示例
```

## 核心设计

### 基类 `MapOverlayLayer`

- 管理覆盖物列表 `overlays` + 数据映射表 `overlayDataMap`
- `bindClick()` 统一绑定点击事件 + 注入业务数据
- `loadData()` 由子类实现：解析 proto → 创建 Polygon/Polyline/Marker → bindClick

### 动态层 FavoriteLayer

- 额外维护 `markerCache`，`refresh()` 做差量更新
- 收藏/取消收藏后调用 `refresh()` 重绘，避免全量销毁重建

### LOD 控制

`LODCameraListener` 监听 `onCameraChangeFinish`，根据 zoom 控制各层显隐和简化级别：

| zoom | 车位 | 电梯 | 道路 | 收藏 |
|------|------|------|------|------|
| ≥18  | 完整 | ✔ | ✔ | ✔ |
| 16~18| 简化 | ✔ | ✔ | ✔ |
| 14~16| 隐藏 | ✔ | ✔ | ✔ |
| <14  | 隐藏 | 隐藏 | ✔ | ✔ |

### 点击流程

```
覆盖物点击 → overlayDataMap 查找 → 获取 OverlayData(id, type, rawData)
    → type 分发 → Repository 匹配详情 → 弹出详情卡片
```

## 使用方式

```java
// 初始化
LayerManager manager = new LayerManager();
manager.registerLayer("parking", new ParkingLayer(aMap));
manager.registerLayer("favorite", new FavoriteLayer(aMap, context));

// 设置全局点击
manager.setOnElementClickListener(data -> {
    if ("parking".equals(data.type)) showParkingCard(...);
});

// 加载数据（静态层）
manager.reloadLayer("parking", parkingProto);

// 刷新数据（动态层）
FavoriteLayer favLayer = manager.getLayer("favorite");
favLayer.refresh(favoriteList);
```
