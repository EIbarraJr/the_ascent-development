package net.ejibarra.pathtoimmortals.item.client;

import net.ejibarra.pathtoimmortals.item.custom.StatArmorItems;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class InfantryUnitArmorRenderer extends GeoArmorRenderer<StatArmorItems> {
    public InfantryUnitArmorRenderer() {
        super(new InfantryUnitArmorModel());
    }
}
