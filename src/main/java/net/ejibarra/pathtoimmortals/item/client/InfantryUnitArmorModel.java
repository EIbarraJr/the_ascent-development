package net.ejibarra.pathtoimmortals.item.client;

import net.ejibarra.pathtoimmortals.PathToImmortals;
import net.ejibarra.pathtoimmortals.item.custom.StatArmorItems;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class InfantryUnitArmorModel extends GeoModel<StatArmorItems> {
    @Override
    public ResourceLocation getModelResource(StatArmorItems InfantryUnitArmorItem) {
        return new ResourceLocation(PathToImmortals.MOD_ID, "geo/standard_infantry_armor.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(StatArmorItems InfantryUnitArmorItem) {
        return new ResourceLocation(PathToImmortals.MOD_ID, "textures/armor/standard_infantry_armor.png");
    }

    @Override
    public ResourceLocation getAnimationResource(StatArmorItems InfantryUnitArmorItem) {
        return new ResourceLocation(PathToImmortals.MOD_ID, "animations/infantry_idle_animation.json");
    }
}
