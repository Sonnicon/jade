package sonnicon.jade.entity.components.graphical;

import sonnicon.jade.entity.Entity;
import sonnicon.jade.game.IPosition;
import sonnicon.jade.generated.EventTypes;
import sonnicon.jade.graphics.RenderLayer;
import sonnicon.jade.graphics.TextureSet;
import sonnicon.jade.util.Point;
import sonnicon.jade.world.Chunk;
import sonnicon.jade.world.Tile;

public class ChunkDrawComponent extends WorldDrawComponent {

	protected Chunk renderingChunk;

	private static final EventTypes.EntityMoveEvent moveEvent = (Entity e, IPosition from, IPosition to) -> {
		e.getComponentFuzzy(ChunkDrawComponent.class).onMoveEvent(from, to);
	};

	protected void onMoveEvent(IPosition from, IPosition to) {
		Chunk newChunk;
		if (to.getWorld() == null) {
			newChunk = null;
		} else {
			Tile newTile = to.getTile();
			newChunk = newTile != null ? newTile.chunk : null;
		}

		if (newChunk != renderingChunk) {
			if (renderingChunk != null) {
				renderingChunk.removeRenderable(this);
			}
			if (newChunk != null) {
				newChunk.addRenderable(this, layer);
				renderingChunk = newChunk;
			}
		}
	}

	public ChunkDrawComponent() {

	}

	public ChunkDrawComponent(TextureSet textures, float width, float height, RenderLayer layer) {
		super(textures, width, height, layer);
	}

	public ChunkDrawComponent(TextureSet textures, float size, RenderLayer layer) {
		super(textures, size, size, layer);
	}

	@Override
	public void addToEntity(Entity entity) {
		super.addToEntity(entity);
		entity.events.register(moveEvent);
		onMoveEvent(Point.NAN, entity);
	}

	@Override
	public void removeFromEntity(Entity entity) {
		super.removeFromEntity(entity);
		onMoveEvent(entity, Point.NAN);
		entity.events.unregister(moveEvent);
	}

	@Override
	public ChunkDrawComponent copy() {
		return (ChunkDrawComponent) super.copy();
	}
}
