package pokepandamon.strife3.client.music;


import net.minecraft.sounds.SoundEvent;
import pokepandamon.strife3.Strife3;

import static pokepandamon.strife3.client.music.MasterMusic.registerSound;

public class SoundEffects {
    /*public static final Identifier ABOVE_WATER_ID = Identifier.of(Strife3.MOD_ID, "ambient_test");
    public static SoundEvent ABOVE_WATER = SoundEvent.of(ABOVE_WATER_ID);
    public static SoundEvent ABOVE_WATER_REGISTERED = Registry.register(Registries.SOUND_EVENT, ABOVE_WATER_ID, ABOVE_WATER);*/

    public static final SoundEvent ETHER_TABLET = registerSound("ether_tablet");
    public static final SoundEvent ELEVATOR = registerSound("elevator");

    public static void init(){
        Strife3.LOGGER.info("Registering " + Strife3.MOD_ID + " Sound Effects");

    }
}
