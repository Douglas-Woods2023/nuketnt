package org.minisoft.nuketnt;

import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.minisoft.nuketnt.block.BlastShieldDoorBlock;
import org.minisoft.nuketnt.block.BlastShieldTrapdoorBlock;
import org.minisoft.nuketnt.block.NukeTNTBlock;
import org.minisoft.nuketnt.entity.FallingNukeEntity;
import org.minisoft.nuketnt.block.HydrogenBombBlock;
import org.minisoft.nuketnt.entity.FallingHydrogenEntity;
import org.minisoft.nuketnt.entity.HydrogenProjectile;
import org.minisoft.nuketnt.entity.NukeProjectile;
import org.minisoft.nuketnt.item.ThrowableHydrogenItem;
import org.minisoft.nuketnt.item.ThrowableNukeItem;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.resources.Identifier;

import java.util.List;
import java.util.Set;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(NukeMod.MODID)
public class NukeMod {
    // Define mod id in a common place for everything to reference
    public static final String MODID = "nuketnt";
    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogUtils.getLogger();
    // Create a Deferred Register to hold Blocks which will all be registered under the "examplemod" namespace
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
    // Create a Deferred Register to hold Items which will all be registered under the "examplemod" namespace
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    // Create a Deferred Register to hold CreativeModeTabs which will all be registered under the "examplemod" namespace
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    // Creates a new Block with the id "examplemod:example_block", combining the namespace and path
    public static final DeferredBlock<Block> NUKE_TNT_BLOCK = BLOCKS.registerBlock("nuke_tnt",
            NukeTNTBlock::new, // 使用我们自己的 NukeTNTBlock 类
            p -> p.mapColor(MapColor.STONE).strength(2.0f)
    );

    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MODID);

    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<FallingNukeEntity>> FALLING_NUKE =
            ENTITY_TYPES.register("falling_nuke",
                    () -> EntityType.Builder.<FallingNukeEntity>of(FallingNukeEntity::new, MobCategory.MISC)
                            .sized(0.98F, 0.98F)
                            .clientTrackingRange(10)
                            .updateInterval(10)
                            .build(ResourceKey.create(Registries.ENTITY_TYPE,
                                    Identifier.fromNamespaceAndPath(MODID, "falling_nuke")))
            );

    // Creates a new BlockItem with the id "examplemod:example_block", combining the namespace and path
    public static final DeferredItem<BlockItem> NUKE_TNT_BLOCK_ITEM = ITEMS.registerSimpleBlockItem("nuke_tnt", NUKE_TNT_BLOCK);

    // 在 BLOCKS 注册中添加氢弹方块
    public static final DeferredBlock<Block> HYDROGEN_BOMB_BLOCK = BLOCKS.registerBlock("hydrogen_bomb",
            HydrogenBombBlock::new,
            p -> p.mapColor(MapColor.COLOR_RED).strength(2.0f)
    );

    // 在 ITEMS 注册中添加氢弹方块物品
    public static final DeferredItem<BlockItem> HYDROGEN_BOMB_BLOCK_ITEM =
            ITEMS.registerSimpleBlockItem("hydrogen_bomb", HYDROGEN_BOMB_BLOCK);

    // 在 ENTITY_TYPES 中注册氢弹实体
    public static final DeferredHolder<EntityType<?>, EntityType<FallingHydrogenEntity>> FALLING_HYDROGEN =
            ENTITY_TYPES.register("falling_hydrogen",
                    () -> EntityType.Builder.<FallingHydrogenEntity>of(FallingHydrogenEntity::new, MobCategory.MISC)
                            .sized(0.98F, 0.98F)
                            .clientTrackingRange(10)
                            .updateInterval(10)
                            .build(ResourceKey.create(Registries.ENTITY_TYPE,
                                    Identifier.fromNamespaceAndPath(MODID, "falling_hydrogen")))
            );

    // Creates a new food item with the id "examplemod:example_id", nutrition 1 and saturation 2
    public static final DeferredItem<Item> URANIUM_ITEM = ITEMS.registerSimpleItem("uranium_item", p -> p.food(new FoodProperties.Builder()
            .alwaysEdible().nutrition(1).saturationModifier(2f).build()));

    // 方块注册
    public static final DeferredBlock<Block> BLAST_SHIELD_DOOR = BLOCKS.registerBlock("blast_shield_door",
            BlastShieldDoorBlock::new,
            p -> p.mapColor(MapColor.COLOR_BLACK).strength(5.0f, 1200.0f).requiresCorrectToolForDrops()
    );

    // 物品注册
    public static final DeferredItem<BlockItem> BLAST_SHIELD_DOOR_ITEM =
            ITEMS.registerSimpleBlockItem("blast_shield_door", BLAST_SHIELD_DOOR);

    // 方块注册
    public static final DeferredBlock<Block> BLAST_SHIELD_TRAPDOOR = BLOCKS.registerBlock("blast_shield_trapdoor",
            BlastShieldTrapdoorBlock::new,
            p -> p.mapColor(MapColor.COLOR_BLACK)
                    .strength(5.0f, 1200.0f)  // 硬度 5（好挖），抗性 1200（防爆）
                    .requiresCorrectToolForDrops()
    );

    // 物品注册
    public static final DeferredItem<BlockItem> BLAST_SHIELD_TRAPDOOR_ITEM =
            ITEMS.registerSimpleBlockItem("blast_shield_trapdoor", BLAST_SHIELD_TRAPDOOR);

    public static final ResourceKey<List<DispenseBehavior>> NUKE_DISPENSE =
            ResourceKey.create(Registries.DISPENSE_BEHAVIOR,
                    Identifier.fromNamespaceAndPath(MODID, "throwable_nuke"));

    public static final ResourceKey<List<DispenseBehavior>> HYDROGEN_DISPENSE =
            ResourceKey.create(Registries.DISPENSE_BEHAVIOR,
                    Identifier.fromNamespaceAndPath(MODID, "throwable_hydrogen"));
    // 可抛掷核弹和氢弹物品注册
    public static final DeferredItem<Item> THROWABLE_NUKE = ITEMS.registerItem("throwable_nuke",
            ThrowableNukeItem::new, () -> new Item.Properties().dispensed(NUKE_DISPENSE));

    public static final DeferredItem<Item> THROWABLE_HYDROGEN = ITEMS.registerItem("throwable_hydrogen",
            ThrowableHydrogenItem::new, () -> new Item.Properties().dispensed(HYDROGEN_DISPENSE));

    // 可抛掷核弹和氢弹实体注册
    public static final DeferredHolder<EntityType<?>, EntityType<NukeProjectile>> NUKE_PROJECTILE =
            ENTITY_TYPES.register("nuke_projectile", () -> EntityType.Builder.<NukeProjectile>of(NukeProjectile::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MODID, "nuke_projectile"))));

    public static final DeferredHolder<EntityType<?>, EntityType<HydrogenProjectile>> HYDROGEN_PROJECTILE =
            ENTITY_TYPES.register("hydrogen_projectile", () -> EntityType.Builder.<HydrogenProjectile>of(HydrogenProjectile::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(MODID, "hydrogen_projectile"))));

    // Creates a creative tab with the id "examplemod:example_tab" for the example item, that is placed after the combat tab
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> EXAMPLE_TAB = CREATIVE_MODE_TABS.register("nuketnt_tab", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.nuketnt")) //The language key for the title of your CreativeModeTab
            .withTabsBefore(CreativeModeTabs.COMBAT)
            .icon(() -> URANIUM_ITEM.get().getDefaultInstance())
            .displayItems((parameters, output) -> {
                output.accept(URANIUM_ITEM.get());// Add the example item to the tab. For your own tabs, this method is preferred over the event
                output.accept(NUKE_TNT_BLOCK_ITEM.get());
                output.accept(HYDROGEN_BOMB_BLOCK_ITEM.get());
                output.accept(BLAST_SHIELD_DOOR_ITEM.get());
                output.accept(BLAST_SHIELD_TRAPDOOR_ITEM.get());
                output.accept(THROWABLE_NUKE.get());
                output.accept(THROWABLE_HYDROGEN.get());
            }).build());

    // The constructor for the mod class is the first code that is run when your mod is loaded.
    // FML will recognize some parameter types like IEventBus or ModContainer and pass them in automatically.
    public NukeMod(IEventBus modEventBus, ModContainer modContainer) {
        // Register the commonSetup method for modloading
        modEventBus.addListener(this::commonSetup);

        // Register the Deferred Register to the mod event bus so blocks get registered
        BLOCKS.register(modEventBus);
        // Register the Deferred Register to the mod event bus so items get registered
        ITEMS.register(modEventBus);
        // Register the Deferred Register to the mod event bus so tabs get registered
        CREATIVE_MODE_TABS.register(modEventBus);
        //BLOCK_ENTITIES.register(modEventBus);
        ENTITY_TYPES.register(modEventBus); // 注册实体

        // Register ourselves for server and other game events we are interested in.
        // Note that this is necessary if and only if we want *this* class (ExampleMod) to respond directly to events.
        // Do not add this line if there are no @SubscribeEvent-annotated functions in this class, like onServerStarting() below.
        NeoForge.EVENT_BUS.register(this);

        // Register the item to a creative tab
        modEventBus.addListener(this::addCreative);

        // Register our mod's ModConfigSpec so that FML can create and load the config file for us
        modContainer.registerConfig(ModConfig.Type.LOCAL, Config.SPEC);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        // Some common setup code
        LOGGER.info("HELLO FROM COMMON SETUP");

        if (Config.LOG_DIRT_BLOCK.getAsBoolean()) {
            LOGGER.info("DIRT BLOCK >> {}", BuiltInRegistries.BLOCK.getKey(Blocks.DIRT));
        }

        LOGGER.info("{}{}", Config.MAGIC_NUMBER_INTRODUCTION.get(), Config.MAGIC_NUMBER.getAsInt());

        Config.ITEM_STRINGS.get().forEach((item) -> LOGGER.info("ITEM >> {}", item));
    }

    // Add the example block item to the building blocks tab
    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) {
            event.accept(NUKE_TNT_BLOCK_ITEM);
        }
    }

    // You can use SubscribeEvent and let the Event Bus discover methods to call
    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        // Do something when the server starts
        LOGGER.info("Welcome to start Nuke TNT Mod on Server!");
    }
}
