package it.pintux.life.common.triggers;

import java.util.Locale;

public record TriggerSpec(String id, String type, TriggerOptions options) {

    public TriggerSpec {
        type = type == null ? "" : type.trim().toLowerCase(Locale.ROOT);
    }
}
