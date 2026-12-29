package com.xy.presence_footsteps_reforged.world;

import com.xy.presence_footsteps_reforged.sound.Isolator;
import com.xy.presence_footsteps_reforged.sound.Options;
import com.xy.presence_footsteps_reforged.sound.State;
import com.xy.presence_footsteps_reforged.util.PlayerUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.block.SoundType;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.entity.EntityOtherPlayerMP;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class PFSolver implements Solver {
    private static final Logger logger = LogManager.getLogger("PFSolver");
    private final Isolator isolator;

    public PFSolver(Isolator isolator) {
        this.isolator = isolator;
    }

    @Override
    public boolean playAssociation(EntityLivingBase ply, Association assos, State eventType) {
        if (!assos.isResult()) {
            return false;
        }
        if (!assos.isNotEmitter()) {
            Association resolved = assos.at(ply);
            if (resolved.hasAssociation()) {
                this.isolator.getAcoustics().playAcoustic(resolved, eventType, Options.EMPTY);
            } else {
                this.isolator.getStepPlayer().playStep(resolved);
            }
        }
        return true;
    }

    @Override
    public Association findAssociation(EntityLivingBase ply, double verticalOffsetAsMinus,
                                       boolean isRightFoot) {
        double rot = Math.toRadians(MathHelper.wrapDegrees(ply.rotationYaw));
        float feetDistanceToCenter = 0.2f * (float) (isRightFoot ? -1 : 1)
                * PlayerUtil.getScale(ply);
        BlockPos footPos = new BlockPos(
                ply.posX + Math.cos(rot) * (double) feetDistanceToCenter,
                ply.getEntityBoundingBox().minY - 0.1 - verticalOffsetAsMinus,
                ply.posZ + Math.sin(rot) * (double) feetDistanceToCenter);
        if (feetDistanceToCenter > 1.0f) {
            Association assos = this.findUnderfoot(ply, footPos, (int) feetDistanceToCenter, 2);
            if (assos != null) {
                return assos;
            }
        }
        return this.findAssociation(ply, footPos);
    }

    /** The first position with a sound around a large foot, nearest first by manhattan distance. */
    @Nullable
    private Association findUnderfoot(EntityLivingBase ply, BlockPos center, int size, int sizeY) {
        for (int depth = 0; depth <= size + sizeY + size; depth++) {
            int maxX = Math.min(size, depth);
            for (int x = -maxX; x <= maxX; x++) {
                int maxY = Math.min(sizeY, depth - Math.abs(x));
                for (int y = -maxY; y <= maxY; y++) {
                    int z = depth - Math.abs(x) - Math.abs(y);
                    if (z > size) {
                        continue;
                    }
                    Association assos = this.findAssociation(ply, center.add(x, y, z));
                    if (assos.hasAssociation()) {
                        return assos;
                    }
                    if (z != 0) {
                        assos = this.findAssociation(ply, center.add(x, y, -z));
                        if (assos.hasAssociation()) {
                            return assos;
                        }
                    }
                }
            }
        }
        return null;
    }

    private Association findAssociation(Entity player, BlockPos pos) {
        if (!(player instanceof EntityOtherPlayerMP)) {
            double motX = player.motionX;
            double motY = player.motionY;
            double motZ = player.motionZ;
            double velSq = motX * motX + motY * motY + motZ * motZ;
            if (velSq != 0.0 && Math.abs(motY) < 0.004) {
                return Association.NOT_EMITTER;
            }
        }

        AxisAlignedBB collider = player.getEntityBoundingBox();
        collider = collider.offset(0.0,
                -(collider.minY - Math.floor(collider.minY)), 0.0);
        double expansionRatio = 0.1;
        collider = collider.grow(expansionRatio);
        if (player.isSprinting()) {
            collider = collider.grow(0.3, 0.5, 0.3);
        }

        Association worked = this.findAssociation(player, pos, collider);
        if (!worked.isNull()) {
            return worked;
        }

        double xdang = (player.posX - (double) pos.getX()) * 2.0 - 1.0;
        double zdang = (player.posZ - (double) pos.getZ()) * 2.0 - 1.0;
        if (Math.max(Math.abs(xdang), Math.abs(zdang)) <= (double) 0.2f) {
            return worked;
        }

        boolean isXdangMax = Math.abs(xdang) > Math.abs(zdang);
        worked = isXdangMax
                ? this.findAssociation(player, pos.east(xdang > 0.0 ? 1 : -1), collider)
                : this.findAssociation(player, pos.south(zdang > 0.0 ? 1 : -1), collider);
        if (!worked.isNull()) {
            return worked;
        }
        if (isXdangMax) {
            return this.findAssociation(player, pos.south(zdang > 0.0 ? 1 : -1), collider);
        }
        return this.findAssociation(player, pos.east(xdang > 0.0 ? 1 : -1), collider);
    }

    private String findForGolem(World world, BlockPos pos, String substrate) {
        List<Entity> golems = world.getEntitiesWithinAABB(Entity.class,
                new AxisAlignedBB(pos).grow(0.5, 0.0, 0.5),
                e -> !(e instanceof EntityPlayer));
        if (!golems.isEmpty()) {
            Entity golem = golems.get(0);
            String golemAssoc = this.isolator.getGolemMap()
                    .getAssociation(golem.getClass(), substrate);
            if (Emitter.isEmitter(golemAssoc)) {
                logger.debug("Golem detected: " + golemAssoc);
                return golemAssoc;
            }
        }
        return Emitter.UNASSIGNED;
    }

    private IBlockState getBlockStateAt(Entity entity, BlockPos pos) {
        World world = entity.world;
        IBlockState state = world.getBlockState(pos);
        // DROPPED: ContraptionCollidable.getCollidedStateAt (Create contraptions, no such mod on 1.12.2)
        return state.getActualState(world, pos);
    }

    private static boolean isAir(IBlockState state, World world, BlockPos pos) {
        return state.getBlock().isAir(state, world, pos);
    }

    /** Bounds of every collision box of a block in world space, or null when it has none. */
    @Nullable
    private static AxisAlignedBB getCollisionBounds(IBlockState state, World world, BlockPos pos) {
        List<AxisAlignedBB> boxes = new ArrayList<>();
        state.addCollisionBoxToList(world, pos, new AxisAlignedBB(pos).grow(2.0), boxes, null, false);
        AxisAlignedBB bounds = null;
        for (AxisAlignedBB box : boxes) {
            bounds = bounds == null ? box : bounds.union(box);
        }
        return bounds;
    }

    private static double getCollisionTop(IBlockState state, World world, BlockPos pos) {
        AxisAlignedBB bounds = getCollisionBounds(state, world, pos);
        return bounds == null ? Double.NEGATIVE_INFINITY : bounds.maxY - (double) pos.getY();
    }

    /** The outline of a block without collision in world space, or null for air and liquids, which have none. */
    @Nullable
    private static AxisAlignedBB getOutline(IBlockState state, World world, BlockPos pos) {
        if (isAir(state, world, pos) || state.getMaterial().isLiquid()) {
            return null;
        }
        return state.getBoundingBox(world, pos).offset(pos);
    }

    private Association findAssociation(Entity entity, BlockPos pos, AxisAlignedBB collider) {
        IBlockState in = this.getBlockStateAt(entity, pos);
        BlockPos up = pos.up();
        IBlockState above = this.getBlockStateAt(entity, up);

        Object association = this.findForGolem(entity.world, up, "carpet");
        boolean wasGolem = false;
        String wetAssociation = Emitter.NOT_EMITTER;

        if (!Emitter.isEmitter((String) association)) {
            association = this.isolator.getBlockMap().getAssociation(above, "carpet");
        } else {
            wasGolem = true;
        }

        if (Emitter.isEmitter((String) association)) {
            logger.debug("Carpet detected: " + association);
            pos = up;
            in = above;
        } else {
            if (isAir(in, entity.world, pos) || getCollisionTop(in, entity.world, pos) < (double) 0.3f) {
                BlockPos down = pos.down();
                IBlockState below = this.getBlockStateAt(entity, down);
                association = this.isolator.getBlockMap().getAssociation(below, "bigger");
                if (Emitter.isResult((String) association)) {
                    logger.debug("Fence detected: " + association);
                    pos = down;
                    in = below;
                }
            }

            AxisAlignedBB shape = getCollisionBounds(in, entity.world, pos);
            if (shape == null) {
                shape = getOutline(in, entity.world, pos);
            }
            if (shape != null && !shape.intersects(collider)) {
                logger.debug("Skipping due to hitbox miss");
                return Association.NOT_EMITTER;
            }

            if (!Emitter.isResult((String) association)) {
                association = this.findForGolem(entity.world, pos, "");
                if (!Emitter.isEmitter((String) association)) {
                    association = this.isolator.getBlockMap().getAssociation(in, "");
                } else {
                    wasGolem = true;
                }
            }

            if (Emitter.isEmitter((String) association)) {
                String foliage = this.isolator.getBlockMap().getAssociation(above, "foliage");
                if (Emitter.isEmitter(foliage)) {
                    logger.debug("Foliage detected: " + foliage);
                    association = (String) association + "," + foliage;
                }
            }
        }

        if (Emitter.isEmitter((String) association)
                && (entity.world.isRainingAt(up) || !wasGolem
                        && (in.getMaterial() == Material.WATER
                        || above.getMaterial() == Material.WATER))) {
            String wet = this.isolator.getBlockMap().getAssociation(in, "wet");
            if (Emitter.isEmitter(wet)) {
                logger.debug("Wet block detected: " + wet);
                wetAssociation = wet;
            }
        }

        if (Emitter.isNonEmitter((String) association)
                && Emitter.isNonEmitter(wetAssociation)) {
            return Association.NOT_EMITTER;
        }
        if (Emitter.isResult((String) association)) {
            return new Association(in, pos).withDry((String) association)
                    .withWet(wetAssociation);
        }
        if (isAir(in, entity.world, pos)) {
            return Association.NOT_EMITTER;
        }

        SoundType sounds = in.getBlock().getSoundType(in, entity.world, pos, entity);
        String substrate = String.format(Locale.ENGLISH, "%.2f_%.2f",
                sounds.getVolume(), sounds.getPitch());
        String primitive = this.isolator.getPrimitiveMap().getAssociation(sounds, substrate);
        if (Emitter.isResult(primitive)) {
            return new Association(in, pos).withDry(primitive).withWet(wetAssociation);
        }
        return Association.NOT_EMITTER;
    }

    @Override
    public Association findAssociation(EntityLivingBase ply, BlockPos pos, String strategy) {
        if (!"find_messy_foliage".equals(strategy)) {
            return Association.NOT_EMITTER;
        }
        IBlockState above = this.getBlockStateAt(ply, pos.up());
        String foliage = this.isolator.getBlockMap().getAssociation(above, "foliage");
        if (!Emitter.isEmitter(foliage)) {
            return Association.NOT_EMITTER;
        }
        if (Emitter.MESSY_GROUND.equals(
                this.isolator.getBlockMap().getAssociation(above, "messy"))) {
            return new Association(above, pos.up()).withDry(foliage);
        }
        return Association.NOT_EMITTER;
    }
}
