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

package dev.architectury.registry.client.neoforge;

import com.mojang.logging.LogUtils;
import dev.architectury.platform.hooks.EventBusesHooks;
import dev.architectury.utils.ArchitecturyConstants;
import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

public class ClientRegistryEntries {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final List<Entry<?>> ENTRIES = new ArrayList<>();
    private static final Set<ResourceKey<? extends Registry<?>>> REGISTERED = new HashSet<>();
    
    static {
        EventBusesHooks.whenAvailable(ArchitecturyConstants.MOD_ID, bus -> bus.register(ClientRegistryEntries.class));
    }
    
    public static <T> void register(ResourceKey<? extends Registry<T>> registry, Supplier<Identifier> id, Supplier<? extends T> value) {
        if (REGISTERED.contains(registry)) {
            LOGGER.warn("Something is attempting to register to {} too late. This will be ignored.", registry.identifier(), new Throwable());
            return;
        }
        
        ENTRIES.add(new Entry<>(registry, id, value));
    }
    
    @SubscribeEvent
    public static void event(RegisterEvent event) {
        for (Entry<?> entry : ENTRIES) {
            entry.register(event);
        }
        
        ENTRIES.removeIf(entry -> entry.registry().equals(event.getRegistryKey()));
        REGISTERED.add(event.getRegistryKey());
    }
    
    private record Entry<T>(ResourceKey<? extends Registry<T>> registry, Supplier<Identifier> id, Supplier<? extends T> value) {
        private void register(RegisterEvent event) {
            event.register(registry, helper -> helper.register(id.get(), value.get()));
        }
    }
}
