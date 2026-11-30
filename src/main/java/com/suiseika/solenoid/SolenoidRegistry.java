package com.suiseika.solenoid;

import net.fabricmc.fabric.api.menu.v1.ExtendedMenuType;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

/**
 * Lightweight Fabric registration helpers that automatically populate {@code ResourceKey} IDs on
 * {@link BlockBehaviour.Properties} and {@link Item.Properties} (required since Minecraft 1.21.2+)
 * and expose {@link Supplier}-compatible holders so existing callers keep working cleanly.
 */
public final class SolenoidRegistry {
    private SolenoidRegistry() {}

    public static class RegHolder<T> implements Supplier<T> {
        private final T value;

        public RegHolder(T value) {
            this.value = value;
        }

        @Override
        public T get() {
            return value;
        }
    }

    public static class BlockHolder<B extends Block> extends RegHolder<B> implements ItemLike {
        public BlockHolder(B block) {
            super(block);
        }

        @Override
        public Item asItem() {
            return get().asItem();
        }
    }

    public static class ItemHolder<I extends Item> extends RegHolder<I> implements ItemLike {
        public ItemHolder(I item) {
            super(item);
        }

        @Override
        public Item asItem() {
            return get();
        }

        public ItemStack toStack() {
            return new ItemStack(get());
        }
    }

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(Solenoid.MODID, path);
    }

    public static <B extends Block> BlockHolder<B> registerBlock(
            String name,
            Function<BlockBehaviour.Properties, B> factory,
            UnaryOperator<BlockBehaviour.Properties> propertiesModifier) {
        Identifier blockId = id(name);
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, blockId);
        BlockBehaviour.Properties props = propertiesModifier.apply(BlockBehaviour.Properties.of().setId(key));
        B block = Registry.register(BuiltInRegistries.BLOCK, blockId, factory.apply(props));
        return new BlockHolder<>(block);
    }

    public static BlockHolder<Block> registerSimpleBlock(
            String name,
            UnaryOperator<BlockBehaviour.Properties> propertiesModifier) {
        return registerBlock(name, Block::new, propertiesModifier);
    }

    public static <I extends Item> ItemHolder<I> registerItem(
            String name,
            Function<Item.Properties, I> factory,
            UnaryOperator<Item.Properties> propertiesModifier) {
        Identifier itemId = id(name);
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, itemId);
        Item.Properties props = propertiesModifier.apply(new Item.Properties().setId(key));
        I item = Registry.register(BuiltInRegistries.ITEM, itemId, factory.apply(props));
        return new ItemHolder<>(item);
    }

    public static <I extends Item> ItemHolder<I> registerItem(
            String name,
            Function<Item.Properties, I> factory) {
        return registerItem(name, factory, UnaryOperator.identity());
    }

    public static ItemHolder<BlockItem> registerSimpleBlockItem(BlockHolder<? extends Block> blockHolder) {
        Block block = blockHolder.get();
        Identifier blockId = BuiltInRegistries.BLOCK.getKey(block);
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, blockId);
        BlockItem item = Registry.register(BuiltInRegistries.ITEM, blockId,
                new BlockItem(block, new Item.Properties().setId(key).useBlockDescriptionPrefix()));
        return new ItemHolder<>(item);
    }

    public static <T extends BlockEntity> RegHolder<BlockEntityType<T>> registerBlockEntity(
            String name,
            FabricBlockEntityTypeBuilder.Factory<? extends T> factory,
            Supplier<? extends Block> block) {
        BlockEntityType<T> type = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id(name),
                FabricBlockEntityTypeBuilder.<T>create(factory, block.get()).build());
        return new RegHolder<>(type);
    }

    public static <M extends AbstractContainerMenu> RegHolder<ExtendedMenuType<M, BlockPos>> registerMenu(
            String name,
            ExtendedMenuType.ExtendedFactory<M, BlockPos> factory) {
        ExtendedMenuType<M, BlockPos> type = Registry.register(BuiltInRegistries.MENU, id(name),
                new ExtendedMenuType<>(factory, BlockPos.STREAM_CODEC));
        return new RegHolder<>(type);
    }

    public static <T> RegHolder<DataComponentType<T>> registerDataComponent(
            String name,
            UnaryOperator<DataComponentType.Builder<T>> builder) {
        DataComponentType<T> component = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, id(name),
                builder.apply(DataComponentType.builder()).build());
        return new RegHolder<>(component);
    }

    public static <R extends Recipe<?>> RegHolder<RecipeType<R>> registerRecipeType(String name) {
        RecipeType<R> type = Registry.register(BuiltInRegistries.RECIPE_TYPE, id(name), new RecipeType<R>() {
            @Override
            public String toString() {
                return name;
            }
        });
        return new RegHolder<>(type);
    }

    public static <R extends Recipe<?>> RegHolder<RecipeSerializer<R>> registerRecipeSerializer(
            String name,
            Supplier<RecipeSerializer<R>> factory) {
        RecipeSerializer<R> serializer = Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, id(name), factory.get());
        return new RegHolder<>(serializer);
    }
}
