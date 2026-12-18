package dev.hariporter.magmatread.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.hariporter.magmatread.MagmaConfig;
import dev.hariporter.magmatread.MagmaWithoutFrostWalker;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.MagmaBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MagmaBlock.class)
abstract class MagmaStepMixin {
    @ModifyExpressionValue(method = "stepOn",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;isSteppingCarefully()Z"), require = 1)
    private boolean magmaTreadCareful(boolean original, Level level, BlockPos pos, BlockState state, Entity entity) {
        // Entity.move already selects the surface via getOnPosLegacy; scope the override
        // here rather than changing the generic Entity method for other block behaviors.
        return original && (level.isClientSide || !state.is(Blocks.MAGMA_BLOCK) || MagmaConfig.sneakingProtects());
    }

    @WrapOperation(method = "stepOn",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z"),
        require = 1)
    private boolean magmaTreadDamage(Entity receiver, DamageSource original, float amount,
            Operation<Boolean> vanilla, Level level, BlockPos pos, BlockState state, Entity entity) {
        if (level.isClientSide || !original.is(DamageTypes.HOT_FLOOR)) {
            return vanilla.call(receiver, original, amount);
        }
        boolean frostWalkerProtects = MagmaConfig.frostWalkerProtects();
        if (MagmaConfig.setsFire() && receiver instanceof LivingEntity living
                && !(frostWalkerProtects && level.registryAccess().registryOrThrow(Registries.ENCHANTMENT)
                    .getHolder(Enchantments.FROST_WALKER)
                    .filter(frostWalker -> EnchantmentHelper.getEnchantmentLevel(frostWalker, living) > 0)
                    .isPresent())) {
            receiver.igniteForSeconds(1.0F);
        }
        return vanilla.call(receiver, frostWalkerProtects ? original : new MagmaWithoutFrostWalker(original), amount);
    }

    @Inject(method = "stepOn", at = @At("HEAD"), require = 1)
    private void magmaTreadNonLiving(Level level, BlockPos pos, BlockState state, Entity entity, CallbackInfo ci) {
        if (level.isClientSide || entity instanceof LivingEntity || !MagmaConfig.damageNonLiving()) {
            return;
        }
        entity.hurt(level.damageSources().hotFloor(), 1.0F);
        if (MagmaConfig.setsFire()) {
            entity.igniteForSeconds(1.0F);
        }
    }
}
