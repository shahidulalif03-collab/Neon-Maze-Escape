import java.awt.Point;
import java.util.ArrayList;

public class Maze {
    private final String[] layout = {
        "###############",
        "#P....#.......#",
        "#.##..#.###.#.#",
        "#....##...#...#",
        "###.####..###.#",
        "#...#....#....#",
        "#.#.#.##.#.##.#",
        "#.#...##......#",
        "#.#####.####..#",
        "#.............#",
        "###############"
    };
    private final ArrayList<Point> keys = new ArrayList<>();
    private final Point exit = new Point(13, 9);
    private final int startX = 1;
    private final int startY = 1;

    public Maze() {
        validateLayout();
        keys.add(new Point(3, 3));
        keys.add(new Point(11, 7));
    }

    private void validateLayout() {
        int expectedColumns = layout[0].length();
        for (String row : layout) {
            if (row.length() != expectedColumns) {
                throw new IllegalStateException("Maze rows must have equal length.");
            }
        }
        if (!isWalkable(startX, startY) || !isWalkable(exit.x, exit.y)) {
            throw new IllegalStateException("The maze start and exit must be on walkable tiles.");
        }
    }

    public int getRows() { return layout.length; }
    public int getColumns() { return layout[0].length(); }
    public int getStartX() { return startX; }
    public int getStartY() { return startY; }
    public Point getExit() { return new Point(exit); }

    public boolean isWalkable(int x, int y) {
        return y >= 0 && y < layout.length && x >= 0 && x < layout[y].length()
                && layout[y].charAt(x) != '#';
    }

    public ArrayList<Point> getKeys() {
        return new ArrayList<>(keys);
    }
}
