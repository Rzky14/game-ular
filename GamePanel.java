import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import javax.swing.JPanel;
import javax.swing.Timer;

/**
 * Panel game yang menangani logika dan rendering Game Ular
 */
public class GamePanel extends JPanel implements ActionListener {
    
    // Konstanta ukuran panel
    private final int PANEL_WIDTH = 600;
    private final int PANEL_HEIGHT = 600;
    private final int UNIT_SIZE = 25;
    private final int GAME_UNITS = (PANEL_WIDTH * PANEL_HEIGHT) / (UNIT_SIZE * UNIT_SIZE);
    private final int DELAY = 100;
    
    // Array untuk menyimpan koordinat tubuh ular
    private final int[] x = new int[GAME_UNITS];
    private final int[] y = new int[GAME_UNITS];
    
    // Variabel game
    private int bodyParts = 6;
    private int foodEaten = 0;
    private int foodX;
    private int foodY;
    private char direction = 'R'; // R=Right, L=Left, U=Up, D=Down
    private boolean running = false;
    private Timer timer;
    
    /**
     * Constructor GamePanel
     */
    public GamePanel() {
        this.setPreferredSize(new Dimension(PANEL_WIDTH, PANEL_HEIGHT));
        this.setBackground(Color.BLACK);
        this.setFocusable(true);
        this.addKeyListener(new MyKeyAdapter());
        startGame();
    }
    
    /**
     * Memulai game
     */
    public void startGame() {
        newFood();
        running = true;
        timer = new Timer(DELAY, this);
        timer.start();
    }
    
