package com.letitwalk.redstoneproxy;

import dev.letitwalk.content.WalkerCoreBlockEntity;
import dev.letitwalk.content.WalkerLink;
import dev.letitwalk.walker.WalkerBrain;
import dev.letitwalk.walker.WalkerTracker;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

import java.util.UUID;

public class WalkerRedstoneProxyBlockEntity extends BlockEntity {
    private static final int FACE_COUNT = ProxyFace.values().length;

    private static final int[] DEFAULT_FACE_ACTIONS = {
            ProxyAction.FORWARD.ordinal(),   // FRONT
            ProxyAction.BACK.ordinal(),      // BACK
            ProxyAction.LEFT.ordinal(),      // LEFT
            ProxyAction.RIGHT.ordinal(),     // RIGHT
            ProxyAction.JUMP.ordinal(),      // TOP
            ProxyAction.CRAB.ordinal()       // BOTTOM
    };

    private final int[] faceActions = new int[FACE_COUNT];
    private UUID linkedWalker;
    private UUID drivenWalkerId;

    public WalkerRedstoneProxyBlockEntity(BlockPos pos, BlockState state) {
        super(ModRegistry.WALKER_REDSTONE_PROXY_BE.get(), pos, state);
        System.arraycopy(DEFAULT_FACE_ACTIONS, 0, faceActions, 0, FACE_COUNT);
    }

    public ProxyAction getFaceAction(ProxyFace face) {
        int ordinal = faceActions[face.ordinal()];
        ProxyAction[] values = ProxyAction.values();
        if (ordinal < 0 || ordinal >= values.length) {
            return ProxyAction.NONE;
        }
        return values[ordinal];
    }

    public void setFaceAction(ProxyFace face, ProxyAction action) {
        faceActions[face.ordinal()] = action.ordinal();
        setChanged();
    }

    public int[] faceActionsCopy() {
        return faceActions.clone();
    }

    public void bind(UUID walkerId) {
        if (linkedWalker != null && linkedWalker.equals(walkerId)) {
            return;
        }
        if (level instanceof ServerLevel serverLevel) {
            releaseDriven(serverLevel);
        }
        linkedWalker = walkerId;
        setChanged();
    }

    @Override
    public void setRemoved() {
        if (level instanceof ServerLevel serverLevel) {
            releaseDriven(serverLevel);
        }
        super.setRemoved();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (linkedWalker != null) {
            tag.putUUID("linkedWalker", linkedWalker);
        }
        tag.putIntArray("FaceActions", faceActions);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        linkedWalker = WalkerLink.read(tag);
        if (tag.contains("FaceActions", Tag.TAG_INT_ARRAY)) {
            int[] saved = tag.getIntArray("FaceActions");
            if (saved.length == FACE_COUNT) {
                System.arraycopy(saved, 0, faceActions, 0, FACE_COUNT);
            }
        }
    }

