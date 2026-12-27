package com.tom.immersivehudplugin.runtime.visibility;

import com.hypixel.hytale.protocol.packets.interface_.HudComponent;
import com.hypixel.hytale.server.core.entity.entities.player.hud.HudManager;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.tom.immersivehudplugin.runtime.PlayerHudState;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import java.util.Set;

import static com.hypixel.hytale.protocol.packets.interface_.HudComponent.*;

public final class HudDeltaApplierTest {
    static void main() {
        var state = new PlayerHudState();
        state.addDynamicHidden(Health);
        state.commitAppliedHidden(state.prepareHudDelta().effectiveHidden());
        state.clearDynamicHidden();
        state.addStaticHidden(BossBar);
        var delta = state.prepareHudDelta();
        verifyUpdate(delta, Set.of(BossBar, Chat), Set.of(Health, Chat));
        verifyUpdate(delta, Set.of(), Set.of(Health));
        System.out.println("Passed 2 mixed HUD update checks.");
    }

    private static void verifyUpdate(PlayerHudState.HudDelta delta, Set<HudComponent> before, Set<HudComponent> expected) {
        var manager = new HudManager() {
            int updates;

            @Override
            @Nonnull
            public Set<HudComponent> getVisibleHudComponents() {
                return before;
            }

            @Override
            public void setVisibleHudComponents(@Nullable PlayerRef ref, @Nonnull Set<HudComponent> components) {
                updates++;
                if (!expected.equals(components)) throw new AssertionError("Unexpected HUD: " + components);
            }
        };
        HudDeltaApplier.sendDelta(manager, null, delta);
        if (manager.updates != 1) throw new AssertionError("Expected one HUD update");
    }
}
