package com.example.builder;

import java.awt.Point;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.example.config.GameConfig;
import com.example.factory.TileFactory;
import com.example.factory.TileFactory.TileType;
import com.example.map.*;


public class SimpleMapBuilder implements MapBuilder {

    private GameMap map;
    private final Random random;
    private final List<Room> rooms;

    /**
     * Internal helper representing a rectangular room.
     */
    private record Room(int x, int y, int width, int height) {

        public Point center() {
            return new Point(x + width / 2, y + height / 2);
        }

        public boolean intersects(Room other) {
            return x < other.x + other.width &&
                    x + width > other.x &&
                    y < other.y + other.height &&
                    y + height > other.y;
        }
    }

    public SimpleMapBuilder() {
        this.random = new Random();
        this.rooms = new ArrayList<>();
    }

    @Override
    public void createNewMap(int width, int height) {
        map = new GameMap(width, height);
        // Fill the map with wall tiles by default
        map.fill(TileFactory.createTile(TileType.WALL));
        rooms.clear();
    }

    @Override
    public void createRooms() {
        GameConfig config = GameConfig.getInstance();
        int maxRooms = config.getMaxRooms();
        int minSize = config.getMinRoomSize();
        int maxSize = config.getMaxRoomSize();
        int mapW = map.getWidth();
        int mapH = map.getHeight();

        for (int i = 0; i < maxRooms * 3; i++) {
            if (rooms.size() >= maxRooms) {
                break;
            }

            int roomW = random.nextInt(maxSize - minSize + 1) + minSize;
            int roomH = random.nextInt(maxSize - minSize + 1) + minSize;
            int roomX = random.nextInt(mapW - roomW - 2) + 1;
            int roomY = random.nextInt(mapH - roomH - 2) + 1;

            Room newRoom = new Room(roomX, roomY, roomW, roomH);

            boolean overlaps = false;
            for (Room other : rooms) {
                // Add a 1-tile padding between rooms
                Room padded = new Room(
                        other.x - 1, other.y - 1,
                        other.width + 2, other.height + 2);
                if (newRoom.intersects(padded)) {
                    overlaps = true;
                    break;
                }
            }

            if (!overlaps) {
                rooms.add(newRoom);
                carveRoom(newRoom);
            }
        }
    }

    /**
     * Carves a room into the map by setting its interior to floor tiles.
     */
    private void carveRoom(Room room) {
        for (int y = room.y(); y < room.y() + room.height(); y++) {
            for (int x = room.x(); x < room.x() + room.width(); x++) {
                map.setTile(x, y, TileFactory.createTile(TileType.FLOOR));
            }
        }
    }

    @Override
    public void createCorridors() {
        // Connect each room to the next one with L-shaped corridors
        for (int i = 0; i < rooms.size() - 1; i++) {
            Point c1 = rooms.get(i).center();
            Point c2 = rooms.get(i + 1).center();
            carveHorizontalCorridor(c1.x, c2.x, c1.y);
            carveVerticalCorridor(c1.y, c2.y, c2.x);
        }
    }

    /**
     * Carves a horizontal corridor at the given y-coordinate.
     */
    private void carveHorizontalCorridor(int x1, int x2, int y) {
        int startX = Math.min(x1, x2);
        int endX = Math.max(x1, x2);
        for (int x = startX; x <= endX; x++) {
            Tile tile = map.getTile(x, y);
            if (tile instanceof WallTile) {
                map.setTile(x, y, TileFactory.createTile(TileType.FLOOR));
            }
        }
    }

    /**
     * Carves a vertical corridor at the given x-coordinate.
     */
    private void carveVerticalCorridor(int y1, int y2, int x) {
        int startY = Math.min(y1, y2);
        int endY = Math.max(y1, y2);
        for (int y = startY; y <= endY; y++) {
            Tile tile = map.getTile(x, y);
            if (tile instanceof WallTile) {
                map.setTile(x, y, TileFactory.createTile(TileType.FLOOR));
            }
        }
    }

    @Override
    public void placeTreasures() {
        // Place 1 treasure per room on a random floor tile inside that room
        for (Room room : rooms) {
            int tx = room.x() + random.nextInt(room.width());
            int ty = room.y() + random.nextInt(room.height());
            map.setTile(tx, ty, TileFactory.createTile(TileType.TREASURE));
        }
    }

    @Override
    public void placeEnemies() {
        // Place 1-2 enemies per room on random floor tiles
        for (Room room : rooms) {
            int enemyCount = random.nextInt(2) + 1;
            for (int i = 0; i < enemyCount; i++) {
                int ex = room.x() + random.nextInt(room.width());
                int ey = room.y() + random.nextInt(room.height());
                Tile existing = map.getTile(ex, ey);
                // Only place on floor tiles, don't overwrite treasure
                if (existing instanceof FloorTile) {
                    map.setTile(ex, ey, TileFactory.createTile(TileType.ENEMY));
                }
            }
        }
    }

    @Override
    public GameMap getMap() {
        return map;
    }
}
