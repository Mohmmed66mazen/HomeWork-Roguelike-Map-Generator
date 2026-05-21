package com.example.config;

/**
 * Singleton pattern: Manages shared game configuration.
 * Provides access to map dimensions, tile size, and other settings.
 */
public class GameConfig {

    private static GameConfig instance;

    private final int mapWidth;
    private final int mapHeight;
    private final int tileSize;
    private final int minRoomSize;
    private final int maxRoomSize;
    private final int maxRooms;

    private GameConfig() {
        this.mapWidth = 40;
        this.mapHeight = 30;
        this.tileSize = 22;
        this.minRoomSize = 4;
        this.maxRoomSize = 9;
        this.maxRooms = 10;
    }

    /**
     * Returns the singleton instance of GameConfig.
     */
    public static synchronized GameConfig getInstance() {
        if (instance == null) {
            instance = new GameConfig();
        }
        return instance;
    }

    public int getMapWidth() {
        return mapWidth;
    }

    public int getMapHeight() {
        return mapHeight;
    }

    public int getTileSize() {
        return tileSize;
    }

    public int getMinRoomSize() {
        return minRoomSize;
    }

    public int getMaxRoomSize() {
        return maxRoomSize;
    }

    public int getMaxRooms() {
        return maxRooms;
    }
}
