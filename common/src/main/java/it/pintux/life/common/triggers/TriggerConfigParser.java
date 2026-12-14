package it.pintux.life.common.triggers;

import it.pintux.life.common.utils.FormConfig;
import it.pintux.life.common.utils.Logger;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class TriggerConfigParser {

    private static final Logger logger = Logger.getLogger(TriggerConfigParser.class.getSimpleName());

    private TriggerConfigParser() {
    }

    public static List<TriggerSpec> parse(FormConfig cfg, String triggersPath, String formName) {
        List<TriggerSpec> specs = new ArrayList<>();
        if (cfg.getKeys(triggersPath).isEmpty()
                && (!cfg.getStringList(triggersPath).isEmpty() || cfg.getString(triggersPath) != null)) {
            logger.warn("Form '" + formName + "' triggers must be a keyed section (triggers: { id: { type: ... } }), ignoring it");
        }
        for (String id : cfg.getKeys(triggersPath)) {
            String entryPath = triggersPath + "." + id;
            String type = cfg.getString(entryPath + ".type");
            if (type == null || type.isBlank()) {
                logger.warn("Form '" + formName + "' trigger '" + id + "' has no type and was skipped");
                continue;
            }
            Map<String, Object> values = cfg.getValues(entryPath);
            Map<String, Object> options = new LinkedHashMap<>();
            for (String key : cfg.getKeys(entryPath)) {
                if (key.equals("type")) {
                    continue;
                }
                Object value = values.get(key);
                if (value instanceof List<?>) {
                    options.put(key, cfg.getStringList(entryPath + "." + key));
                } else if (value != null) {
                    options.put(key, String.valueOf(value));
                }
            }
            specs.add(new TriggerSpec(id, type, new TriggerOptions(options)));
        }
        return specs;
    }
}
