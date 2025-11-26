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
    
    // Variabel untuk animasi
    private int animationTick = 0;
    private boolean foodPulse = false;
    private java.util.List<StarParticle> stars = new java.util.ArrayList<>();
    private java.util.List<Particle> particles = new java.util.ArrayList<>();
    
    /**
     * Constructor GamePanel
     */
    public GamePanel() {
        this.setPreferredSize(new Dimension(PANEL_WIDTH, PANEL_HEIGHT));
        this.setBackground(Color.BLACK);
        this.setFocusable(true);
        this.addKeyListener(new MyKeyAdapter());
        loadHighScore();
        initStars();
        // Set posisi awal ular di tengah, aligned dengan grid 25x25
        x[0] = 12 * UNIT_SIZE; // 300
        y[0] = 12 * UNIT_SIZE; // 300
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
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        // Background gradient cantik
        drawGradientBackground(g2d);
        draw(g);
    }
    
    /**
     * Menggambar background gradient dengan bintang dan grid
     */
    private void drawGradientBackground(Graphics2D g2d) {
        // Gradient background dinamis berdasarkan level dengan tema warna berbeda
        Color color1, color2, accentColor;
        if (level >= 15) {
            // Purple nebula
            color1 = new Color(40, 0, 60);
            color2 = new Color(10, 0, 25);
            accentColor = new Color(120, 0, 180, 30);
        } else if (level >= 10) {
            // Deep blue
            color1 = new Color(0, 20, 60);
            color2 = new Color(0, 5, 30);
            accentColor = new Color(0, 100, 200, 30);
        } else if (level >= 5) {
            // Ocean teal
            color1 = new Color(0, 30, 50);
            color2 = new Color(0, 10, 20);
            accentColor = new Color(0, 150, 150, 30);
        } else {
            // Dark space
            color1 = new Color(15, 15, 40);
            color2 = new Color(5, 5, 15);
            accentColor = new Color(50, 50, 100, 30);
        }
        
        // Base gradient
        java.awt.GradientPaint gradient = new java.awt.GradientPaint(
            0, 0, color1, 0, PANEL_HEIGHT, color2
        );
        g2d.setPaint(gradient);
        g2d.fillRect(0, 0, PANEL_WIDTH, PANEL_HEIGHT);
        
        // Nebula clouds effect
        for (int i = 0; i < 3; i++) {
            int cloudX = (int)(Math.sin(animationTick * 0.01 + i) * 100) + 200;
            int cloudY = 150 + i * 150;
            java.awt.RadialGradientPaint cloudGradient = new java.awt.RadialGradientPaint(
                cloudX, cloudY, 180,
                new float[]{0.0f, 0.7f, 1.0f},
                new Color[]{accentColor, new Color(accentColor.getRed(), accentColor.getGreen(), accentColor.getBlue(), 10), new Color(0, 0, 0, 0)}
            );
            g2d.setPaint(cloudGradient);
            g2d.fillRect(0, 0, PANEL_WIDTH, PANEL_HEIGHT);
        }
        
        // Subtle grid pattern
        g2d.setColor(new Color(255, 255, 255, 15));
        for (int i = 0; i < PANEL_WIDTH; i += UNIT_SIZE) {
            g2d.drawLine(i, 0, i, PANEL_HEIGHT);
        }
        for (int i = 0; i < PANEL_HEIGHT; i += UNIT_SIZE) {
            g2d.drawLine(0, i, PANEL_WIDTH, i);
        }
        
        // Gambar bintang dengan efek twinkle
        updateStars();
        for (StarParticle star : stars) {
            star.draw(g2d);
        }
        
        // Gambar partikel efek makan
        java.util.Iterator<Particle> iterator = particles.iterator();
        while (iterator.hasNext()) {
            Particle p = iterator.next();
            p.update();
            if (p.isDead()) {
                iterator.remove();
            } else {
                p.draw(g2d);
            }
        }
    }
    
    /**
     * Inisialisasi bintang background
     */
    private void initStars() {
        for (int i = 0; i < 100; i++) {
            stars.add(new StarParticle());
        }
    }
    
    /**
     * Update posisi dan brightness bintang
     */
    private void updateStars() {
        for (StarParticle star : stars) {
            star.update();
        }
    }
    
    /**
     * Menggambar ular, makanan, dan skor
     */
    public void draw(Graphics g) {
        if (running) {
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            
            // Menggambar makanan dengan efek glow multi-layer dan animasi
            animationTick++;
            float pulseScale = 1.0f + (float)Math.sin(animationTick * 0.1) * 0.15f;
            
            // Outer glow (paling besar dan transparan)
            g2d.setColor(new Color(255, 0, 0, 50));
            int glowSize = (int)(UNIT_SIZE * 1.5 * pulseScale);
            g2d.fillOval(foodX - (glowSize - UNIT_SIZE)/2, foodY - (glowSize - UNIT_SIZE)/2, glowSize, glowSize);
            
            // Middle glow
            g2d.setColor(new Color(255, 50, 0, 100));
            int midSize = (int)(UNIT_SIZE * 1.2 * pulseScale);
            g2d.fillOval(foodX - (midSize - UNIT_SIZE)/2, foodY - (midSize - UNIT_SIZE)/2, midSize, midSize);
            
            // Main body dengan gradient radial effect
            java.awt.RadialGradientPaint radialPaint = new java.awt.RadialGradientPaint(
                foodX + UNIT_SIZE/2, foodY + UNIT_SIZE/2, UNIT_SIZE/2,
                new float[]{0.0f, 0.6f, 1.0f},
                new Color[]{new Color(255, 255, 150), new Color(255, 100, 0), new Color(200, 0, 0)}
            );
            g2d.setPaint(radialPaint);
            g2d.fillOval(foodX, foodY, UNIT_SIZE, UNIT_SIZE);
            
            // Highlight untuk efek 3D
            g2d.setColor(new Color(255, 255, 255, 180));
            g2d.fillOval(foodX + 6, foodY + 4, 8, 8);
            
            // Menggambar ular dengan efek 3D dan scales
            for (int i = 0; i < bodyParts; i++) {
                if (i == 0) {
                    // Shadow untuk kepala
                    g2d.setColor(new Color(0, 0, 0, 100));
                    g2d.fillRoundRect(x[i] + 2, y[i] + 2, UNIT_SIZE, UNIT_SIZE, 12, 12);
                    
                    // Gradient untuk kepala ular (3D effect)
                    java.awt.GradientPaint headGradient = new java.awt.GradientPaint(
                        x[i], y[i], new Color(0, 255, 100),
                        x[i], y[i] + UNIT_SIZE, new Color(0, 180, 50)
                    );
                    g2d.setPaint(headGradient);
                    g2d.fillRoundRect(x[i], y[i], UNIT_SIZE, UNIT_SIZE, 12, 12);
                    
                    // Outline untuk kepala
                    g2d.setColor(new Color(0, 100, 0));
                    g2d.setStroke(new java.awt.BasicStroke(2));
                    g2d.drawRoundRect(x[i], y[i], UNIT_SIZE, UNIT_SIZE, 12, 12);
                    
                    // Mata ular dengan detail lebih bagus
                    int eyeOffset = direction == 'L' ? 3 : direction == 'R' ? 5 : 5;
                    int eyeY = direction == 'U' ? y[i] + 5 : direction == 'D' ? y[i] + 15 : y[i] + 7;
                    
                    // Mata putih
                    g2d.setColor(Color.WHITE);
                    g2d.fillOval(x[i] + eyeOffset, eyeY, 8, 8);
                    g2d.fillOval(x[i] + eyeOffset + 10, eyeY, 8, 8);
                    
                    // Pupil hitam
                    g2d.setColor(Color.BLACK);
                    g2d.fillOval(x[i] + eyeOffset + 2, eyeY + 2, 4, 4);
                    g2d.fillOval(x[i] + eyeOffset + 12, eyeY + 2, 4, 4);
                    
                    // Highlight mata (refleksi cahaya)
                    g2d.setColor(new Color(255, 255, 255, 200));
                    g2d.fillOval(x[i] + eyeOffset + 1, eyeY + 1, 2, 2);
                    g2d.fillOval(x[i] + eyeOffset + 11, eyeY + 1, 2, 2);
                } else {
                    // Shadow untuk tubuh
                    g2d.setColor(new Color(0, 0, 0, 80));
                    g2d.fillRoundRect(x[i] + 2, y[i] + 2, UNIT_SIZE, UNIT_SIZE, 10, 10);
                    
                    // Gradient untuk tubuh ular dengan fade effect
                    int green = Math.max(120, 255 - (i * 4));
                    int darkGreen = Math.max(60, 180 - (i * 4));
                    java.awt.GradientPaint bodyGradient = new java.awt.GradientPaint(
                        x[i], y[i], new Color(0, green, 30),
                        x[i], y[i] + UNIT_SIZE, new Color(0, darkGreen, 10)
                    );
                    g2d.setPaint(bodyGradient);
                    g2d.fillRoundRect(x[i], y[i], UNIT_SIZE, UNIT_SIZE, 10, 10);
                    
                    // Scales pattern (sisik ular)
                    if (i % 2 == 0) {
                        g2d.setColor(new Color(0, Math.min(255, green + 20), 40, 100));
                        g2d.fillOval(x[i] + 5, y[i] + 5, 6, 6);
                        g2d.fillOval(x[i] + 14, y[i] + 5, 6, 6);
                        g2d.fillOval(x[i] + 5, y[i] + 14, 6, 6);
                        g2d.fillOval(x[i] + 14, y[i] + 14, 6, 6);
                    }
                    
                    // Outline untuk tubuh
                    g2d.setColor(new Color(0, Math.max(50, darkGreen - 30), 0));
                    g2d.setStroke(new java.awt.BasicStroke(1.5f));
                    g2d.drawRoundRect(x[i], y[i], UNIT_SIZE, UNIT_SIZE, 10, 10);
                }
            }
            g2d.setStroke(new java.awt.BasicStroke(1));
            
            // Panel info dengan glass effect
            java.awt.GradientPaint panelGradient = new java.awt.GradientPaint(
                0, 0, new Color(30, 30, 60, 220),
                0, 40, new Color(10, 10, 30, 200)
            );
            g2d.setPaint(panelGradient);
            g2d.fillRoundRect(5, 5, PANEL_WIDTH - 10, 35, 15, 15);
            
            // Neon border untuk panel
            g2d.setColor(new Color(0, 200, 255, 150));
            g2d.setStroke(new java.awt.BasicStroke(2));
            g2d.drawRoundRect(5, 5, PANEL_WIDTH - 10, 35, 15, 15);
            
            // Inner glow
            g2d.setColor(new Color(255, 255, 255, 30));
            g2d.fillRoundRect(7, 7, PANEL_WIDTH - 14, 8, 10, 10);
            
            // Menampilkan skor dengan glow effect
            g2d.setFont(new Font("Arial", Font.BOLD, 20));
            String scoreText = "Skor: " + foodEaten;
            // Shadow
            g2d.setColor(new Color(0, 0, 0, 150));
            g2d.drawString(scoreText, 21, 29);
            // Glow
            g2d.setColor(new Color(255, 255, 0, 100));
            g2d.drawString(scoreText, 19, 27);
            g2d.drawString(scoreText, 21, 27);
            // Main text
            g2d.setColor(new Color(255, 255, 100));
            g2d.drawString(scoreText, 20, 28);
            
            // Menampilkan level dengan glow effect
            String levelText = "Level: " + level;
            // Shadow
            g2d.setColor(new Color(0, 0, 0, 150));
            g2d.drawString(levelText, 201, 29);
            // Glow
            g2d.setColor(new Color(0, 255, 255, 100));
            g2d.drawString(levelText, 199, 27);
            g2d.drawString(levelText, 201, 27);
            // Main text
            g2d.setColor(new Color(100, 255, 255));
            g2d.drawString(levelText, 200, 28);
            
            // Menampilkan high score dengan glow effect
            String highScoreText = "High Score: " + highScore;
            // Shadow
            g2d.setColor(new Color(0, 0, 0, 150));
            g2d.drawString(highScoreText, 371, 29);
            // Glow
            g2d.setColor(new Color(255, 150, 0, 100));
            g2d.drawString(highScoreText, 369, 27);
            g2d.drawString(highScoreText, 371, 27);
            // Main text
            g2d.setColor(new Color(255, 180, 50));
            g2d.drawString(highScoreText, 370, 28);
            
            g2d.setStroke(new java.awt.BasicStroke(1));
        } else {
            gameOver(g);
        }
    }
    
    /**
     * Membuat makanan baru di posisi random
     */
    public void newFood() {
        // Grid: 24 kolom (0-23), Hindari row 0-1 (info panel area)
        int col = (int)(Math.random() * 24); // 0-23
        int row = (int)(Math.random() * 22) + 2; // 2-23 (y: 50-575)
        
        foodX = col * UNIT_SIZE;  // 0, 25, 50, ..., 575
        foodY = row * UNIT_SIZE; // 50, 75, 100, ..., 575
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
            
            // Create particle explosion effect
            for (int i = 0; i < 15; i++) {
                particles.add(new Particle(foodX + UNIT_SIZE/2, foodY + UNIT_SIZE/2));
            }
            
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
        
        // Background dengan gradient gelap
        java.awt.GradientPaint bgGradient = new java.awt.GradientPaint(
            0, 0, new Color(20, 0, 0, 230),
            0, PANEL_HEIGHT, new Color(0, 0, 0, 250)
        );
        g2d.setPaint(bgGradient);
        g2d.fillRect(0, 0, PANEL_WIDTH, PANEL_HEIGHT);
        
        // Pulse effect untuk Game Over text
        float pulse = 1.0f + (float)Math.sin(System.currentTimeMillis() * 0.003) * 0.1f;
        
        // Menampilkan teks Game Over dengan multiple shadows dan glow
        g2d.setFont(new Font("Arial", Font.BOLD, 75));
        FontMetrics metrics2 = getFontMetrics(g2d.getFont());
        String gameOverText = "GAME OVER";
        int gameOverX = (PANEL_WIDTH - metrics2.stringWidth(gameOverText)) / 2;
        int gameOverY = PANEL_HEIGHT / 2 - 100;
        
        // Outer glow (red)
        for (int i = 8; i > 0; i--) {
            g2d.setColor(new Color(255, 0, 0, 20));
            g2d.drawString(gameOverText, gameOverX - i, gameOverY - i);
            g2d.drawString(gameOverText, gameOverX + i, gameOverY - i);
            g2d.drawString(gameOverText, gameOverX - i, gameOverY + i);
            g2d.drawString(gameOverText, gameOverX + i, gameOverY + i);
        }
        
        // Multiple shadows untuk depth
        g2d.setColor(new Color(150, 0, 0, 200));
        g2d.drawString(gameOverText, gameOverX + 4, gameOverY + 4);
        g2d.setColor(new Color(100, 0, 0, 150));
        g2d.drawString(gameOverText, gameOverX + 2, gameOverY + 2);
        
        // Main text dengan gradient
        java.awt.GradientPaint textGradient = new java.awt.GradientPaint(
            gameOverX, gameOverY - 50, new Color(255, 100, 100),
            gameOverX, gameOverY + 20, new Color(200, 0, 0)
        );
        g2d.setPaint(textGradient);
        g2d.drawString(gameOverText, gameOverX, gameOverY);
        
        // Box untuk stats dengan glass effect
        g2d.setColor(new Color(255, 255, 255, 20));
        g2d.fillRoundRect(100, PANEL_HEIGHT / 2 - 50, 400, 150, 20, 20);
        g2d.setColor(new Color(100, 200, 255, 100));
        g2d.setStroke(new java.awt.BasicStroke(3));
        g2d.drawRoundRect(100, PANEL_HEIGHT / 2 - 50, 400, 150, 20, 20);
        
        // Menampilkan skor akhir dengan glow
        g2d.setFont(new Font("Arial", Font.BOLD, 35));
        FontMetrics metrics1 = getFontMetrics(g2d.getFont());
        String scoreText = "Skor Anda: " + foodEaten;
        int scoreX = (PANEL_WIDTH - metrics1.stringWidth(scoreText)) / 2;
        
        // Glow untuk skor
        g2d.setColor(new Color(255, 255, 0, 100));
        g2d.drawString(scoreText, scoreX - 1, PANEL_HEIGHT / 2 - 19);
        g2d.drawString(scoreText, scoreX + 1, PANEL_HEIGHT / 2 - 19);
        // Main text
        java.awt.GradientPaint scoreGradient = new java.awt.GradientPaint(
            scoreX, PANEL_HEIGHT / 2 - 40, new Color(255, 255, 150),
            scoreX, PANEL_HEIGHT / 2, new Color(255, 200, 0)
        );
        g2d.setPaint(scoreGradient);
        g2d.drawString(scoreText, scoreX, PANEL_HEIGHT / 2 - 20);
        
        // Menampilkan level dengan glow
        String levelText = "Level: " + level;
        int levelX = (PANEL_WIDTH - metrics1.stringWidth(levelText)) / 2;
        
        g2d.setColor(new Color(0, 255, 255, 100));
        g2d.drawString(levelText, levelX - 1, PANEL_HEIGHT / 2 + 19);
        g2d.drawString(levelText, levelX + 1, PANEL_HEIGHT / 2 + 19);
        java.awt.GradientPaint levelGradient = new java.awt.GradientPaint(
            levelX, PANEL_HEIGHT / 2, new Color(100, 255, 255),
            levelX, PANEL_HEIGHT / 2 + 40, new Color(0, 200, 255)
        );
        g2d.setPaint(levelGradient);
        g2d.drawString(levelText, levelX, PANEL_HEIGHT / 2 + 20);
        
        // Menampilkan high score atau new high score dengan animasi
        if (foodEaten >= highScore) {
            g2d.setFont(new Font("Arial", Font.BOLD, 32));
            FontMetrics metrics4 = getFontMetrics(g2d.getFont());
            String newHighText = "★ NEW HIGH SCORE! ★";
            int highX = (PANEL_WIDTH - metrics4.stringWidth(newHighText)) / 2;
            
            // Pulse animation
            float highPulse = 1.0f + (float)Math.sin(System.currentTimeMillis() * 0.005) * 0.15f;
            g2d.setFont(new Font("Arial", Font.BOLD, (int)(32 * highPulse)));
            metrics4 = getFontMetrics(g2d.getFont());
            highX = (PANEL_WIDTH - metrics4.stringWidth(newHighText)) / 2;
            
            // Rainbow glow effect
            for (int i = 5; i > 0; i--) {
                g2d.setColor(new Color(255, 200, 0, 40));
                g2d.drawString(newHighText, highX - i, PANEL_HEIGHT / 2 + 61 - i);
                g2d.drawString(newHighText, highX + i, PANEL_HEIGHT / 2 + 61 + i);
            }
            
            java.awt.GradientPaint highGradient = new java.awt.GradientPaint(
                highX, PANEL_HEIGHT / 2 + 40, new Color(255, 215, 0),
                highX, PANEL_HEIGHT / 2 + 80, new Color(255, 140, 0)
            );
            g2d.setPaint(highGradient);
            g2d.drawString(newHighText, highX, PANEL_HEIGHT / 2 + 60);
        } else {
            g2d.setFont(new Font("Arial", Font.BOLD, 28));
            FontMetrics metrics4 = getFontMetrics(g2d.getFont());
            String highText = "High Score: " + highScore;
            int highX = (PANEL_WIDTH - metrics4.stringWidth(highText)) / 2;
            
            g2d.setColor(new Color(255, 150, 0, 100));
            g2d.drawString(highText, highX - 1, PANEL_HEIGHT / 2 + 59);
            g2d.drawString(highText, highX + 1, PANEL_HEIGHT / 2 + 59);
            java.awt.GradientPaint highGradient = new java.awt.GradientPaint(
                highX, PANEL_HEIGHT / 2 + 40, new Color(255, 200, 100),
                highX, PANEL_HEIGHT / 2 + 80, new Color(255, 120, 0)
            );
            g2d.setPaint(highGradient);
            g2d.drawString(highText, highX, PANEL_HEIGHT / 2 + 60);
        }
        
        g2d.setStroke(new java.awt.BasicStroke(1));
        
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
                        // Reset posisi ular di tengah area bermain, hindari info panel
                        for (int i = 0; i < GAME_UNITS; i++) {
                            x[i] = 0;
                            y[i] = 0;
                        }
                        // Posisi awal ular di tengah
                        x[0] = PANEL_WIDTH / 2;
                        y[0] = PANEL_HEIGHT / 2;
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
    
    /**
     * Menggambar icon box untuk panel info
     */
    private void drawIconBox(Graphics2D g2d, int x, int y, Color color) {
        // Glow
        g2d.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 60));
        g2d.fillRoundRect(x - 1, y - 1, 22, 22, 7, 7);
        
        // Box
        g2d.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), 200));
        g2d.fillRoundRect(x, y, 20, 20, 6, 6);
        
        // Border
        g2d.setColor(color);
        g2d.drawRoundRect(x, y, 19, 19, 6, 6);
    }
    
    /**
     * Inner class untuk efek partikel saat makan
     */
    class Particle {
        private float x, y;
        private float vx, vy;
        private int life;
        private Color color;
        
        public Particle(int startX, int startY) {
            this.x = startX;
            this.y = startY;
            double angle = Math.random() * Math.PI * 2;
            double speed = Math.random() * 3 + 2;
            this.vx = (float)(Math.cos(angle) * speed);
            this.vy = (float)(Math.sin(angle) * speed);
            this.life = 30 + (int)(Math.random() * 20);
            
            // Random bright colors
            int colorChoice = (int)(Math.random() * 4);
            switch(colorChoice) {
                case 0: color = new Color(255, 255, 100); break; // Yellow
                case 1: color = new Color(255, 150, 0); break;   // Orange
                case 2: color = new Color(255, 50, 50); break;   // Red
                default: color = new Color(255, 255, 255); break; // White
            }
        }
        
        public void update() {
            x += vx;
            y += vy;
            vy += 0.2f; // Gravity
            life--;
        }
        
        public boolean isDead() {
            return life <= 0;
        }
        
        public void draw(Graphics2D g2d) {
            if (life > 0) {
                int alpha = Math.min(255, life * 8);
                g2d.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha));
                int size = Math.max(2, life / 5);
                g2d.fillOval((int)x, (int)y, size, size);
                
                // Glow effect
                g2d.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha/3));
                g2d.fillOval((int)x - 2, (int)y - 2, size + 4, size + 4);
            }
        }
    }
    
    /**
     * Inner class untuk bintang background
     */
    class StarParticle {
        private int x, y;
        private float brightness;
        private float twinkleSpeed;
        private int size;
        
        public StarParticle() {
            this.x = (int)(Math.random() * PANEL_WIDTH);
            this.y = (int)(Math.random() * PANEL_HEIGHT);
            this.brightness = (float)Math.random();
            this.twinkleSpeed = (float)(Math.random() * 0.02 + 0.01);
            this.size = (int)(Math.random() * 2) + 1;
        }
        
        public void update() {
            brightness += twinkleSpeed;
            if (brightness > 1.0f || brightness < 0.2f) {
                twinkleSpeed = -twinkleSpeed;
            }
        }
        
        public void draw(Graphics2D g2d) {
            int alpha = (int)(brightness * 180);
            g2d.setColor(new Color(255, 255, 255, alpha));
            g2d.fillOval(x, y, size, size);
        }
    }
}
