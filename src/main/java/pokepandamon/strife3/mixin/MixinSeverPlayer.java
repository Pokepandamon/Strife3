package pokepandamon.strife3.mixin;

import com.mojang.authlib.GameProfile;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayer.class)
public abstract class MixinSeverPlayer extends MixinPlayer{
    @Shadow
    ServerGamePacketListenerImpl connection;

    @Unique
    boolean seenBiomeChange;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void constructor(MinecraftServer server, ServerLevel level, GameProfile gameProfile, ClientInformation clientInformation, CallbackInfo ci){
        seenBiomeChange = false;
    }

    @Inject(method = "tick", at = @At(value = "HEAD"))
    private void insertCustomTick(CallbackInfo ci){
        this.serverPlayerTick();
    }

    @Unique
    private void serverPlayerTick(){
        locationTick();
    }

    @Override
    protected void locationTick(){
        if (this.inDeepOptic()){
            ((ServerPlayer) (Object) this).connection.send(new ClientboundSystemChatPacket(Component.literal("Depth: " + (255 - ((Double) this.getY()).intValue() + 555) + " meters"), true));
        }else{
            if(seenBiomeChange){
                seenBiomeChange = !(this.getY() <= 90 || (this.getY() >= 110 && this.getY() <= 140) || this.getY() >= 160);
            }
            if (!seenBiomeChange && ((((Double) this.getY()).intValue() == 100) || (((Double) this.getY()).intValue() == 150))) {
                seenBiomeChange = true;

                Component title;
                Component subtitle;

                if (((Double) this.getY()).intValue() == 100) {
                    if (super.currentZone.equals("Lush")) {
                        title = Component.literal("You are entering the Depths").withStyle(ChatFormatting.BOLD, ChatFormatting.DARK_PURPLE);
                        subtitle = Component.literal("Your mining speed has been decreased").withStyle(ChatFormatting.GRAY);
                    } else {
                        title = Component.literal("You are entering the Lush").withStyle(ChatFormatting.BOLD, ChatFormatting.DARK_GREEN);
                        subtitle = Component.literal("Your mining speed has been increased").withStyle(ChatFormatting.GRAY);
                    }
                } else {
                    if (super.currentZone.equals("Shallows")) {
                        title = Component.literal("You are entering the Lush").withStyle(ChatFormatting.BOLD, ChatFormatting.DARK_GREEN);
                        subtitle = Component.literal("Your mining speed has been decreased").withStyle(ChatFormatting.GRAY);
                    } else {
                        title = Component.literal("You are entering the Shallows").withStyle(ChatFormatting.BOLD, ChatFormatting.AQUA);
                        subtitle = Component.literal("Your mining speed has been increased").withStyle(ChatFormatting.GRAY);
                    }
                }

                //net.minecraft.network.packet.s2c.play.

                ClientboundSetTitleTextPacket titlePacket = new ClientboundSetTitleTextPacket(title);
                ClientboundSetSubtitleTextPacket subtitlePacket = new ClientboundSetSubtitleTextPacket(subtitle);

                ((ServerPlayer) (Object) this).connection.send(titlePacket);
                ((ServerPlayer) (Object) this).connection.send(subtitlePacket);
            }
            if (this.isInWater()) {
                ((ServerPlayer) (Object) this).connection.send(new ClientboundSystemChatPacket(Component.literal("Depth: " + (255 - ((Double) this.getY()).intValue()) + " meters"), true));
            }
        }
        super.locationTick();
    }

    protected MixinSeverPlayer(EntityType<? extends LivingEntity> type, Level level) {
        super(type, level);
    }
}
