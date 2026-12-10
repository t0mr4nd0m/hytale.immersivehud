package com.tom.immersivehudplugin.runtime.signal;

import com.hypixel.hytale.builtin.mounts.MountedComponent;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.protocol.InteractionType;
import com.hypixel.hytale.server.core.asset.type.blocktype.config.BlockType;
import com.hypixel.hytale.server.core.modules.entity.component.Interactable;
import com.hypixel.hytale.server.core.modules.interaction.Interactions;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.util.TargetUtil;
import com.hypixel.hytale.server.npc.role.support.StateSupport;
import com.tom.immersivehudplugin.config.GlobalConfig;
import com.tom.immersivehudplugin.hud.trigger.HudTrigger;
import com.tom.immersivehudplugin.runtime.PlayerHudState;
import com.tom.immersivehudplugin.runtime.HudDetectionPlan;
import com.tom.immersivehudplugin.runtime.context.PlayerTickContext;

import com.hypixel.hytale.server.core.universe.world.chunk.section.BlockSection;
import com.hypixel.hytale.server.core.universe.world.storage.ChunkStore;

import org.joml.Vector3ic;

import javax.annotation.Nullable;

public final class ReticleSignalTracker {

    public void updateReticleSignalsIfNeeded(
            PlayerHudState state,
            World world,
            PlayerTickContext tickContext,
            GlobalConfig global,
            long now,
            int hideDelay,
            HudDetectionPlan plan
    ) {
        // Zero-delay signals have no retention to bridge a skipped HUD update.
        if (hideDelay > 0 && !shouldScanReticle(state, global, now)) return;

        float targetRange = reticleTargetRange(global);
        ReticleScanResult scan = scanReticle(world, tickContext, targetRange, plan);

        if (scan.targetEntity()) state.t.pulse(HudTrigger.TARGET_ENTITY, now, hideDelay);

        if (scan.interactableBlock()) state.t.pulse(HudTrigger.INTERACTABLE_BLOCK, now, hideDelay);

        markReticleScanExecuted(state, now);
    }

    private boolean shouldScanReticle(
            PlayerHudState state,
            GlobalConfig global,
            long now
    ) {
        return (now - state.lastReticleScanMs) >= reticleScanIntervalMs(global);
    }

    private int reticleScanIntervalMs(GlobalConfig global) {
        return Math.max(100, intervalMs(global));
    }

    private int intervalMs(GlobalConfig cfg) {
        return cfg != null ? cfg.getIntervalMs() : GlobalConfig.INTERVAL_MS;
    }

    private float reticleTargetRange(GlobalConfig cfg) {
        return cfg != null ? cfg.getReticleTargetRange() : GlobalConfig.RETICLE_TARGET_RANGE;
    }

    private void markReticleScanExecuted(PlayerHudState state, long now) {
        state.lastReticleScanMs = now;
    }

    private ReticleScanResult scanReticle(
            World world,
            PlayerTickContext tickContext,
            float targetRange,
            HudDetectionPlan plan
    ) {
        Ref<EntityStore> target = plan.requires(HudTrigger.TARGET_ENTITY) ? TargetUtil.getTargetEntity(
                tickContext.ref(),
                targetRange,
                tickContext.store()
        ) : null;
        boolean hasEntityTarget = isInteractableEntity(target, tickContext);

        boolean lookingAtInteractable = false;
        var blockPos = plan.requires(HudTrigger.INTERACTABLE_BLOCK) ? TargetUtil.getTargetBlock(
                tickContext.ref(),
                targetRange,
                tickContext.store()
        ) : null;

        if (blockPos != null) {
            BlockType blockType = getBlockType(world, blockPos);
            lookingAtInteractable = isInteractableBlock(blockType);
        }

        return new ReticleScanResult(hasEntityTarget, lookingAtInteractable);
    }

    private boolean isInteractableEntity(@Nullable Ref<EntityStore> target, PlayerTickContext tickContext) {
        if (target == null || !target.isValid() || target.equals(tickContext.ref())) return false;

        var store = tickContext.store();
        if (store.getComponent(target, Interactable.getComponentType()) == null) return false;

        // Hytale suppresses entity interaction prompts while the player is mounted.
        if (store.getComponent(tickContext.ref(), MountedComponent.getComponentType()) != null) return false;

        var interactions = store.getComponent(target, Interactions.getComponentType());
        if (interactions != null && interactions.getInteractionId(InteractionType.Use) != null) return true;

        // NPC behavior can enable interactions such as taming for individual players.
        var npcState = store.getComponent(target, StateSupport.getComponentType());
        return npcState != null && npcState.willInteractWith(tickContext.ref());
    }

    private record ReticleScanResult(
            boolean targetEntity,
            boolean interactableBlock
    ) {}

    private static final String GENERIC_INTERACTION_HINT = "server.interactionHints.generic";

    private boolean isInteractableBlock(BlockType blockType) {
        if (blockType == null) return false;

        String interactionHint = blockType.getInteractionHint();

        boolean hasContextualHint = interactionHint != null
                && !GENERIC_INTERACTION_HINT.equals(interactionHint);

        var interactions = blockType.getInteractions();
        boolean hasExplicitInteraction = interactions != null
                && (interactions.containsKey(InteractionType.Use)
                || interactions.containsKey(InteractionType.Pickup)
                || interactions.containsKey(InteractionType.Pick));

        return hasContextualHint || hasExplicitInteraction;
    }

    @Nullable
    private BlockType getBlockType(World world, Vector3ic blockPos) {
        ChunkStore chunkStore = world.getChunkStore();

        Ref<ChunkStore> sectionRef =
                chunkStore.getChunkSectionReferenceAtBlock(
                        blockPos.x(),
                        blockPos.y(),
                        blockPos.z()
                );

        if (sectionRef == null || !sectionRef.isValid()) {
            return null;
        }

        BlockSection blockSection = chunkStore.getStore().getComponent(
                sectionRef,
                BlockSection.getComponentType()
        );

        if (blockSection == null) {
            return null;
        }

        int blockId = blockSection.get(
                blockPos.x(),
                blockPos.y(),
                blockPos.z()
        );

        return BlockType.getAssetMap().getAsset(blockId);
    }
}
