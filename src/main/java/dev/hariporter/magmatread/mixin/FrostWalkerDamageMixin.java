package dev.hariporter.magmatread.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.hariporter.magmatread.MagmaWithoutFrostWalker;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.enchantment.ConditionalEffect;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.DamageSourceCondition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Enchantment.class)
abstract class FrostWalkerDamageMixin {
    @WrapOperation(method = "isImmuneToDamage",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/enchantment/ConditionalEffect;matches(Lnet/minecraft/world/level/storage/loot/LootContext;)Z"),
        require = 1)
    private boolean magmaTreadScopeFrostWalkerOnly(ConditionalEffect<?> effect, LootContext context,
            Operation<Boolean> vanilla, ServerLevel level, int enchantmentLevel, Entity victim, DamageSource source) {
        boolean baseMatch = vanilla.call(effect, context);
        if (baseMatch && source instanceof MagmaWithoutFrostWalker
                && (Object) this == level.registryAccess().registryOrThrow(Registries.ENCHANTMENT).get(Enchantments.FROST_WALKER)
                && effect.requirements().orElse(null) instanceof DamageSourceCondition condition
                && condition.predicate().isPresent()) {
            return false;
        }
        return baseMatch;
    }
}
