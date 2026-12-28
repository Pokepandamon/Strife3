package pokepandamon.strife3.datagen;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;

public class Strife3DataGenerator implements DataGeneratorEntrypoint {

    @Override
    public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
        var pack = fabricDataGenerator.createPack();

        pack.addProvider(Strife3RegistryDataProvider::new);
    }

    @Override
    public void buildRegistry(RegistrySetBuilder registryBuilder){
        registryBuilder.add(Registries.DIMENSION_TYPE, Strife3Dimensions::bootstrapType);
        registryBuilder.add(Registries.LEVEL_STEM, Strife3Dimensions::bootstrapStem);
    }

}
