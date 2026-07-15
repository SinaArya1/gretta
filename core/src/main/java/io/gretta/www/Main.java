package io.gretta.www;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import io.gretta.www.entities.Levels;
import io.gretta.www.entities.TileMap;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main extends ApplicationAdapter {


    ShapeRenderer shapeRenderer;
    TileMap tileMap;

    // Player
    float playerX     = 64;
    float playerY     = 32;   // one tile above the floor
    float playerWidth  = 28;  // slightly narrower than a tile to feel good
    float playerHeight = 44;

    // Physics constants
    static final float GRAVITY    = -900f;
    static final float MOVE_SPEED = 220f;
    static final float JUMP_FORCE = 500f;

    float   velocityX  = 0;
    float   velocityY  = 0;
    boolean isGrounded = false;

    @Override
    public void create() {
        shapeRenderer = new ShapeRenderer();
        tileMap = new TileMap(Levels.LEVEL_1);
    }

    @Override
    public void render() {
        float delta = Math.min(Gdx.graphics.getDeltaTime(), 0.05f);

        handleInput();
        applyGravity(delta);
        moveAndCollide(delta);
        draw();
    }

    @Override
    public void dispose() {
        shapeRenderer.dispose();
    }

    private void handleInput() {
        if (Gdx.input.isKeyPressed(Input.Keys.LEFT))       velocityX = -MOVE_SPEED;
        else if (Gdx.input.isKeyPressed(Input.Keys.RIGHT)) velocityX =  MOVE_SPEED;
        else                                               velocityX =  0;

        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE) && isGrounded) {
            velocityY  = JUMP_FORCE;
            isGrounded = false;
        }
    }

    private void applyGravity(float delta) {
        velocityY += GRAVITY * delta;
    }

    /**
     * Move on X, resolve tile collisions, then move on Y, resolve again.
     * Separating axes prevents corner-catching bugs.
     */
    private void moveAndCollide(float delta) {
        // ── X axis ──
        playerX += velocityX * delta;
        resolveX();

        // ── Y axis ──
        playerY += velocityY * delta;
        resolveY();
    }

    private void resolveX() {
        // The Y range of tiles the player spans (inset slightly to ignore floor/ceiling edge)
        int tyBottom = tileMap.toTileY(playerY + 2);
        int tyTop    = tileMap.toTileY(playerY + playerHeight - 2);

        if (velocityX < 0) { // moving left → check left edge
            int txLeft = tileMap.toTileX(playerX);
            for (int ty = tyBottom; ty <= tyTop; ty++) {
                if (tileMap.isSolid(txLeft, ty)) {
                    playerX   = tileMap.tileToWorldX(txLeft + 1); // push right of wall
                    velocityX = 0;
                    break;
                }
            }
        } else if (velocityX > 0) { // moving right → check right edge
            int txRight = tileMap.toTileX(playerX + playerWidth);
            for (int ty = tyBottom; ty <= tyTop; ty++) {
                if (tileMap.isSolid(txRight, ty)) {
                    playerX   = tileMap.tileToWorldX(txRight) - playerWidth; // push left of wall
                    velocityX = 0;
                    break;
                }
            }
        }
    }

    private void resolveY() {
        isGrounded = false;

        // The X range of tiles the player spans (inset slightly to avoid wall edges)
        int txLeft  = tileMap.toTileX(playerX + 2);
        int txRight = tileMap.toTileX(playerX + playerWidth - 2);

        if (velocityY <= 0) { // falling → check feet
            int tyBottom = tileMap.toTileY(playerY);
            for (int tx = txLeft; tx <= txRight; tx++) {
                if (tileMap.isSolid(tx, tyBottom)) {
                    playerY    = tileMap.tileToWorldY(tyBottom + 1); // snap to tile top
                    velocityY  = 0;
                    isGrounded = true;
                    break;
                }
            }
        }

        if (velocityY > 0) { // jumping → check head
            int tyTop = tileMap.toTileY(playerY + playerHeight);
            for (int tx = txLeft; tx <= txRight; tx++) {
                if (tileMap.isSolid(tx, tyTop)) {
                    playerY   = tileMap.tileToWorldY(tyTop) - playerHeight; // snap below tile
                    velocityY = 0;
                    break;
                }
            }
        }
    }

    private void draw() {
        Gdx.gl.glClearColor(0.12f, 0.12f, 0.18f, 1f);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        tileMap.render(shapeRenderer);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(isGrounded ? Color.CYAN : Color.YELLOW);
        shapeRenderer.rect(playerX, playerY, playerWidth, playerHeight);
        shapeRenderer.end();
    }


}
