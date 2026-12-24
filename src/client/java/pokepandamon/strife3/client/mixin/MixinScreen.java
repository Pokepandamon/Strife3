package pokepandamon.strife3.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import pokepandamon.strife3.Strife3;

@Mixin(Screen.class)
public class MixinScreen {
    @WrapOperation(method = "<clinit>", at = @At(value = "INVOKE", target = "Lnet/minecraft/resources/Identifier;withDefaultNamespace(Ljava/lang/String;)Lnet/minecraft/resources/Identifier;", ordinal = 0))
    private static Identifier menuBackgroundReplace(String id, Operation<Identifier> original){
        return Strife3.id("textures/gui/menu_background.png");
    }

    @WrapOperation(method = "<clinit>", at = @At(value = "INVOKE", target = "Lnet/minecraft/resources/Identifier;withDefaultNamespace(Ljava/lang/String;)Lnet/minecraft/resources/Identifier;", ordinal = 4))
    private static Identifier menuBackgroundReplace2(String id, Operation<Identifier> original){
        return Strife3.id("textures/gui/menu_background.png");
    }
}
