package it.pintux.life.common.triggers;

import it.pintux.life.common.utils.Logger;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class TriggerRegistry {

    private static final Logger logger = Logger.getLogger(TriggerRegistry.class.getSimpleName());
    private static volatile TriggerRegistry instance;

    private final Map<String, TriggerHandler> handlers = new ConcurrentHashMap<>();
    private final Set<String> running = new HashSet<>();
    private Map<String, List<TriggerBinding>> pending = Map.of();

    private TriggerRegistry() {
    }

    public static TriggerRegistry getInstance() {
        if (instance == null) {
            synchronized (TriggerRegistry.class) {
                if (instance == null) {
                    instance = new TriggerRegistry();
                }
            }
        }
        return instance;
    }

    public synchronized boolean registerHandler(TriggerHandler handler) {
        if (handler == null) {
            throw new IllegalArgumentException("Trigger handler cannot be null");
        }
        String type = handler.getTriggerType();
        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException("Trigger type cannot be null or empty");
        }
        type = type.toLowerCase(Locale.ROOT).trim();
        TriggerHandler existing = handlers.get(type);
        if (existing != null) {
            if (existing.getClass().getClassLoader() != handler.getClass().getClassLoader()) {
                logger.warn("Refused trigger handler " + handler.getClass().getName() + " for type '" + type
                        + "': already registered by " + existing.getClass().getName());
                return false;
            }
            stopHandler(type, existing);
        }
        handlers.put(type, handler);
        List<TriggerBinding> bindings = pending.get(type);
        if (bindings != null && !bindings.isEmpty()) {
            logger.info("Bound " + bindings.size() + " trigger(s) for late type " + type);
            startHandler(type, handler);
        }
        return true;
    }

    public synchronized boolean unregisterHandler(String type) {
        if (type == null) {
            return false;
        }
        type = type.toLowerCase(Locale.ROOT).trim();
        TriggerHandler removed = handlers.remove(type);
        if (removed == null) {
            return false;
        }
        stopHandler(type, removed);
        return true;
    }

    public synchronized int unregisterHandlersFrom(ClassLoader loader) {
        int count = 0;
        for (Map.Entry<String, TriggerHandler> e : new ArrayList<>(handlers.entrySet())) {
            if (e.getValue().getClass().getClassLoader() == loader) {
                handlers.remove(e.getKey());
                stopHandler(e.getKey(), e.getValue());
                count++;
            }
        }
        return count;
    }

    public TriggerHandler getHandler(String type) {
        return type == null ? null : handlers.get(type.toLowerCase(Locale.ROOT).trim());
    }

    public Collection<TriggerHandler> getAllHandlers() {
        return handlers.values();
    }

    public synchronized void bind(Map<String, List<TriggerBinding>> byType) {
        stopRunning();
        pending = new HashMap<>(byType);
        for (Map.Entry<String, TriggerHandler> e : handlers.entrySet()) {
            if (pending.containsKey(e.getKey())) {
                startHandler(e.getKey(), e.getValue());
            }
        }
    }

    public synchronized List<String> unboundTypes() {
        List<String> out = new ArrayList<>();
        for (String type : pending.keySet()) {
            if (!handlers.containsKey(type)) {
                out.add(type);
            }
        }
        return out;
    }

    public synchronized void stopAll() {
        stopRunning();
        pending.values().forEach(list -> list.forEach(b -> b.setActive(false)));
        pending = Map.of();
    }

    private void stopRunning() {
        for (String type : new ArrayList<>(running)) {
            TriggerHandler h = handlers.get(type);
            if (h != null) {
                stopHandler(type, h);
            }
        }
        running.clear();
        pending.values().forEach(list -> list.forEach(b -> b.setActive(false)));
    }

    private void stopHandler(String type, TriggerHandler handler) {
        if (running.remove(type)) {
            try {
                handler.stop();
            } catch (Throwable t) {
                logger.warn("Trigger handler '" + type + "' failed to stop: " + t);
            }
        }
        List<TriggerBinding> bindings = pending.get(type);
        if (bindings != null) {
            bindings.forEach(b -> b.setActive(false));
        }
    }

    private void startHandler(String type, TriggerHandler handler) {
        List<TriggerBinding> valid = new ArrayList<>();
        for (TriggerBinding b : pending.getOrDefault(type, List.of())) {
            if (handler.isValidConfig(b.options())) {
                valid.add(b);
            } else {
                logger.warn("Invalid '" + type + "' trigger '" + b.spec().id() + "' in form '" + b.formName()
                        + "', skipping");
            }
        }
        Set<String> known = handler.getOptionKeys();
        if (!known.isEmpty()) {
            Set<String> unknown = new LinkedHashSet<>();
            valid.forEach(b -> b.options().keys().stream().filter(k -> !known.contains(k)).forEach(unknown::add));
            unknown.forEach(k -> logger.warn("Unknown option '" + k + "' for '" + type + "' triggers"));
        }
        if (valid.isEmpty()) {
            return;
        }
        valid.forEach(b -> b.setActive(true));
        try {
            handler.start(List.copyOf(valid));
            running.add(type);
        } catch (Throwable t) {
            logger.error("Trigger handler '" + type + "' failed to start: " + t);
            try {
                handler.stop();
            } catch (Throwable stopFailure) {
                logger.warn("Trigger handler '" + type + "' failed to stop: " + stopFailure);
            }
            valid.forEach(b -> b.setActive(false));
        }
    }
}
