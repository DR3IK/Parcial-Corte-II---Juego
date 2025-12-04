import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Random;
import javax.swing.*;

public class SnakeGame extends JPanel implements ActionListener, KeyListener {
    
    private static final long serialVersionUID = 1L;
    
    private static final int TILE_SIZE = 25;
    private static final int PANEL_WIDTH = 600;
    private static final int PANEL_HEIGHT = 600;
    
    private ArrayList<Point> snake;
    private Point food;
    private final ArrayList<Point> obstacles = new ArrayList<>();
    private char direction = 'R';
    private char nextDirection = 'R';
    private boolean running = false;
    private Timer timer;
    private final Random random = new Random();
    private int score = 0;
    
    private enum GameState { MENU, MAP_SELECT, PLAYING, GAME_OVER }
    private GameState gameState = GameState.MENU;
    private int selectedMap = 0;
    private int menuOption = 0;
    
    public SnakeGame() {
        setPreferredSize(new Dimension(PANEL_WIDTH, PANEL_HEIGHT));
        setBackground(Color.BLACK);
        setFocusable(true);
    }
    
    private void init() {
        addKeyListener(this);
    }
    
    private void startGame() {
        snake = new ArrayList<>();
        snake.add(new Point(PANEL_WIDTH / 2, PANEL_HEIGHT / 2));
        snake.add(new Point(PANEL_WIDTH / 2 - TILE_SIZE, PANEL_HEIGHT / 2));
        snake.add(new Point(PANEL_WIDTH / 2 - 2 * TILE_SIZE, PANEL_HEIGHT / 2));
        
        loadMap();
        spawnFood();
        direction = 'R';
        nextDirection = 'R';
        running = true;
        score = 0;
        gameState = GameState.PLAYING;
        
        if (timer != null) {
            timer.stop();
        }
        timer = new Timer(100, this);
        timer.start();
    }
    
    private void loadMap() {
        obstacles.clear();
        
        if (selectedMap == 1) {
            for (int i = 0; i < 5; i++) {
                obstacles.add(new Point(100 + i * TILE_SIZE, 100));
                obstacles.add(new Point(375 + i * TILE_SIZE, 100));
                obstacles.add(new Point(100 + i * TILE_SIZE, 475));
                obstacles.add(new Point(375 + i * TILE_SIZE, 475));
            }
            
            for (int i = 0; i < 6; i++) {
                obstacles.add(new Point(PANEL_WIDTH / 2 - TILE_SIZE / 2, 200 + i * TILE_SIZE));
            }
            
            for (int i = 0; i < 4; i++) {
                obstacles.add(new Point(50, 250 + i * TILE_SIZE));
                obstacles.add(new Point(525, 250 + i * TILE_SIZE));
            }
        }
    }
    
    private void spawnFood() {
        int x, y;
        boolean invalid;
        do {
            x = random.nextInt(PANEL_WIDTH / TILE_SIZE) * TILE_SIZE;
            y = random.nextInt(PANEL_HEIGHT / TILE_SIZE) * TILE_SIZE;
            invalid = false;
            
            for (Point p : snake) {
                if (p.x == x && p.y == y) {
                    invalid = true;
                    break;
                }
            }
            
            if (!invalid) {
                for (Point o : obstacles) {
                    if (o.x == x && o.y == y) {
                        invalid = true;
                        break;
                    }
                }
            }
        } while (invalid);
        food = new Point(x, y);
    }
    
    private void move() {
        direction = nextDirection;
        Point head = snake.get(0);
        Point newHead = new Point(head);
        
        switch (direction) {
            case 'U' -> newHead.y -= TILE_SIZE;
            case 'D' -> newHead.y += TILE_SIZE;
            case 'L' -> newHead.x -= TILE_SIZE;
            case 'R' -> newHead.x += TILE_SIZE;
            default -> {}
        }
        
        if (newHead.x < 0) newHead.x = PANEL_WIDTH - TILE_SIZE;
        if (newHead.x >= PANEL_WIDTH) newHead.x = 0;
        if (newHead.y < 0) newHead.y = PANEL_HEIGHT - TILE_SIZE;
        if (newHead.y >= PANEL_HEIGHT) newHead.y = 0;
        
        for (int i = 1; i < snake.size(); i++) {
            if (newHead.equals(snake.get(i))) {
                endGame();
                return;
            }
        }
        
        for (Point o : obstacles) {
            if (newHead.equals(o)) {
                endGame();
                return;
            }
        }
        
        snake.add(0, newHead);
        
        if (newHead.equals(food)) {
            score += 10;
            spawnFood();
        } else {
            snake.remove(snake.size() - 1);
        }
    }
    
