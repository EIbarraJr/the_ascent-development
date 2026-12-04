package net.ejibarra.pathtoimmortals.item.client;

import net.ejibarra.pathtoimmortals.item.custom.StatArmorItems;
import software.bernie.geckolib.model.GeoModel;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class BasicUnitArmorRenderer extends GeoArmorRenderer<StatArmorItems> {
    public BasicUnitArmorRenderer() {
        super(new BasicUnitArmorModel());
    }
}
