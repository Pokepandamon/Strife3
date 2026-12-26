package pokepandamon.strife3.client.mixin;

import net.minecraft.client.gui.screens.worldselection.WorldCreationContext;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pokepandamon.strife3.client.MixinWorldCreationUiStateInterface;

import java.nio.file.Path;
import java.util.Optional;
import java.util.OptionalLong;

@Mixin(WorldCreationUiState.class)
public abstract class MixinWorldCreationUiState implements MixinWorldCreationUiStateInterface {
    @Shadow
    public abstract void onChanged();

    @Unique
    private boolean strife3World;

    @Unique
    public void setStrife3World(final boolean strife3World){
        this.strife3World = strife3World;
        this.onChanged();
    }

    @Unique
    public boolean isStrife3World(){
        return this.strife3World;
    }

    @Inject(method = "<init>", at = @At(value = "TAIL"))
    private void startUp(Path savesFolder, WorldCreationContext settings, Optional preset, OptionalLong seed, CallbackInfo ci){
        this.strife3World = true;
    }
}
