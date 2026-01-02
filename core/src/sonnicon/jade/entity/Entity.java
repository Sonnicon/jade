package sonnicon.jade.entity;

import sonnicon.jade.EventGenerator;
import sonnicon.jade.Jade;
import sonnicon.jade.entity.components.Component;
import sonnicon.jade.game.IPosition;
import sonnicon.jade.game.IPositionMoving;
import sonnicon.jade.generated.EventTypes;
import sonnicon.jade.util.*;
import sonnicon.jade.world.Tile;
import sonnicon.jade.world.World;

import java.awt.geom.Point2D;
import java.util.*;
import java.util.stream.Stream;

//todo velocity change events
@EventGenerator(id = "EntityComponentAdd", param = {Entity.class, Component.class}, label = {"entity", "component"})
@EventGenerator(id = "EntityComponentRemove", param = {Entity.class, Component.class}, label = {"entity", "component"})
@EventGenerator(id = "EntityTraitAdd", param = {Entity.class, Traits.Trait.class}, label = {"entity", "trait"})
@EventGenerator(id = "EntityTraitRemove", param = {Entity.class, Traits.Trait.class}, label = {"entity", "trait"})
//Note: This does not fire on dynamic physics bodies (they just move too darn much)
@EventGenerator(id = "EntityMove", param = {Entity.class, IPosition.class, IPosition.class},
        label = {"entity", "from", "to"})
public class Entity implements ICopyable, IComparable, IDebuggable, IPositionMoving {
    public HashMap<Class<? extends Component>, Component> components;
    protected Traits traits;
    protected final int id;
    protected IPositionMoving positionProvider = Point.NAN.copy();
    private static int nextId = 1;

    public final Events events = new Events();

    public Entity() {
        components = new HashMap<>();
        traits = new Traits();
        id = nextId++;

        events.register((EventTypes.EntityMoveEvent) Entity::handleEntityMoveEvent);
    }

    public Entity(Component... components) {
        this();
        addComponents(components);
    }

    public Entity addComponents(Component... comps) {
        for (Component component : comps) {
            addComponent(component);
        }
        return this;
    }

    public void addTrait(Traits.Trait trait) {
        traits.addTrait(trait);
        EventTypes.EntityTraitAddEvent.handle(events, this, trait);
    }

    public Entity addTraits(Traits.Trait... traits) {
        for (Traits.Trait trait : traits) {
            addTrait(trait);
        }
        return this;
    }

    public void removeTrait(Traits.Trait trait) {
        traits.removeTrait(trait);
        EventTypes.EntityTraitRemoveEvent.handle(events, this, trait);
    }

    public Entity removeTraits(Traits.Trait... traits) {
        for (Traits.Trait trait : traits) {
            removeTrait(trait);
        }
        return this;
    }

    public boolean canAddComponent(Component component) {
        if (component == null) {
            return false;
        }

        if (component.entity != null || components.containsKey(component.getKeyClass())) {
            return false;
        }
        return component.canAddToEntity(this);
    }

    public boolean canRemoveComponent(Component component) {
        if (component == null) {
            return false;
        }

        if (component.entity != this || !hasComponent(component.getClass())) {
            return false;
        }
        return component.canRemoveFromEntity(this);
    }

    public boolean addComponent(Component component) {
        if (!canAddComponent(component)) {
            return false;
        }

        components.put(component.getKeyClass(), component);
        component.addToEntity(this);
        EventTypes.EntityComponentAddEvent.handle(events, this, component);
        return true;
    }

    public boolean removeComponent(Component component) {
        if (!canRemoveComponent(component)) {
            return false;
        }

        components.remove(component.getKeyClass(), component);
        component.removeFromEntity(this);
        EventTypes.EntityComponentRemoveEvent.handle(events, this, component);
        return true;
    }

    public boolean removeComponent(Class<? extends Component> type) {
        return removeComponent(getComponent(type));
    }

    public <T extends Component> T getComponent(Class<T> type) {
        return (T) components.getOrDefault(type, null);
    }

    public <T extends Component> T getComponentFuzzy(Class<T> type) {
        T comp = getComponent(type);
        if (comp != null) {
            return comp;
        }
        Optional<T> opt = (Optional<T>) findComponentsFuzzy(type).findAny();
        return opt.orElse(null);
    }

    // todo find a way to make the bound include T and Component
    public <T> Stream<? extends T> findComponentsFuzzy(Class<T> type) {
        return (Stream<? extends T>) components.entrySet().stream()
                .filter(entry -> type.isAssignableFrom(entry.getKey()))
                .map(Map.Entry::getValue);
    }

    public boolean hasComponent(Class<? extends Component> type) {
        return components.containsKey(type);
    }

