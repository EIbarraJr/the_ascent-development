package net.ejibarra.pathtoimmortals.item.client;

import net.ejibarra.pathtoimmortals.item.custom.StatArmorItems;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class SquireArmorRenderer extends GeoArmorRenderer<StatArmorItems> {
    public SquireArmorRenderer() {
        super(new SquireArmorModel());
    }
}
