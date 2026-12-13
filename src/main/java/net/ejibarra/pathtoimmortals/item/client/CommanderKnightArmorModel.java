package net.ejibarra.pathtoimmortals.item.client;

import net.ejibarra.pathtoimmortals.PathToImmortals;
import net.ejibarra.pathtoimmortals.item.custom.StatArmorItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;

public class CommanderKnightArmorModel extends GeoModel<StatArmorItems> {
    @Override
    public ResourceLocation getModelResource(StatArmorItems animatable) {
        return new ResourceLocation(
                PathToImmortals.MOD_ID,
                "geo/knight_commander.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(StatArmorItems animatable) {
        return new ResourceLocation(
                PathToImmortals.MOD_ID,
                "textures/armor/knight_commander.png");
    }

    @Override
    public ResourceLocation getAnimationResource(StatArmorItems animatable) {
        return new ResourceLocation(
                PathToImmortals.MOD_ID,
                "animations/knight_commander_animations.json");
    }

    @Override
    public void setCustomAnimations(
            StatArmorItems animatable,
            long instanceId,
            AnimationState<StatArmorItems> animationState) {

        super.setCustomAnimations(
                animatable, instanceId, animationState);

        if (animatable.getType() != ArmorItem.Type.CHESTPLATE) {
            return;
        }

        Entity entity = animationState.getData(DataTickets.ENTITY);

        if (!(entity instanceof LivingEntity livingEntity)) {
            return;
        }

        getBone("top_most").ifPresent(capeBone ->
                CapeMotionController.applyMovement(
                        capeBone,
                        getBone("cape_seg5").orElse(null),
                        getBone("cape_seg6").orElse(null),
                        getBone("cape_seg7").orElse(null),
                        livingEntity));
    }
}
