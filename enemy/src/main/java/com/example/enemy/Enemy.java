package com.example.enemy;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.Pane;
import java.util.Random;

public class Enemy extends Entity
{
    // directions
    public enum Direction
    {
        UP,
        DOWN,
        LEFT,
        RIGHT
    }
    // state
    public enum State
    {
        ALIVE,
        DYING,
        DEAD
    }

    private Direction direction;
    private State state = State.ALIVE;

    private final int TILE_SIZE = 32;
    private final double speed = 1.0;

    private Image[] deathFrames;
    private int deathFrameIndex = 0;
    private long lastFrameTime = 0;

    private Random random = new Random();

    public Enemy(double startX, double startY, String walkSpritePath, String[] deathSpritePaths)
    {
        this.x = startX;
        this.y = startY;

        // normal sprite
        Image image = new Image(walkSpritePath);
        this.sprite = new ImageView(image);
        this.sprite.setFitWidth(TILE_SIZE);
        this.sprite.setFitHeight(TILE_SIZE);

        // load death animation frames
        deathFrames = new Image[deathSpritePaths.length];
        for (int i = 0; i < deathSpritePaths.length; i++)
        {
            deathFrames[i] = new Image(deathSpritePaths[i]);
        }

        changeDirection();
        updateSpritePosition();
    }

    @Override
    public void update()
    {
        if (state == State.DEAD)
            return;

        if (state == State.DYING)
        {
            playDeathAnimation();
            return;
        }

        move();

        if (isBlocked()) {
            undoMove();
            moveAwayFromWall();
        }

        updateSpritePosition();
    }
    // move

    private void move()
    {
        switch (direction)
        {
            case UP    -> y -= speed;
            case DOWN  -> y += speed;
            case LEFT  -> x -= speed;
            case RIGHT -> x += speed;
        }
    }

    // Switch to opposite or random direction in case of wall block
    private void moveAwayFromWall()
    {
        switch (direction)
        {
            case UP    -> direction = Direction.DOWN;
            case DOWN  -> direction = Direction.UP;
            case LEFT  -> direction = Direction.RIGHT;
            case RIGHT -> direction = Direction.LEFT;
        }

        // Optional small randomness
        if (random.nextInt(100) < 30)
        {
            changeDirection();
        }
    }

    private void changeDirection()
    {
        Direction[] dirs = Direction.values();
        direction = dirs[random.nextInt(dirs.length)];
    }

    private void undoMove()
    {
        switch (direction) {
            case UP    -> y += speed;
            case DOWN  -> y -= speed;
            case LEFT  -> x += speed;
            case RIGHT -> x -= speed;
        }
    }

    private boolean isBlocked()
    {
        // Hook into your TILE MAP collision
        // Example check:
        // return map.isWallAt((int)x / TILE_SIZE, (int)y / TILE_SIZE);

        return false; // replace with real logic
    }

    // bombed

    public void checkBombCollision(double bombX, double bombY, double radius)
    {
        if (state != State.ALIVE) return;

        double dx = (x + TILE_SIZE / 2) - bombX;
        double dy = (y + TILE_SIZE / 2) - bombY;

        double distance = Math.sqrt(dx * dx + dy * dy);

        if (distance < radius)
        {
            die();
        }
    }

    private void die()
    {
        state = State.DYING;
        deathFrameIndex = 0;
    }

    private void playDeathAnimation()
    {

        if (deathFrameIndex >= deathFrames.length)
        {
            state = State.DEAD;
            sprite.setVisible(false);
            return;
        }

        long now = System.nanoTime();
        if (now - lastFrameTime > 150_000_000) { // 150ms
            sprite.setImage(deathFrames[deathFrameIndex]);
            deathFrameIndex++;
            lastFrameTime = now;
        }
    }

    // render sprite

    private void updateSpritePosition() {
        sprite.setTranslateX(x);
        sprite.setTranslateY(y);
    }

    @Override
    public void render(Pane layer) {
        if (!layer.getChildren().contains(sprite)) {
            layer.getChildren().add(sprite);
        }
    }

    public boolean isDead() {
        return state == State.DEAD;
    }

    public ImageView getSprite() {
        return sprite;
    }
}

