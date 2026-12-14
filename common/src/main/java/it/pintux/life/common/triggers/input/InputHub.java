package it.pintux.life.common.triggers.input;

import it.pintux.life.common.utils.Logger;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

public final class InputHub {

    private static final Logger logger = Logger.getLogger(InputHub.class.getSimpleName());

    private final String filterKey;
    private final CopyOnWriteArrayList<Consumer<InputEvent>> subscribers = new CopyOnWriteArrayList<>();

    public InputHub(String filterKey) {
        this.filterKey = filterKey;
    }

    public String filterKey() {
        return filterKey;
    }

    public boolean hasSubscribers() {
        return !subscribers.isEmpty();
    }

    public void subscribe(Consumer<InputEvent> subscriber) {
        subscribers.addIfAbsent(subscriber);
    }

    public void unsubscribe(Consumer<InputEvent> subscriber) {
        subscribers.remove(subscriber);
    }

    public void post(InputEvent event) {
        for (Consumer<InputEvent> s : subscribers) {
            try {
                s.accept(event);
            } catch (Throwable t) {
                logger.warn("Input subscriber failed for " + event.type() + ": " + t);
            }
        }
    }
}
