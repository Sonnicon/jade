package sonnicon.jade.world;

import com.badlogic.gdx.math.Vector2;
import sonnicon.jade.input.WorldInput;
import sonnicon.jade.util.IDebuggable;
import sonnicon.jade.util.Utils;

import java.util.HashMap;
import java.util.Map;

public class World implements IDebuggable {
    public final HashMap<Integer, Chunk> chunks = new HashMap<>();
    public com.badlogic.gdx.physics.box2d.World physicsWorld;

    public World() {
        new WorldInput();
        this.physicsWorld = new com.badlogic.gdx.physics.box2d.World(new Vector2(), true);
    }

    public Tile getTile(int x, int y) {
        short chunkX = (short) Math.floorDiv(x, Chunk.CHUNK_SIZE);
        short chunkY = (short) Math.floorDiv(y, Chunk.CHUNK_SIZE);
        Chunk chunk = chunks.get(Chunk.getHashcode(chunkX, chunkY));
        if (chunk == null) {
            return null;
        }
        return chunk.getTile((short) (x % Chunk.CHUNK_SIZE), (short) (y % Chunk.CHUNK_SIZE));
    }

    public Tile getTile(float x, float y) {
        return getTile((int) (x / Tile.TILE_SIZE), (int) (y / Tile.TILE_SIZE));
    }

    @Override
    public Map<Object, Object> debugProperties() {
        return Utils.mapFrom("chunks", chunks);
    }
}
