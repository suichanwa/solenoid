package com.suiseika.solenoid.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.suiseika.solenoid.SolenoidRegistry;
import com.suiseika.solenoid.SolenoidRegistry.RegHolder;
import net.fabricmc.fabric.api.recipe.v1.sync.RecipeSynchronization;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

import java.util.Optional;

public class SolenoidRecipes {
    public static final RegHolder<RecipeType<CrushingRecipe>> CRUSHING_TYPE =
            SolenoidRegistry.registerRecipeType("crushing");

    public static final RegHolder<RecipeSerializer<CrushingRecipe>> CRUSHING_SERIALIZER =
            SolenoidRegistry.registerRecipeSerializer("crushing", () -> {
                MapCodec<CrushingRecipe> codec = RecordCodecBuilder.mapCodec(inst -> inst.group(
                        Ingredient.CODEC.fieldOf("ingredient").forGetter(CrushingRecipe::ingredient),
                        ItemStackTemplate.CODEC.fieldOf("result").forGetter(CrushingRecipe::result),
                        Codec.INT.fieldOf("energy").forGetter(CrushingRecipe::energy),
                        Codec.INT.fieldOf("time").forGetter(CrushingRecipe::time)
                ).apply(inst, CrushingRecipe::new));

                StreamCodec<RegistryFriendlyByteBuf, CrushingRecipe> streamCodec = StreamCodec.composite(
                        Ingredient.CONTENTS_STREAM_CODEC, CrushingRecipe::ingredient,
                        ItemStackTemplate.STREAM_CODEC, CrushingRecipe::result,
                        ByteBufCodecs.INT, CrushingRecipe::energy,
                        ByteBufCodecs.INT, CrushingRecipe::time,
                        CrushingRecipe::new
                );

                return new RecipeSerializer<>(codec, streamCodec);
            });

    public static final RegHolder<RecipeType<SeparatingRecipe>> SEPARATING_TYPE =
            SolenoidRegistry.registerRecipeType("separating");

    public static final RegHolder<RecipeSerializer<SeparatingRecipe>> SEPARATING_SERIALIZER =
            SolenoidRegistry.registerRecipeSerializer("separating", () -> {
                MapCodec<SeparatingRecipe> codec = RecordCodecBuilder.mapCodec(inst -> inst.group(
                        Ingredient.CODEC.fieldOf("ingredient").forGetter(SeparatingRecipe::ingredient),
                        SeparationOutput.CODEC.listOf().optionalFieldOf("outputs", java.util.List.of()).forGetter(SeparatingRecipe::outputs),
                        Codec.INT.fieldOf("energy").forGetter(SeparatingRecipe::energy),
                        Codec.INT.fieldOf("time").forGetter(SeparatingRecipe::time),
                        ItemStackTemplate.CODEC.optionalFieldOf("result").forGetter(r -> Optional.empty()),
                        ItemStackTemplate.CODEC.optionalFieldOf("secondary").forGetter(r -> Optional.empty()),
                        Codec.FLOAT.optionalFieldOf("secondaryChance", 0.0f).forGetter(r -> 0.0f)
                ).apply(inst, (ing, outputs, energy, time, res, sec, secChance) -> {
                    if (outputs.isEmpty() && res.isPresent()) {
                        java.util.List<SeparationOutput> legacy = new java.util.ArrayList<>();
                        legacy.add(new SeparationOutput(res.get(), 1.0f));
                        sec.ifPresent(s -> legacy.add(new SeparationOutput(s, secChance)));
                        return new SeparatingRecipe(ing, legacy, energy, time);
                    }
                    return new SeparatingRecipe(ing, outputs, energy, time);
                }));

                StreamCodec<RegistryFriendlyByteBuf, SeparatingRecipe> streamCodec = StreamCodec.composite(
                        Ingredient.CONTENTS_STREAM_CODEC, SeparatingRecipe::ingredient,
                        SeparationOutput.STREAM_CODEC.apply(ByteBufCodecs.list()), SeparatingRecipe::outputs,
                        ByteBufCodecs.INT, SeparatingRecipe::energy,
                        ByteBufCodecs.INT, SeparatingRecipe::time,
                        SeparatingRecipe::new
                );

                return new RecipeSerializer<>(codec, streamCodec);
            });

    // ---- Chemical Reactor: reacting ----------------------------------------------------------

    public static final RegHolder<RecipeType<ReactingRecipe>> REACTING_TYPE =
            SolenoidRegistry.registerRecipeType("reacting");

