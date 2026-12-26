package pokepandamon.strife3.client.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.mojang.serialization.Lifecycle;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.nbt.*;
import net.minecraft.network.chat.Component;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.gamerules.GameRules;
import org.apache.commons.io.FileUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pokepandamon.strife3.Strife3;
import pokepandamon.strife3.client.MixinWorldCreationUiStateInterface;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@Mixin(CreateWorldScreen.class)
public abstract class MixinCreateWorldScreen extends Screen {

    protected MixinCreateWorldScreen(Component title) {
        super(title);
    }

    @WrapWithCondition(method = "onCreate", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/worldselection/WorldOpenFlows;confirmWorldCreation(Lnet/minecraft/client/Minecraft;Lnet/minecraft/client/gui/screens/worldselection/CreateWorldScreen;Lcom/mojang/serialization/Lifecycle;Ljava/lang/Runnable;Z)V"))
    private boolean isNormalGen(Minecraft minecraft, CreateWorldScreen parent, Lifecycle lifecycle, Runnable task, boolean skipWarning){
        return !((MixinWorldCreationUiStateInterface) parent.getUiState()).isStrife3World();
    }

    @Inject(method = "onCreate", at = @At(value = "TAIL"))
    private void isStrife3Gen(CallbackInfo ci){
        CreateWorldScreen parent = (CreateWorldScreen) (Object) this;
        if(((MixinWorldCreationUiStateInterface) parent.getUiState()).isStrife3World()){
            String newWorldName = parent.getUiState().getName();
            String originalNewWorldName = parent.getUiState().getName();

            Path savesDirectory = FabricLoader.getInstance().getGameDir().resolve("saves");
            Path newWorldPath = savesDirectory.resolve(newWorldName);

            int numberOfFiles = 0;
            if (newWorldPath.toFile().isDirectory()) {
                numberOfFiles = 1;
                while (savesDirectory.resolve(newWorldName + " (" + numberOfFiles + ")").toFile().isDirectory()) {
                    numberOfFiles++;
                }
                newWorldPath = savesDirectory.resolve(newWorldName + " (" + numberOfFiles + ")");
                Strife3.LOGGER.info("File Backup? " + numberOfFiles);
            }

            if (numberOfFiles != 0) {
                newWorldName = newWorldName + " (" + numberOfFiles + ")";
            }

            Path modResourcesPath = FabricLoader.getInstance().getModContainer(Strife3.MOD_ID)
                    .flatMap(container -> container.findPath("assets/" + Strife3.MOD_ID))
                    .orElseThrow(() -> new RuntimeException("Could not find Strife III container"));

            Path templateWorldPath = modResourcesPath.resolve("Strife3Worldv1.1");

            if (!Files.exists(templateWorldPath)) {
                Strife3.LOGGER.info("Template world not found at: " + templateWorldPath);
                return;
            }

            try {
                FileUtils.copyDirectory(templateWorldPath.toFile(), newWorldPath.toFile());

                // 7. Rename level.dat inside the new world folder if necessary to change the display name.
                // First, find level.dat within the newly copied world
                Path newLevelDat = newWorldPath.resolve("level.dat");

                // Rename the file
                if (Files.exists(newLevelDat)) {
                    // If level.dat exists, the copy operation was successful. No need to rename for the directory copy
                    Strife3.LOGGER.info("World successfully copied and level.dat found. Consider updating level.dat for display name if necessary.");

                    CompoundTag rootTag;
                    try (FileInputStream fileInputStream = new FileInputStream(newLevelDat.toFile())) {
                        // Create an NbtSizeTracker with a limit (e.g., 2097152 bytes = 2MB)
                        // You can adjust this limit, but it's important to have one
                        NbtAccounter sizeTracker = new NbtAccounter(2097152, 500);
                        rootTag = NbtIo.readCompressed(fileInputStream, sizeTracker);
                    }

                    // if (rootTag.contains("Data", Tag.COMPOUND_TYPE)) {
                    if (rootTag.contains("Data")) {
                        CompoundTag dataTag = rootTag.getCompound("Data").get();
                        Strife3.LOGGER.info(dataTag.toString());

                        // 4. Check if "LevelName" exists and is a string, or doesn't exist
                        if (!dataTag.contains("LevelName") || dataTag.get("LevelName") instanceof StringTag) {
                            dataTag.putString("LevelName", originalNewWorldName);

                            // 5. Write the modified NBT data back to the file (compressed)
                            try (FileOutputStream fileOutputStream = new FileOutputStream(newLevelDat.toFile())) {
                                NbtIo.writeCompressed(rootTag, fileOutputStream);
                            }

                            Strife3.LOGGER.info("World name changed successfully!");
                        } else {
                            Strife3.LOGGER.info("Error: 'LevelName' key exists but is not a string. Cannot safely overwrite.");
                            Strife3.LOGGER.info(dataTag.get("LevelName").getType().toString());
                        }

                        if (!dataTag.contains("allowCommands") || dataTag.get("allowCommands") instanceof ByteTag) {
                            if (parent.getUiState().isAllowCommands()) {
                                dataTag.putByte("allowCommands", (byte) 1);
                            } else {
                                dataTag.putByte("allowCommands", (byte) 0);
                            }


                            // 5. Write the modified NBT data back to the file (compressed)
                            try (FileOutputStream fileOutputStream = new FileOutputStream(newLevelDat.toFile())) {
                                NbtIo.writeCompressed(rootTag, fileOutputStream);
                            }

                            Strife3.LOGGER.info("Allow Commands updated");
                        } else {
                            Strife3.LOGGER.info("Error: 'allowCommands' key exists but is not a byte. Cannot safely overwrite.");
                            Strife3.LOGGER.info(dataTag.get("allowCommands").getType().toString());
                        }

                        if (!dataTag.contains("GameType") || dataTag.get("GameType") instanceof IntTag) {
                            dataTag.putInt("GameType", parent.getUiState().getGameMode().gameType.getId());


                            // 5. Write the modified NBT data back to the file (compressed)
                            try (FileOutputStream fileOutputStream = new FileOutputStream(newLevelDat.toFile())) {
                                NbtIo.writeCompressed(rootTag, fileOutputStream);
                            }

                            Strife3.LOGGER.info("Default Gamemode updated");
                        } else {
                            Strife3.LOGGER.info("Error: 'GameType' key exists but is not an integer. Cannot safely overwrite.");
                            Strife3.LOGGER.info(dataTag.get("GameType").getType().toString());
                        }

                        if (!dataTag.contains("Difficulty") || dataTag.get("Difficulty").getType().equals(Tag.TAG_BYTE)) {
                            dataTag.putByte("Difficulty", (byte) parent.getUiState().getDifficulty().getId());


                            // 5. Write the modified NBT data back to the file (compressed)
                            try (FileOutputStream fileOutputStream = new FileOutputStream(newLevelDat.toFile())) {
                                NbtIo.writeCompressed(rootTag, fileOutputStream);
                            }

                            Strife3.LOGGER.info("Difficulty updated");
                        } else {
                            Strife3.LOGGER.info("Error: 'Difficulty' key exists but is not a byte. Cannot safely overwrite.");
                        }

                        if (!dataTag.contains("GameRules") || dataTag.get("GameRules").getType().equals(Tag.TAG_COMPOUND)) {
                            dataTag.put("GameRules", GameRules.codec(FeatureFlags.VANILLA_SET).encodeStart(NbtOps.INSTANCE, parent.getUiState().getGameRules()).getOrThrow());


                            // 5. Write the modified NBT data back to the file (compressed)
                            try (FileOutputStream fileOutputStream = new FileOutputStream(newLevelDat.toFile())) {
                                NbtIo.writeCompressed(rootTag, fileOutputStream);
                            }

                            Strife3.LOGGER.info("Game Rules updated");
                        } else {
                            Strife3.LOGGER.info("Error: 'GameRules' key exists but is not a byte. Cannot safely overwrite.");
                        }

                    } else {
                        Strife3.LOGGER.info("Error: 'Data' compound tag not found in level.dat.");
                    }


                } else {
                    Strife3.LOGGER.info("Failed to find level.dat in the copied world. The world might not have been copied correctly.");
                    // Handle this error appropriately. Perhaps try copying again or alert the user.
                }

                Strife3.LOGGER.info("World created successfully from template!");
            } catch (IOException e) {
                Strife3.LOGGER.info("Failed to create world from template: " + e.getMessage());
                // Handle error appropriately (e.g., display an error message to the user)
                return;
            }

            this.minecraft.createWorldOpenFlows().openWorld(newWorldName, () -> {
                this.minecraft.setScreenAndShow(this);
            });
        }
    }
}
