package io.gretta.www.entities;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

public class TileMap {
    public static final int TILE_SIZE = 32;

    // Tile type constants — add more later (spikes, ladders, etc.)
    public static final int EMPTY  = 0;
    public static final int SOLID  = 1;

    private final int[][] tiles;   // tiles[row][col], row 0 = VISUAL TOP of map
    public  final int mapWidth;
    public  final int mapHeight;

    public TileMap(int[][] levelData) {
        this.tiles     = levelData;
        this.mapHeight = levelData.length;
        this.mapWidth  = levelData[0].length;
    }

    // ── Coordinate conversion ────────────────────────────────────────────────

    /** World X → tile column */
    public int toTileX(float worldX) {
        return (int)(worldX / TILE_SIZE);
    }

    /**
     * World Y → tile row index in *world* orientation (0 = bottom tile row).
     * The internal array is stored top-down; this handles the flip.
     */
    public int toTileY(float worldY) {
        return (int)(worldY / TILE_SIZE);
    }

    /** Bottom-left world X of a tile column */
    public float tileToWorldX(int tileX) {
        return tileX * TILE_SIZE;
    }

    /** Bottom-left world Y of a tile row (world-oriented, 0 = bottom) */
    public float tileToWorldY(int tileY) {
        return tileY * TILE_SIZE;
    }

    // ── Collision query ──────────────────────────────────────────────────────

    /**
     * Is the tile at (tileX, tileY) solid?
     * tileY=0 is the bottom of the world; out-of-bounds is treated as solid.
     */
    public boolean isSolid(int tileX, int tileY) {
        if (tileX < 0 || tileX >= mapWidth || tileY < 0 || tileY >= mapHeight)
            return true; // world boundary = solid wall
        int row = mapHeight - 1 - tileY; // flip: array row 0 = visual top
        return tiles[row][tileX] == SOLID;
    }

    // ── Rendering ────────────────────────────────────────────────────────────

    public void render(ShapeRenderer sr) {
        sr.begin(ShapeRenderer.ShapeType.Filled);

        for (int row = 0; row < mapHeight; row++) {
            for (int col = 0; col < mapWidth; col++) {
                if (tiles[row][col] == SOLID) {
                    int   tileY = mapHeight - 1 - row; // flip to world orientation
                    float wx    = col   * TILE_SIZE;
                    float wy    = tileY * TILE_SIZE;

                    // Base tile
                    sr.setColor(new Color(0.44f, 0.44f, 0.50f, 1f));
                    sr.rect(wx, wy, TILE_SIZE, TILE_SIZE);

                    // Top highlight — makes tiles feel solid
                    sr.setColor(new Color(0.62f, 0.62f, 0.68f, 1f));
                    sr.rect(wx, wy + TILE_SIZE - 3, TILE_SIZE, 3);

                    // Left highlight
                    sr.rect(wx, wy, 3, TILE_SIZE - 3);
                }
            }
        }

        sr.end();
    }
}
