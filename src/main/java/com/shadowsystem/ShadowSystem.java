package com.shadowsystem;

import net.minecraft.item.*;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

@Mod(ShadowSystem.ID)
public class ShadowSystem {
    public static final String ID = "shadowsystem";
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);

    public static final ItemGroup TAB = new ItemGroup(ID) {
        @Override
        public ItemStack makeIcon() { return new ItemStack(MANA_CRYSTAL.get()); }
    };

    public static final RegistryObject<Item> MANA_CRYSTAL = ITEMS.register("mana_crystal",
            () -> new Item(new Item.Properties().tab(TAB)));
    public static final RegistryObject<Item> KEY_E = ITEMS.register("gate_key_e",
            () -> new GateKeyItem(1, new Item.Properties().tab(TAB).stacksTo(16)));
    public static final RegistryObject<Item> KEY_C = ITEMS.register("gate_key_c",
            () -> new GateKeyItem(2, new Item.Properties().tab(TAB).stacksTo(16)));
    public static final RegistryObject<Item> KEY_S = ITEMS.register("gate_key_s",
            () -> new GateKeyItem(3, new Item.Properties().tab(TAB).stacksTo(16)));
    public static final RegistryObject<Item> FANG = ITEMS.register("venom_fang",
            () -> new SwordItem(ItemTier.DIAMOND, 3, -1.6F, new Item.Properties().tab(TAB)));

    public ShadowSystem() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(bus);
        ModEntities.TYPES.register(bus);
        bus.addListener(ModEntities::attributes);
        Network.register();
        bus.addListener((FMLClientSetupEvent e) -> e.enqueueWork(ClientSetup::register));
    }
}
