package com.ricedotwho.rsm.utils;

import com.ricedotwho.rsm.core.Init;
import com.ricedotwho.rsm.type.Accessor;
import com.ricedotwho.rsm.type.MutablePos;
import com.ricedotwho.rsm.type.Pair;
import lombok.experimental.UtilityClass;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.piston.PistonHeadBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.*;

@UtilityClass
public class EtherUtils implements Accessor {
    public final double STAND_EYE_HEIGHT = 1.6200000047683716;
    public final double SNEAK_EYE_HEIGHT = 1.27; // Change to 1.27d when update to 1.21.10
    public final double SNEAK_HEIGHT_INVERTED = 0.0800000429153443;
    public final double DEGREES_TO_RADIAN = Math.PI / 180.0;
    public final double EPSILON = 0.001f;

    private final Set<Class<? extends Block>> validTypes = new HashSet<>(Arrays.asList(
            ButtonBlock.class, DoublePlantBlock.class,
            SkullBlock.class, WallSkullBlock.class, SaplingBlock.class,
            FlowerBlock.class, StemBlock.class, CropBlock.class,
            RailBlock.class, BubbleColumnBlock.class, SnowLayerBlock.class,
            TripWireBlock.class, TripWireHookBlock.class, FireBlock.class,
            AirBlock.class, TorchBlock.class, VineBlock.class, LadderBlock.class,
            TallFlowerBlock.class, TallDryGrassBlock.class, BushBlock.class,
            SeagrassBlock.class, TallSeagrassBlock.class, SugarCaneBlock.class,
            LiquidBlock.class, MushroomBlock.class, TallGrassBlock.class,
            PistonHeadBlock.class, WebBlock.class, ShortDryGrassBlock.class,
            DryVegetationBlock.class, SmallDripleafBlock.class, LeverBlock.class,
            NetherWartBlock.class, NetherPortalBlock.class, RedstoneWireBlock.class,
            ComparatorBlock.class, RedstoneTorchBlock.class, RepeaterBlock.class
    ));

    private final Set<Class<? extends Block>> invalidTypes = new HashSet<>(Arrays.asList(
            LadderBlock.class,
            FlowerPotBlock.class,
            SkullBlock.class,
            WallSkullBlock.class
    ));

    private final Set<Class<? extends Block>> aboveTypes = new HashSet<>(Arrays.asList(
            FenceBlock.class, FenceGateBlock.class, WallBlock.class
    ));

    // teleport
    private static final double STEPS = 1000;

    private final Set<Class<? extends Block>> IGNORED_BLOCKS_CLASSES = new HashSet<>(Arrays.asList(
            ButtonBlock.class, AirBlock.class, CarpetBlock.class, RedstoneWireBlock.class, MushroomBlock.class,
            FlowerBlock.class, StemBlock.class, CropBlock.class, TripWireBlock.class, RailBlock.class
    ));

    private static final List<Block> IGNORED_BLOCKS = Arrays.asList(
            Blocks.LAVA,
            Blocks.WATER
    );

    private final Set<Class<? extends Block>> SPECIAL_BLOCKS = new HashSet<>(Arrays.asList(
            LadderBlock.class, LilyPadBlock.class
    ));

    private final BitSet validEtherwarpSpaceIds = new BitSet(0);
    private final BitSet invalidEtherwarpSpaceIds = new BitSet(0);
    private final BitSet aboveEtherwarpIds = new BitSet(0);


    @Init
    public void initIDs() {
        BuiltInRegistries.BLOCK.forEach(block -> {
            int blockId = Block.getId(block.defaultBlockState());

            for (Class<?> type : validTypes) {
                if (type.isInstance(block)) {
                    validEtherwarpSpaceIds.set(blockId);
                    break;
                }
            }

            for (Class<?> type : invalidTypes) {
                if (type.isInstance(block)) {
                    invalidEtherwarpSpaceIds.set(blockId);
                    break;
                }
            }

            for (Class<?> type : aboveTypes) {
                if (type.isInstance(block)) {
                    aboveEtherwarpIds.set(blockId);
                    break;
                }
            }
        });
    }

