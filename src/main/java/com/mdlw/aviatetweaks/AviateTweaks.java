package com.mdlw.aviatetweaks;

import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(AviateTweaks.MODID)
public final class AviateTweaks {
    public static final String MODID = "aviate_tweaks";

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);

    public static final DeferredItem<Item> INCOMPLETE_ALTIMETER =
            ITEMS.registerSimpleItem("incomplete_altimeter", new Item.Properties());
    public static final DeferredItem<Item> INCOMPLETE_RANGEFINDER =
            ITEMS.registerSimpleItem("incomplete_rangefinder", new Item.Properties());
    public static final DeferredItem<Item> INCOMPLETE_PROPELLER_BLADE =
            ITEMS.registerSimpleItem("incomplete_propeller_blade", new Item.Properties());
    public static final DeferredItem<Item> INCOMPLETE_OIL_FILTER =
            ITEMS.registerSimpleItem("incomplete_oil_filter", new Item.Properties());
    public static final DeferredItem<Item> INCOMPLETE_HEADPHONES =
            ITEMS.registerSimpleItem("incomplete_headphones", new Item.Properties());

    public static final DeferredItem<Item> INCOMPLETE_RADIAL_ENGINE =
            ITEMS.registerSimpleItem("incomplete_radial_engine", new Item.Properties());
    public static final DeferredItem<Item> INCOMPLETE_INLINE_ENGINE =
            ITEMS.registerSimpleItem("incomplete_inline_engine", new Item.Properties());
    public static final DeferredItem<Item> INCOMPLETE_V_BANK_ENGINE =
            ITEMS.registerSimpleItem("incomplete_v_bank_engine", new Item.Properties());
    public static final DeferredItem<Item> INCOMPLETE_BOXER_ENGINE =
            ITEMS.registerSimpleItem("incomplete_boxer_engine", new Item.Properties());
    public static final DeferredItem<Item> INCOMPLETE_A_BANK_ENGINE =
            ITEMS.registerSimpleItem("incomplete_a_bank_engine", new Item.Properties());
    public static final DeferredItem<Item> INCOMPLETE_ROTARY_ENGINE =
            ITEMS.registerSimpleItem("incomplete_rotary_engine", new Item.Properties());
    public static final DeferredItem<Item> INCOMPLETE_LARGE_RADIAL_ENGINE =
            ITEMS.registerSimpleItem("incomplete_large_radial_engine", new Item.Properties());

    public AviateTweaks(IEventBus modBus) {
        ITEMS.register(modBus);
    }
}
