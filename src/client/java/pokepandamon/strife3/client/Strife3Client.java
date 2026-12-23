package pokepandamon.strife3.client;

import net.fabricmc.api.ClientModInitializer;
import pokepandamon.strife3.client.music.MasterMusic;

public class Strife3Client implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		MasterMusic.init();
	}
}