package net.ejibarra.pathtoimmortals.item.client;

import net.ejibarra.pathtoimmortals.item.custom.StatArmorItems;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class EliteKnightArmorRenderer extends GeoArmorRenderer<StatArmorItems> {
    public EliteKnightArmorRenderer() {
        super(new EliteKnightArmorModel());
    }
}
