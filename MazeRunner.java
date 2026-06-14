import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

class Player {
    int x, y;

    public Player(int x, int y) {
        this.x = x;
        this.y = y;
    }
}

class Enemy {
    int x, y;
    int dirX, dirY;

    public Enemy(int x, int y) {
        this.x = x;
        this.y = y;
        this.dirX = 1;
        this.dirY = 0;
    }

    public void move(char[][] maze, int width, int height) {
        int nextX = x + dirX;
        int nextY = y + dirY;

        if (nextX >= 0 && nextX < width && nextY >= 0 && nextY < height && maze[nextY][nextX] != '#') {
            x = nextX;
            y = nextY;
        } else {
            // Change direction if hitting a wall or boundary
            dirX *= -1;
            dirY *= -1;
            if (dirX == 0 && dirY == 0) {
                dirX = 1;
                dirY = 0;
            }
            nextX = x + dirX;
            nextY = y + dirY;
            if (nextX >= 0 && nextX < width && nextY >= 0 && nextY < height && maze[nextY][nextX] != '#') {
                x = nextX;
                y = nextY;
            }
        }
    }
}

public class MazeRunner {

    private static final int MAZE_WIDTH = 20;
    private static final int MAZE_HEIGHT = 15;
    private static final int NUM_ENEMIES = 3;
    private static final char WALL = '#';
    private static final char PATH = '.';
    private static final char PLAYER = '@';
    private static final char ENEMY = 'E';
    private static final char GOAL = 'G';
    private static final char ITEM = '*';

    private char[][] maze;
    private Player player;
    private List<Enemy> enemies;
    private int itemsCollected;
    private int totalItems;
    private boolean gameOver;
    private boolean gameWon;

    public MazeRunner() {
        generateMaze();
        initializeGame();
    }

    private void generateMaze() {
        maze = new char[MAZE_HEIGHT][MAZE_WIDTH];
        Random rand = new Random();

        // Initialize with walls
        for (int y = 0; y < MAZE_HEIGHT; y++) {
            for (int x = 0; x < MAZE_WIDTH; x++) {
                maze[y][x] = WALL;
            }
        }

        // Simple maze generation using Randomized Prim's algorithm idea
        List<int[]> walls = new ArrayList<>();
        int startX = rand.nextInt(MAZE_WIDTH / 2) * 2 + 1;
        int startY = rand.nextInt(MAZE_HEIGHT / 2) * 2 + 1;
        maze[startY][startX] = PATH;
        addWalls(walls, startX, startY);

        while (!walls.isEmpty()) {
            int randIndex = rand.nextInt(walls.size());
            int[] wall = walls.remove(randIndex);
            int x = wall[0];
            int y = wall[1];

            int nx = 0, ny = 0;
            int passages = 0;

            // Check neighbors
            if (x % 2 == 0 && y % 2 != 0) { // Vertical wall
                nx = x + 1;
                ny = y;
                if (nx >= 0 && nx < MAZE_WIDTH && maze[ny][nx] == PATH) {
                    passages++;
                }
                nx = x - 1;
                ny = y;
                if (nx >= 0 && nx < MAZE_WIDTH && maze[ny][nx] == PATH) {
                    passages++;
                }
            } else if (x % 2 != 0 && y % 2 == 0) { // Horizontal wall
                nx = x;
                ny = y + 1;
                if (ny >= 0 && ny < MAZE_HEIGHT && maze[ny][nx] == PATH) {
                    passages++;
                }
                nx = x;
                ny = y - 1;
                if (ny >= 0 && ny < MAZE_HEIGHT && maze[ny][nx] == PATH) {
                    passages++;
                }
            }

            if (passages == 1) {
                maze[y][x] = PATH;
                // Find the cell on the other side of the wall
                if (x % 2 == 0) {
                    nx = x + (x > MAZE_WIDTH / 2 ? -1 : 1);
                    ny = y;
                } else {
                    nx = x;
                    ny = y + (y > MAZE_HEIGHT / 2 ? -1 : 1);
                }
                if (nx >= 0 && nx < MAZE_WIDTH && ny >= 0 && ny < MAZE_HEIGHT) {
                    maze[ny][nx] = PATH;
                    addWalls(walls, nx, ny);
                }
            }
        }

        // Place player, goal, and items
        placeObjects();
    }

    private void addWalls(List<int[]> walls, int x, int y) {
        int[] dx = {0, 0, 1, -1};
        int[] dy = {1, -1, 0, 0};

        for (int i = 0; i < 4; i++) {
            int wx = x + dx[i];
            int wy = y + dy[i];
            if (wx > 0 && wx < MAZE_WIDTH - 1 && wy > 0 && wy < MAZE_HEIGHT - 1 && maze[wy][wx] == WALL) {
                walls.add(new int[]{wx, wy});
                maze[wy][wx] = PATH; // Temporarily mark as path to avoid re-adding
            }
        }
    }

