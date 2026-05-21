package com.example.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import javax.swing.JPanel;

import com.example.config.GameConfig;
import com.example.map.EnemyTile;
import com.example.map.GameMap;
import com.example.map.Tile;
import com.example.map.TreasureTile;

/**
 * JPanel that renders the dungeon map by drawing coloured rectangles
 * for each tile, with a dark background and subtle grid lines.
 */
public class MapPanel extends JPanel {

    private static final Color GRID_COLOR = new Color(45, 45, 50);
    private static final Color BG_COLOR = new Color(15, 15, 18);

    private GameMap map;

    public MapPanel() {
        setBackground(BG_COLOR);
    }

    /**
     * Sets the map to render and triggers a repaint.
     */
    public void setMap(GameMap map) {
        this.map = map;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (map == null) {
            return;
        }

        int tileSize = GameConfig.getInstance().getTileSize();
        Graphics2D g2d = (Graphics2D) g;

        for (int y = 0; y < map.getHeight(); y++) {
            for (int x = 0; x < map.getWidth(); x++) {
                Tile tile = map.getTile(x, y);
                int px = x * tileSize;
                int py = y * tileSize;

                if (tile != null) {
                    // Fill tile colour
                    g2d.setColor(tile.getColor());
                    g2d.fillRect(px, py, tileSize, tileSize);

                    // Draw a subtle outline around special tiles
                    if (tile instanceof TreasureTile || tile instanceof EnemyTile) {
                        g2d.setColor(tile instanceof TreasureTile
                                ? new Color(200, 180, 0)
                                : new Color(200, 50, 50));
                        g2d.setStroke(new BasicStroke(1.5f));
                        g2d.drawRect(px + 1, py + 1, tileSize - 3, tileSize - 3);
                    }
                }

                // Subtle grid line
                g2d.setColor(GRID_COLOR);
                g2d.drawRect(px, py, tileSize, tileSize);
            }
        }
    }
}