    public float[] getYawAndPitch(double dx, double dy, double dz) {
        double horizontalDistance = Math.sqrt(dx * dx + dz * dz);

        double yaw = Math.toDegrees(Math.atan2(-dx, dz));
        double pitch = -Math.toDegrees(Math.atan2(dy, horizontalDistance));

        double normalizedYaw = yaw < -180 ? yaw + 360 : yaw;

        return new float[] { (float) normalizedYaw, (float) pitch };
    }

    public float[] getYawAndPitch(net.minecraft.world.phys.Vec3 vec3, boolean sneaking, LocalPlayer playerSP, boolean doY) {
        double dx = vec3.x - playerSP.getX();
        double dy = !doY ? 0 : (vec3.y - (playerSP.getY() + getEyeHeight(sneaking ? Pose.CROUCHING : Pose.STANDING)));
        double dz = vec3.z - playerSP.getZ();
        return getYawAndPitch(dx, dy, dz);
    }

    public BlockPos fastGetEtherFromOrigin(net.minecraft.world.phys.Vec3 start, float yaw, float pitch, int dist) {
        return fastGetEtherFromOrigin(start, yaw, pitch, dist, false);
    }

    public static net.minecraft.world.phys.Vec3 fastGetEtherFromOriginVec(net.minecraft.world.phys.Vec3 start, float dirX, float dirY, float dirZ, int dist, boolean topFullOnly, BlockPos.MutableBlockPos blockRet) {
        if (Minecraft.getInstance().level == null) {
            return null;
        } else {
            net.minecraft.world.phys.Vec3 direction = new net.minecraft.world.phys.Vec3(dirX * (float)dist, dirY * (float)dist, dirZ * (float)dist);
            ClientLevel world = Minecraft.getInstance().level;
            net.minecraft.world.phys.Vec3 end = start.add(direction);
            int[] step = new int[3];
            for(int i = 0; i < 3; ++i) {
                step[i] = (int)Math.signum(getCoord(direction, i));
            }
            double[] invDirection = new double[3];
            for(int i = 0; i < 3; ++i) {
                double d = getCoord(direction, i);
                invDirection[i] = d != (double)0.0F ? (double)1.0F / d : Double.MAX_VALUE;
            }
            double[] tDelta = new double[3];
            for(int i = 0; i < 3; ++i) {
                tDelta[i] = invDirection[i] * (double)step[i];
            }
            int[] currentPos = new int[3];
            int[] endPos = new int[3];
            for(int i = 0; i < 3; ++i) {
                currentPos[i] = (int)Math.floor(getCoord(start, i));
                endPos[i] = (int)Math.floor(getCoord(end, i));
            }
            double[] tMax = new double[3];
            for(int i = 0; i < 3; ++i) {
                double startCoord = getCoord(start, i);
                tMax[i] = Math.abs((Math.floor(startCoord) + (double)Math.max(step[i], 0) - startCoord) * invDirection[i]);
            }

            double currentT = 0.0;

            BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
            for(int i = 0; i < 1000; ++i) {
                pos.set(currentPos[0], currentPos[1], currentPos[2]);
                if (!Minecraft.getInstance().level.hasChunk(pos.getX() >> 4, pos.getZ() >> 4)) {
                    return null;
                }
                ChunkAccess chunk = world.getChunk(pos);
                BlockState blockState = chunk.getBlockState(pos);
                Block currentBlock = blockState.getBlock();
                int currentBlockId = Block.getId(currentBlock.defaultBlockState());
                if (aboveEtherwarpIds.get(currentBlockId)) {
                    pos.set(pos.getX(), pos.getY() + 1, pos.getZ());
                    return null; // Don't allow aboves for this
                }
                if (!validEtherwarpSpaceIds.get(currentBlockId)) {
                    int footBlockId = Block.getId(chunk.getBlockState(new BlockPos(pos.getX(), pos.getY() + 1, pos.getZ())).getBlock().defaultBlockState());
                    if (validEtherwarpSpaceIds.get(footBlockId) && !invalidEtherwarpSpaceIds.get(footBlockId) && (!topFullOnly || hasFullTopFace(blockState, Minecraft.getInstance().level, pos))) {
                        int headBlockId = Block.getId(chunk.getBlockState(new BlockPos(pos.getX(), pos.getY() + 2, pos.getZ())).getBlock().defaultBlockState());
                        if (validEtherwarpSpaceIds.get(headBlockId) && !invalidEtherwarpSpaceIds.get(headBlockId)) {
                            blockRet.set(pos);
                            return start.add(direction.scale(currentT));
                        }
                        return null;
                    }
                    return null;
                }
                if (currentPos[0] == endPos[0] && currentPos[1] == endPos[1] && currentPos[2] == endPos[2]) {
                    return null;
                }
                int minIndex;
                if (tMax[0] <= tMax[1]) {
                    minIndex = tMax[0] <= tMax[2] ? 0 : 2;
                } else {
                    minIndex = tMax[1] <= tMax[2] ? 1 : 2;
                }
                currentT = tMax[minIndex];
                tMax[minIndex] += tDelta[minIndex];
                currentPos[minIndex] += step[minIndex];
            }
            return null;
        }
    }

