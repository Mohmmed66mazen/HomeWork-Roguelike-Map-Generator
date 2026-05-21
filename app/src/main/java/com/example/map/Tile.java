package com.example.map;

import java.awt.Color;

/**
 * Abstract base class for all tile types.
 */
public abstract class Tile {

    private final boolean walkable; // Whether the tile can be walked on
    private final Color color; // The color used to render the tile
    private final String symbol; // A symbol representing the tile (for text-based rendering) for debugging

    protected Tile(boolean walkable, Color color, String symbol) {
        this.walkable = walkable;
        this.color = color;
        this.symbol = symbol;
    }

    public boolean isWalkable() {
        return walkable;
    }

    public Color getColor() {
        return color;
    }

    public String getSymbol() {
        return symbol;
    }

    @Override
    public String toString() {
        return symbol;
    }
}