    /**
     * Menggambar komponen game
     */
    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }
    
    /**
     * Menggambar ular, makanan, dan skor
     */
    public void draw(Graphics g) {
        if (running) {
            // Menggambar grid (opsional)
            /*
            g.setColor(Color.DARK_GRAY);
            for (int i = 0; i < PANEL_HEIGHT / UNIT_SIZE; i++) {
                g.drawLine(i * UNIT_SIZE, 0, i * UNIT_SIZE, PANEL_HEIGHT);
                g.drawLine(0, i * UNIT_SIZE, PANEL_WIDTH, i * UNIT_SIZE);
            }
            */
            
            // Menggambar makanan
            g.setColor(Color.RED);
            g.fillOval(foodX, foodY, UNIT_SIZE, UNIT_SIZE);
            
            // Menggambar ular
            for (int i = 0; i < bodyParts; i++) {
                if (i == 0) {
                    // Kepala ular
                    g.setColor(Color.GREEN);
                    g.fillRect(x[i], y[i], UNIT_SIZE, UNIT_SIZE);
                } else {
                    // Tubuh ular
                    g.setColor(new Color(45, 180, 0));
                    g.fillRect(x[i], y[i], UNIT_SIZE, UNIT_SIZE);
                }
            }
            
            // Menampilkan skor
            g.setColor(Color.WHITE);
            g.setFont(new Font("Ink Free", Font.BOLD, 30));
            FontMetrics metrics = getFontMetrics(g.getFont());
            g.drawString("Skor: " + foodEaten, (PANEL_WIDTH - metrics.stringWidth("Skor: " + foodEaten)) / 2, g.getFont().getSize());
        } else {
            gameOver(g);
        }
    }
    
    /**
     * Membuat makanan baru di posisi random
     */
    public void newFood() {
        foodX = (int)(Math.random() * (PANEL_WIDTH / UNIT_SIZE)) * UNIT_SIZE;
        foodY = (int)(Math.random() * (PANEL_HEIGHT / UNIT_SIZE)) * UNIT_SIZE;
    }
    
    /**
     * Menggerakkan ular
     */
    public void move() {
        // Menggeser tubuh ular
        for (int i = bodyParts; i > 0; i--) {
            x[i] = x[i - 1];
            y[i] = y[i - 1];
        }
        
        // Menggerakkan kepala berdasarkan arah
        switch(direction) {
            case 'U':
                y[0] = y[0] - UNIT_SIZE;
                break;
            case 'D':
                y[0] = y[0] + UNIT_SIZE;
                break;
            case 'L':
                x[0] = x[0] - UNIT_SIZE;
                break;
            case 'R':
                x[0] = x[0] + UNIT_SIZE;
                break;
        }
    }
    
    /**
     * Memeriksa apakah ular memakan makanan
     */
    public void checkFood() {
        if ((x[0] == foodX) && (y[0] == foodY)) {
            bodyParts++;
            foodEaten++;
            newFood();
        }
    }
    
    /**
     * Memeriksa tabrakan dengan dinding atau tubuh sendiri
     */
    public void checkCollisions() {
        // Cek apakah kepala menabrak tubuh
        for (int i = bodyParts; i > 0; i--) {
            if ((x[0] == x[i]) && (y[0] == y[i])) {
                running = false;
            }
        }
        
        // Cek apakah kepala menabrak dinding kiri
        if (x[0] < 0) {
            running = false;
        }
        
        // Cek apakah kepala menabrak dinding kanan
        if (x[0] >= PANEL_WIDTH) {
            running = false;
        }
        
        // Cek apakah kepala menabrak dinding atas
        if (y[0] < 0) {
            running = false;
        }
        
        // Cek apakah kepala menabrak dinding bawah
        if (y[0] >= PANEL_HEIGHT) {
            running = false;
        }
        
        if (!running) {
            timer.stop();
        }
    }
    
    /**
     * Menampilkan layar game over
     */
    public void gameOver(Graphics g) {
        // Menampilkan skor akhir
        g.setColor(Color.RED);
        g.setFont(new Font("Ink Free", Font.BOLD, 40));
        FontMetrics metrics1 = getFontMetrics(g.getFont());
        g.drawString("Skor Akhir: " + foodEaten, (PANEL_WIDTH - metrics1.stringWidth("Skor Akhir: " + foodEaten)) / 2, PANEL_HEIGHT / 2);
        
        // Menampilkan teks Game Over
        g.setColor(Color.RED);
        g.setFont(new Font("Ink Free", Font.BOLD, 75));
        FontMetrics metrics2 = getFontMetrics(g.getFont());
        g.drawString("Game Over", (PANEL_WIDTH - metrics2.stringWidth("Game Over")) / 2, PANEL_HEIGHT / 2 - 50);
        
        // Instruksi restart
        g.setColor(Color.WHITE);
        g.setFont(new Font("Ink Free", Font.BOLD, 20));
        FontMetrics metrics3 = getFontMetrics(g.getFont());
        g.drawString("Tekan SPACE untuk main lagi", (PANEL_WIDTH - metrics3.stringWidth("Tekan SPACE untuk main lagi")) / 2, PANEL_HEIGHT / 2 + 50);
    }
    
    /**
     * Action yang dipanggil setiap tick timer
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        if (running) {
            move();
            checkFood();
            checkCollisions();
        }
        repaint();
    }
    
    /**
     * Inner class untuk menangani input keyboard
     */
    public class MyKeyAdapter extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            switch(e.getKeyCode()) {
                case KeyEvent.VK_LEFT:
                    if (direction != 'R') {
                        direction = 'L';
                    }
                    break;
                case KeyEvent.VK_RIGHT:
                    if (direction != 'L') {
                        direction = 'R';
                    }
                    break;
                case KeyEvent.VK_UP:
                    if (direction != 'D') {
                        direction = 'U';
                    }
                    break;
                case KeyEvent.VK_DOWN:
                    if (direction != 'U') {
                        direction = 'D';
                    }
                    break;
                case KeyEvent.VK_SPACE:
                    if (!running) {
                        // Restart game
                        bodyParts = 6;
                        foodEaten = 0;
                        direction = 'R';
                        for (int i = 0; i < bodyParts; i++) {
                            x[i] = 0;
                            y[i] = 0;
                        }
                        startGame();
                    }
                    break;
            }
        }
    }
}
