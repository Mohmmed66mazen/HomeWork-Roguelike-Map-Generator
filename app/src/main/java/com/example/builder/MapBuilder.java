package com.example.builder;

import com.example.map.GameMap;


public interface MapBuilder {

    /**
     * Initialises a new empty map of the given dimensions.
     */
    void createNewMap(int width, int height);

    /**
     * Carves out rooms on the map.
     */
    void createRooms();

    /**
     * Connects rooms with corridors.
     */
    void createCorridors();

    /**
     * Places treasure tiles on the map.
     */
    void placeTreasures();

    /**
     * Places enemy tiles on the map.
     */
    void placeEnemies();

    /**
     * Returns the fully built GameMap.
     */
    GameMap getMap();
}
