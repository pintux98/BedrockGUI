package it.pintux.life.common.triggers;

import it.pintux.life.common.form.obj.FormMenu;
import it.pintux.life.common.utils.Logger;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class TriggerBindings {

    private static final Logger logger = Logger.getLogger(TriggerBindings.class.getSimpleName());

    private TriggerBindings() {
    }

    public static Map<String, List<TriggerBinding>> build(Map<String, FormMenu> menus, TriggerDispatcher dispatcher) {
        Map<String, List<TriggerBinding>> byType = new LinkedHashMap<>();
        for (Map.Entry<String, FormMenu> entry : menus.entrySet()) {
            String form = entry.getKey();
            FormMenu menu = entry.getValue();
            if (menu.getTriggers().isEmpty()) {
                continue;
            }
            if (menu.getRequiredArgs() > 0) {
                logger.warn("Form '" + form + "' declares triggers but its command requires arguments; triggers ignored");
                continue;
            }
            for (TriggerSpec spec : menu.getTriggers()) {
                List<TriggerBinding> bound = byType.computeIfAbsent(spec.type(), k -> new ArrayList<>());
                TriggerBinding twin = bound.stream().filter(b -> b.options().equals(spec.options())).findFirst().orElse(null);
                if (twin != null) {
                    logger.warn("Trigger '" + spec.id() + "' of form '" + form + "' duplicates trigger '" + twin.spec().id()
                            + "' of form '" + twin.formName() + "' (same type and options); dropped");
                    continue;
                }
                bound.add(new TriggerBinding(form, spec, dispatcher));
            }
        }
        return byType;
    }
}