    private void endGame() {
        running = false;
        gameState = GameState.GAME_OVER;
        timer.stop();
    }
    
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        
        Graphics2D g2d = (Graphics2D) g;
        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        
        switch (gameState) {
            case MENU -> drawMenu(g2d);
            case MAP_SELECT -> drawMapSelect(g2d);
            case PLAYING -> drawGame(g2d);
            case GAME_OVER -> {
                drawGame(g2d);
                drawGameOver(g2d);
            }
        }
    }
    
    private void drawMenu(Graphics2D g) {
        g.setColor(new Color(0, 200, 0));
        g.setFont(new Font("Arial", Font.BOLD, 60));
        String title = "SNAKE";
        FontMetrics fm = getFontMetrics(g.getFont());
        g.drawString(title, (PANEL_WIDTH - fm.stringWidth(title)) / 2, 150);
        
        g.setColor(new Color(45, 180, 0));
        for (int i = 0; i < 8; i++) {
            g.fillRoundRect(150 + i * 40, 200, 35, 35, 10, 10);
        }
        
        String[] options = {"JUGAR", "SALIR"};
        g.setFont(new Font("Arial", Font.BOLD, 30));
        fm = getFontMetrics(g.getFont());
        
        for (int i = 0; i < options.length; i++) {
            if (i == menuOption) {
                g.setColor(Color.YELLOW);
                String selected = "> " + options[i] + " <";
                g.drawString(selected, (PANEL_WIDTH - fm.stringWidth(selected)) / 2, 350 + i * 60);
            } else {
                g.setColor(Color.WHITE);
                g.drawString(options[i], (PANEL_WIDTH - fm.stringWidth(options[i])) / 2, 350 + i * 60);
            }
        }
        
        g.setColor(Color.GRAY);
        g.setFont(new Font("Arial", Font.PLAIN, 16));
        String instructions = "Usa ↑↓ para navegar, ENTER para seleccionar";
        fm = getFontMetrics(g.getFont());
        g.drawString(instructions, (PANEL_WIDTH - fm.stringWidth(instructions)) / 2, 550);
    }
    
    private void drawMapSelect(Graphics2D g) {
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 40));
        String title = "SELECCIONA MAPA";
        FontMetrics fm = getFontMetrics(g.getFont());
        g.drawString(title, (PANEL_WIDTH - fm.stringWidth(title)) / 2, 80);
        
        int mapWidth = 200;
        int mapHeight = 200;
        int map1X = 80;
        int map2X = 320;
        int mapY = 150;
        
        g.setColor(menuOption == 0 ? Color.YELLOW : Color.GRAY);
        g.setStroke(new BasicStroke(menuOption == 0 ? 4 : 2));
        g.drawRect(map1X - 5, mapY - 5, mapWidth + 10, mapHeight + 10);
        
        g.setColor(new Color(20, 20, 20));
        g.fillRect(map1X, mapY, mapWidth, mapHeight);
        
        g.setFont(new Font("Arial", Font.BOLD, 20));
        fm = getFontMetrics(g.getFont());
        g.setColor(menuOption == 0 ? Color.YELLOW : Color.WHITE);
        String map1Name = "CLÁSICO";
        g.drawString(map1Name, map1X + (mapWidth - fm.stringWidth(map1Name)) / 2, mapY + mapHeight + 35);
        
        g.setColor(menuOption == 1 ? Color.YELLOW : Color.GRAY);
        g.setStroke(new BasicStroke(menuOption == 1 ? 4 : 2));
        g.drawRect(map2X - 5, mapY - 5, mapWidth + 10, mapHeight + 10);
        
        g.setColor(new Color(20, 20, 20));
        g.fillRect(map2X, mapY, mapWidth, mapHeight);
        
        g.setColor(new Color(139, 69, 19));
        int previewTile = 12;
        for (int i = 0; i < 3; i++) {
            g.fillRect(map2X + 30 + i * previewTile, mapY + 30, previewTile - 1, previewTile - 1);
            g.fillRect(map2X + 130 + i * previewTile, mapY + 30, previewTile - 1, previewTile - 1);
            g.fillRect(map2X + 30 + i * previewTile, mapY + 155, previewTile - 1, previewTile - 1);
            g.fillRect(map2X + 130 + i * previewTile, mapY + 155, previewTile - 1, previewTile - 1);
        }
        for (int i = 0; i < 4; i++) {
            g.fillRect(map2X + 94, mapY + 70 + i * previewTile, previewTile - 1, previewTile - 1);
        }
        
        g.setFont(new Font("Arial", Font.BOLD, 20));
        g.setColor(menuOption == 1 ? Color.YELLOW : Color.WHITE);
        String map2Name = "OBSTÁCULOS";
        g.drawString(map2Name, map2X + (mapWidth - fm.stringWidth(map2Name)) / 2, mapY + mapHeight + 35);
        
        g.setColor(Color.GRAY);
        g.setFont(new Font("Arial", Font.PLAIN, 16));
        String instructions = "Usa ←→ para seleccionar, ENTER para confirmar, ESC para volver";
        fm = getFontMetrics(g.getFont());
        g.drawString(instructions, (PANEL_WIDTH - fm.stringWidth(instructions)) / 2, 550);
    }
    
    private void drawGame(Graphics2D g) {
        for (Point o : obstacles) {
            g.setColor(new Color(139, 69, 19));
            g.fillRect(o.x, o.y, TILE_SIZE - 1, TILE_SIZE - 1);
            g.setColor(new Color(101, 67, 33));
            g.drawRect(o.x + 3, o.y + 3, TILE_SIZE - 7, TILE_SIZE - 7);
        }
        
        g.setColor(Color.RED);
        g.fillOval(food.x + 2, food.y + 2, TILE_SIZE - 4, TILE_SIZE - 4);
        g.setColor(new Color(255, 100, 100));
        g.fillOval(food.x + 5, food.y + 5, 6, 6);
        
        for (int i = 0; i < snake.size(); i++) {
            Point p = snake.get(i);
            g.setColor(i == 0 ? new Color(0, 220, 0) : new Color(45, 180, 0));
            g.fillRoundRect(p.x + 1, p.y + 1, TILE_SIZE - 2, TILE_SIZE - 2, 8, 8);
        }
        
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 18));
        g.drawString("Puntaje: " + score, 10, 25);
    }
    
    private void drawGameOver(Graphics2D g) {
        g.setColor(new Color(0, 0, 0, 180));
        g.fillRect(0, 0, PANEL_WIDTH, PANEL_HEIGHT);
        
        g.setColor(Color.RED);
        g.setFont(new Font("Arial", Font.BOLD, 50));
        FontMetrics fm = getFontMetrics(g.getFont());
        String gameOverText = "GAME OVER";
        g.drawString(gameOverText, (PANEL_WIDTH - fm.stringWidth(gameOverText)) / 2, PANEL_HEIGHT / 2 - 60);
        
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 25));
        fm = getFontMetrics(g.getFont());
        String scoreText = "Puntaje final: " + score;
        g.drawString(scoreText, (PANEL_WIDTH - fm.stringWidth(scoreText)) / 2, PANEL_HEIGHT / 2);
        
        g.setFont(new Font("Arial", Font.PLAIN, 18));
        fm = getFontMetrics(g.getFont());
        String restartText = "ESPACIO - Reiniciar  |  ESC - Menú principal";
        g.drawString(restartText, (PANEL_WIDTH - fm.stringWidth(restartText)) / 2, PANEL_HEIGHT / 2 + 50);
    }
    
    @Override
    public void actionPerformed(ActionEvent e) {
        if (running) {
            move();
        }
        repaint();
    }
    
    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();
        
        switch (gameState) {
            case MENU -> handleMenuInput(key);
            case MAP_SELECT -> handleMapSelectInput(key);
            case PLAYING -> handleGameInput(key);
            case GAME_OVER -> handleGameOverInput(key);
        }
        repaint();
    }
    
    private void handleMenuInput(int key) {
        switch (key) {
            case KeyEvent.VK_UP, KeyEvent.VK_W -> menuOption = (menuOption - 1 + 2) % 2;
            case KeyEvent.VK_DOWN, KeyEvent.VK_S -> menuOption = (menuOption + 1) % 2;
            case KeyEvent.VK_ENTER -> {
                if (menuOption == 0) {
                    gameState = GameState.MAP_SELECT;
                    menuOption = 0;
                } else {
                    System.exit(0);
                }
            }
            default -> {}
        }
    }
    
    private void handleMapSelectInput(int key) {
        switch (key) {
            case KeyEvent.VK_LEFT, KeyEvent.VK_A -> menuOption = 0;
            case KeyEvent.VK_RIGHT, KeyEvent.VK_D -> menuOption = 1;
            case KeyEvent.VK_ENTER -> {
                selectedMap = menuOption;
                startGame();
            }
            case KeyEvent.VK_ESCAPE -> {
                gameState = GameState.MENU;
                menuOption = 0;
            }
            default -> {}
        }
    }
    
    private void handleGameInput(int key) {
        switch (key) {
            case KeyEvent.VK_UP, KeyEvent.VK_W -> {
                if (direction != 'D') nextDirection = 'U';
            }
            case KeyEvent.VK_DOWN, KeyEvent.VK_S -> {
                if (direction != 'U') nextDirection = 'D';
            }
            case KeyEvent.VK_LEFT, KeyEvent.VK_A -> {
                if (direction != 'R') nextDirection = 'L';
            }
            case KeyEvent.VK_RIGHT, KeyEvent.VK_D -> {
                if (direction != 'L') nextDirection = 'R';
            }
            case KeyEvent.VK_ESCAPE -> {
                if (timer != null) timer.stop();
                gameState = GameState.MENU;
                menuOption = 0;
            }
            default -> {}
        }
    }
    
    private void handleGameOverInput(int key) {
        switch (key) {
            case KeyEvent.VK_SPACE -> startGame();
            case KeyEvent.VK_ESCAPE -> {
                gameState = GameState.MENU;
                menuOption = 0;
            }
            default -> {}
        }
    }
    
    @Override
    public void keyReleased(KeyEvent e) {
        // No se necesita implementación
    }
    
    @Override
    public void keyTyped(KeyEvent e) {
        // No se necesita implementación
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Snake Game");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setResizable(false);
            SnakeGame game = new SnakeGame();
            game.init();
            frame.add(game);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}