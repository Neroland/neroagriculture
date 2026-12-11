package za.co.neroland.neroagriculture.neoforge;

import java.util.List;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
//? if >=1.20.4 <26.4 {
/*import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
*///?}

import za.co.neroland.neroagriculture.client.CropTintSource;
import za.co.neroland.neroagriculture.client.ScreenBindings;
import za.co.neroland.neroagriculture.fluid.FluidKind;
import za.co.neroland.neroagriculture.registry.ModBlocks;

/** NeoForge client-only fabrication screen + colour-handler wiring. */
public final class NeoForgeClientSetup {
    private NeoForgeClientSetup() { }
    public static void init(IEventBus bus) {
        //? if >=1.20.4 {
        bus.addListener(NeoForgeClientSetup::screens);
        //?} else {
        /*bus.addListener((net.neoforged.fml.event.lifecycle.FMLClientSetupEvent event) ->
                event.enqueueWork(NeoForgeClientSetup::legacyScreens));
        *///?}
        bus.addListener(NeoForgeClientSetup::blockTints);
        //? if >=1.21 {
        bus.addListener(NeoForgeClientSetup::fluidExtensions);
        //?}
        //? if <1.21.4 {
        /*// 1.21.1 tints item stacks through colour handlers (1.21.4+ item models read the custom model data).
        bus.addListener(NeoForgeClientSetup::itemTints);
        *///?}
        // Clear all client-session caches on disconnect so server A's synced catalogs never leak into
        // a session on server B (or on a server without this mod, which sends no fresh snapshot).
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(
                (net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut event) ->
                        za.co.neroland.neroagriculture.lifecycle.ClientStateReset.disconnected());
        // Keep the client's copy of the server's synced fabrication recipes for recipe viewers
        // (compat.jei / compat.emi); 26.x clients hold no full recipe list of their own.
        // (1.21.1 still receives every recipe; ViewerRecipes reads the client level there. NeoForge 21.3 has
        // no RecipesReceivedEvent, and no recipe viewer is pinned for 1.21.3.)
        //? if >=1.21.4 {
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(
                (net.neoforged.neoforge.client.event.RecipesReceivedEvent event) ->
                        za.co.neroland.neroagriculture.compat.viewer.ViewerRecipes.accept(event.getRecipeMap()));
        //?}
    }

    //? if >=26.1 {
    /** Give every NeroAgriculture fluid its still/flow sprites (26.x fluid models, per-fluid registration). */
    private static void fluidExtensions(net.neoforged.neoforge.client.event.RegisterFluidModelsEvent event) {
        for (FluidKind kind : FluidKind.values()) {
            //? if >=26.4 {
            event.register(kind.source(), fluidModel(kind));
            //?} else {
            /*event.register(fluidModel(kind), kind.source(), kind.flowing());
            *///?}
        }
    }

    private static net.minecraft.client.renderer.block.FluidModel.Unbaked fluidModel(FluidKind kind) {
        return new net.minecraft.client.renderer.block.FluidModel.Unbaked(
                new net.minecraft.client.resources.model.sprite.Material(
                        net.minecraft.resources.Identifier.fromNamespaceAndPath("neroagriculture", "block/" + kind.id() + "_still")),
                new net.minecraft.client.resources.model.sprite.Material(
                        net.minecraft.resources.Identifier.fromNamespaceAndPath("neroagriculture", "block/" + kind.id() + "_flow")),
                null,
                //? if >=26.4 {
                (net.minecraft.client.color.block.BlockTintSource) null);
                //?} else {
                /*(net.neoforged.neoforge.client.fluid.FluidTintSource) null);
                *///?}
    }
    private static void blockTints(RegisterColorHandlersEvent.BlockTintSources event) {
        event.register(List.of(new CropTintSource()), ModBlocks.RESOURCE_CROP.get());
    }
    //?} elif >=1.21 {
    /*// Before 26.1 the still/flow sprites come from each fluid type's client extensions.
    private static void fluidExtensions(net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent event) {
        for (FluidKind kind : FluidKind.values()) {
            event.registerFluidType(za.co.neroland.neroagriculture.platform.NeoForgeFluidFactory.textures(kind),
                    za.co.neroland.neroagriculture.platform.NeoForgeFluidFactory.type(kind));
        }
    }
    private static void blockTints(RegisterColorHandlersEvent.Block event) {
        event.register(new CropTintSource(), ModBlocks.RESOURCE_CROP.get());
    }
    *///?} else {
    /*private static void blockTints(RegisterColorHandlersEvent.Block event) {
        event.register(new CropTintSource(), ModBlocks.RESOURCE_CROP.get());
    }
    *///?}
    //? if <1.21.4 {
    /*private static void itemTints(RegisterColorHandlersEvent.Item event) {
        event.register(za.co.neroland.neroagriculture.client.MaterialItemTint::color,
                za.co.neroland.neroagriculture.registry.ModItems.RESOURCE_FRAGMENT.get(),
                za.co.neroland.neroagriculture.registry.ModItems.RESOURCE_SEED.get());
    }
    *///?}
    //? if <1.20.4 {
    /*// NeoForge 20.2 / 20.3 have no RegisterMenuScreensEvent: screens go through vanilla MenuScreens in client setup.
    private static void legacyScreens() {
        ScreenBindings.registerAll(new ScreenBindings.Registrar() {
            @Override
            public <M extends AbstractContainerMenu, U extends AbstractContainerScreen<M>> void register(
                    MenuType<M> type, ScreenBindings.ScreenFactory<M, U> factory) {
                net.minecraft.client.gui.screens.MenuScreens.register(type, factory::create);
            }
        });
    }
    *///?} else if >=26.4 {
    // 26.4 keeps menu screens in a client registry, filled through RegisterEvent.
    private static void screens(net.neoforged.neoforge.registries.RegisterEvent event) {
        event.register(net.minecraft.client.core.registries.ClientRegistries.MENU_SCREEN, helper ->
                ScreenBindings.registerAll(new ScreenBindings.Registrar() {
                    @Override
                    public <M extends AbstractContainerMenu, U extends AbstractContainerScreen<M>> void register(
                            MenuType<M> type, ScreenBindings.ScreenFactory<M, U> factory) {
                        net.minecraft.client.gui.screens.MenuScreens.ScreenConstructor<M, U> ctor = factory::create;
                        helper.register(net.minecraft.core.registries.BuiltInRegistries.MENU.getKey(type), ctor);
                    }
                }));
    }
    //?} else {
    /*private static void screens(RegisterMenuScreensEvent event) {
        // One canonical menu->screen table in common; adapted onto the NeoForge event here.
        ScreenBindings.registerAll(new ScreenBindings.Registrar() {
            @Override
            public <M extends AbstractContainerMenu, U extends AbstractContainerScreen<M>> void register(
                    MenuType<M> type, ScreenBindings.ScreenFactory<M, U> factory) {
                event.register(type, factory::create);
            }
        });
    }
    *///?}
}
