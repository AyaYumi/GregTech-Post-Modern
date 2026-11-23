package com.gregtechceu.gtceu.data.loot;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.registry.GTRegistries;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.ValidationContext;
import net.minecraft.world.level.storage.loot.parameters.LootContextParam;
import net.minecraft.world.level.storage.loot.providers.number.LootNumberProviderType;
import net.minecraft.world.level.storage.loot.providers.number.NumberProvider;
import net.minecraft.world.level.storage.loot.providers.number.NumberProviders;

import com.google.common.collect.Sets;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.Set;

record AdditionalRolls(NumberProvider original, NumberProvider extra) implements NumberProvider {

    private static final MapCodec<AdditionalRolls> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            NumberProviders.CODEC.fieldOf("original").forGetter(AdditionalRolls::original),
            NumberProviders.CODEC.fieldOf("extra").forGetter(AdditionalRolls::extra))
            .apply(instance, AdditionalRolls::new));
    private static final LootNumberProviderType TYPE = GTRegistries.register(BuiltInRegistries.LOOT_NUMBER_PROVIDER_TYPE,
            GTCEu.id("additional_rolls"), new LootNumberProviderType(CODEC));

    static void init() {}

    @Override
    public LootNumberProviderType getType() {
        return TYPE;
    }

    @Override
    public int getInt(LootContext context) {
        return original.getInt(context) + extra.getInt(context);
    }

    @Override
    public float getFloat(LootContext context) {
        return original.getFloat(context) + extra.getFloat(context);
    }

    @Override
    public Set<LootContextParam<?>> getReferencedContextParams() {
        return Sets.union(original.getReferencedContextParams(), extra.getReferencedContextParams());
    }

    @Override
    public void validate(ValidationContext context) {
        original.validate(context.forChild(".original"));
        extra.validate(context.forChild(".extra"));
    }
}
