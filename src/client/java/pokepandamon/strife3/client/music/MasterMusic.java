package pokepandamon.strife3.client.music;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import pokepandamon.strife3.Strife3;

public class MasterMusic {
    public static void init(){
        Strife3.LOGGER.info("Registering " + Strife3.MOD_ID + " Sounds");
        Ambient.init();
        Song.init();
        SoundEffects.init();
    }

    protected static SoundEvent registerSound(String id) {
        Identifier identifier = Strife3.id(id);
        return Registry.register(BuiltInRegistries.SOUND_EVENT, identifier, SoundEvent.createVariableRangeEvent(identifier));
    }
}
