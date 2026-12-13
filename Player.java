import java.awt.Point;

public class Player {
    private int x;
    private int y;

    public Player(int startX, int startY) {
        x = startX;
        y = startY;
    }

    public int getX() { return x; }
    public int getY() { return y; }

    public void move(int dx, int dy, Maze maze) {
        int nextX = x + dx;
        int nextY = y + dy;
        if (maze.isWalkable(nextX, nextY)) {
            x = nextX;
            y = nextY;
        }
    }

    public Point getPosition() {
        return new Point(x, y);
    }
}
