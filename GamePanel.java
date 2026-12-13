
import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import javax.swing.AbstractAction;
import javax.swing.KeyStroke;

public class GamePanel extends JPanel {

    private static final int TILE = 42;

    private final Maze maze;
    private Player player;

    private final ArrayList<Point> keys;
    private final Set<Point> collectedKeys = new HashSet<>();

    private final Timer timer;

    private int elapsedSeconds = 0;
    private int moves = 0;

    private boolean started = false;
    private boolean paused = false;
    private boolean won = false;

    private final Color background = new Color(7, 15, 25);
    private final Color neon = new Color(40, 255, 170);

    public GamePanel() {

        maze = new Maze();

        player = new Player(
                maze.getStartX(),
                maze.getStartY());

        keys = maze.getKeys();

        setPreferredSize(new Dimension(
                maze.getColumns() * TILE,
                maze.getRows() * TILE + 92));

        setBackground(background);
        setFocusable(true);

        setupKeys();

        timer = new Timer(1000, e -> {

            if (started && !paused && !won) {
                elapsedSeconds++;
            }

            repaint();
        });

        timer.start();
    }

    // KEYBOARD CONTROLS
    private void setupKeys() {

        // WASD controls
        bind(KeyEvent.VK_W, "up", 0, -1);
        bind(KeyEvent.VK_S, "down", 0, 1);
        bind(KeyEvent.VK_A, "left", -1, 0);
        bind(KeyEvent.VK_D, "right", 1, 0);

        // Arrow key controls
        bind(KeyEvent.VK_UP, "arrowUp", 0, -1);
        bind(KeyEvent.VK_DOWN, "arrowDown", 0, 1);
        bind(KeyEvent.VK_LEFT, "arrowLeft", -1, 0);
        bind(KeyEvent.VK_RIGHT, "arrowRight", 1, 0);

        // Pause / Resume
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0),
                "pause");

        getActionMap().put("pause", new AbstractAction() {

            @Override
            public void actionPerformed(ActionEvent e) {

                if (started && !won) {
                    paused = !paused;
                }

                repaint();
            }
        });

        // Restart
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0),
                "restart");

        getActionMap().put("restart", new AbstractAction() {

            @Override
            public void actionPerformed(ActionEvent e) {
                restartGame();
            }
        });
    }

    // BIND MOVEMENT KEYS
    private void bind(int keyCode, String name, int dx, int dy) {

        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(
                KeyStroke.getKeyStroke(keyCode, 0),
                name);

        getActionMap().put(name, new AbstractAction() {

            @Override
            public void actionPerformed(ActionEvent e) {
                movePlayer(dx, dy);
            }
        });
    }

    // PLAYER MOVEMENT
    private void movePlayer(int dx, int dy) {

        if (won || paused) {
            return;
        }

        started = true;

        int oldX = player.getX();
        int oldY = player.getY();

        player.move(dx, dy, maze);

        // Count successful movements only
        if (oldX != player.getX() || oldY != player.getY()) {
            moves++;
        }

        // Check key collection
        Point position = player.getPosition();

        for (Point key : keys) {

            if (position.equals(key)) {
                collectedKeys.add(key);
            }
        }

        // Check exit condition
        if (collectedKeys.size() == keys.size()
                && position.equals(maze.getExit())) {

            won = true;
        }

        repaint();
    }

    // RESTART GAME
    private void restartGame() {

        player = new Player(
                maze.getStartX(),
                maze.getStartY());

        collectedKeys.clear();

        elapsedSeconds = 0;
        moves = 0;

        started = false;
        paused = false;
        won = false;

        repaint();
    }

    // DRAW GAME
    @Override
    protected void paintComponent(Graphics graphics) {

        super.paintComponent(graphics);

        Graphics2D g = (Graphics2D) graphics.create();

        g.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        drawMaze(g);
        drawHUD(g);

        if (!started) {

            drawOverlay(
                    g,
                    "FIND BOTH KEYS",
                    "Use ARROW KEYS or WASD | Collect 2 keys | Reach the exit");
        }

        if (paused) {

            drawOverlay(
                    g,
                    "PAUSED",
                    "Press SPACE to continue");
        }

        if (won) {

            drawOverlay(
                    g,
                    "YOU ESCAPED!",
                    "Time: " + elapsedSeconds +
                            "s   Moves: " + moves +
                            "   |   Press ENTER to play again");
        }

        g.dispose();
    }

    // DRAW MAZE
    private void drawMaze(Graphics2D g) {

        for (int y = 0; y < maze.getRows(); y++) {

            for (int x = 0; x < maze.getColumns(); x++) {

                int px = x * TILE;
                int py = y * TILE;

                if (!maze.isWalkable(x, y)) {

                    // Wall
                    g.setColor(new Color(15, 48, 58));

                    g.fillRoundRect(
                            px + 2, py + 2,
                            TILE - 4, TILE - 4,
                            8, 8);

                    g.setColor(new Color(20, 115, 105));
                    g.setStroke(new BasicStroke(1.2f));

                    g.drawRoundRect(
                            px + 3, py + 3,
                            TILE - 6, TILE - 6,
                            8, 8);

                } else {

                    // Walkable path
                    g.setColor(new Color(10, 24, 35));

                    g.fillRect(px, py, TILE, TILE);

                    g.setColor(new Color(19, 43, 53));

                    g.drawRect(px, py, TILE, TILE);
                }
            }
        }

        // DRAW KEYS
        for (Point key : keys) {

            if (!collectedKeys.contains(key)) {

                int cx = key.x * TILE + TILE / 2;
                int cy = key.y * TILE + TILE / 2;

                g.setColor(new Color(255, 210, 65));

                g.fillOval(
                        cx - 8, cy - 8,
                        16, 16);

                g.setColor(new Color(255, 245, 170));

                g.drawOval(
                        cx - 8, cy - 8,
                        16, 16);
            }
        }

        // DRAW EXIT
        Point exit = maze.getExit();

        if (collectedKeys.size() == keys.size()) {
            g.setColor(neon);
        } else {
            g.setColor(new Color(90, 100, 110));
        }

        g.setStroke(new BasicStroke(3f));

        g.drawRoundRect(
                exit.x * TILE + 9,
                exit.y * TILE + 7,
                TILE - 18,
                TILE - 14,
                7, 7);

        g.drawLine(
                exit.x * TILE + 15,
                exit.y * TILE + 7,
                exit.x * TILE + 15,
                exit.y * TILE + TILE - 7);

        // DRAW PLAYER
        int playerX = player.getX() * TILE;
        int playerY = player.getY() * TILE;

        g.setColor(new Color(40, 255, 170, 65));

        g.fillOval(
                playerX + 3,
                playerY + 3,
                TILE - 6,
                TILE - 6);

        g.setColor(neon);

        g.fillOval(
                playerX + 10,
                playerY + 10,
                TILE - 20,
                TILE - 20);

        // Player eyes
        g.setColor(Color.WHITE);

        g.fillOval(playerX + 16, playerY + 15, 4, 4);
        g.fillOval(playerX + 24, playerY + 15, 4, 4);
    }

    // DRAW HUD
    private void drawHUD(Graphics2D g) {

        int top = maze.getRows() * TILE;

        g.setColor(new Color(5, 12, 20));

        g.fillRect(
                0, top,
                getWidth(), 92);

        g.setFont(
                new Font("Consolas", Font.BOLD, 17));

        g.setColor(neon);

        g.drawString(
                "NEON MAZE ESCAPE",
                18, top + 27);

        g.setFont(
                new Font("Consolas", Font.PLAIN, 14));

        g.setColor(Color.WHITE);

        g.drawString(
                "KEYS: " + collectedKeys.size() + "/" + keys.size(),
                18, top + 55);

        g.drawString(
                "TIME: " + elapsedSeconds + "s",
                145, top + 55);

        g.drawString(
                "MOVES: " + moves,
                260, top + 55);

        g.setColor(new Color(150, 180, 190));

        g.drawString(
                "SPACE: Pause     ENTER: Restart",
                18, top + 78);
    }

    // DRAW OVERLAY
    private void drawOverlay(
            Graphics2D g,
            String title,
            String subtitle) {

        int w = 520;
        int h = 112;

        int x = (getWidth() - w) / 2;

        int y = (maze.getRows() * TILE - h) / 2;

        g.setColor(new Color(3, 10, 17, 225));

        g.fillRoundRect(
                x, y, w, h,
                18, 18);

        g.setColor(neon);

        g.setStroke(new BasicStroke(2f));

        g.drawRoundRect(
                x, y, w, h,
                18, 18);

        g.setFont(
                new Font("Consolas", Font.BOLD, 25));

        g.drawString(
                title,
                x + 22, y + 40);

        g.setFont(
                new Font("Consolas", Font.PLAIN, 12));

        g.setColor(Color.WHITE);

        g.drawString(
                subtitle,
                x + 22, y + 72);
    }
}
