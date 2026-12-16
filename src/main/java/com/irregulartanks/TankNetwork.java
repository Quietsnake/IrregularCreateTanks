package com.irregulartanks;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.TreeMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

/**
 * A connected group of Create fluid tanks that behaves as a single fluid
 * inventory.
 *
 * <p>Membership is discovered with a breadth-first flood fill from a seed
 * tank across adjacent fluid tank blocks. Every controller in the
 * structure contributes its own {@link FluidTank} store; the network
 * presents them as one logical tank (or several, when the contents differ)
 * and keeps the stores balanced on every tick via {@link #settle()}.</p>
 */
public final class TankNetwork implements IFluidHandler {

    public static final int BLOCK_CAPACITY = 8000;

    private static final Direction[] FACES = Direction.values();

    private final List<FluidTankBlockEntity> members = new ArrayList<>();
    private final List<FluidTank> stores = new ArrayList<>();
    private final TreeMap<Integer, List<Slice>> layers = new TreeMap<>();
    private boolean needsBalance = true;

    private TankNetwork() {
    }

    /**
     * Flood-fills the structure containing {@code start} and builds a
     * network for it. Returns {@code null} when the seed tank does not
     * belong to a valid structure (e.g. it is a detached part or its
     * controller is invalid).
     */
    public static TankNetwork connect(FluidTankBlockEntity start) {
        Level level = start.getLevel();
        TankNetwork network = new TankNetwork();
        TreeMap<BlockPos, FluidTankBlockEntity> controllers = new TreeMap<>();
        HashSet<BlockPos> visited = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        queue.add(start.getBlockPos());

        while (!queue.isEmpty()) {
            BlockPos pos = queue.removeFirst();
            if (!visited.add(pos) || !level.hasChunkAt(pos)
                    || !AllBlocks.FLUID_TANK.has(level.getBlockState(pos))) {
                continue;
            }
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (!(blockEntity instanceof FluidTankBlockEntity part) || part.isRemoved()
                    || !level.hasChunkAt(part.getController())) {
                continue;
            }
            FluidTankBlockEntity root = part.getControllerBE();
            if (root == null || root.isRemoved() || !root.isController()
                    || root.boiler.isActive()
                    || !AllBlocks.FLUID_TANK.has(root.getBlockState())) {
                continue;
            }
            network.members.add(part);
            controllers.put(root.getBlockPos(), root);
            for (Direction face : FACES) {
                queue.addLast(pos.relative(face));
            }
        }

        if (!network.members.contains(start)) {
            return null;
        }

        for (FluidTankBlockEntity root : controllers.values()) {
            int index = network.stores.size();
            network.stores.add(root.getTankInventory());
            int area = root.getWidth() * root.getWidth();
            for (int offset = 0; offset < root.getHeight(); ++offset) {
                int y = root.getBlockPos().getY() + offset;
                List<Slice> layer = network.layers.get(y);
                if (layer == null) {
                    layer = new ArrayList<>();
                    network.layers.put(y, layer);
                }
                layer.add(new Slice(index, area));
            }
        }

        for (FluidTankBlockEntity member : network.members) {
            detach(member);
            ((TankNode) member).irregularTanks$attach(network);
        }
        return network;
    }

    /**
     * Detaches a tank from whatever network it belongs to, clearing the
     * network's stores and invalidating the members' capabilities.
     */
    public static void detach(FluidTankBlockEntity part) {
        TankNetwork network = ((TankNode) part).irregularTanks$network();
        if (network == null) {
            return;
        }
        network.stores.clear();
        network.layers.clear();
        for (FluidTankBlockEntity member : network.members) {
            ((TankNode) member).irregularTanks$attach(null);
        }
        for (FluidTankBlockEntity member : network.members) {
            member.invalidateCapabilities();
        }
        network.members.clear();
    }

    /**
     * Called when a tank's connectivity may have changed (placement,
     * removal, capability refresh). Detaches the tank and its neighbors
     * so they rebuild their networks on the next capability query.
     */
    public static void changed(FluidTankBlockEntity part) {
        detach(part);
        Level level = part.getLevel();
        if (level == null) {
            return;
        }
        for (Direction face : FACES) {
            BlockPos pos = part.getBlockPos().relative(face);
            if (!level.hasChunkAt(pos)) {
                continue;
            }
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (!(blockEntity instanceof FluidTankBlockEntity neighbor)) {
                continue;
            }
            detach(neighbor);
        }
    }

    /**
     * Number of logical tanks the network currently exposes. All stores
     * holding the same fluid count as one tank; otherwise each non-empty
     * store is its own tank.
     */
    @Override
    public int getTanks() {
        FluidStack first = FluidStack.EMPTY;
        for (FluidTank store : stores) {
            if (store.isEmpty()) {
                continue;
            }
            if (!first.isEmpty() && !FluidStack.isSameFluidSameComponents(first, store.getFluid())) {
                return stores.size();
            }
            first = store.getFluid();
        }
        return stores.isEmpty() ? 0 : 1;
    }

