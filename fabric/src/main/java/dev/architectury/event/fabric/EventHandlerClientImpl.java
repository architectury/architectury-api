/*
 * This file is part of architectury.
 * Copyright (C) 2020, 2021, 2022 architectury
 *
 * This program is free software; you can redistribute it and/or
 * modify it under the terms of the GNU Lesser General Public
 * License as published by the Free Software Foundation; either
 * version 3 of the License, or (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the GNU
 * Lesser General Public License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with this program; if not, write to the Free Software Foundation,
 * Inc., 51 Franklin Street, Fifth Floor, Boston, MA  02110-1301, USA.
 */

package dev.architectury.event.fabric;

import com.mojang.brigadier.CommandDispatcher;
import dev.architectury.event.events.client.*;
import dev.architectury.event.events.common.ChunkEvent;
import dev.architectury.event.events.common.EntityEvent;
import dev.architectury.event.events.common.InteractionEvent;
import dev.architectury.utils.ArchitecturyConstants;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.event.client.player.ClientPreAttackCallback;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.BlockHitResult;

/**
 * The client half of {@link EventHandlerImpl}, kept in its own class on purpose.
 *
 * <p>Fabric strips {@code @Environment(CLIENT)} members on a dedicated server, but the synthetic lambdas
 * such a method generates are not themselves annotated, so they survive with client types still in their
 * descriptors. Loading the enclosing class server-side then has to resolve those types and fails with
 * {@code Cannot load class ... in environment type SERVER}. Holding them in a client-only class that the
 * server never loads avoids that entirely.
 */
@Environment(EnvType.CLIENT)
public final class EventHandlerClientImpl {
    private EventHandlerClientImpl() {
    }
    
    public static void register(){
        ClientLifecycleEvents.CLIENT_STARTED.register(instance -> ClientLifecycleEvent.CLIENT_STARTED.invoker().stateChanged(instance));
        ClientLifecycleEvents.CLIENT_STOPPING.register(instance -> ClientLifecycleEvent.CLIENT_STOPPING.invoker().stateChanged(instance));
        
        ClientTickEvents.START_CLIENT_TICK.register(instance -> ClientTickEvent.CLIENT_PRE.invoker().tick(instance));
        ClientTickEvents.END_CLIENT_TICK.register(instance -> ClientTickEvent.CLIENT_POST.invoker().tick(instance));
        ClientTickEvents.START_LEVEL_TICK.register(instance -> ClientTickEvent.CLIENT_LEVEL_PRE.invoker().tick(instance));
        ClientTickEvents.END_LEVEL_TICK.register(instance -> ClientTickEvent.CLIENT_LEVEL_POST.invoker().tick(instance));
        
        ItemTooltipCallback.EVENT.register((itemStack, tooltipContext, tooltipFlag, list) -> ClientTooltipEvent.ITEM.invoker().append(itemStack, list, tooltipContext, tooltipFlag));
        
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath(ArchitecturyConstants.MOD_ID, "render_hud"),
                graphics -> ClientGuiEvent.RENDER_HUD.invoker().renderHud(graphics, graphics.deltaTracker()));
        
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) ->
                ClientCommandRegistrationEvent.EVENT.invoker().register((CommandDispatcher<ClientCommandRegistrationEvent.ClientCommandSourceStack>)
                (CommandDispatcher<?>) dispatcher, access));
        
        ScreenEvents.AFTER_INIT.register((minecraft, screen, scaledWidth, scaledHeight) -> {
            ScreenKeyboardEvents.allowCharType(screen).register((parent, event) ->
                    ClientScreenInputEvent.CHAR_TYPED_PRE.invoker().charTyped(minecraft, parent, event).isEmpty());
            ScreenKeyboardEvents.afterCharType(screen).register((parent, event) ->
                    ClientScreenInputEvent.CHAR_TYPED_POST.invoker().charTyped(minecraft, parent, event));
            ScreenEvents.afterBackground(screen).register((parent, graphics) ->
                    ClientGuiEvent.RENDER_BACKGROUND.invoker().render(parent, graphics, graphics.mouseX(), graphics.mouseY(), graphics.partialTicks()));
            ScreenEvents.remove(screen).register(parent ->
                    ClientGuiEvent.SCREEN_CLOSING.invoker().closing(parent));
        });

        ClientChunkEvents.CHUNK_LOAD.register((level, chunk) -> ChunkEvent.LOAD.invoker().load(chunk, level, false));
        ClientChunkEvents.CHUNK_UNLOAD.register((level, chunk) -> ChunkEvent.UNLOAD.invoker().unload(chunk, level));

        ClientEntityEvents.ENTITY_UNLOAD.register((entity, level) -> EntityEvent.REMOVE.invoker().remove(entity, level));

        ClientPreAttackCallback.EVENT.register((client, player, clickCount) ->
                InteractionEvent.CLIENT_PRE_ATTACK.invoker().preAttack(player, clickCount).isFalse());

        LevelExtractionEvents.END_EXTRACTION.register(context ->
                ClientLevelRenderEvent.END_EXTRACTION.invoker().extract(new LevelExtractionContextImpl(context)));
        LevelExtractionEvents.AFTER_BLOCK_OUTLINE_EXTRACTION.register((context, hitResult) -> {
            LevelRenderState levelState = context.levelState();
            if (levelState.blockOutlineRenderState != null && hitResult instanceof BlockHitResult blockHitResult) {
                if (ClientLevelRenderEvent.BLOCK_OUTLINE.invoker().extractBlockOutline(new LevelExtractionContextImpl(context), blockHitResult,
                        context.level().getBlockState(blockHitResult.getBlockPos())).isFalse()) {
                    levelState.blockOutlineRenderState = null;
                }
            }
        });
        LevelRenderEvents.COLLECT_SUBMITS.register(context ->
                ClientLevelRenderEvent.COLLECT_SUBMITS.invoker().collectSubmits(new LevelSubmitContextImpl(context)));
        LevelRenderEvents.AFTER_OPAQUE_TERRAIN.register(context ->
                ClientLevelRenderEvent.AFTER_OPAQUE_BLOCKS.invoker().render(new LevelRenderPassContextImpl(context)));
        LevelRenderEvents.AFTER_SOLID_FEATURES.register(context ->
                ClientLevelRenderEvent.AFTER_OPAQUE_FEATURES.invoker().render(new LevelRenderPassContextImpl(context)));
        LevelRenderEvents.AFTER_TRANSLUCENT_FEATURES.register(context ->
                ClientLevelRenderEvent.AFTER_TRANSLUCENT_FEATURES.invoker().render(new LevelTranslucentContextImpl(context)));
        LevelRenderEvents.AFTER_TRANSLUCENT_TERRAIN.register(context ->
                ClientLevelRenderEvent.AFTER_TRANSLUCENT_BLOCKS.invoker().render(new LevelTranslucentContextImpl(context)));
        LevelRenderEvents.END_MAIN.register(context -> {
            if (!Minecraft.getInstance().gameRenderer.useImprovedTransparency()) {
                ClientLevelRenderEvent.AFTER_TRANSLUCENT_PARTICLES.invoker().render(new LevelRenderPassContextImpl(context));
            }
        });

        LivingEntityRenderLayerRegistrationCallback.EVENT.register((entityType, entityRenderer, registrationHelper, context) ->
                ClientEntityRendererEvent.ADD_LAYERS.invoker().addLayers(entityType, entityRenderer, registrationHelper::register, context));
    }
}
