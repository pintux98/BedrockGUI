package it.pintux.life.common.triggers.builtin;

import it.pintux.life.common.triggers.TriggerBinding;
import it.pintux.life.common.triggers.TriggerHandler;
import it.pintux.life.common.triggers.TriggerOptions;
import it.pintux.life.common.triggers.input.InputEvent;
import it.pintux.life.common.triggers.input.InputHub;
import it.pintux.life.common.triggers.input.InputType;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.function.Predicate;

public abstract class GestureTrigger implements TriggerHandler {

    protected final InputHub hub;
    private final Consumer<InputEvent> subscriber = this::handle;
    private final List<Map<UUID, ?>> states = new ArrayList<>();
    private final Map<UUID, Map<TriggerBinding, List<Long>>> hits = state(new ConcurrentHashMap<>());
    private final Map<UUID, Boolean> sneaking = state(new ConcurrentHashMap<>());
    private volatile List<TriggerBinding> bindings = List.of();

    protected GestureTrigger(InputHub hub) {
        this.hub = hub;
    }

    protected final <M extends Map<UUID, ?>> M state(M map) {
        states.add(map);
        return map;
    }

    protected final List<TriggerBinding> bindings() {
        return bindings;
    }

    protected abstract Set<String> extraOptionKeys();

    protected abstract void onInput(InputEvent e);

    @Override
    public boolean isValidConfig(TriggerOptions options) {
        return true;
    }

    @Override
    public final Set<String> getOptionKeys() {
        Set<String> keys = new LinkedHashSet<>();
        keys.add(hub.filterKey());
        keys.addAll(extraOptionKeys());
        return keys;
    }

    @Override
    public void start(List<TriggerBinding> bindings) {
        this.bindings = List.copyOf(bindings);
        hub.subscribe(subscriber);
    }

    @Override
    public void stop() {
        hub.unsubscribe(subscriber);
        bindings = List.of();
        states.forEach(Map::clear);
    }

    private void handle(InputEvent e) {
        if (e.type() == InputType.QUIT) {
            clearPlayer(e.player().getUniqueId());
        }
        onInput(e);
    }

    protected void clearPlayer(UUID id) {
        states.forEach(m -> m.remove(id));
    }

    protected final boolean fireFirst(InputEvent e, Predicate<TriggerBinding> matches, long originMillis) {
        for (TriggerBinding b : bindings) {
            if (inContext(b, e.context()) && matches.test(b) && b.fire(e.player(), originMillis)) {
                return true;
            }
        }
        return false;
    }

    private boolean inContext(TriggerBinding b, String context) {
        List<String> filter = b.options().getStringList(hub.filterKey());
        if (filter.isEmpty()) {
            return true;
        }
        if (context == null) {
            return false;
        }
        for (String f : filter) {
            if (f.equalsIgnoreCase(context)) {
                return true;
            }
        }
        return false;
    }

    protected final boolean hit(UUID id, TriggerBinding b, long time, long window, int count) {
        List<Long> times = hits.computeIfAbsent(id, k -> new ConcurrentHashMap<>())
                .computeIfAbsent(b, k -> new ArrayList<>());
        synchronized (times) {
            times.removeIf(t -> time - t > window);
            times.add(time);
            if (times.size() >= count) {
                times.clear();
                return true;
            }
            return false;
        }
    }

    protected final void resetHits(UUID id) {
        hits.remove(id);
    }

    protected final void trackSneak(InputEvent e) {
        if (e.type() == InputType.SNEAK_START) {
            sneaking.put(e.player().getUniqueId(), Boolean.TRUE);
        } else if (e.type() == InputType.SNEAK_STOP) {
            sneaking.remove(e.player().getUniqueId());
        }
    }

    protected final boolean isSneaking(UUID id) {
        return sneaking.containsKey(id);
    }
}
