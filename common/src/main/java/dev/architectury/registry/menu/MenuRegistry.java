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

package dev.architectury.registry.menu;

import dev.architectury.injectables.annotations.ExpectPlatform;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/**
 * A utility class to register {@link MenuType}s and {@link Screen}s for containers
 * @see dev.architectury.registry.client.gui.MenuScreenRegistry
 */
public final class MenuRegistry {
    private MenuRegistry() {
    }
    
    /**
     * Opens a menu created with {@link #ofExtended(ExtendedMenuDataFactory, StreamCodec)}, sending the
     * extra data supplied by the provider to the client.
     *
     * @param player   The player affected
     * @param provider The {@link ExtendedMenuDataProvider} that provides the menu and its extra data
     * @param <D>      The type of the extra data
     */
    @ExpectPlatform
    public static <D> void openExtendedMenu(ServerPlayer player, ExtendedMenuDataProvider<D> provider) {
        throw new AssertionError();
    }
    
    /**
     * Opens the menu.
     *
     * @param player   The player affected
     * @param provider The {@link MenuProvider} that provides the menu
     */
    public static void openMenu(ServerPlayer player, MenuProvider provider) {
        player.openMenu(provider);
    }
    
    /**
     * Creates an extended {@link MenuType} whose extra data is serialized with the given {@link StreamCodec}.
     *
     * <p>The same codec must be returned by {@link ExtendedMenuDataProvider#getExtraDataCodec()} on the
     * provider passed to {@link #openExtendedMenu(ServerPlayer, ExtendedMenuDataProvider)}.
     *
     * @param factory A functional interface to create the menu from an id (Integer), {@link Inventory} and the decoded data
     * @param codec   The codec used to encode and decode the extra data
     * @param <T>     The type of {@link AbstractContainerMenu} that handles the logic for the {@link MenuType}
     * @param <D>     The type of the extra data
     * @return The {@link MenuType} for your {@link AbstractContainerMenu}
     */
    @ExpectPlatform
    public static <T extends AbstractContainerMenu, D> MenuType<T> ofExtended(ExtendedMenuDataFactory<T, D> factory, StreamCodec<? super RegistryFriendlyByteBuf, D> codec) {
        throw new AssertionError();
    }
    
    /**
     * Creates extended menus from data decoded by a {@link StreamCodec}.
     *
     * @param <T> The {@link AbstractContainerMenu} type
     * @param <D> The type of the extra data
     */
    @FunctionalInterface
    public interface ExtendedMenuDataFactory<T extends AbstractContainerMenu, D> {
        /**
         * Creates a new {@link T} that extends {@link AbstractContainerMenu}.
         *
         * @param id        The id for the menu
         * @param inventory The {@link Inventory} for the menu
         * @param data      The extra data sent by the server
         * @return A new {@link T} that extends {@link AbstractContainerMenu}
         */
        T create(int id, Inventory inventory, D data);
    }
}
