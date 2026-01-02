package sonnicon.jade.content;

import com.badlogic.gdx.physics.box2d.BodyDef;
import com.badlogic.gdx.physics.box2d.PolygonShape;
import sonnicon.jade.entity.Entity;
import sonnicon.jade.entity.components.graphical.ChunkDrawComponent;
import sonnicon.jade.entity.components.storage.EntitySizeComponent;
import sonnicon.jade.entity.components.storage.StorableComponent;
import sonnicon.jade.entity.components.storage.StorageComponent;
import sonnicon.jade.entity.components.usage.UseFunctionComponent;
import sonnicon.jade.entity.components.weapon.ClickSwingComponent;
import sonnicon.jade.entity.components.world.DynamicCollisionComponent;
import sonnicon.jade.game.EntityStorage;
import sonnicon.jade.game.IPosition;
import sonnicon.jade.graphics.RenderLayer;
import sonnicon.jade.graphics.TextureSet;
import sonnicon.jade.graphics.Textures;
import sonnicon.jade.world.Tile;

public class ItemPrinter {
	public static Entity printItemDebug(IPosition location) {
		Entity result = new Entity();
		result.addComponents(
				new ChunkDrawComponent(new TextureSet("item-debug"),
						Tile.TILE_SIZE, Tile.TILE_SIZE, RenderLayer.objects),
				EntitySizeComponent.medium,
				new StorableComponent("teleporter box", "Teleport user to clicked position. Is also a box.",
						Textures.atlasFindDrawable("item-debug")),
				new StorageComponent(new EntityStorage()),
				new UseFunctionComponent((Entity user, Float x, Float y) -> {
					user.moveTo(user.getWorld(), x, y, 0f);
					return true;
				})
		);
		result.moveTo(location);
		return result;
	}

	public static Entity printWeaponDebug(IPosition location) {
		PolygonShape shape = new PolygonShape();
		shape.setAsBox(Tile.TILE_SIZE * 0.5f, Tile.TILE_SIZE * 1.5f);

		Entity result = new Entity();
		result.addComponents(
				new ChunkDrawComponent(new TextureSet("item-weapon"),
						Tile.TILE_SIZE * 0.5f, Tile.TILE_SIZE * 1.5f, RenderLayer.objects),
				EntitySizeComponent.medium,
				new StorableComponent("debug weapon", "for swinging", Textures.atlasFindDrawable("item-weapon")),
				new DynamicCollisionComponent()
						.setup(shape, c -> {
							DynamicCollisionComponent dc = (DynamicCollisionComponent) c;
							dc.setType(BodyDef.BodyType.DynamicBody);
							dc.setDamping(2f, 3f);
						}),
				new ClickSwingComponent()
		);

		result.moveTo(location);
//		shape.dispose();
		return result;
	}
}