    public static final RegHolder<RecipeSerializer<ReactingRecipe>> REACTING_SERIALIZER =
            SolenoidRegistry.registerRecipeSerializer("reacting", () -> {
                MapCodec<ReactingRecipe> codec = RecordCodecBuilder.mapCodec(inst -> inst.group(
                        Ingredient.CODEC.fieldOf("ingredient").forGetter(ReactingRecipe::ingredient),
                        Codec.INT.optionalFieldOf("inputCount", 1).forGetter(ReactingRecipe::inputCount),
                        ItemStackTemplate.CODEC.fieldOf("result").forGetter(ReactingRecipe::result),
                        Codec.INT.fieldOf("energy").forGetter(ReactingRecipe::energy),
                        Codec.INT.fieldOf("time").forGetter(ReactingRecipe::time)
                ).apply(inst, ReactingRecipe::new));

                StreamCodec<RegistryFriendlyByteBuf, ReactingRecipe> streamCodec = StreamCodec.composite(
                        Ingredient.CONTENTS_STREAM_CODEC, ReactingRecipe::ingredient,
                        ByteBufCodecs.INT, ReactingRecipe::inputCount,
                        ItemStackTemplate.STREAM_CODEC, ReactingRecipe::result,
                        ByteBufCodecs.INT, ReactingRecipe::energy,
                        ByteBufCodecs.INT, ReactingRecipe::time,
                        ReactingRecipe::new
                );

                return new RecipeSerializer<>(codec, streamCodec);
            });

    // ---- Digester: digesting -----------------------------------------------------------------

    public static final RegHolder<RecipeType<DigestingRecipe>> DIGESTING_TYPE =
            SolenoidRegistry.registerRecipeType("digesting");

    public static final RegHolder<RecipeSerializer<DigestingRecipe>> DIGESTING_SERIALIZER =
            SolenoidRegistry.registerRecipeSerializer("digesting", () -> {
                MapCodec<DigestingRecipe> codec = RecordCodecBuilder.mapCodec(inst -> inst.group(
                        Ingredient.CODEC.fieldOf("ingredient").forGetter(DigestingRecipe::ingredient),
                        Ingredient.CODEC.fieldOf("reagent").forGetter(DigestingRecipe::reagent),
                        SeparationOutput.CODEC.listOf().optionalFieldOf("outputs", java.util.List.of()).forGetter(DigestingRecipe::outputs),
                        Codec.INT.fieldOf("energy").forGetter(DigestingRecipe::energy),
                        Codec.INT.fieldOf("time").forGetter(DigestingRecipe::time)
                ).apply(inst, DigestingRecipe::new));

                StreamCodec<RegistryFriendlyByteBuf, DigestingRecipe> streamCodec = StreamCodec.composite(
                        Ingredient.CONTENTS_STREAM_CODEC, DigestingRecipe::ingredient,
                        Ingredient.CONTENTS_STREAM_CODEC, DigestingRecipe::reagent,
                        SeparationOutput.STREAM_CODEC.apply(ByteBufCodecs.list()), DigestingRecipe::outputs,
                        ByteBufCodecs.INT, DigestingRecipe::energy,
                        ByteBufCodecs.INT, DigestingRecipe::time,
                        DigestingRecipe::new
                );

                return new RecipeSerializer<>(codec, streamCodec);
            });

    // ---- Centrifuge: centrifuging ------------------------------------------------------------

    public static final RegHolder<RecipeType<CentrifugingRecipe>> CENTRIFUGING_TYPE =
            SolenoidRegistry.registerRecipeType("centrifuging");

    public static final RegHolder<RecipeSerializer<CentrifugingRecipe>> CENTRIFUGING_SERIALIZER =
            SolenoidRegistry.registerRecipeSerializer("centrifuging", () -> {
                MapCodec<CentrifugingRecipe> codec = RecordCodecBuilder.mapCodec(inst -> inst.group(
                        Ingredient.CODEC.fieldOf("ingredient").forGetter(CentrifugingRecipe::ingredient),
                        SeparationOutput.CODEC.listOf().optionalFieldOf("outputs", java.util.List.of()).forGetter(CentrifugingRecipe::outputs),
                        Codec.INT.fieldOf("energy").forGetter(CentrifugingRecipe::energy),
                        Codec.INT.fieldOf("time").forGetter(CentrifugingRecipe::time)
                ).apply(inst, CentrifugingRecipe::new));

                StreamCodec<RegistryFriendlyByteBuf, CentrifugingRecipe> streamCodec = StreamCodec.composite(
                        Ingredient.CONTENTS_STREAM_CODEC, CentrifugingRecipe::ingredient,
                        SeparationOutput.STREAM_CODEC.apply(ByteBufCodecs.list()), CentrifugingRecipe::outputs,
                        ByteBufCodecs.INT, CentrifugingRecipe::energy,
                        ByteBufCodecs.INT, CentrifugingRecipe::time,
                        CentrifugingRecipe::new
                );

                return new RecipeSerializer<>(codec, streamCodec);
            });

    public static void register() {
        RecipeSynchronization.synchronizeRecipeSerializer(CRUSHING_SERIALIZER.get());
        RecipeSynchronization.synchronizeRecipeSerializer(SEPARATING_SERIALIZER.get());
        RecipeSynchronization.synchronizeRecipeSerializer(REACTING_SERIALIZER.get());
        RecipeSynchronization.synchronizeRecipeSerializer(DIGESTING_SERIALIZER.get());
        RecipeSynchronization.synchronizeRecipeSerializer(CENTRIFUGING_SERIALIZER.get());
    }
}