    private static boolean hasFullTopFace(BlockState blockState, BlockGetter level, BlockPos pos) {
        VoxelShape shape = blockState.getCollisionShape(level, pos);
        if (shape.isEmpty()) return false;
        return shape.bounds().maxY >= 1.0 - 1.0E-5;
    }

    public BlockPos fastGetEtherFromOrigin(net.minecraft.world.phys.Vec3 start, float dirX, float dirY, float dirZ, int dist, boolean fullOnly) {
        if (Minecraft.getInstance().level == null) return null;
        net.minecraft.world.phys.Vec3 direction = new net.minecraft.world.phys.Vec3(dirX * dist, dirY * dist, dirZ * dist);
        ClientLevel world = Minecraft.getInstance().level;

        net.minecraft.world.phys.Vec3 end = start.add(direction);

        int[] step = new int[3];
        for (int i = 0; i < 3; i++) {
            step[i] = (int) Math.signum(getCoord(direction, i));
        }

        double[] invDirection = new double[3];
        for (int i = 0; i < 3; i++) {
            double d = getCoord(direction, i);
            invDirection[i] = (d != 0.0) ? (1.0 / d) : Double.MAX_VALUE;
        }

        double[] tDelta = new double[3];
        for (int i = 0; i < 3; i++) {
            tDelta[i] = invDirection[i] * step[i];
        }

        int[] currentPos = new int[3];
        int[] endPos = new int[3];
        for (int i = 0; i < 3; i++) {
            currentPos[i] = (int) Math.floor(getCoord(start, i));
            endPos[i] = (int) Math.floor(getCoord(end, i));
        }

        double[] tMax = new double[3];
        for (int i = 0; i < 3; i++) {
            double startCoord = getCoord(start, i);
            tMax[i] = Math.abs((Math.floor(startCoord) + Math.max(step[i], 0) - startCoord) * invDirection[i]);
        }

        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int i = 0; i < 1000; i++) {
            pos.set(currentPos[0], currentPos[1], currentPos[2]);

            if (!Minecraft.getInstance().level.hasChunk(pos.getX() >> 4, pos.getZ() >> 4))
                return null;
            ChunkAccess chunk = world.getChunk(pos);

            BlockState blockState = chunk.getBlockState(pos);
            Block currentBlock = blockState.getBlock();
            int currentBlockId = Block.getId(currentBlock.defaultBlockState());

            if (aboveEtherwarpIds.get(currentBlockId)) {
                pos.set(pos.getX(), pos.getY() + 1, pos.getZ());
            }

            if (!validEtherwarpSpaceIds.get(currentBlockId)) {
                int footBlockId = Block.getId(
                        chunk.getBlockState(
                                        new BlockPos(
                                                pos.getX(),
                                                pos.getY() + 1,
                                                pos.getZ()))
                                .getBlock().defaultBlockState());
                if (!validEtherwarpSpaceIds.get(footBlockId) || invalidEtherwarpSpaceIds.get(footBlockId) || (fullOnly && !blockState.isCollisionShapeFullBlock(Minecraft.getInstance().level, pos)))
                    return null;

                int headBlockId = Block.getId(
                        chunk.getBlockState(
                                        new BlockPos(
                                                pos.getX(),
                                                pos.getY() + 2,
                                                pos.getZ()))
                                .getBlock().defaultBlockState());
                if (!validEtherwarpSpaceIds.get(headBlockId) || invalidEtherwarpSpaceIds.get(headBlockId))
                    return null;

                return pos;
            }

            if (currentPos[0] == endPos[0] && currentPos[1] == endPos[1] && currentPos[2] == endPos[2]) {
                return null;
            }

            int minIndex;
            if (tMax[0] <= tMax[1]) {
                minIndex = (tMax[0] <= tMax[2]) ? 0 : 2;
            } else {
                minIndex = (tMax[1] <= tMax[2]) ? 1 : 2;
            }

            tMax[minIndex] += tDelta[minIndex];
            currentPos[minIndex] += step[minIndex];
        }

