package it.pintux.life.common.triggers;

import it.pintux.life.common.utils.ValidationUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class TriggerOptions {

    private final Map<String, Object> values;

    public TriggerOptions(Map<String, Object> raw) {
        Map<String, Object> copy = new LinkedHashMap<>();
        if (raw != null) {
            raw.forEach((k, v) -> {
                if (v instanceof List<?> list) {
                    List<String> strings = new ArrayList<>();
                    list.forEach(o -> strings.add(String.valueOf(o)));
                    copy.put(k, Collections.unmodifiableList(strings));
                } else if (v != null) {
                    copy.put(k, v);
                }
            });
        }
        this.values = Collections.unmodifiableMap(copy);
    }

    public String getString(String key, String def) {
        Object v = values.get(key);
        if (v == null || v instanceof List) {
            return def;
        }
        return String.valueOf(v);
    }

    @SuppressWarnings("unchecked")
    public List<String> getStringList(String key) {
        Object v = values.get(key);
        if (v == null) {
            return List.of();
        }
        if (v instanceof List) {
            return (List<String>) v;
        }
        return List.of(String.valueOf(v));
    }

    public int getInt(String key, int def, int min, int max) {
        String s = getString(key, null);
        if (s == null) {
            return def;
        }
        try {
            int n = Integer.parseInt(s.trim());
            return n < min || n > max ? def : n;
        } catch (NumberFormatException e) {
            return def;
        }
    }

    public double getDouble(String key, double def, double min, double max) {
        String s = getString(key, null);
        if (s == null) {
            return def;
        }
        try {
            double n = Double.parseDouble(s.trim());
            return Double.isNaN(n) || n < min || n > max ? def : n;
        } catch (NumberFormatException e) {
            return def;
        }
    }

    public long getMillis(String key, long def) {
        return ValidationUtils.parseMillis(getString(key, null), def);
    }

    public boolean has(String key) {
        return values.containsKey(key);
    }

    public Set<String> keys() {
        return values.keySet();
    }

    public Map<String, Object> asMap() {
        return values;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof TriggerOptions other && values.equals(other.values);
    }

    @Override
    public int hashCode() {
        return values.hashCode();
    }

    @Override
    public String toString() {
        return values.toString();
    }
}
