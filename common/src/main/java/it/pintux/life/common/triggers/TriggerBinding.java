package it.pintux.life.common.triggers;

import it.pintux.life.common.utils.FormPlayer;

public final class TriggerBinding {

    private final String formName;
    private final TriggerSpec spec;
    private final TriggerDispatcher dispatcher;
    private volatile boolean active;

    public TriggerBinding(String formName, TriggerSpec spec, TriggerDispatcher dispatcher) {
        this.formName = formName;
        this.spec = spec;
        this.dispatcher = dispatcher;
    }

    public String formName() {
        return formName;
    }

    public TriggerSpec spec() {
        return spec;
    }

    public TriggerOptions options() {
        return spec.options();
    }

    public boolean isActive() {
        return active;
    }

    public boolean fire(FormPlayer player) {
        return fire(player, dispatcher.now());
    }

    public boolean fire(FormPlayer player, long originMillis) {
        return active && dispatcher.fire(player, formName, originMillis);
    }

    void setActive(boolean active) {
        this.active = active;
    }
}
