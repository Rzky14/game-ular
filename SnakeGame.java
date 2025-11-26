import javax.swing.JFrame;

/**
 * Kelas utama untuk menjalankan Game Ular
 * @author Your Name
 * @version 1.0
 */
public class SnakeGame extends JFrame {
    
    public SnakeGame() {
        initUI();
    }
    
    /**
     * Inisialisasi User Interface
     */
    private void initUI() {
        add(new GamePanel());
        
        setResizable(false);
        pack();
        
        setTitle("Game Ular");
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }
    
    /**
     * Main method untuk menjalankan game
     */
    public static void main(String[] args) {
        java.awt.EventQueue.invokeLater(() -> {
            JFrame frame = new SnakeGame();
            frame.setVisible(true);
        });
    }
}
