package net.ejibarra.pathtoimmortals.item.client;

import net.ejibarra.pathtoimmortals.item.custom.StatArmorItems;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class CommanderKnightArmorRenderer extends GeoArmorRenderer<StatArmorItems> {
    public CommanderKnightArmorRenderer() {
        super(new CommanderKnightArmorModel());
    }
}
