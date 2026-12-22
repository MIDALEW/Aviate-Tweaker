package com.mdlw.aviatetweaks;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.BasicItemListing;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;

@EventBusSubscriber(modid = AviateTweaks.MODID)
public final class CommonEvents {
    private CommonEvents() {
    }

    @SubscribeEvent
    public static void onVillagerTrades(VillagerTradesEvent event) {
        if (event.getType() != VillagerProfession.FARMER) {
            return;
        }
        Item beans = BuiltInRegistries.ITEM.get(
                ResourceLocation.fromNamespaceAndPath("create_aviate", "castor_beans"));
        if (beans == net.minecraft.world.item.Items.AIR) {
            return;
        }
        event.getTrades().get(2).add(new BasicItemListing(1, new ItemStack(beans, 2), 16, 2, 0.05f));
    }
}
