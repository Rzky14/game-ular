import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.*;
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
    private int delay = 100;
    private final int MIN_DELAY = 50;
    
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
    private int highScore = 0;
    private int level = 1;
    private final String HIGH_SCORE_FILE = "highscore.dat";
    
    /**
     * Constructor GamePanel
     */
    public GamePanel() {
        this.setPreferredSize(new Dimension(PANEL_WIDTH, PANEL_HEIGHT));
        this.setBackground(Color.BLACK);
        this.setFocusable(true);
        this.addKeyListener(new MyKeyAdapter());
        loadHighScore();
        startGame();
    }
    
    /**
     * Memulai game
     */
    public void startGame() {
        newFood();
        running = true;
        timer = new Timer(delay, this);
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
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // Menggambar makanan dengan efek berkilau
            g2d.setColor(new Color(255, 0, 0));
            g2d.fillOval(foodX, foodY, UNIT_SIZE, UNIT_SIZE);
            g2d.setColor(new Color(255, 100, 100));
            g2d.fillOval(foodX + 5, foodY + 5, UNIT_SIZE - 10, UNIT_SIZE - 10);
            
            // Menggambar ular dengan gradient
            for (int i = 0; i < bodyParts; i++) {
                if (i == 0) {
                    // Kepala ular dengan warna terang
                    g2d.setColor(new Color(0, 255, 0));
                    g2d.fillRoundRect(x[i], y[i], UNIT_SIZE, UNIT_SIZE, 10, 10);
                    // Mata ular
                    g2d.setColor(Color.WHITE);
                    g2d.fillOval(x[i] + 5, y[i] + 5, 5, 5);
                    g2d.fillOval(x[i] + 15, y[i] + 5, 5, 5);
                    g2d.setColor(Color.BLACK);
                    g2d.fillOval(x[i] + 7, y[i] + 7, 2, 2);
                    g2d.fillOval(x[i] + 17, y[i] + 7, 2, 2);
                } else {
                    // Tubuh ular dengan gradient dari terang ke gelap
                    int green = Math.max(100, 255 - (i * 5));
                    g2d.setColor(new Color(0, green, 0));
                    g2d.fillRoundRect(x[i], y[i], UNIT_SIZE, UNIT_SIZE, 8, 8);
                }
            }
            
            // Panel info di bagian atas
            g2d.setColor(new Color(50, 50, 50, 200));
            g2d.fillRect(0, 0, PANEL_WIDTH, 40);
            
            // Menampilkan skor
            g2d.setColor(Color.YELLOW);
            g2d.setFont(new Font("Arial", Font.BOLD, 20));
            g2d.drawString("Skor: " + foodEaten, 20, 28);
            
            // Menampilkan level
            g2d.setColor(Color.CYAN);
            g2d.drawString("Level: " + level, 200, 28);
            
            // Menampilkan high score
            g2d.setColor(Color.ORANGE);
            g2d.drawString("High Score: " + highScore, 370, 28);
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
            
            // Tingkatkan level setiap 5 makanan
            if (foodEaten % 5 == 0) {
                level++;
                // Tingkatkan kecepatan game
                if (delay > MIN_DELAY) {
                    delay = Math.max(MIN_DELAY, delay - 5);
                    timer.setDelay(delay);
                }
            }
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
        if (y[0] < 40) { // Hindari info panel
            running = false;
        }
        
        // Cek apakah kepala menabrak dinding bawah
        if (y[0] >= PANEL_HEIGHT) {
            running = false;
        }
        
        if (!running) {
            timer.stop();
            // Update high score jika diperlukan
            if (foodEaten > highScore) {
                highScore = foodEaten;
                saveHighScore();
            }
        }
    }
    
    /**
     * Menampilkan layar game over
     */
    public void gameOver(Graphics g) {
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Background semi-transparan
        g2d.setColor(new Color(0, 0, 0, 200));
        g2d.fillRect(0, 0, PANEL_WIDTH, PANEL_HEIGHT);
        
        // Menampilkan teks Game Over dengan shadow
        g2d.setFont(new Font("Arial", Font.BOLD, 75));
        FontMetrics metrics2 = getFontMetrics(g2d.getFont());
        // Shadow
        g2d.setColor(new Color(100, 0, 0));
        g2d.drawString("GAME OVER", (PANEL_WIDTH - metrics2.stringWidth("GAME OVER")) / 2 + 3, PANEL_HEIGHT / 2 - 97);
        // Text utama
        g2d.setColor(Color.RED);
        g2d.drawString("GAME OVER", (PANEL_WIDTH - metrics2.stringWidth("GAME OVER")) / 2, PANEL_HEIGHT / 2 - 100);
        
        // Menampilkan skor akhir
        g2d.setColor(Color.YELLOW);
        g2d.setFont(new Font("Arial", Font.BOLD, 35));
        FontMetrics metrics1 = getFontMetrics(g2d.getFont());
        g2d.drawString("Skor Anda: " + foodEaten, (PANEL_WIDTH - metrics1.stringWidth("Skor Anda: " + foodEaten)) / 2, PANEL_HEIGHT / 2 - 20);
        
        // Menampilkan level
        g2d.setColor(Color.CYAN);
        g2d.drawString("Level: " + level, (PANEL_WIDTH - metrics1.stringWidth("Level: " + level)) / 2, PANEL_HEIGHT / 2 + 20);
        
        // Menampilkan high score
        if (foodEaten >= highScore) {
            g2d.setColor(Color.ORANGE);
            g2d.setFont(new Font("Arial", Font.BOLD, 30));
            FontMetrics metrics4 = getFontMetrics(g2d.getFont());
            g2d.drawString("🏆 NEW HIGH SCORE! 🏆", (PANEL_WIDTH - metrics4.stringWidth("🏆 NEW HIGH SCORE! 🏆")) / 2, PANEL_HEIGHT / 2 + 60);
        } else {
            g2d.setColor(Color.ORANGE);
            g2d.setFont(new Font("Arial", Font.BOLD, 25));
            FontMetrics metrics4 = getFontMetrics(g2d.getFont());
            g2d.drawString("High Score: " + highScore, (PANEL_WIDTH - metrics4.stringWidth("High Score: " + highScore)) / 2, PANEL_HEIGHT / 2 + 60);
        }
        
        // Instruksi restart
        g2d.setColor(Color.WHITE);
        g2d.setFont(new Font("Arial", Font.BOLD, 22));
        FontMetrics metrics3 = getFontMetrics(g2d.getFont());
        g2d.drawString("Tekan SPACE untuk main lagi", (PANEL_WIDTH - metrics3.stringWidth("Tekan SPACE untuk main lagi")) / 2, PANEL_HEIGHT / 2 + 120);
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
                        level = 1;
                        delay = 100;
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
    
    /**
     * Load high score dari file
     */
    private void loadHighScore() {
        try (BufferedReader reader = new BufferedReader(new FileReader(HIGH_SCORE_FILE))) {
            String line = reader.readLine();
            if (line != null) {
                highScore = Integer.parseInt(line);
            }
        } catch (IOException | NumberFormatException e) {
            highScore = 0;
        }
    }
    
    /**
     * Simpan high score ke file
     */
    private void saveHighScore() {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(HIGH_SCORE_FILE))) {
            writer.write(String.valueOf(highScore));
        } catch (IOException e) {
            System.err.println("Error saving high score: " + e.getMessage());
        }
    }
}