    public boolean hasComponentFuzzy(Class<? extends Component> type) {
        if (hasComponent(type)) {
            return true;
        } else {
            return components.entrySet().stream().anyMatch(entry -> type.isAssignableFrom(entry.getKey()));
        }
    }

    @Override
    public Entity copy() {
        Entity newEntity = new Entity();

        // Component dependency order resolution

        // Output list of sort
        LinkedList<Class<? extends Component>> ordered = new LinkedList<>();
        // Map of node:outgoing graph links
        Map<Class<?>, HashSet<Class<? extends Component>>> graph = new HashMap<>();
        components.forEach((key, value) -> graph.put(key, value.getDependencies()));
        // Nodes without incoming edges
        HashSet<Class<? extends Component>> roots = new HashSet<>(components.keySet());
        HashSet<Class<? extends Component>> newRoots = new HashSet<>();
        graph.values().stream()
                .filter(Objects::nonNull)
                .forEach(set -> set.forEach(roots::remove));

        while (!roots.isEmpty()) {
            Iterator<Class<? extends Component>> iter = roots.iterator();

            while (iter.hasNext()) {
                Class<? extends Component> node = iter.next();
                iter.remove();
                ordered.add(node);
                HashSet<Class<? extends Component>> nodeSet = graph.getOrDefault(node, null);
                if (nodeSet == null) {
                    continue;
                }
                Iterator<Class<? extends Component>> iter2 = nodeSet.iterator();
                while (iter2.hasNext()) {
                    Class<? extends Component> edge = iter2.next();
                    iter2.remove();
                    if (graph.values().stream().filter(Objects::nonNull).noneMatch(set -> set.contains(edge))) {
                        newRoots.add(edge);
                    }
                }
            }
            roots.addAll(newRoots);
            newRoots.clear();
        }

        ordered.descendingIterator().forEachRemaining(comp -> newEntity.addComponent(components.get(comp).copy()));

        traits.copyTo(newEntity.traits);

        return newEntity;
    }

    @Override
    public boolean compare(IComparable o) {
        if (!(o instanceof Entity)) {
            return false;
        }
        Entity other = (Entity) o;

        if (!traits.equals(other.traits) ||
                components.size() != other.components.size()) {
            return false;
        }

        for (Map.Entry<Class<? extends Component>, Component> comp : components.entrySet()) {
            if (!other.components.containsKey(comp.getKey()) ||
                    !comp.getValue().compare(other.getComponent(comp.getKey()))) {
                return false;
            }
        }
        return true;
    }

    @Override
	public void moveTo(World world, float x, float y, float r) {
		World fromWorld = world;
        float fromX = this.getX();
        float fromY = this.getY();
        float fromR = this.getR();

        positionProvider.moveTo(world, x, y, r);
        events.handle(EventTypes.EntityMoveEvent.class, this, Point.at(fromWorld, fromX, fromY, fromR), this);
    }

    @Override
    public Map<Object, Object> debugProperties() {
        return Utils.mapFrom(
                "components", components,
                "traits", traits,
                "id", id,
                "events", events,
                "getX", getX(), "getY", getY(), "getR", getR(),
                "getTile", getTile());
    }

    @Override
    public String debugName() {
        return IDebuggable.super.debugName() + " (" + components.size() + " components)";
    }

    @Override
    public Map<Object, Runnable> debugActions() {
        return Utils.mapFrom(
                "Move to null", (Runnable) () -> moveTo(Point.NAN),
                "Move to camera", (Runnable) () -> moveTo(getWorld(), Jade.renderer.camera.position, 0f),
                "Rotate 15 Clockwise", (Runnable) () -> moveBy(0f, 0f, 15f),
                "Snap to tile", (Runnable) () -> moveTo(getWorld(), getTile().getX(), getTile().getY(), getTile().getR())
        );
    }

    @Override
    public float getX() {
        return positionProvider.getX();
    }

    @Override
    public float getY() {
        return positionProvider.getY();
    }

    @Override
    public float getR() {
        return positionProvider.getR();
    }

    @Override
    public World getWorld() {
        return positionProvider.getWorld();
    }

    public void setCollisionProvider(IPositionMoving newProvider) {
        newProvider.moveTo(this.positionProvider);
        this.positionProvider = newProvider;
    }

    protected void handleEntityMoveEvent(IPosition from, IPosition to) {
        Tile tileFrom = from.getTile();
        Tile tileTo = to.getTile();

        if (tileFrom != tileTo) {
            if (tileFrom != null) {
                tileFrom.entities.remove(this);
            }
            if (tileTo != null) {
                tileTo.entities.add(this);
            }
        }
    }
}