        return null;
    }

    public BlockPos fastGetEtherFromOrigin(net.minecraft.world.phys.Vec3 start, float yaw, float pitch, int dist, boolean fullOnly) {
        net.minecraft.world.phys.Vec3 viewVector = calculateViewVector(pitch, yaw);
        return fastGetEtherFromOrigin(start, (float) viewVector.x, (float) viewVector.y, (float) viewVector.z, dist, fullOnly);
    }

    public Pair<BlockPos, Boolean> getEtherPosFromOrigin(net.minecraft.world.phys.Vec3 origin, float yaw, float pitch, int dist) {
        if (mc.player == null)
            return new Pair<>(null, false);

        net.minecraft.world.phys.Vec3 endVec3 = mc.player.calculateViewVector(pitch, yaw).scale(dist).add(origin);
        return traverseVoxels(origin, endVec3);
    }

    public Pair<BlockPos, Boolean> getEtherPosFromOrigin(net.minecraft.world.phys.Vec3 origin, int distance) {
        if (mc.player == null)
            return new Pair<>(null, false);

        net.minecraft.world.phys.Vec3 endVec3 = mc.player.getLookAngle().scale(distance).add(origin);
        return traverseVoxels(origin, endVec3);
    }
    private double getCoord(net.minecraft.world.phys.Vec3 vec, int i) {
        return switch (i) {
            case 0 -> vec.x;
            case 1 -> vec.y;
            case 2 -> vec.z;
            default -> 0d;
        };
    }

    public static net.minecraft.world.phys.Vec3 calculateViewVector(final float xRot, final float yRot) {
        float realXRot = xRot * ((float)Math.PI / 180F);
        float realYRot = -yRot * ((float)Math.PI / 180F);
        float yCos = Mth.cos(realYRot);
        float ySin = Mth.sin(realYRot);
        float xCos = Mth.cos(realXRot);
        float xSin = Mth.sin(realXRot);
        return new net.minecraft.world.phys.Vec3((ySin * xCos), (-xSin), (yCos * xCos));
    }

    // is air // 0b00
    // or it's a full block // 0b01
    // is above type // 0b10
    // is invalid (cannot ether onto) // 0b11
    public static byte convertToByte(BlockPos pos, Level level) {
        int blockId = Block.getId(level.getBlockState(pos).getBlock().defaultBlockState());
        if (validEtherwarpSpaceIds.get(blockId)) return 0b00;
        if (invalidEtherwarpSpaceIds.get(blockId)) return 0b11;
        if (aboveEtherwarpIds.get(blockId)) return 0b10;
        return 0b01;
    }

    public Pair<BlockPos, Boolean> traverseVoxels(net.minecraft.world.phys.Vec3 start, net.minecraft.world.phys.Vec3 end) {
        if (mc.level == null)
            return new Pair<>(null, false);
        ClientLevel world = mc.level;

        net.minecraft.world.phys.Vec3 direction = end.subtract(start);

        int[] step = new int[3];
        for (int i = 0; i < 3; i++) {
            step[i] = (int) Math.signum(getCoord(direction, i));
        }

        double[] invDirection = new double[3];
        for (int i = 0; i < 3; i++) {
            double d = getCoord(direction, i);
            invDirection[i] = (d != 0.0) ? (1.0 / d) : Double.MAX_VALUE;
        }

        double[] tDelta = new double[3];
        for (int i = 0; i < 3; i++) {
            tDelta[i] = invDirection[i] * step[i];
        }

        int[] currentPos = new int[3];
        int[] endPos = new int[3];
        for (int i = 0; i < 3; i++) {
            currentPos[i] = (int) Math.floor(getCoord(start, i));
            endPos[i] = (int) Math.floor(getCoord(end, i));
        }

        double[] tMax = new double[3];
        for (int i = 0; i < 3; i++) {
            double startCoord = getCoord(start, i);
            tMax[i] = Math.abs((Math.floor(startCoord) + Math.max(step[i], 0) - startCoord) * invDirection[i]);
        }

        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();

        for (int i = 0; i < 1000; i++) {
            pos.set(currentPos[0], currentPos[1], currentPos[2]);

            assert Minecraft.getInstance().level != null;
            if (!Minecraft.getInstance().level.hasChunk(pos.getX() >> 4, pos.getZ() >> 4))
                return new Pair<>(null, false);
            ChunkAccess chunk = world.getChunk(pos);

            BlockState blockState = chunk.getBlockState(pos);
            Block currentBlock = blockState.getBlock();
            int currentBlockId = Block.getId(currentBlock.defaultBlockState());

            if (aboveEtherwarpIds.get(currentBlockId)) {
                pos.set(pos.getX(), pos.getY() + 1, pos.getZ());
            }

            if (!validEtherwarpSpaceIds.get(currentBlockId)) {
                BlockPos footPos = new BlockPos(
                        pos.getX(),
                        pos.getY() + 1,
                        pos.getZ()
                );

                BlockState footState = chunk.getBlockState(footPos);
                Block footBlock = footState.getBlock();
                int footBlockId = Block.getId(footBlock.defaultBlockState());

                if (!validEtherwarpSpaceIds.get(footBlockId) || invalidEtherwarpSpaceIds.get(footBlockId))
                    return new Pair<>(pos, false);

                BlockPos headPos = new BlockPos(
                        pos.getX(),
                        pos.getY() + 2,
                        pos.getZ()
                );

                BlockState headState = chunk.getBlockState(headPos);
                Block headBlock = headState.getBlock();
                int headBlockId = Block.getId(headBlock.defaultBlockState());

                if (!validEtherwarpSpaceIds.get(headBlockId) || invalidEtherwarpSpaceIds.get(headBlockId))
                    return new Pair<>(pos, false);

                return new Pair<>(pos, true);
            }

            if (Arrays.equals(currentPos, endPos)) {
                return new Pair<>(null, false);
            }

            int minIndex;
            if (tMax[0] <= tMax[1]) {
                minIndex = (tMax[0] <= tMax[2]) ? 0 : 2;
            } else {
                minIndex = (tMax[1] <= tMax[2]) ? 1 : 2;
            }

            tMax[minIndex] += tDelta[minIndex];
            currentPos[minIndex] += step[minIndex];
        }

        return new Pair<>(null, false);
    }

    private static int getBlockId(BlockPos pos, ChunkAccess chunk) {
        return Block.getId(chunk.getBlockState(pos).getBlock().defaultBlockState());
    }

    public static boolean isValidEtherwarpPosition(BlockPos pos) {
        if (Minecraft.getInstance().level == null)
            return false;
        ChunkAccess chunk = Minecraft.getInstance().level.getChunk(pos);

        if (validEtherwarpSpaceIds.get(getBlockId(pos, chunk)))
            return false;

        int footBlockId = getBlockId(pos.above(1), chunk);
        if (!validEtherwarpSpaceIds.get(footBlockId) || invalidEtherwarpSpaceIds.get(footBlockId))
            return false;

        int headBlockId = getBlockId(pos.above(2), chunk);
        return validEtherwarpSpaceIds.get(headBlockId) && !invalidEtherwarpSpaceIds.get(headBlockId);
    }

    public net.minecraft.world.phys.Vec3 rayTraceBlock(int maxDistance, float yaw, float pitch, net.minecraft.world.phys.Vec3 playerEyeVec3) {
        double roundedYaw = round(yaw) * DEGREES_TO_RADIAN;
        double roundedPitch = round(pitch) * DEGREES_TO_RADIAN;

        double cosPitch = Math.cos(roundedPitch);
        double dx = -cosPitch * Math.sin(roundedYaw);
        double dy = -Math.sin(roundedPitch);
        double dz = cosPitch * Math.cos(roundedYaw);

        int x = (int) Math.floor(playerEyeVec3.x());
        int y = (int) Math.floor(playerEyeVec3.y());
        int z = (int) Math.floor(playerEyeVec3.z());

        int stepX = dx < 0 ? -1 : 1;
        int stepY = dy < 0 ? -1 : 1;
        int stepZ = dz < 0 ? -1 : 1;

        double tDeltaX = Math.abs(1.0 / dx);
        double tDeltaY = Math.abs(1.0 / dy);
        double tDeltaZ = Math.abs(1.0 / dz);

        double tMaxX = (dx < 0 ? playerEyeVec3.x() - x : x + 1 - playerEyeVec3.x()) * tDeltaX;
        double tMaxY = (dy < 0 ? playerEyeVec3.y() - y : y + 1 - playerEyeVec3.y()) * tDeltaY;
        double tMaxZ = (dz < 0 ? playerEyeVec3.z() - z : z + 1 - playerEyeVec3.z()) * tDeltaZ;

        if (!isAir(new BlockPos(x, y, z))) {
            return new net.minecraft.world.phys.Vec3(playerEyeVec3.x(), playerEyeVec3.y(), playerEyeVec3.z());
        }

        int i = 0;
        while (i < maxDistance) {
            i++;

            double c = Math.min(tMaxX, Math.min(tMaxY, tMaxZ));

            double hitX = Math.round((playerEyeVec3.x() + dx * c) * 1e10) * 1e-10;
            double hitY = Math.round((playerEyeVec3.y() + dy * c) * 1e10) * 1e-10;
            double hitZ = Math.round((playerEyeVec3.z() + dz * c) * 1e10) * 1e-10;

            if (tMaxX < tMaxY && tMaxX < tMaxZ) {
                x += stepX;
                tMaxX += tDeltaX;
            } else if (tMaxY < tMaxZ) {
                y += stepY;
                tMaxY += tDeltaY;
            } else {
                z += stepZ;
                tMaxZ += tDeltaZ;
            }

            if (!isAir(new BlockPos(x, y, z))) {
                return new net.minecraft.world.phys.Vec3(hitX, hitY, hitZ);
            }
        }

        return null;
    }

    private boolean isAir(BlockPos pos) {
        if (Minecraft.getInstance().level == null
                || !Minecraft.getInstance().level.hasChunk(pos.getX() >> 4, pos.getZ() >> 4))
            return true;
        Block block = Minecraft.getInstance().level.getBlockState(pos).getBlock();
        int currentBlockId = Block.getId(block.defaultBlockState());
        // ChatUtils.chat(block.getName() + " : " + bl);
        return validEtherwarpSpaceIds.get(currentBlockId);
    }

    private double round(double value) {
        double scale = Math.pow(10, 14);
        return Math.round(value * scale) / scale;
    }

    public Vec3 predictTeleport(int distance, Vec3 start, float yaw, float pitch) {
        Vec3 forward = RotationUtils.getVec(pitch, yaw).multiply(1.0 / STEPS);
        Vec3 player = start.add(0.0, getEyeHeight(), 0.0);
        MutablePos cur = new MutablePos(player.x, player.y, player.z);
        int i = 0;

        while (true) {
            if ((double) i < (double) distance * STEPS) {

                // full block
                if ((double) i % STEPS == 0.0 && !isSpecial(cur) && !isIgnored(cur)) {
                    cur.selfAdd(forward.multiply(-STEPS));
                    return i != 0 && isIgnored(cur)
                            ? new Vec3(Math.floor(cur.x()) + 0.5, Math.floor(cur.y()), Math.floor(cur.z()) + 0.5)
                            : null;
                }

                //
                if ((isIgnored2(cur) || !inBB(cur)) && (isIgnored2(cur.add(0.0, 1.0, 0.0)) || !inBB(cur.add(0.0, 1.0, 0.0)))) {
                    cur.selfAdd(forward);
                    ++i;
                    continue;
                }

                cur.selfAdd(forward.multiply(-STEPS));
                if (i == 0 || !isIgnored(cur) && inBB(cur)
                        || !isIgnored(cur.add(0.0, 1.0, 0.0)) && inBB(cur.add(0.0, 1.0, 0.0))) {
                    return null;
                }
            }

            Vec3 vec3 = player.add(RotationUtils.getVec(pitch, yaw).multiply(Math.floor((double) i / STEPS)));
            if ((isIgnored(cur) || !inBB(cur)) && (isIgnored(cur.add(0.0, 1.0, 0.0)) || !inBB(cur.add(0.0, 1.0, 0.0)))) {
                return new Vec3(Math.floor(vec3.x()) + 0.5, Math.floor(vec3.y()), Math.floor(vec3.z()) + 0.5);
            }

            return null;
        }
    }

    // hypixel probably isnt using the other poses yet
    public Pose getPose() {
        if (isSneaking()) return Pose.CROUCHING;
        if (isSwimming()) return Pose.SWIMMING;
        return Pose.STANDING;
    }

    public double getSneakHeight() {
        return mc.player.getEyeHeight(Pose.CROUCHING);
    }

    public double getEyeHeight() {
        return mc.player.getEyeHeight(getPose());
    }

    public double getEyeHeight(Pose pose) {
        return mc.player.getEyeHeight(pose);
    }

    public boolean isSneaking() {
        if (mc.player == null) return false;
        return mc.player.getLastSentInput().shift();
    }

    public boolean isSwimming() {
        if (mc.player == null) return false;
        return mc.player.isVisuallySwimming();
    }

    // so like do we just use pose now orrr
    // yes
    /**
     * Deprecated
     * Use {@link EtherUtils#getEyeHeight(Pose pose)} instead
     * @param sneak If the player should be sneaking
     * @return The eye height
     */
    @Deprecated(since = "1.2.0", forRemoval = true)
    public double getEyeHeight(boolean sneak) {
        return sneak ? getSneakHeight() : STAND_EYE_HEIGHT;
    }

    public Vec3 predictTeleportNoCheck(int distance, Vec3 start, float yaw, float pitch) {
        Vec3 player = start.add(0.0, STAND_EYE_HEIGHT, 0.0);
        Vec3 dir = RotationUtils.getVec(pitch, yaw);
        Vec3 end = player.add(dir.multiply(distance));
        return new Vec3(
                Math.floor(end.x()) + 0.5,
                Math.floor(end.y()),
                Math.floor(end.z()) + 0.5);
    }

    private boolean isIgnored(MutablePos pos) {
        BlockState state = mc.level.getBlockState(pos.asBlockPos());
        return isIgnored(state);
    }

    private boolean isIgnored(BlockState state) {
        return IGNORED_BLOCKS.contains(state.getBlock())
                || IGNORED_BLOCKS_CLASSES.stream().anyMatch(c -> c.isInstance(state.getBlock()));
    }

    private boolean isIgnored2(MutablePos pos) {
        BlockState state = mc.level.getBlockState(pos.asBlockPos());
        return isIgnored(state) || state.getBlock() instanceof SlabBlock;
    }

    public boolean isSpecial(MutablePos pos) {
        BlockState state = mc.level.getBlockState(pos.asBlockPos());
        return SPECIAL_BLOCKS.stream().anyMatch(c -> c.isInstance(state.getBlock()));
    }

    // todo: verify if this is even correct
    public boolean inBB(MutablePos pos) {
        // if (!isSpecial(x, y, z)) return true;
        BlockState block = mc.level.getBlockState(pos.asBlockPos());
        AABB bb = block.getShape(mc.level, pos.asBlockPos()).bounds();
        return bb.contains(pos.asVec3());
    }

    // private int getIdFromPos(BlockPos pos) {
    // return Block.getId(
    // mc.level.getChunk(pos).getBlockState(
    // new BlockPos(
    // pos.getX(),
    // pos.getY() + 2,
    // pos.getZ()
    // )
    // ).getBlock().defaultBlockState());
    // }
    //
    //
    // public Pos predictTeleport(Vec3 start, float yaw, float pitch, float
    // distance) {
    // Pos cur = new Pos(start);
    // Pos forward = Pos.fromRotation(pitch, yaw);
    // int stepsTaken = 0;
    // for (int i = 0; i < (int)(distance * STEPS) + 1; i++) {
    // if (i % STEPS == 0 && !isSpecial(cur) && !isSpecial(cur.add(0, 1, 0))) {
    // if (!isIgnored(cur) || !isIgnored(cur.add(0, 1, 0))) {
    // cur = cur.add(forward.multiply(-STEPS));
    // if (i == 0 || !isIgnored(cur) || !isIgnored(cur.add(0, 1, 0))) {
    // return null;
    // }
    // return new Pos(Mth.floor(cur.x) + 0.5, Mth.floor(cur.y), Mth.floor(cur.z) +
    // 0.5);
    // }
    // }
    // if ((!isIgnored2(cur) && inBB(cur)) || (!isIgnored2(cur.add(0, 1, 0)) &&
    // inBB(cur.add(0, 1, 0)))) {
    // cur = cur.add(forward.multiply(-STEPS));
    // if (i == 0 || (!isIgnored(cur) && inBB(cur)) || (!isIgnored(cur.add(0, 1, 0))
    // && inBB(cur.add(0, 1, 0)))) {
    // return null;
    // }
    // stepsTaken = i;
    // break;
    // }
    // cur = cur.add(forward);
    // stepsTaken = i;
    // }
    // float multiplicationFactor = Mth.floor(stepsTaken / STEPS);
    // Vec3 pos = start.add(Pos.fromRotation(pitch,
    // yaw).multiply(multiplicationFactor).asVec3());
    // if ((!isIgnored(cur) && inBB(cur)) || (!isIgnored(cur.add(0, 1, 0)) &&
    // inBB(cur.add(0, 1, 0)))) return null;
    // return new Pos(Mth.floor(pos.x) + 0.5, Mth.floor(pos.y), Mth.floor(pos.z) +
    // 0.5);
    // }
    //
    // @Nullable
    // private Pos predictTeleport2(Vec3 start, float yaw, float pitch, float
    // distance) {
    // Pos cur = new Pos(start);
    //
    // Pos forward = Pos.fromRotation(pitch, yaw)
    // .multiply(1f / STEPS);
    //
    // int stepsTaken = 0;
    // int maxSteps = (int) (distance * STEPS);
    //
    // for (int i = 0; i <= maxSteps; i++) {
    //
    // if (i % STEPS == 0 && !isSpecial(cur) && !isSpecial(cur.above())) {
    // if (!isIgnored(cur) || !isIgnored(cur.above())) {
    // cur = cur.add(forward.multiply(-STEPS));
    //
    // if (i == 0 || !isIgnored(cur) || !isIgnored(cur.above())) {
    // return null;
    // }
    //
    // return new Pos(
    // Math.floor(cur.x) + 0.5,
    // Math.floor(cur.y),
    // Math.floor(cur.z) + 0.5
    // );
    // }
    // }
    //
    // if ((!isIgnored2(cur) && inBB(cur))
    // || (!isIgnored2(cur.above()) && inBB(cur.above()))) {
    //
    // cur = cur.add(forward.multiply(-STEPS));
    //
    // if (i == 0
    // || (!isIgnored(cur) && inBB(cur))
    // || (!isIgnored(cur.above()) && inBB(cur.above()))) {
    // return null;
    // }
    //
    // stepsTaken = i;
    // break;
    // }
    //
    // cur = cur.add(forward);
    // stepsTaken = i;
    // }
    //
    // float multiplicationFactor = (float) Math.floor((float) stepsTaken / STEPS);
    //
    // Pos pos = new Pos(start).add(Pos.fromRotation(pitch,
    // yaw).multiply(multiplicationFactor)
    // );
    //
    // if ((!isIgnored(cur) && inBB(cur))
    // || (!isIgnored(cur.above()) && inBB(cur.above()))) {
    // return null;
    // }
    //
    // return new Pos(
    // Math.floor(pos.x) + 0.5,
    // Math.floor(pos.y),
    // Math.floor(pos.z) + 0.5
    // );
    // }
}
