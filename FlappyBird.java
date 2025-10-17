import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;

public class FlappyBird extends JPanel implements ActionListener, KeyListener {
    private static final int WIDTH = 800;
    private static final int HEIGHT = 600;
    private static final int GRAVITY = 1;
    private static final int JUMP_STRENGTH = -15;
    private static final int PIPE_WIDTH = 80;
    private static final int PIPE_GAP = 200;
    private static final int PIPE_SPEED = 5;
    
    private int birdY;
    private int birdVelocity;
    private ArrayList<Rectangle> pipes;
    private Random random;
    private Timer timer;
    private int score;
    private boolean gameOver;
    private boolean gameStarted;
    
    public FlappyBird() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(new Color(135, 206, 235));
        addKeyListener(this);
        setFocusable(true);
        
        initializeGame();
    }
    
    private void initializeGame() {
        birdY = HEIGHT / 2;
        birdVelocity = 0;
        pipes = new ArrayList<>();
        random = new Random();
        score = 0;
        gameOver = false;
        gameStarted = false;
        
        timer = new Timer(20, this);
    }
    
    private void startGame() {
        gameStarted = true;
        timer.start();
        addPipe();
    }
    
    private void addPipe() {
        int pipeHeight = 100 + random.nextInt(200);
        pipes.add(new Rectangle(WIDTH, 0, PIPE_WIDTH, pipeHeight));
        pipes.add(new Rectangle(WIDTH, pipeHeight + PIPE_GAP, PIPE_WIDTH, HEIGHT - pipeHeight - PIPE_GAP));
    }
    
    private void jump() {
        if (!gameStarted) {
            startGame();
        }
        if (!gameOver) {
            birdVelocity = JUMP_STRENGTH;
        } else {
            resetGame();
        }
    }
    
    private void resetGame() {
        pipes.clear();
        birdY = HEIGHT / 2;
        birdVelocity = 0;
        score = 0;
        gameOver = false;
        gameStarted = false;
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        // Draw bird
        g.setColor(Color.YELLOW);
        g.fillOval(WIDTH / 4, birdY, 30, 30);
        g.setColor(Color.ORANGE);
        g.fillOval(WIDTH / 4 + 20, birdY + 10, 15, 10);
        
        // Draw pipes
        g.setColor(Color.GREEN);
        for (Rectangle pipe : pipes) {
            g.fillRect(pipe.x, pipe.y, pipe.width, pipe.height);
        }
        
        // Draw ground
        g.setColor(new Color(139, 69, 19));
        g.fillRect(0, HEIGHT - 50, WIDTH, 50);
        
        // Draw score
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 36));
        g.drawString("Score: " + score, 20, 40);
        
        // Draw game messages
        if (!gameStarted) {
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 48));
            g.drawString("FLAPPY BIRD", WIDTH / 2 - 150, HEIGHT / 2 - 50);
            g.setFont(new Font("Arial", Font.PLAIN, 24));
            g.drawString("Press SPACE to start", WIDTH / 2 - 120, HEIGHT / 2 + 20);
        }
        
        if (gameOver) {
            g.setColor(Color.RED);
            g.setFont(new Font("Arial", Font.BOLD, 48));
            g.drawString("GAME OVER", WIDTH / 2 - 150, HEIGHT / 2 - 50);
            g.setFont(new Font("Arial", Font.PLAIN, 24));
            g.drawString("Press SPACE to restart", WIDTH / 2 - 120, HEIGHT / 2 + 20);
        }
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        if (!gameStarted || gameOver) return;
        
        // Apply gravity
        birdVelocity += GRAVITY;
        birdY += birdVelocity;
        
        // Move pipes
        for (int i = 0; i < pipes.size(); i++) {
            Rectangle pipe = pipes.get(i);
            pipe.x -= PIPE_SPEED;
            
            // Remove pipes that are off screen
            if (pipe.x + pipe.width < 0) {
                pipes.remove(i);
                i--;
            }
        }
        
        // Add new pipes
        if (pipes.isEmpty() || pipes.get(pipes.size() - 1).x < WIDTH - 300) {
            addPipe();
        }
        
        // Check collisions
        Rectangle birdRect = new Rectangle(WIDTH / 4, birdY, 30, 30);
        
        // Ground collision
        if (birdY > HEIGHT - 80) {
            gameOver = true;
        }
        
        // Ceiling collision
        if (birdY < 0) {
            gameOver = true;
        }
        
        // Pipe collision
        for (Rectangle pipe : pipes) {
            if (birdRect.intersects(pipe)) {
                gameOver = true;
                break;
            }
        }
        
        // Score point when passing pipes
        for (int i = 0; i < pipes.size(); i += 2) {
            Rectangle pipe = pipes.get(i);
            if (pipe.x + pipe.width == WIDTH / 4) {
                score++;
            }
        }
        
        repaint();
    }
    
    @Override
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_SPACE) {
            jump();
        }
    }
    
    @Override
    public void keyReleased(KeyEvent e) {}
    
    @Override
    public void keyTyped(KeyEvent e) {}
    
    public static void main(String[] args) {
        JFrame frame = new JFrame("Flappy Bird");
        FlappyBird game = new FlappyBird();
        
        frame.add(game);
        frame.pack();
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLocationRelativeTo(null);
        frame.setResizable(false);
        frame.setVisible(true);
    }
}