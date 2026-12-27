package com.tom.immersivehudplugin.runtime.visibility;

import com.hypixel.hytale.protocol.packets.interface_.HudComponent;
import com.hypixel.hytale.server.core.entity.entities.player.hud.HudManager;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.tom.immersivehudplugin.runtime.PlayerHudState;
import com.tom.immersivehudplugin.runtime.context.PlayerTickContext;

import java.util.EnumSet;

public final class HudDeltaApplier {

    public void apply(PlayerTickContext tickContext, PlayerHudState state) {
        PlayerHudState.HudDelta delta = state.prepareHudDelta();

        if (!delta.changed()) {
            return;
        }

        sendDelta(tickContext.player().getHudManager(), tickContext.playerRef(), delta);
        state.commitAppliedHidden(delta.effectiveHidden());
    }

    static void sendDelta(HudManager manager, PlayerRef ref, PlayerHudState.HudDelta delta) {
        if (delta.toHide().isEmpty()) {
            manager.showHudComponents(ref, delta.toShow());
        } else if (delta.toShow().isEmpty()) {
            manager.hideHudComponents(ref, delta.toHide().toArray(HudComponent[]::new));
        } else {
            // Each manager call sends the entire HUD. Publish mixed changes together.
            var visible = EnumSet.noneOf(HudComponent.class);
            visible.addAll(manager.getVisibleHudComponents());
            visible.removeAll(delta.toHide());
            visible.addAll(delta.toShow());
            manager.setVisibleHudComponents(ref, visible);
        }
    }

    public void applySnapshot(PlayerTickContext tickContext, PlayerHudState state) {
        PlayerHudState.HudDelta delta = state.prepareHudDelta();

        if (!delta.effectiveHidden().isEmpty()) {
            tickContext.player().getHudManager().hideHudComponents(
                    tickContext.playerRef(),
                    delta.effectiveHidden().toArray(HudComponent[]::new)
            );
        }

        state.commitAppliedHidden(delta.effectiveHidden());
    }
}
