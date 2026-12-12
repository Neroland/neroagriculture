package za.co.neroland.neroagriculture.menu;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import za.co.neroland.neroagriculture.machine.FoundationMachineBlockEntity;
import za.co.neroland.neroagriculture.machine.MachineBlockedReason;
import za.co.neroland.neroagriculture.machine.MachineKind;
import za.co.neroland.neroagriculture.registry.ModMenuTypes;
import za.co.neroland.nerolandcore.upgrade.UpgradeHints;
import za.co.neroland.nerolandcore.upgrade.UpgradeType;

/** Five-slot fabrication menu with bounded progress, energy, status, and machine-kind sync. */
public final class FoundationMachineMenu extends AbstractContainerMenu {
    private static final int MACHINE_SLOTS = FoundationMachineBlockEntity.TOTAL_MENU_SLOTS;
    /** Server-side base slots: progress, max, energy, status, kind. */
    public static final int BASE_COUNT = 5;
    /** The base slots plus exact energy stored / capacity as split pairs (gauge tooltips). */
    public static final int SYNCED_COUNT = BASE_COUNT + GaugeData.splitSlots(2);
    /** Extractor, Infuser and Synthesizer: Speed shortens a fabrication, Efficiency lowers its energy cost. */
    private static final List<Component> FABRICATION_HINT = UpgradeHints.forTypes(UpgradeType.SPEED,
            UpgradeType.EFFICIENCY);
    /** Field Generator and Seed Research Bench: no module changes what they do. */
    private static final List<Component> NO_EFFECT_HINT = UpgradeHints.builder()
            .note(Component.translatable("screen.neroagriculture.upgrade_hint.no_effect"))
            .build();
    private final Container machine;
    private final ContainerData data;
    private final BlockPos blockPos;

    public FoundationMachineMenu(int id, Inventory inventory) {
        this(id, inventory, new SimpleContainer(MACHINE_SLOTS), new SimpleContainerData(SYNCED_COUNT), BlockPos.ZERO);
    }

    public FoundationMachineMenu(int id, Inventory inventory, Container machine, ContainerData data,
            BlockPos blockPos) {
        super(ModMenuTypes.FOUNDATION_MACHINE.get(), id);
        checkContainerSize(machine, MACHINE_SLOTS);
        checkContainerDataCount(data, SYNCED_COUNT);
        this.machine = machine;
        this.data = data;
        this.blockPos = blockPos;
        machine.startOpen(inventory.player);
        // One clean row: inputs | upgrades | outputs (status/progress live in their own bands below).
        // Inputs enforce the machine's own hopper filter so a click can't stash items the resolvers
        // never consume (every other menu already routes mayPlace through canPlaceItem).
        //? if >=26.4 {
        addSlot(new Slot(machine, 0, 17, 30, Slot.Section.CONTAINER) {
        //?} else {
        /*addSlot(new Slot(machine, 0, 17, 30) {
        *///?}
            @Override public boolean mayPlace(ItemStack stack) { return machine.canPlaceItem(0, stack); }
        });
        //? if >=26.4 {
        addSlot(new Slot(machine, 1, 39, 30, Slot.Section.CONTAINER) {
        //?} else {
        /*addSlot(new Slot(machine, 1, 39, 30) {
        *///?}
            @Override public boolean mayPlace(ItemStack stack) { return machine.canPlaceItem(1, stack); }
        });
        //? if >=26.4 {
        addSlot(new Slot(machine, 2, 61, 30, Slot.Section.CONTAINER) {
        //?} else {
        /*addSlot(new Slot(machine, 2, 61, 30) {
        *///?}
            @Override public boolean mayPlace(ItemStack stack) { return machine.canPlaceItem(2, stack); }
        });
        //? if >=26.4 {
        addSlot(new Slot(machine, 3, 127, 30, Slot.Section.RESULT) {
        //?} else {
        /*addSlot(new Slot(machine, 3, 127, 30) {
        *///?}
            @Override public boolean mayPlace(ItemStack stack) { return false; }
        });
        //? if >=26.4 {
        addSlot(new Slot(machine, 4, 149, 30, Slot.Section.RESULT) {
        //?} else {
        /*addSlot(new Slot(machine, 4, 149, 30) {
        *///?}
            @Override public boolean mayPlace(ItemStack stack) { return false; }
        });
        addSlot(new ModuleSlot(machine, 5, 83, 30, () -> upgradeHint(machineKind())));
        addSlot(new ModuleSlot(machine, 6, 105, 30, () -> upgradeHint(machineKind())));
        for (int row = 0; row < 3; row++) {
            //? if >=26.4 {
            for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col + row * 9 + 9,
                    8 + col * 18, 88 + row * 18, Slot.Section.INVENTORY));
            //?} else {
            /*for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col + row * 9 + 9,
                    8 + col * 18, 88 + row * 18));
            *///?}
        }
        //? if >=26.4 {
        for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col, 8 + col * 18, 146, Slot.Section.HOTBAR));
        //?} else {
        /*for (int col = 0; col < 9; col++) addSlot(new Slot(inventory, col, 8 + col * 18, 146));
        *///?}
        addDataSlots(data);
    }

    public BlockPos blockPos() { return blockPos; }
    // Gauge values are synced as permille fractions of the live server-side maxima (see GaugeData):
    // progress() runs 0..maxProgress() (= GaugeData.SCALE) and energy() runs 0..GaugeData.SCALE.
    public int progress() { return data.get(0); }
    public int maxProgress() { return data.get(1); }
    public int energy() { return data.get(2); }
    /** Exact energy stored, from the split pair after the fraction slots (see GaugeData#withRaw). */
    public long energyStored() { return GaugeData.join(data.get(BASE_COUNT), data.get(BASE_COUNT + 1)); }
    /** Exact energy capacity. */
    public long energyCapacity() { return GaugeData.join(data.get(BASE_COUNT + 2), data.get(BASE_COUNT + 3)); }
    public MachineBlockedReason blockedReason() { return MachineBlockedReason.byOrdinal(data.get(3)); }
    public MachineKind machineKind() {
        int value = data.get(4);
        return value >= 0 && value < MachineKind.values().length ? MachineKind.values()[value] : MachineKind.OTHER;
    }

    /** The hover hint for this machine's empty upgrade slots. */
    private static List<Component> upgradeHint(MachineKind kind) {
        return switch (kind) {
            case EXTRACTOR, INFUSER, SYNTHESIZER -> FABRICATION_HINT;
            default -> NO_EFFECT_HINT;
        };
    }

    @Override public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack current = slot.getItem();
        ItemStack copy = current.copy();
        if (index < MACHINE_SLOTS) {
            if (!moveItemStackTo(current, MACHINE_SLOTS, slots.size(), true)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(current, 0, MACHINE_SLOTS, false)) {
            return ItemStack.EMPTY;
        }
        if (current.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        return copy;
    }

    @Override public boolean stillValid(Player player) { return machine.stillValid(player); }
    @Override public void removed(Player player) { super.removed(player); machine.stopOpen(player); }
}
