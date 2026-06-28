package io.gretta.www;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main extends ApplicationAdapter {


    ShapeRenderer shapeRenderer;


    float playerX = 100;
    float playerY = 300;
    float playerWidth = 32;
    float playerHeight = 48;

    // Physics
    float velocityX = 0;
    float velocityY = 0;
    final float GRAVITY = -800f;
    final float MOVE_SPEED = 250f;
    final float JUMP_FORCE = 500f;

    // State
    boolean isGrounded = false;
    Rectangle floor;

    @Override
    public void create() {
        shapeRenderer = new ShapeRenderer();
        floor = new Rectangle(0, 40, Gdx.graphics.getWidth(), 10);
    }

    @Override
    public void render() {
        float delta = Gdx.graphics.getDeltaTime();
        delta = Math.min(delta, 0.05f);

        handleInput(delta);
        applyPhysics(delta);
        handleCollision();

        draw();
    }

    @Override
    public void dispose() {
        shapeRenderer.dispose();
    }

    private void handleInput(float delta) {
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            velocityX = -MOVE_SPEED;
        } else if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            velocityX = MOVE_SPEED;
        } else {
            velocityX = 0;
        }

        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE) && isGrounded) {
            velocityY = JUMP_FORCE;
            isGrounded = false;
        }
    }

    private void applyPhysics(float delta) {
        velocityY += GRAVITY * delta;

        playerX += velocityX * delta;
        playerY += velocityY * delta;
    }

    private void handleCollision() {
        Rectangle playerRect = new Rectangle(playerX, playerY, playerWidth, playerHeight);

        if (playerRect.overlaps(floor)) {
            playerY = floor.y + floor.height;
            velocityY = 0;
            isGrounded = true;
        } else {
            isGrounded = false;
        }

        if (playerX < 0) playerX = 0;
        if (playerX + playerWidth > Gdx.graphics.getWidth()) {
            playerX = Gdx.graphics.getWidth() - playerWidth;
        }
    }

    private void draw() {
        // Clear
        Gdx.gl.glClearColor(0.15f, 0.15f, 0.2f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        // Floor — white
        shapeRenderer.setColor(Color.WHITE);
        shapeRenderer.rect(floor.x, floor.y, floor.width, floor.height);

        // Player — cyan, or yellow when airborne so you can see the state
        shapeRenderer.setColor(isGrounded ? Color.CYAN : Color.YELLOW);
        shapeRenderer.rect(playerX, playerY, playerWidth, playerHeight);

        shapeRenderer.end();
    }


}
