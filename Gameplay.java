import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class Gameplay extends JPanel implements KeyListener, ActionListener {
    private boolean play = false;
    private int score = 0;
    private int totalBricks = 21;

    private Timer timer;
    private int delay = 8;

    private int playerX = 310;
    private int ballPosX = 120;
    private int ballPosY = 350;
    private int ballXdir = -1;
    private int ballYdir = -2;

    private int currentLevel = 1;
    private int lives = 3;

    private MapGenerator map;

    public Gameplay() {
        map = new MapGenerator(3, 7); // Level 1 bricks
        addKeyListener(this);
        setFocusable(true);
        setFocusTraversalKeysEnabled(false);
        timer = new Timer(delay, this);
        timer.start();
    }

    public void paint(Graphics g) {
        // Background
        g.setColor(Color.black);
        g.fillRect(1, 1, 692, 592);

        // Borders
        g.setColor(Color.yellow);
        g.fillRect(0, 0, 3, 592);
        g.fillRect(0, 0, 692, 3);
        g.fillRect(691, 0, 3, 592);

        // Score
        g.setColor(Color.white);
        g.setFont(new Font("serif", Font.BOLD, 18));
        g.drawString("Score: " + score, 560, 30);
        g.drawString("Lives: " + lives, 460, 30);
        g.drawString("Level: " + currentLevel, 360, 30);

        // Map
        map.draw((Graphics2D) g);

        // Paddle
        g.setColor(Color.green);
        g.fillRect(playerX, 550, getPaddleWidth(), 8);

        // Ball
        g.setColor(Color.yellow);
        g.fillOval(ballPosX, ballPosY, 20, 20);

        if (totalBricks <= 0) {
            if (currentLevel < 3) {
                nextLevel();
                return;
            } else {
                play = false;
                ballXdir = 0;
                ballYdir = 0;
                g.setColor(Color.red);
                g.setFont(new Font("serif", Font.BOLD, 30));
                g.drawString("🎉 You Won! Final Score: " + score, 190, 300);

                g.setFont(new Font("serif", Font.BOLD, 20));
                g.drawString("Press Enter to Restart", 240, 350);
            }
        }

        if (ballPosY > 570) {
            lives--;
            if (lives > 0) {
                resetBall();
            } else {
                play = false;
                ballXdir = 0;
                ballYdir = 0;
                g.setColor(Color.red);
                g.setFont(new Font("serif", Font.BOLD, 30));
                g.drawString("Game Over! Score: " + score, 190, 300);

                g.setFont(new Font("serif", Font.BOLD, 20));
                g.drawString("Press Enter to Restart", 230, 350);
            }
        }

        g.dispose();
    }

    private void nextLevel() {
        currentLevel++;
        play = false;
        ballPosX = 120;
        ballPosY = 350;
        ballXdir = -1 - currentLevel;
        ballYdir = -2 - currentLevel;
        playerX = 310;
        map = new MapGenerator(currentLevel + 2, 7); // more rows
        totalBricks = (currentLevel + 2) * 7;
        repaint();

        play = true;
    }

    private void resetBall() {
        play = false;
        ballPosX = 120;
        ballPosY = 350;
        ballXdir = -1;
        ballYdir = -2;
        playerX = 310;
    }

    private int getPaddleWidth() {
        return 100 - (currentLevel - 1) * 20; // decreases with each level
    }

    public void actionPerformed(ActionEvent e) {
        timer.start();

        if (play) {
            if (new Rectangle(ballPosX, ballPosY, 20, 20)
                    .intersects(new Rectangle(playerX, 550, getPaddleWidth(), 8))) {
                ballYdir = -ballYdir;
            }

            A:
            for (int i = 0; i < map.map.length; i++) {
                for (int j = 0; j < map.map[0].length; j++) {
                    if (map.map[i][j] > 0) {
                        int brickX = j * map.brickWidth + 80;
                        int brickY = i * map.brickHeight + 50;
                        int brickWidth = map.brickWidth;
                        int brickHeight = map.brickHeight;

                        Rectangle rect = new Rectangle(brickX, brickY, brickWidth, brickHeight);
                        Rectangle ballRect = new Rectangle(ballPosX, ballPosY, 20, 20);

                        if (ballRect.intersects(rect)) {
                            map.setBrickValue(0, i, j);
                            totalBricks--;
                            score += 5;

                            if (ballPosX + 19 <= rect.x || ballPosX + 1 >= rect.x + rect.width)
                                ballXdir = -ballXdir;
                            else
                                ballYdir = -ballYdir;

                            break A;
                        }
                    }
                }
            }

            ballPosX += ballXdir;
            ballPosY += ballYdir;

            if (ballPosX < 0) ballXdir = -ballXdir;
            if (ballPosY < 0) ballYdir = -ballYdir;
            if (ballPosX > 670) ballXdir = -ballXdir;
        }

        repaint();
    }

    public void keyTyped(KeyEvent e) {}
    public void keyReleased(KeyEvent e) {}

    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_RIGHT) {
            if (playerX >= 600) playerX = 600;
            else moveRight();
        }

        if (e.getKeyCode() == KeyEvent.VK_LEFT) {
            if (playerX < 10) playerX = 10;
            else moveLeft();
        }

        if (e.getKeyCode() == KeyEvent.VK_ENTER) {
            if (!play) {
                score = 0;
                lives = 3;
                currentLevel = 1;
                totalBricks = 21;
                playerX = 310;
                ballPosX = 120;
                ballPosY = 350;
                ballXdir = -1;
                ballYdir = -2;
                map = new MapGenerator(3, 7);
                repaint();
            }
        }
    }

    public void moveRight() {
        play = true;
        playerX += 20;
    }

    public void moveLeft() {
        play = true;
        playerX -= 20;
    }
}