    private void placeObjects() {
        Random rand = new Random();
        int placed = 0;
        totalItems = 0;

        // Place player
        while (true) {
            int x = rand.nextInt(MAZE_WIDTH);
            int y = rand.nextInt(MAZE_HEIGHT);
            if (maze[y][x] == PATH) {
                player = new Player(x, y);
                break;
            }
        }

        // Place goal
        while (true) {
            int x = rand.nextInt(MAZE_WIDTH);
            int y = rand.nextInt(MAZE_HEIGHT);
            if (maze[y][x] == PATH && (x != player.x || y != player.y)) {
                maze[y][x] = GOAL;
                break;
            }
        }

        // Place items
        while (placed < (MAZE_WIDTH * MAZE_HEIGHT) / 20) {
            int x = rand.nextInt(MAZE_WIDTH);
            int y = rand.nextInt(MAZE_HEIGHT);
            if (maze[y][x] == PATH) {
                maze[y][x] = ITEM;
                totalItems++;
                placed++;
            }
        }

        // Place enemies
        enemies = new ArrayList<>();
        for (int i = 0; i < NUM_ENEMIES; i++) {
            while (true) {
                int x = rand.nextInt(MAZE_WIDTH);
                int y = rand.nextInt(MAZE_HEIGHT);
                if (maze[y][x] == PATH) {
                    enemies.add(new Enemy(x, y));
                    break;
                }
            }
        }
    }

    private void initializeGame() {
        itemsCollected = 0;
        gameOver = false;
        gameWon = false;
    }

    public void run() {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Welcome to Arcade Maze Runner!");
        System.out.println("Navigate the maze using W (up), A (left), S (down), D (right).");
        System.out.println("Collect all items (*) to unlock the goal (G).");
        System.out.println("Avoid the enemies (E).");

        while (!gameOver && !gameWon) {
            drawMaze();
            System.out.print("Enter move (W/A/S/D): ");
            String input = scanner.nextLine().trim().toUpperCase();

            if (input.length() == 1) {
                movePlayer(input.charAt(0));
                moveEnemies();
                checkCollisions();
            } else {
                System.out.println("Invalid input. Use W, A, S, or D.");
            }
        }

        drawMaze();
        if (gameWon) {
            System.out.println("Congratulations! You won!");
        } else {
            System.out.println("Game Over! You were caught by an enemy.");
        }
        scanner.close();
    }

    private void drawMaze() {
        System.out.print("\033[H\033[2J"); // Clear console
        char[][] displayMaze = new char[MAZE_HEIGHT][MAZE_WIDTH];
        for (int y = 0; y < MAZE_HEIGHT; y++) {
            for (int x = 0; x < MAZE_WIDTH; x++) {
                displayMaze[y][x] = maze[y][x];
            }
        }

        // Draw player
        displayMaze[player.y][player.x] = PLAYER;

        // Draw enemies
        for (Enemy enemy : enemies) {
            if (enemy.x >= 0 && enemy.x < MAZE_WIDTH && enemy.y >= 0 && enemy.y < MAZE_HEIGHT) {
                displayMaze[enemy.y][enemy.x] = ENEMY;
            }
        }

        // Print maze
        for (int y = 0; y < MAZE_HEIGHT; y++) {
            for (int x = 0; x < MAZE_WIDTH; x++) {
                System.out.print(displayMaze[y][x]);
            }
            System.out.println();
        }
        System.out.println("Items collected: " + itemsCollected + "/" + totalItems);
    }

    private void movePlayer(char direction) {
        int nextX = player.x;
        int nextY = player.y;

        switch (direction) {
            case 'W': nextY--; break;
            case 'S': nextY++; break;
            case 'A': nextX--; break;
            case 'D': nextX++; break;
            default: return;
        }

        if (nextX >= 0 && nextX < MAZE_WIDTH && nextY >= 0 && nextY < MAZE_HEIGHT && maze[nextY][nextX] != WALL) {
            // Check for goal
            if (maze[nextY][nextX] == GOAL) {
                if (itemsCollected == totalItems) {
                    gameWon = true;
                    player.x = nextX;
                    player.y = nextY;
                    return;
                } else {
                    System.out.println("Collect all items first!");
                    return;
                }
            }

            // Check for item
            if (maze[nextY][nextX] == ITEM) {
                itemsCollected++;
                maze[nextY][nextX] = PATH; // Remove item
            }

            player.x = nextX;
            player.y = nextY;
        }
    }

    private void moveEnemies() {
        for (Enemy enemy : enemies) {
            enemy.move(maze, MAZE_WIDTH, MAZE_HEIGHT);
        }
    }

    private void checkCollisions() {
        // Player vs Enemy collision
        for (Enemy enemy : enemies) {
            if (player.x == enemy.x && player.y == enemy.y) {
                gameOver = true;
                return;
            }
        }
    }

    public static void main(String[] args) {
        MazeRunner game = new MazeRunner();
        game.run();
    }
}
