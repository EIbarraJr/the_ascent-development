package net.ejibarra.pathtoimmortals.item.client;

import net.ejibarra.pathtoimmortals.PathToImmortals;
import net.ejibarra.pathtoimmortals.item.custom.StatArmorItems;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class KnightArmorModel extends GeoModel<StatArmorItems> {
    @Override
    public ResourceLocation getModelResource(StatArmorItems KnightArmorItem) {
        return new ResourceLocation(PathToImmortals.MOD_ID, "geo/knight_soldier.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(StatArmorItems KnightArmorItem) {
        return new ResourceLocation(PathToImmortals.MOD_ID, "textures/armor/knight_soldier.png");
    }

    @Override
    public ResourceLocation getAnimationResource(StatArmorItems KnightArmorItem) {
        return new ResourceLocation(PathToImmortals.MOD_ID, "animations/knight_idle_animation.json");
    }
}
