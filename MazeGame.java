import javax.swing.JFrame;

public class MazeGame extends JFrame {
    public MazeGame() {
        setTitle("NEON MAZE ESCAPE");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        add(new GamePanel());
        pack();
        setLocationRelativeTo(null);
    }
}
