package it.pintux.life.common.triggers.input;

import it.pintux.life.common.utils.FormPlayer;

public record InputEvent(FormPlayer player, InputType type, float pitch, String context, long timeMillis) {
}
