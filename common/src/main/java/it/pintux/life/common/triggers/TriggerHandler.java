package it.pintux.life.common.triggers;

import java.util.List;
import java.util.Set;

public interface TriggerHandler {

    String getTriggerType();

    boolean isValidConfig(TriggerOptions options);

    default Set<String> getOptionKeys() {
        return Set.of();
    }

    String getDescription();

    String[] getUsageExamples();

    void start(List<TriggerBinding> bindings);

    void stop();
}