    public void serverTick(ServerLevel level) {
        Direction facing = getBlockState().getValue(WalkerRedstoneProxyBlock.FACING);
        int[] strengths = new int[ProxyAction.values().length];
        boolean anySignal = false;

        for (ProxyFace face : ProxyFace.values()) {
            ProxyAction action = getFaceAction(face);
            if (action == ProxyAction.NONE) {
                continue;
            }
            Direction worldDirection = face.worldDirection(facing);
            int signal = level.getSignal(worldPosition.relative(worldDirection), worldDirection);
            if (signal > 0) {
                int index = action.ordinal();
                if (signal > strengths[index]) {
                    strengths[index] = signal;
                }
                anySignal = true;
            }
        }

        if (!anySignal) {
            releaseDriven(level);
            return;
        }

        WalkerCoreBlockEntity walker = resolveWalker(level);
        if (walker == null) {
            releaseDriven(level);
            return;
        }

        UUID walkerId = walker.walkerId();
        if (drivenWalkerId != null && !drivenWalkerId.equals(walkerId)) {
            releaseDriven(level);
        }
        drivenWalkerId = walkerId;

        int input = 0;
        int forward = strengths[ProxyAction.FORWARD.ordinal()];
        int back = strengths[ProxyAction.BACK.ordinal()];
        int driveDiff = forward - back;
        if (driveDiff > 0) {
            input |= WalkerBrain.KEY_FORWARD;
        } else if (driveDiff < 0) {
            input |= WalkerBrain.KEY_BACK;
        }

        int left = strengths[ProxyAction.LEFT.ordinal()];
        int right = strengths[ProxyAction.RIGHT.ordinal()];
        int turnDiff = left - right;
        if (turnDiff > 0) {
            input |= WalkerBrain.KEY_LEFT;
        } else if (turnDiff < 0) {
            input |= WalkerBrain.KEY_RIGHT;
        }

        boolean crab = strengths[ProxyAction.CRAB.ordinal()] > 0;
        if (crab) {
            input |= WalkerBrain.KEY_CRAB;
        }
        if (strengths[ProxyAction.JUMP.ordinal()] > 0) {
            input |= WalkerBrain.KEY_JUMP;
        }
        if (strengths[ProxyAction.SUSPENSION_UP.ordinal()] > 0) {
            input |= WalkerBrain.KEY_UP;
        }
        if (strengths[ProxyAction.SUSPENSION_DOWN.ordinal()] > 0) {
            input |= WalkerBrain.KEY_DOWN;
        }
        if (strengths[ProxyAction.GALLOP.ordinal()] > 0) {
            input |= WalkerBrain.KEY_GALLOP;
        }
        if (strengths[ProxyAction.FLIGHT.ordinal()] > 0) {
            input |= WalkerBrain.KEY_FLIGHT;
        }
        if (strengths[ProxyAction.DASH.ordinal()] > 0) {
            input |= WalkerBrain.KEY_DASH;
        }
        if (strengths[ProxyAction.GRAB.ordinal()] > 0) {
            input |= WalkerBrain.KEY_GRAB;
        }

        double driveMagnitude = Math.abs(driveDiff) / 15.0;
        double turnMagnitude = Math.abs(turnDiff) / 15.0;
        if (crab && turnDiff != 0) {
            // In crab mode lateral motion uses analogDrive, so the turn face scales strafe speed.
            driveMagnitude = Math.max(driveMagnitude, turnMagnitude);
        }

        int gearSignal = strengths[ProxyAction.GEAR.ordinal()];
        int gear;
        double analogDrive;
        if (gearSignal > 0) {
            // Match the Walker Control Receiver: redstone strength 1-5 directly selects gear 1-5.
            gear = Math.min(5, gearSignal) - 1;
            analogDrive = 1.0;
        } else if (driveMagnitude > 0.0) {
            double targetSpeed = driveMagnitude * WalkerBrain.GEAR_SPEED[2];
            gear = 0;
            while (gear < 2 && WalkerBrain.GEAR_SPEED[gear] < targetSpeed - 1.0e-9) {
                gear++;
            }
            analogDrive = Math.min(1.0, targetSpeed / WalkerBrain.GEAR_SPEED[gear]);
        } else {
            // With throttle at zero, select top gear so jump/suspension/turn inputs do not downshift the walker.
            gear = 2;
            analogDrive = 1.0;
        }
        input |= (gear << WalkerBrain.GEAR_SHIFT);

        walker.receiveAnalog(input, analogDrive, turnMagnitude, level.getGameTime());
    }

    private WalkerCoreBlockEntity resolveWalker(ServerLevel level) {
        if (linkedWalker != null) {
            WalkerCoreBlockEntity walker = WalkerCoreBlockEntity.linked(level.getServer(), linkedWalker);
            if (walker != null && walker.isAssembled()) {
                return walker;
            }
            return null;
        }

        SubLevel subLevel = Sable.HELPER.getContaining(level, worldPosition);
        if (subLevel == null) {
            return null;
        }
        BlockPos corePos = WalkerTracker.coreOf(subLevel);
        if (corePos == null) {
            return null;
        }
        WalkerCoreBlockEntity walker = WalkerCoreBlockEntity.at(level, corePos);
        if (walker != null && walker.isAssembled()) {
            return walker;
        }
        return null;
    }

    private void releaseDriven(ServerLevel level) {
        if (drivenWalkerId == null) {
            return;
        }
        WalkerCoreBlockEntity walker = WalkerCoreBlockEntity.linked(level.getServer(), drivenWalkerId);
        if (walker == null) {
            SubLevel subLevel = Sable.HELPER.getContaining(level, worldPosition);
            if (subLevel != null) {
                BlockPos corePos = WalkerTracker.coreOf(subLevel);
                if (corePos != null) {
                    WalkerCoreBlockEntity candidate = WalkerCoreBlockEntity.at(level, corePos);
                    if (candidate != null && drivenWalkerId.equals(candidate.walkerId())) {
                        walker = candidate;
                    }
                }
            }
        }
        if (walker != null) {
            walker.receiveAnalog(0, 0.0, 0.0, level.getGameTime());
        }
        drivenWalkerId = null;
    }
}
