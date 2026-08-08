package io.gretta.www;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.math.Rectangle;
import io.gretta.www.entities.Levels;
import io.gretta.www.entities.TileMap;

/** {@link com.badlogic.gdx.ApplicationListener} implementation shared by all platforms. */
public class Main extends ApplicationAdapter {


    ShapeRenderer shapeRenderer;
    TileMap tileMap;

    OrthographicCamera camera;
    OrthographicCamera hudCamera;


    float playerX     = 64;
    float playerY     = 32;   // one tile above the floor
    float playerWidth  = 28;  // slightly narrower than a tile to feel good
    float playerHeight = 44;

    // How fast the camera catches up to the player (0=no movement, 1=instant snap)
    static final float CAMERA_LERP = 0.08f;

    // Viewport size — the "window into the world"
    static final float VIEW_WIDTH  = 640;
    static final float VIEW_HEIGHT = 480;
    // Player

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

        camera = new OrthographicCamera();
        camera.setToOrtho(false, VIEW_WIDTH, VIEW_HEIGHT);

        // Start the camera centered on the player immediately (no lerp on first frame)
        camera.position.set(playerX, playerY, 0);
        camera.update();

        hudCamera = new OrthographicCamera();
        hudCamera.setToOrtho(false, VIEW_WIDTH, VIEW_HEIGHT);
        hudCamera.update();
    }

    @Override
    public void render() {
        float delta = Math.min(Gdx.graphics.getDeltaTime(), 0.05f);

        handleInput();
        applyGravity(delta);
        moveAndCollide(delta);
        updateCamera();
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

        // ── World (camera follows player) ──
        shapeRenderer.setProjectionMatrix(camera.combined);
        tileMap.render(shapeRenderer);

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(isGrounded ? Color.CYAN : Color.YELLOW);
        shapeRenderer.rect(playerX, playerY, playerWidth, playerHeight);
        shapeRenderer.end();

        // ── HUD (fixed to screen) ──
        shapeRenderer.setProjectionMatrix(hudCamera.combined);
        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);

        // Simple health bar — 3 red squares top-left
        shapeRenderer.setColor(Color.RED);
        shapeRenderer.rect(10, VIEW_HEIGHT - 30, 20, 20);
        shapeRenderer.rect(36, VIEW_HEIGHT - 30, 20, 20);
        shapeRenderer.rect(62, VIEW_HEIGHT - 30, 20, 20);

        shapeRenderer.end();
    }

    private void updateCamera() {
        float worldWidth  = tileMap.mapWidth  * TileMap.TILE_SIZE;
        float worldHeight = tileMap.mapHeight * TileMap.TILE_SIZE;

        float targetX = playerX + playerWidth  / 2f;
        float targetY = playerY + playerHeight / 2f;

        float dx = targetX - camera.position.x;
        float dy = targetY - camera.position.y;

        // Snap if close enough, otherwise lerp
        camera.position.x = Math.abs(dx) < 0.5f ? targetX : camera.position.x + dx * CAMERA_LERP;
        camera.position.y = Math.abs(dy) < 0.5f ? targetY : camera.position.y + dy * CAMERA_LERP;

        float halfW = VIEW_WIDTH  / 2f;
        float halfH = VIEW_HEIGHT / 2f;
        camera.position.x = MathUtils.clamp(camera.position.x, halfW, worldWidth  - halfW);
        camera.position.y = MathUtils.clamp(camera.position.y, halfH, worldHeight - halfH);

        camera.update();
    }


}
