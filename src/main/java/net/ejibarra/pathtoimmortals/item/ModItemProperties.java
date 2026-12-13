package net.ejibarra.pathtoimmortals.item;

import net.ejibarra.pathtoimmortals.PathToImmortals;
import net.ejibarra.pathtoimmortals.item.empowerment.EmpowerableWeapon;
import net.ejibarra.pathtoimmortals.item.empowerment.WeaponEmpowermentManager;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public class ModItemProperties {
    public static void addCustomItemProperties(){
        //Shield Renderer
        ItemProperties.register(ModItems.LOWER_HUMAN_GRADE_SHIELD.get(), new ResourceLocation("blocking"), (itemStack, level, livingEntity, i) -> {
            return livingEntity != null && livingEntity.isUsingItem() && livingEntity.getUseItem() == itemStack ? 1.0F : 0.0F;
        });
        ItemProperties.register(ModItems.MEDIUM_HUMAN_GRADE_SHIELD.get(), new ResourceLocation("blocking"), (itemStack, level, livingEntity, i) -> {
            return livingEntity != null && livingEntity.isUsingItem() && livingEntity.getUseItem() == itemStack ? 1.0F : 0.0F;
        });
        ItemProperties.register(ModItems.UPPER_HUMAN_GRADE_SHIELD.get(), new ResourceLocation("blocking"), (itemStack, level, livingEntity, i) -> {
            return livingEntity != null && livingEntity.isUsingItem() && livingEntity.getUseItem() == itemStack ? 1.0F : 0.0F;
        });
        ItemProperties.register(ModItems.DIVINE_HUMAN_GRADE_SHIELD.get(), new ResourceLocation("blocking"), (itemStack, level, livingEntity, i) -> {
            return livingEntity != null && livingEntity.isUsingItem() && livingEntity.getUseItem() == itemStack ? 1.0F : 0.0F;
        });
        // Empowerment property for all supported mod weapons
        ResourceLocation empowered = new ResourceLocation(PathToImmortals.MOD_ID, "empowered");
        for (var entry : ModItems.ITEMS.getEntries()) {
            Item item = entry.get();
            if (item instanceof EmpowerableWeapon weapon && weapon.supportsEmpowerment()) {
                ItemProperties.register(item, empowered,
                        (stack, level, entity, seed) -> WeaponEmpowermentManager.isEmpowered(stack) ? 1.0F : 0.0F);
            }
        }
    }


}
