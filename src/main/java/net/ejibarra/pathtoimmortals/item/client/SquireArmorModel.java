package net.ejibarra.pathtoimmortals.item.client;

import net.ejibarra.pathtoimmortals.PathToImmortals;
import net.ejibarra.pathtoimmortals.item.custom.StatArmorItems;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class SquireArmorModel extends GeoModel<StatArmorItems> {
    @Override
    public ResourceLocation getModelResource(StatArmorItems SquireArmorItem) {
        return new ResourceLocation(PathToImmortals.MOD_ID, "geo/squire_armor.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(StatArmorItems SquireArmorItem) {
        return new ResourceLocation(PathToImmortals.MOD_ID, "textures/armor/squire_armor.png");
    }

    @Override
    public ResourceLocation getAnimationResource(StatArmorItems SquireArmorItem) {
        return new ResourceLocation(PathToImmortals.MOD_ID, "animations/squire_idle_animation.json");
    }
}
