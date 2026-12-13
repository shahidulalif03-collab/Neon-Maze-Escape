import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                MazeGame game = new MazeGame();
                game.setVisible(true);
            } catch (IllegalStateException exception) {
                JOptionPane.showMessageDialog(null,
                        "Unable to start the game: " + exception.getMessage(),
                        "Game Configuration Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
