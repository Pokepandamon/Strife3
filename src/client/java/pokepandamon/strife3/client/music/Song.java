package pokepandamon.strife3.client.music;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import pokepandamon.strife3.Strife3;

public class Song {
    public static final Holder<SoundEvent> SHALLOWS = registerSound("song_shallows");
    public static final Holder<SoundEvent> LUSH = registerSound("song_lush");
    public static final Holder<SoundEvent> DEEP = registerSound("song_deep");
    public static final Holder<SoundEvent> VICTORY1 = registerSound("song_victory1");
    public static final Holder<SoundEvent> VICTORY2 = registerSound("song_victory2");
    public static final Holder<SoundEvent> DEEP_OPTIC = registerSound("song_deep_optic");
    public static final Holder<SoundEvent> BOSS_BATTLE = registerSound("song_boss_battle");

    public static void init(){
        Strife3.LOGGER.info("Registering " + Strife3.MOD_ID + " Songs");
    }

    private static Holder<SoundEvent> registerSound(String id) {
        Identifier identifier = Strife3.id(id);
        return Registry.registerForHolder(BuiltInRegistries.SOUND_EVENT, identifier, SoundEvent.createVariableRangeEvent(identifier));
    }
}
