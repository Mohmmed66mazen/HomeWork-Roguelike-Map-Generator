package com.example.builder;

import com.example.config.GameConfig;
import com.example.map.GameMap;

public class MapDirector {

    private final MapBuilder builder;

    public MapDirector(MapBuilder builder) {
        this.builder = builder;
    }

    public GameMap construct() {
        GameConfig config = GameConfig.getInstance();

        builder.createNewMap(config.getMapWidth(), config.getMapHeight());
        builder.createRooms();
        builder.createCorridors();
        builder.placeTreasures();
        builder.placeEnemies();

        return builder.getMap();
    }
}
