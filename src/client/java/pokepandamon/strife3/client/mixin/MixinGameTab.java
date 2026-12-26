package pokepandamon.strife3.client.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.tabs.GridLayoutTab;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pokepandamon.strife3.Strife3;
import pokepandamon.strife3.client.MixinWorldCreationUiStateInterface;

@Mixin(targets = "net.minecraft.client.gui.screens.worldselection.CreateWorldScreen$GameTab")
public class MixinGameTab extends GridLayoutTab {
    @Unique
    private static final Component STRIFE_3_WORLD = Component.translatable("selectWorld.strife3.strife3Gen");

    @Inject(method = "<init>", at = @At(value = "TAIL"))
    private void addStrife3Button(CreateWorldScreen helper1, CallbackInfo ci, @Local GridLayout.RowHelper helper){
        CycleButton<Boolean> strife3Button = (CycleButton) helper.addChild(((CycleButton.Builder)CycleButton.onOffBuilder(((MixinWorldCreationUiStateInterface) helper1.getUiState()).isStrife3World()).withTooltip((state) -> Tooltip.create(Component.nullToEmpty("Whether to generate the premade Strife III world")))).create(0, 0, 210, 20, STRIFE_3_WORLD, (b, state) -> ((MixinWorldCreationUiStateInterface) helper1.getUiState()).setStrife3World((Boolean) state)));
        helper1.getUiState().addListener((d) -> {
            strife3Button.setValue(((MixinWorldCreationUiStateInterface) helper1.getUiState()).isStrife3World());
        });
    }
}
