package pokepandamon.strife3.mixin;

import com.mojang.authlib.GameProfile;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pokepandamon.strife3.datagen.Strife3Dimensions;

@Mixin(Player.class)
public abstract class MixinPlayer extends Avatar {
    @Unique
    protected String currentZone;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void constructor(Level level, GameProfile gameProfile, CallbackInfo ci){
        currentZone = "";
    }

    @Unique
    public boolean inDeepOptic(){
        return this.level().dimension().equals(Strife3Dimensions.DEEP_OPTIC_LEVEL_KEY);
    }

    @Unique
    protected void locationTick(){
        if(inDeepOptic()){
            currentZone = "deepOptic";
        }else{
            if (((Double) this.getY()).intValue() > 150) {
                currentZone = "Shallows";
            } else if (((Double) this.getY()).intValue() > 100) {
                currentZone = "Lush";
                this.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, 2, 0, true, false));
            } else {
                currentZone = "Depths";
                this.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, 2, 1, true, false));
            }
        }
    }

    protected MixinPlayer(EntityType<? extends LivingEntity> type, Level level) {
        super(type, level);
    }
}
