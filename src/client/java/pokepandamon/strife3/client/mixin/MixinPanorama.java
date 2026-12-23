package pokepandamon.strife3.client.mixin;

import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import pokepandamon.strife3.Strife3;

import java.util.ArrayList;
import java.util.List;

@Mixin(GuiRenderer.class)
public class MixinPanorama {
    private static ArrayList<Identifier> panoramas = new ArrayList<>(List.of(Strife3.id("textures/gui/title/deep_optic_panorama"), Strife3.id("textures/gui/title/depths_panorama"), Strife3.id("textures/gui/title/lush_panorama"), Strife3.id("textures/gui/title/caves_panorama")));

    @ModifyArg(method = "<init>", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/CubeMap;<init>(Lnet/minecraft/resources/Identifier;)V"))
    private Identifier panorama(Identifier iden){
        return panoramas.get(java.util.concurrent.ThreadLocalRandom.current().nextInt(0, 4));
    }
}
