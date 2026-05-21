package com.example.factory;

import com.example.map.*;


public class TileFactory {

    /**
     * Enumeration of tile types that can be created.
     */
    public enum TileType {
        WALL,
        FLOOR,
        TREASURE,
        ENEMY
    }

    public static Tile createTile(TileType type) {
        return switch (type) {
            case WALL -> new WallTile();
            case FLOOR -> new FloorTile();
            case TREASURE -> new TreasureTile();
            case ENEMY -> new EnemyTile();
        };
    }
}
