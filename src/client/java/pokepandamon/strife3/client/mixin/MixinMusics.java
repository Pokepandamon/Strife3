package pokepandamon.strife3.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.Holder;
import net.minecraft.sounds.Music;
import net.minecraft.sounds.Musics;
import net.minecraft.sounds.SoundEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import pokepandamon.strife3.client.music.Song;

@Mixin(Musics.class)
public class MixinMusics {
    @ModifyArg(method = "<clinit>", at = @At(value = "INVOKE", target = "Lnet/minecraft/sounds/Music;<init>(Lnet/minecraft/core/Holder;IIZ)V", ordinal = 0))
    private static Holder<SoundEvent> changeMenuMusic(Holder<SoundEvent> prev){
        return Song.DEEP_OPTIC;
    }
}
