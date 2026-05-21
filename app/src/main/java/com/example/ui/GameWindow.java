package com.example.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

import com.example.builder.MapDirector;
import com.example.builder.SimpleMapBuilder;
import com.example.config.GameConfig;
import com.example.map.GameMap;


public class GameWindow extends JFrame {

    private static final Color DARK_BG = new Color(30, 30, 35);
    private static final Color ACCENT = new Color(200, 160, 60);
    private static final Color DARKER_BG = new Color(22, 22, 26);

    private final MapPanel mapPanel;
    private final MapDirector director;
    private final JLabel statusLabel;

    public GameWindow() {
        super("Roguelike Map Generator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(DARK_BG);
        setLayout(new BorderLayout());

        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(DARKER_BG);
        titlePanel.setBorder(BorderFactory.createEmptyBorder(12, 10, 8, 10));

        JLabel titleLabel = new JLabel("\u2694\uFE0F  Roguelike Map Generator  \u2694\uFE0F", SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 22));
        titleLabel.setForeground(ACCENT);
        titlePanel.add(titleLabel, BorderLayout.CENTER);

        JLabel subtitleLabel = new JLabel("Procedural Dungeon Generation", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("SansSerif", Font.ITALIC, 12));
        subtitleLabel.setForeground(new Color(140, 140, 150));
        titlePanel.add(subtitleLabel, BorderLayout.SOUTH);

        add(titlePanel, BorderLayout.NORTH);

        JPanel legendPanel = createLegendPanel();
        add(legendPanel, BorderLayout.WEST);

        // ---- Map Panel ----
        GameConfig config = GameConfig.getInstance();
        mapPanel = new MapPanel();
        int panelWidth = config.getMapWidth() * config.getTileSize();
        int panelHeight = config.getMapHeight() * config.getTileSize();
        mapPanel.setPreferredSize(new Dimension(panelWidth, panelHeight));
        mapPanel.setBorder(BorderFactory.createLineBorder(new Color(80, 80, 90), 2));

        JPanel mapContainer = new JPanel();
        mapContainer.setBackground(DARK_BG);
        mapContainer.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        mapContainer.add(mapPanel);
        add(mapContainer, BorderLayout.CENTER);

        // ---- Bottom Panel: Status + Button ----
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(DARKER_BG);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(8, 12, 10, 12));

        statusLabel = new JLabel("Ready");
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        statusLabel.setForeground(new Color(160, 160, 170));
        bottomPanel.add(statusLabel, BorderLayout.WEST);

        JButton generateButton = new JButton("Generate New Map");
        generateButton.setFont(new Font("SansSerif", Font.BOLD, 14));
        generateButton.setBackground(new Color(60, 60, 70));
        generateButton.setForeground(Color.WHITE);
        generateButton.setFocusPainted(false);
        generateButton.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(100, 100, 110), 1),
                BorderFactory.createEmptyBorder(6, 18, 6, 18)));
        generateButton.addActionListener(e -> generateNewMap());
        bottomPanel.add(generateButton, BorderLayout.EAST);

        add(bottomPanel, BorderLayout.SOUTH);

        // ---- Builder / Director setup ----
        director = new MapDirector(new SimpleMapBuilder());

        // Generate the first map on startup
        generateNewMap();

        pack();
        setLocationRelativeTo(null);
        setResizable(false);
    }

    /**
     * Creates the legend panel showing tile colour mappings.
     */
    private JPanel createLegendPanel() {
        JPanel panel = new JPanel(new GridLayout(5, 1, 2, 12));
        panel.setBackground(DARKER_BG);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(8, 10, 8, 4),
                BorderFactory.createLineBorder(new Color(60, 60, 70), 1)));

        JLabel legendTitle = new JLabel("Legend", SwingConstants.CENTER);
        legendTitle.setFont(new Font("SansSerif", Font.BOLD, 12));
        legendTitle.setForeground(ACCENT);
        panel.add(legendTitle);

        panel.add(createLegendItem(Color.BLACK, "Wall"));
        panel.add(createLegendItem(Color.GRAY, "Floor"));
        panel.add(createLegendItem(Color.YELLOW, "Treasure"));
        panel.add(createLegendItem(Color.RED, "Enemy"));

        return panel;
    }

    /**
     * Creates a single legend row with a colour swatch and label.
     */
    private JPanel createLegendItem(Color color, String text) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        row.setBackground(DARKER_BG);

        JLabel swatch = new JLabel("  ");
        swatch.setOpaque(true);
        swatch.setBackground(color);
        swatch.setPreferredSize(new Dimension(14, 14));
        swatch.setBorder(BorderFactory.createLineBorder(new Color(80, 80, 90)));

        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.PLAIN, 11));
        label.setForeground(new Color(180, 180, 190));

        row.add(swatch);
        row.add(label);
        return row;
    }

    /**
     * Generates a new random dungeon map and updates the display.
     */
    private void generateNewMap() {
        GameMap map = director.construct();
        mapPanel.setMap(map);

        // Count tiles for status
        int rooms = 0, treasures = 0, enemies = 0;
        for (int y = 0; y < map.getHeight(); y++) {
            for (int x = 0; x < map.getWidth(); x++) {
                com.example.map.Tile tile = map.getTile(x, y);
                if (tile instanceof com.example.map.FloorTile)
                    rooms++;
                else if (tile instanceof com.example.map.TreasureTile)
                    treasures++;
                else if (tile instanceof com.example.map.EnemyTile)
                    enemies++;
            }
        }
        statusLabel.setText(String.format(
                "  Map generated  |  Floor tiles: %d  |  Treasures: %d  |  Enemies: %d",
                rooms, treasures, enemies));
    }

    /**
     * Convenience method to launch the window on the EDT.
     */
    public static void launch() {
        SwingUtilities.invokeLater(() -> {
            try {
                javax.swing.UIManager.setLookAndFeel(
                        javax.swing.UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            GameWindow window = new GameWindow();
            window.setVisible(true);
        });
    }
}
