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

package dev.architectury.impl;

import dev.architectury.platform.Platform;
import dev.architectury.utils.Env;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;

@ApiStatus.Internal
public final class RegistryLookup {
    public static final Identifier CLIENT_ROOT = Identifier.withDefaultNamespace("client_root");

    private RegistryLookup() {
    }

    public static boolean isClientRegistry(ResourceKey<?> registryKey) {
        return CLIENT_ROOT.equals(registryKey.registry());
    }

    @Nullable
    public static <T> Registry<T> find(ResourceKey<? extends Registry<T>> registryKey) {
        if (isClientRegistry(registryKey)) {
            if (Platform.getEnvironment() != Env.CLIENT) return null;
            return Client.find(registryKey);
        }
        return (Registry<T>) BuiltInRegistries.REGISTRY.getValue(registryKey.identifier());
    }

    public static <T> Registry<T> findOrThrow(ResourceKey<? extends Registry<T>> registryKey) {
        if (isClientRegistry(registryKey) && Platform.getEnvironment() != Env.CLIENT) {
            throw new IllegalStateException("Registry " + registryKey + " is client-only and isn't available on a dedicated server");
        }
        return java.util.Objects.requireNonNull(find(registryKey), "Registry " + registryKey + " not found");
    }

    private static final class Client {
        private static <T> Registry<T> find(ResourceKey<? extends Registry<T>> registryKey) {
            return (Registry<T>) BuiltInClientRegistries.REGISTRY.getValue(registryKey.identifier());
        }
    }
}
