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

package dev.architectury.event.events.client;

import dev.architectury.event.Event;
import dev.architectury.event.EventFactory;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.ApiStatus;

public interface ClientEntityRendererEvent {
    /**
     * @see AddLayers#addLayers(EntityType, LivingEntityRenderer, LayerRegistrar, EntityRendererProvider.Context)
     */
    Event<AddLayers> ADD_LAYERS = EventFactory.createLoop();

    interface AddLayers {
        /**
         * Invoked for every living entity renderer each time the entity renderers are created, which happens on
         * every resource reload. Use this to add render layers to renderers of entities you do not own.
         *
         * <p>Player and mannequin renderers are reported once per player model type, with
         * {@code EntityTypes.PLAYER} as their entity type.
         *
         * <p>Equivalent to NeoForge's {@code EntityRenderersEvent.AddLayers} and Fabric's
         * {@code LivingEntityRenderLayerRegistrationCallback}.
         *
         * @param entityType The entity type the renderer draws.
         * @param renderer   The renderer.
         * @param registrar  The registrar to add render layers to the renderer with.
         * @param context    The context the renderer was created with.
         */
        void addLayers(EntityType<? extends LivingEntity> entityType, LivingEntityRenderer<?, ?, ?> renderer, LayerRegistrar registrar, EntityRendererProvider.Context context);
    }

    @ApiStatus.NonExtendable
    interface LayerRegistrar {
        /**
         * Adds a render layer to the renderer.
         *
         * @param layer The render layer to add.
         * @param <S>   The render state of the renderer.
         */
        <S extends EntityRenderState> void register(RenderLayer<S, ? extends EntityModel<S>> layer);
    }
}
