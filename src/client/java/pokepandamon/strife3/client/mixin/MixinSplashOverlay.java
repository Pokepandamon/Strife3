package pokepandamon.strife3.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.screens.LoadingOverlay;
import net.minecraft.client.renderer.texture.TextureProvider;
import net.minecraft.client.renderer.texture.TextureProvider2d;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
import pokepandamon.strife3.Strife3;

@Mixin(LoadingOverlay.class)
public class MixinSplashOverlay {
    @WrapOperation(method = "<clinit>", at = @At(value = "INVOKE", target = "Lnet/minecraft/resources/Identifier;withDefaultNamespace(Ljava/lang/String;)Lnet/minecraft/resources/Identifier;"))
    private static Identifier menuBackgroundReplace(String id, Operation<Identifier> original){
        return Strife3.id("textures/gui/loading_screen.png");
    }

    @ModifyArg(method = "registerTextures", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/texture/TextureManager;registerProvider(Lnet/minecraft/resources/Identifier;Lnet/minecraft/client/renderer/texture/TextureProvider;)V"))
    private static TextureProvider menuBackgroundRegistration(TextureProvider provider){
        return new TextureProvider2d();
    }

    @ModifyArgs(method = "<clinit>", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/ARGB;color(IIII)I", ordinal = 0))
    private static void menuBackgroundColor(Args args){
        args.set(1, 0);
        args.set(2, 0);
        args.set(3, 0);
    }

    @ModifyArgs(method = "extractProgressBar", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/ARGB;color(IIII)I"))
    private void menuProgressBarColor(Args args){
        args.set(1, 1);
    }
}