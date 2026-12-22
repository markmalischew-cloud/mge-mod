package com.mgebratya;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.*;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.common.ForgeSpawnEggItem;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.*;
import java.util.List;

@Mod(MgeMod.ID)
public class MgeMod {
    public static final String ID = "mgebratya";
    static final DeferredRegister<EntityType<?>> ENTITIES = DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, ID);
    static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ID);
    static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ID);

    public static final RegistryObject<EntityType<Brother>> SOLDIER = mob("soldier");
    public static final RegistryObject<EntityType<Brother>> DEMOMAN = mob("bomber");
    public static final RegistryObject<EntityType<Brother>> SCOUT = mob("runner");
    public static final RegistryObject<EntityType<Brother>> FURRY = mob("furry");
    public static final List<RegistryObject<EntityType<Brother>>> MOBS = List.of(SOLDIER, DEMOMAN, SCOUT, FURRY);

    public static final RegistryObject<Item> WHISTLE = ITEMS.register("whistle",
            () -> new WhistleItem(new Item.Properties().stacksTo(1)));
    public static final RegistryObject<Item> MEDAL = ITEMS.register("medal",
            () -> new Item(new Item.Properties().rarity(Rarity.RARE)));
    public static final RegistryObject<Item> SHAKE = ITEMS.register("shake",
            () -> new Item(new Item.Properties().food(new FoodProperties.Builder()
                    .nutrition(4).saturationMod(0.5f).alwaysEat()
                    .effect(() -> new MobEffectInstance(MobEffects.DAMAGE_BOOST, 600, 1), 1f)
                    .effect(() -> new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 600, 0), 1f)
                    .build())));

    static {
        egg("soldier_egg", SOLDIER, 0x9b3030, 0x5a5a32);
        egg("bomber_egg", DEMOMAN, 0x2f4f7f, 0x222222);
        egg("runner_egg", SCOUT, 0xd04040, 0xeeeeee);
        egg("furry_egg", FURRY, 0xe8801f, 0xffffff);
        TABS.register("main", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.mgebratya"))
                .icon(() -> new ItemStack(MEDAL.get()))
                .displayItems((params, out) -> ITEMS.getEntries().forEach(i -> out.accept(i.get())))
                .build());
    }

    private static RegistryObject<EntityType<Brother>> mob(String name) {
        return ENTITIES.register(name, () -> EntityType.Builder.of(Brother::new, MobCategory.CREATURE)
                .sized(0.7f, 2.0f).build(name));
    }

    private static void egg(String name, RegistryObject<EntityType<Brother>> type, int a, int b) {
        ITEMS.register(name, () -> new ForgeSpawnEggItem(type, a, b, new Item.Properties()));
    }

    public MgeMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        ENTITIES.register(bus);
        ITEMS.register(bus);
        TABS.register(bus);
        bus.addListener(this::attributes);
        bus.addListener(this::spawns);
    }

    private void attributes(EntityAttributeCreationEvent e) {
        e.put(SOLDIER.get(), Brother.attributes(40, 0.25, 6).build());
        e.put(DEMOMAN.get(), Brother.attributes(50, 0.23, 7).build());
        e.put(SCOUT.get(), Brother.attributes(25, 0.35, 4).build());
        e.put(FURRY.get(), Brother.attributes(30, 0.30, 3).build());
    }

    private void spawns(SpawnPlacementRegisterEvent e) {
        for (RegistryObject<EntityType<Brother>> t : MOBS) {
            e.register(t.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
                    Mob::checkMobSpawnRules, SpawnPlacementRegisterEvent.Operation.REPLACE);
        }
    }
}
