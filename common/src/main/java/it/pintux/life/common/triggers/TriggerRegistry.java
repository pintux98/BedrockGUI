package it.pintux.life.common.triggers;

import it.pintux.life.common.utils.Logger;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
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
        return unregisterHandler(type, null);
    }

    public synchronized boolean unregisterHandler(String type, ClassLoader requester) {
        if (type == null) {
            return false;
        }
        type = type.toLowerCase(Locale.ROOT).trim();
        TriggerHandler existing = handlers.get(type);
        if (existing == null) {
            return false;
        }
        if (requester != null && existing.getClass().getClassLoader() != requester) {
            logger.warn("Refused to unregister trigger type '" + type + "': handler " + existing.getClass().getName()
                    + " belongs to another plugin");
            return false;
        }
        TriggerHandler removed = handlers.remove(type);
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

    public synchronized Map<String, List<String>> unboundTypes() {
        Map<String, List<String>> out = new java.util.LinkedHashMap<>();
        for (Map.Entry<String, List<TriggerBinding>> e : pending.entrySet()) {
            if (!handlers.containsKey(e.getKey())) {
                out.put(e.getKey(), e.getValue().stream()
                        .map(b -> "trigger '" + b.spec().id() + "' in form '" + b.formName() + "'").toList());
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
        List<TriggerBinding> bindings = pending.get(type);
        if (bindings != null) {
            bindings.forEach(b -> b.setActive(false));
        }
        if (running.remove(type)) {
            try {
                handler.stop();
            } catch (Throwable t) {
                logger.warn("Trigger handler '" + type + "' failed to stop", t);
            }
        }
    }

    private void startHandler(String type, TriggerHandler handler) {
        List<TriggerBinding> valid = new ArrayList<>();
        for (TriggerBinding b : pending.getOrDefault(type, List.of())) {
            boolean ok;
            try {
                ok = handler.isValidConfig(b.options());
            } catch (Throwable t) {
                logger.warn("Trigger handler '" + type + "' failed to validate trigger '" + b.spec().id()
                        + "' in form '" + b.formName() + "'", t);
                ok = false;
            }
            if (ok) {
                valid.add(b);
            } else {
                logger.warn("Invalid '" + type + "' trigger '" + b.spec().id() + "' in form '" + b.formName()
                        + "', skipping");
            }
        }
        Set<String> known = Set.of();
        try {
            Set<String> keys = handler.getOptionKeys();
            if (keys != null) {
                known = keys;
            }
        } catch (Throwable t) {
            logger.warn("Trigger handler '" + type + "' failed to list its option keys, skipping the option check", t);
        }
        if (!known.isEmpty()) {
            Set<String> allowed = known;
            Map<String, String> unknown = new java.util.LinkedHashMap<>();
            valid.forEach(b -> b.options().keys().stream().filter(k -> !allowed.contains(k))
                    .forEach(k -> unknown.putIfAbsent(b.formName() + "/" + k, "Unknown option '" + k + "' for '" + type
                            + "' trigger '" + b.spec().id() + "' in form '" + b.formName() + "'")));
            unknown.values().forEach(logger::warn);
        }
        if (valid.isEmpty()) {
            return;
        }
        valid.forEach(b -> b.setActive(true));
        try {
            handler.start(List.copyOf(valid));
            running.add(type);
        } catch (Throwable t) {
            logger.error("Trigger handler '" + type + "' failed to start", t);
            try {
                handler.stop();
            } catch (Throwable stopFailure) {
                logger.warn("Trigger handler '" + type + "' failed to stop", stopFailure);
            }
            valid.forEach(b -> b.setActive(false));
        }
    }
}
