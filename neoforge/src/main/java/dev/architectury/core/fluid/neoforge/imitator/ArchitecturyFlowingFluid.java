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

package dev.architectury.core.fluid.neoforge.imitator;

import com.google.common.base.MoreObjects;
import dev.architectury.core.fluid.ArchitecturyFluidAttributes;
import dev.architectury.hooks.fluid.neoforge.FluidStackHooksForge;
import dev.architectury.platform.Platform;
import dev.architectury.platform.hooks.EventBusesHooks;
import dev.architectury.utils.ArchitecturyConstants;
import dev.architectury.utils.Env;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.level.BlockAndLightGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.FogType;
import net.neoforged.neoforge.client.event.RegisterFluidModelsEvent;
import net.neoforged.neoforge.common.SoundAction;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public class ArchitecturyFlowingFluid extends FlowingFluid {
    private final ArchitecturyFluidAttributes attributes;
    
    public ArchitecturyFlowingFluid(ArchitecturyFluidAttributes attributes) {
        super(Fluid.Properties.of());
        this.attributes = attributes;
        if (Platform.getEnvironment() == Env.CLIENT) {
            Client.registerModel(this, attributes);
        }
    }
    
    public ArchitecturyFluidAttributes getAttributes() {
        return attributes;
    }
    
    @Override
    protected boolean canConvertToSource(ServerLevel level) {
        return attributes.canConvertToSource();
    }
    
    @Override
    protected void beforeDestroyingBlock(LevelAccessor level, BlockPos pos, BlockState state) {
        // Same implementation as in WaterFluid.
        BlockEntity blockEntity = state.hasBlockEntity() ? level.getBlockEntity(pos) : null;
        Block.dropResources(state, level, pos, blockEntity);
    }
    
    @Override
    protected int getSlopeFindDistance(LevelReader level) {
        return attributes.getSlopeFindDistance(level);
    }
    
    @Override
    protected int getDropOff(LevelReader level) {
        return attributes.getDropOff(level);
    }
    
    @Override
    public ResourceKey<Item> getBucket() {
        Item item = attributes.getBucketItem();
        return BuiltInRegistries.ITEM.getResourceKey(item == null ? Items.AIR : item)
                .orElseGet(() -> BuiltInRegistries.ITEM.getResourceKey(Items.AIR).orElseThrow());
    }
    
    @Override
    protected boolean canBeReplacedWith(FluidState state, BlockGetter level, BlockPos pos, FluidState other, Direction direction) {
        // Same implementation as in WaterFluid.
        return direction == Direction.DOWN && !other.is(this);
    }
    
    @Override
    public int getTickDelay(LevelReader level) {
        return attributes.getTickDelay(level);
    }
    
    @Override
    protected float getExplosionResistance() {
        return attributes.getExplosionResistance();
    }
    
    @Override
    public float getDrag() {
        return attributes.getDrag();
    }
    
    @Override
    public FogType getFogType() {
        return attributes.getFogType();
    }
    
    @Override
    public float getFallDistanceMultiplier() {
        return attributes.getFallDistanceMultiplier();
    }
    
    @Override
    protected BlockState createLegacyBlock(FluidState state) {
        LiquidBlock block = attributes.getBlock();
        if (block == null) return Blocks.AIR.defaultBlockState();
        return block.defaultBlockState().setValue(LiquidBlock.LEVEL, getLegacyLevel(state));
    }
    
    @NotNull
    @Override
    public Optional<SoundEvent> getPickupSound() {
        return Optional.ofNullable(attributes.getFillSound());
    }
    
    @Override
    public ItemStack getBucket(FluidStack stack) {
        Item item = attributes.getBucketItem();
        return item == null ? ItemStack.EMPTY : new ItemStack(item);
    }
    
    @Override
    public ItemStack getBucket(BlockGetter level, BlockPos pos, FluidState state) {
        Item item = attributes.getBucketItem();
        return item == null ? ItemStack.EMPTY : new ItemStack(item);
    }
    
    @Override
    public int getLightEmission() {
        return attributes.getLuminosity();
    }
    
    @Override
    public int getLightEmission(FluidState state, BlockAndLightGetter getter, BlockPos pos) {
        return attributes.getLuminosity(convertSafe(state), getter, pos);
    }
    
    @Override
    public Rarity getRarity() {
        return attributes.getRarity();
    }
    
    @Override
    public Component getDescription() {
        return attributes.getName();
    }
    
    @Override
    public Component getDescription(FluidStack stack) {
        return attributes.getName(convertSafe(stack));
    }
    
    @Override
    public String getDescriptionId() {
        return MoreObjects.firstNonNull(attributes.getTranslationKey(), super.getDescriptionId());
    }
    
    @Override
    public String getDescriptionId(FluidStack stack) {
        return MoreObjects.firstNonNull(attributes.getTranslationKey(convertSafe(stack)), super.getDescriptionId());
    }
    
    @Override
    @Nullable
    public SoundEvent getSound(SoundAction action) {
        if (SoundActions.BUCKET_EMPTY.equals(action)) {
            return attributes.getEmptySound();
        }
        return super.getSound(action);
    }
    
    @Nullable
    private static dev.architectury.fluid.FluidStack convertSafe(@Nullable FluidStack stack) {
        return stack == null ? null : FluidStackHooksForge.fromForge(stack);
    }
    
    @Nullable
    private static dev.architectury.fluid.FluidStack convertSafe(@Nullable FluidState state) {
        return state == null ? null : dev.architectury.fluid.FluidStack.create(state.getType(), dev.architectury.fluid.FluidStack.bucketAmount());
    }
    
    private static class Client {
        private static void registerModel(Fluid fluid, ArchitecturyFluidAttributes attributes) {
            EventBusesHooks.whenAvailable(ArchitecturyConstants.MOD_ID, bus ->
                    bus.addListener(RegisterFluidModelsEvent.class, event -> event.register(fluid, createModel(attributes))));
        }
        
        private static FluidModel.Unbaked createModel(ArchitecturyFluidAttributes attributes) {
            var overlayTexture = attributes.getOverlayTexture();
            BlockTintSource tintSource = state -> attributes.getColor();
            return new FluidModel.Unbaked(
                    new Material(attributes.getSourceTexture()),
                    new Material(attributes.getFlowingTexture()),
                    new Material(overlayTexture != null ? overlayTexture : attributes.getFlowingTexture()),
                    tintSource
            );
        }
    }
}
