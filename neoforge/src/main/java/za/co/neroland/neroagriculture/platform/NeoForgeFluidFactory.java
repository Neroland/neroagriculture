package za.co.neroland.neroagriculture.platform;

//? if <26.4 {
/*import java.util.EnumMap;
import java.util.Map;
*///?}

//? if <26.1 {
/*import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
*///?}
import net.minecraft.world.level.material.Fluid;
import net.neoforged.bus.api.IEventBus;
//? if <26.4 {
/*import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
*///?}

import za.co.neroland.neroagriculture.NeroAgricultureCommon;
import za.co.neroland.neroagriculture.fluid.FluidKind;

/**
 * NeoForge fluid implementations: one {@link FluidType} and one set of
 * {@link BaseFlowingFluid.Properties} per {@link FluidKind}.
 */
public final class NeoForgeFluidFactory implements FluidFactory {
    //? if >=26.4 {
    // 26.4 has no fluid types: one fluid per liquid, with NeoForge's extended properties on Fluid.Properties
    // and BaseFlowingFluid's old flow values (slope 4, drop-off 1, every 5 ticks). Density and viscosity are gone.
    public static void registerFluidTypes(IEventBus bus) {
    }

    @Override
    public Fluid createSource(FluidKind kind) {
        return new za.co.neroland.neroagriculture.fluid.AgricultureLiquidFluid(
                za.co.neroland.neroagriculture.fluid.AgricultureLiquidFluid.properties(kind)
                        .descriptionId("fluid." + NeroAgricultureCommon.MOD_ID + "." + kind.id()),
                kind, 4, 1, 5, true);
    }

    @Override
    public Fluid createFlowing(FluidKind kind) {
        throw new UnsupportedOperationException("26.4 has no separate flowing fluid");
    }
    //?} else {
    /*private static final DeferredRegister<FluidType> TYPES =
            DeferredRegister.create(NeoForgeRegistries.Keys.FLUID_TYPES, NeroAgricultureCommon.MOD_ID);
    private static final Map<FluidKind, DeferredHolder<FluidType, FluidType>> TYPE_BY_KIND =
            new EnumMap<>(FluidKind.class);
    private static final Map<FluidKind, BaseFlowingFluid.Properties> PROPERTIES_BY_KIND =
            new EnumMap<>(FluidKind.class);

    static {
        for (FluidKind kind : FluidKind.values()) {
            TYPE_BY_KIND.put(kind, TYPES.register(kind.id(), () -> fluidType(kind)));
        }
    }

    private static FluidType fluidType(FluidKind kind) {
        FluidType.Properties properties = FluidType.Properties.create()
                .density(kind.density()).viscosity(kind.viscosity()).canConvertToSource(false);
        //? if >=1.21 {
        return new FluidType(properties);
        //?} else {
        /^return new FluidType(properties) {
            @Override
            public void initializeClient(java.util.function.Consumer<IClientFluidTypeExtensions> consumer) {
                consumer.accept(textures(kind));
            }
        };
        ^///?}
    }

    //? if <26.1 {
    /^public static IClientFluidTypeExtensions textures(FluidKind kind) {
        Identifier still = Identifier.fromNamespaceAndPath(NeroAgricultureCommon.MOD_ID, "block/" + kind.id() + "_still");
        Identifier flowing = Identifier.fromNamespaceAndPath(NeroAgricultureCommon.MOD_ID, "block/" + kind.id() + "_flow");
        return new IClientFluidTypeExtensions() {
            @Override public Identifier getStillTexture() { return still; }
            @Override public Identifier getFlowingTexture() { return flowing; }
        };
    }
    ^///?}

    /^* The registered fluid type for {@code kind} (client extensions before 26.1 attach to it). ^/
    public static FluidType type(FluidKind kind) {
        return TYPE_BY_KIND.get(kind).get();
    }

    public static void registerFluidTypes(IEventBus bus) {
        TYPES.register(bus);
    }

    @Override
    public Fluid createSource(FluidKind kind) {
        return new BaseFlowingFluid.Source(properties(kind));
    }

    @Override
    public Fluid createFlowing(FluidKind kind) {
        return new BaseFlowingFluid.Flowing(properties(kind));
    }

    /^*
     * Built on first use rather than in the static initialiser: the registry entries these properties
     * point at are assigned while {@code ModFluids} initialises, which happens before the fluids
     * themselves are created.
     ^/
    private static BaseFlowingFluid.Properties properties(FluidKind kind) {
        return PROPERTIES_BY_KIND.computeIfAbsent(kind, k -> new BaseFlowingFluid.Properties(
                TYPE_BY_KIND.get(k), k.source(), k.flowing()).bucket(k.bucket()).block(k.block()));
    }
    *///?}
}
