package sonnicon.jade.content;

import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.PolygonShape;
import sonnicon.jade.entity.Entity;
import sonnicon.jade.entity.components.DebugComponent;
import sonnicon.jade.entity.components.graphical.ChunkDrawComponent;
import sonnicon.jade.entity.components.graphical.FowDrawComponent;
import sonnicon.jade.entity.components.graphical.WallDrawComponent;
import sonnicon.jade.entity.components.world.DynamicCollisionComponent;
import sonnicon.jade.entity.components.world.StaticCollisionComponent;
import sonnicon.jade.graphics.RenderLayer;
import sonnicon.jade.graphics.TextureSet;
import sonnicon.jade.world.Tile;

public class WorldPrinter {
    private static final TextureSet wallTextures = new TextureSet("debug");
    private static final TextureSet floorTextures = new TextureSet("debug2");

    private static final PolygonShape WALL_SHAPE = new PolygonShape();

    static {
        WALL_SHAPE.setAsBox(Tile.HALF_TILE_SIZE, Tile.HALF_TILE_SIZE);
    }

    public static Entity printFloorEntity(Tile location) {
        Entity floorEntity = new Entity();
        floorEntity.addComponents(
                new DebugComponent(),
                new ChunkDrawComponent(floorTextures, Tile.TILE_SIZE, Tile.TILE_SIZE, RenderLayer.floor));
        floorEntity.moveTo(location);
        return floorEntity;
    }

    public static Entity printWallEntity(Tile location) {
        Entity wallEntity = new Entity();
        wallEntity.addComponents(
                new DebugComponent(),
                new WallDrawComponent(wallTextures),
                new FowDrawComponent()
        );

        StaticCollisionComponent collisionComponent = new StaticCollisionComponent().setup(WALL_SHAPE, null);
        wallEntity.addComponents(collisionComponent);

        wallEntity.moveTo(location);
        return wallEntity;
    }

    public static Entity printRedboxEntity(Tile location) {
        Entity redboxEntity = new Entity();
        redboxEntity.addComponents(
                new ChunkDrawComponent(new TextureSet("debug-redbox"), 96f, 16f, RenderLayer.objects)
        );

        PolygonShape shape = new PolygonShape();
        shape.setAsBox(48f, 8f);
        StaticCollisionComponent collisionComponent = new StaticCollisionComponent().setup(shape, null);
        redboxEntity.addComponents(collisionComponent);
//        shape.dispose();

        redboxEntity.moveTo(location);
        redboxEntity.moveBy(0f, 0f, 45f);
        return redboxEntity;
    }
}