    @Override
    public FluidStack getFluidInTank(int tank) {
        if (stores.isEmpty()) {
            return FluidStack.EMPTY;
        }
        if (getTanks() > 1) {
            return stores.get(tank).getFluid().copy();
        }
        FluidStack result = FluidStack.EMPTY;
        for (FluidTank store : stores) {
            if (store.isEmpty()) {
                continue;
            }
            if (result.isEmpty()) {
                result = store.getFluid().copy();
                continue;
            }
            result.grow(store.getFluidAmount());
        }
        return result;
    }

    @Override
    public int getTankCapacity(int tank) {
        if (getTanks() > 1) {
            return stores.get(tank).getCapacity();
        }
        return members.size() * BLOCK_CAPACITY;
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
        if (stores.isEmpty() || stack.isEmpty()) {
            return false;
        }
        if (getTanks() > 1) {
            return stores.get(tank).isFluidValid(stack);
        }
        for (FluidTank store : stores) {
            if (store.isEmpty()) {
                continue;
            }
            return FluidStack.isSameFluidSameComponents(store.getFluid(), stack);
        }
        return true;
    }

    /**
     * Rebalances the stores so a single-fluid network is evenly spread
     * across all members. Called from the tank's tick.
     */
    public void settle() {
        if (!needsBalance) {
            return;
        }
        needsBalance = false;
        if (stores.size() < 2 || getTanks() != 1) {
            return;
        }
        FluidStack contents = getFluidInTank(0);
        if (!contents.isEmpty()) {
            transfer(contents, 0, FluidAction.EXECUTE);
        }
    }

    /**
     * Moves {@code fluid} between the stores by {@code delta} (positive
     * = fill, negative = drain), distributing the contents evenly across
     * the layer slices of every compatible store.
     */
    private int transfer(FluidStack fluid, int delta, FluidAction action) {
        int amount = 0;
        int blocks = 0;
        for (FluidTank store : stores) {
            if (!store.isEmpty() && !FluidStack.isSameFluidSameComponents(store.getFluid(), fluid)) {
                continue;
            }
            amount += store.getFluidAmount();
            blocks += store.getCapacity() / BLOCK_CAPACITY;
        }
        if (blocks == 0) {
            return 0;
        }
        int change = Math.clamp((long) delta, -amount, blocks * BLOCK_CAPACITY - amount);
        if (action.simulate() || delta != 0 && change == 0) {
            return change;
        }

        int remaining = amount + change;
        int[] targets = new int[stores.size()];
        for (int i = 0; i < stores.size(); ++i) {
            FluidTank store = stores.get(i);
            if (store.isEmpty() || FluidStack.isSameFluidSameComponents(store.getFluid(), fluid)) {
                continue;
            }
            targets[i] = -1;
        }

        for (List<Slice> layer : layers.values()) {
            if (remaining == 0) {
                break;
            }
            int area = 0;
            for (Slice slice : layer) {
                if (targets[slice.store()] < 0) {
                    continue;
                }
                area += slice.blocks();
            }
            if (area == 0) {
                continue;
            }
            int volume = Math.min(remaining, area * BLOCK_CAPACITY);
            remaining -= volume;
            int perBlock = volume / area;
            int extra = volume % area;
            for (Slice slice : layer) {
                if (targets[slice.store()] < 0) {
                    continue;
                }
                int share = Math.min(extra, slice.blocks());
                int n = slice.store();
                targets[n] = targets[n] + (slice.blocks() * perBlock + share);
                extra -= share;
            }
        }

        for (int i = 0; i < stores.size(); ++i) {
            FluidTank store = stores.get(i);
            if (targets[i] < 0 || targets[i] == store.getFluidAmount()) {
                continue;
            }
            store.setFluid(fluid.copyWithAmount(targets[i]));
        }
        return change;
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        if (!isFluidValid(0, resource)) {
            return 0;
        }
        return transfer(resource, resource.getAmount(), action);
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        if (resource.isEmpty()) {
            return FluidStack.EMPTY;
        }
        int change = transfer(resource, -resource.getAmount(), action);
        return resource.copyWithAmount(-change);
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        if (maxDrain <= 0) {
            return FluidStack.EMPTY;
        }
        for (FluidTank store : stores) {
            if (store.isEmpty()) {
                continue;
            }
            return drain(store.getFluid().copyWithAmount(maxDrain), action);
        }
        return FluidStack.EMPTY;
    }

    /** One controller's contribution to a horizontal layer: which store and how many blocks wide. */
    private record Slice(int store, int blocks) {
    }
}