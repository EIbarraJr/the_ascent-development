package net.ejibarra.pathtoimmortals.item.client;

import net.ejibarra.pathtoimmortals.PathToImmortals;
import net.ejibarra.pathtoimmortals.item.custom.StatArmorItems;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class BasicUnitArmorModel extends GeoModel<StatArmorItems> {
    @Override
    public ResourceLocation getModelResource(StatArmorItems BasicUnitArmorItem) {
        return new ResourceLocation(PathToImmortals.MOD_ID, "geo/basic_armor.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(StatArmorItems BasicUnitArmorItem) {
        return new ResourceLocation(PathToImmortals.MOD_ID, "textures/armor/basic_unit.png");
    }

    @Override
    public ResourceLocation getAnimationResource(StatArmorItems BasicUnitArmorItem) {
        return new ResourceLocation(PathToImmortals.MOD_ID, "animations/basic_armor_idle_animation.json");
    }
}
