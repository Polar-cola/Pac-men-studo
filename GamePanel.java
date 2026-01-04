import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class GamePanel extends JPanel implements ActionListener {

    public static final int TILE_SIZE = 20;
    private static final int WIDTH = 21 * TILE_SIZE;
    private static final int HEIGHT = 23 * TILE_SIZE;
    private static final int SPEED = 2; // pixels por tick (pac-man e fantasmas)

    private final int[][] map = {
        {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0},
        {0,1,1,1,1,1,1,1,1,1,0,1,1,1,1,1,1,1,1,1,0},
        {0,1,0,0,0,1,0,0,0,1,0,1,0,0,0,1,0,0,0,1,0},
        {0,1,0,0,0,1,0,0,0,1,0,1,0,0,0,1,0,0,0,1,0},
        {0,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,0},
        {0,1,0,0,0,1,0,1,0,0,0,0,0,1,0,1,0,0,0,1,0},
        {0,1,1,1,1,1,0,1,1,1,0,1,1,1,0,1,1,1,1,1,0},
        {0,0,0,0,0,1,0,0,0,2,2,2,0,0,0,1,0,0,0,0,0},
        {0,0,0,0,0,1,0,2,2,2,2,2,2,2,0,1,0,0,0,0,0},
        {0,0,0,0,0,1,0,2,0,0,0,0,0,2,0,1,0,0,0,0,0},
        {0,0,0,0,0,1,0,2,0,2,2,2,0,2,0,1,0,0,0,0,0},
        {0,0,0,0,0,1,0,2,0,2,2,2,0,2,0,1,0,0,0,0,0},
        {0,0,0,0,0,1,0,2,0,0,0,0,0,2,0,1,0,0,0,0,0},
        {0,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,0},
        {0,1,0,0,0,1,0,0,0,1,0,1,0,0,0,1,0,0,0,1,0},
        {0,1,1,1,0,1,1,1,1,1,1,1,1,1,1,1,0,1,1,1,0},
        {0,0,0,1,0,1,0,1,0,0,0,0,0,1,0,1,0,1,0,0,0},
        {0,1,1,1,1,1,0,1,1,1,0,1,1,1,0,1,1,1,1,1,0},
        {0,1,0,0,0,0,0,0,0,1,0,1,0,0,0,0,0,0,0,1,0},
        {0,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,1,0},
        {0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0,0}
    };

    private int pacManX, pacManY, pacManDX, pacManDY;
    private List<Ghost> ghosts;
    private final Random random = new Random();

    private Timer gameTimer;
    private int score = 0;
    private int dotsLeft = 0;

    public GamePanel() {
        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(new PacManKeyAdapter());
        initGame();
    }

    private void initGame() {
        pacManX = 10 * TILE_SIZE;
        pacManY = 15 * TILE_SIZE;
        pacManDX = 0;
        pacManDY = 0;

        ghosts = new ArrayList<>();
        ghosts.add(new Ghost(9 * TILE_SIZE, 9 * TILE_SIZE, Color.RED));
        ghosts.add(new Ghost(10 * TILE_SIZE, 9 * TILE_SIZE, Color.PINK));
        ghosts.add(new Ghost(11 * TILE_SIZE, 9 * TILE_SIZE, Color.CYAN));

        dotsLeft = countDots();
    }

    public void startGame() {
        gameTimer = new Timer(20, this); // 20 ms por tick
        gameTimer.start();
        // pede foco para receber teclado (chamar depois de mostrar frame também ajuda)
        requestFocusInWindow();
    }

    private int countDots() {
        int count = 0;
        for (int[] row : map) {
            for (int tile : row) {
                if (tile == 1) count++;
            }
        }
        return count;
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        updateGame();
        repaint();
    }

    private void updateGame() {
        movePacMan();
        moveGhosts();
        checkCollisions();
    }

    private void movePacMan() {
        int nextPacManX = pacManX + pacManDX;
        int nextPacManY = pacManY + pacManDY;

        if (!isCollision(nextPacManX, nextPacManY)) {
            pacManX = nextPacManX;
            pacManY = nextPacManY;
        } else {
            // se colidiu, pare o movimento (evita "grudar" na parede)
            pacManDX = 0;
            pacManDY = 0;
        }

        int gridX = pacManX / TILE_SIZE;
        int gridY = pacManY / TILE_SIZE;
        if (gridY >= 0 && gridY < map.length && gridX >= 0 && gridX < map[0].length) {
            if (map[gridY][gridX] == 1) {
                map[gridY][gridX] = 2;
                score += 10;
                dotsLeft--;
                if (dotsLeft == 0) {
                    System.out.println("Parabéns, você venceu! Pontuação: " + score);
                    if (gameTimer != null) gameTimer.stop();
                }
            }
        }
    }

    private void moveGhosts() {
        for (Ghost ghost : ghosts) {
            // Só escolhe nova direção quando o fantasma está no centro de uma célula
            if (ghost.getX() % TILE_SIZE == 0 && ghost.getY() % TILE_SIZE == 0) {
                int ghostGridX = ghost.getX() / TILE_SIZE;
                int ghostGridY = ghost.getY() / TILE_SIZE;

                // tenta até 4 direções aleatórias para achar uma que não seja parede
                boolean found = false;
                for (int attempt = 0; attempt < 4 && !found; attempt++) {
                    int newDir = random.nextInt(4); // 0..3
                    int dirTileX = 0, dirTileY = 0;
                    switch (newDir) {
                        case 0: dirTileY = -1; break; // cima
                        case 1: dirTileY = 1;  break; // baixo
                        case 2: dirTileX = -1; break; // esquerda
                        case 3: dirTileX = 1;  break; // direita
                    }
                    int nextGridX = ghostGridX + dirTileX;
                    int nextGridY = ghostGridY + dirTileY;

                    // checa limites e se não é parede
                    if (nextGridY >= 0 && nextGridY < map.length &&
                        nextGridX >= 0 && nextGridX < map[0].length &&
                        map[nextGridY][nextGridX] != 0) {

                        // setDirection em pixels (dirTile * SPEED)
                        ghost.setDirection(dirTileX * SPEED, dirTileY * SPEED);
                        found = true;
                    }
                }
                if (!found) {
                    // se não achou direção livre, para
                    ghost.setDirection(0, 0);
                }
            }
            ghost.move();
        }
    }

    private void checkCollisions() {
        Rectangle pacRect = new Rectangle(pacManX, pacManY, TILE_SIZE, TILE_SIZE);
        for (Ghost ghost : ghosts) {
            if (ghost.getBounds().intersects(pacRect)) {
                System.out.println("Game Over! Você foi pego. Pontuação: " + score);
                if (gameTimer != null) gameTimer.stop();
            }
        }
    }

    // testa se a coordenada (pixel) está dentro de parede ou fora do mapa
    private boolean isCollision(int x, int y) {
        if (x < 0 || y < 0 || x >= WIDTH || y >= HEIGHT) return true;
        int gridX = x / TILE_SIZE;
        int gridY = y / TILE_SIZE;
        if (gridY < 0 || gridY >= map.length || gridX < 0 || gridX >= map[0].length) return true;
        return map[gridY][gridX] == 0;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        draw(g);
    }

    private void draw(Graphics g) {
        // labirinto e pontos
        for (int y = 0; y < map.length; y++) {
            for (int x = 0; x < map[y].length; x++) {
                if (map[y][x] == 0) {
                    g.setColor(Color.BLUE);
                    g.fillRect(x * TILE_SIZE, y * TILE_SIZE, TILE_SIZE, TILE_SIZE);
                } else if (map[y][x] == 1) {
                    g.setColor(Color.WHITE);
                    int size = 6;
                    g.fillOval(x * TILE_SIZE + TILE_SIZE/2 - size/2, y * TILE_SIZE + TILE_SIZE/2 - size/2, size, size);
                }
            }
        }

        // Pac-Man
        g.setColor(Color.YELLOW);
        g.fillArc(pacManX, pacManY, TILE_SIZE, TILE_SIZE, 45, 270);

        // Fantasmas
        for (Ghost ghost : ghosts) {
            g.setColor(ghost.getColor());
            g.fillRect(ghost.getX(), ghost.getY(), TILE_SIZE, TILE_SIZE);
        }

        // Pontuação
        g.setColor(Color.WHITE);
        g.drawString("Pontuação: " + score, 10, HEIGHT - 5);

        Toolkit.getDefaultToolkit().sync();
    }

    private class PacManKeyAdapter extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            int key = e.getKeyCode();

            // só permite mudar a direção quando Pac-Man estiver centralizado na célula
            if (pacManX % TILE_SIZE == 0 && pacManY % TILE_SIZE == 0) {
                switch (key) {
                    case KeyEvent.VK_LEFT:
                        if (!isCollision(pacManX - TILE_SIZE, pacManY)) {
                            pacManDX = -SPEED;
                            pacManDY = 0;
                        }
                        break;
                    case KeyEvent.VK_RIGHT:
                        if (!isCollision(pacManX + TILE_SIZE, pacManY)) {
                            pacManDX = SPEED;
                            pacManDY = 0;
                        }
                        break;
                    case KeyEvent.VK_UP:
                        if (!isCollision(pacManX, pacManY - TILE_SIZE)) {
                            pacManDX = 0;
                            pacManDY = -SPEED;
                        }
                        break;
                    case KeyEvent.VK_DOWN:
                        if (!isCollision(pacManX, pacManY + TILE_SIZE)) {
                            pacManDX = 0;
                            pacManDY = SPEED;
                        }
                        break;
                }
            }
        }
    }
} // oi
