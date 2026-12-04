package net.ejibarra.pathtoimmortals.item.client;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import software.bernie.geckolib.cache.object.GeoBone;

import java.util.Map;
import java.util.WeakHashMap;

public class CapeMotionController {
    private static final float IDLE_LIFT = 0.0F;
    private static final float SNEAK_LIFT = 5.0F;
    private static final float WALK_LIFT = 20.0F;
    private static final float SPRINT_LIFT = 40.0F;

    private static final double MOVEMENT_THRESHOLD = 0.01;

    private static final float LIFT_SPEED = 8.0F;
    private static final float FALL_SPEED = 4.0F;

    private static final float ASCENT_MULTIPLIER = 35.0F;
    private static final float DESCENT_MULTIPLIER = 65.0F;

    private static final float MAX_ASCENT_REDUCTION = 15.0F;
    private static final float MAX_DESCENT_LIFT = 55.0F;
    private static final float MAX_TOTAL_LIFT = 80.0F;

    private static final float SIDE_MULTIPLIER = 75.0F;
    private static final float TURN_MULTIPLIER = 1.5F;

    private static final float MAX_SIDE_LEAN = 20.0F;
    private static final float MAX_TURN_TWIST = 25.0F;

    private static final float SIDE_SPEED = 7.0F;
    private static final float TURN_SPEED = 6.0F;

    // Distributed cape movement
    private static final float SEGMENT_LIFT_FACTOR = 0.10F;
    private static final float SEGMENT_SIDE_FACTOR = 0.10F;
    private static final float SEGMENT_TWIST_FACTOR = 0.08F;

    private static final float MAX_SEGMENT_LIFT = 8.0F;
    private static final float MAX_SEGMENT_SIDE = 4.0F;
    private static final float MAX_SEGMENT_TWIST = 4.0F;

    private static final float[] SEGMENT_SPEEDS = {
            5.0F, 4.0F, 3.0F
    };

    private static final Map<LivingEntity, CapeState> CAPE_STATES =
            new WeakHashMap<>();

    private static class CapeState {

        float currentLift = 0.0F;
        float currentSide = 0.0F;
        float currentTwist = 0.0F;

        final float[] segmentLift = new float[3];
        final float[] segmentSide = new float[3];
        final float[] segmentTwist = new float[3];

        long lastUpdate = System.nanoTime();
    }

    public static void applyMovement(
            GeoBone capeBone,
            GeoBone segment5,
            GeoBone segment6,
            GeoBone segment7,
            LivingEntity entity) {

        CapeState state = CAPE_STATES.computeIfAbsent(
                entity, key -> new CapeState());

        long now = System.nanoTime();

        float deltaTime = Math.min(
                (now - state.lastUpdate) / 1_000_000_000.0F,
                0.1F);

        state.lastUpdate = now;

        double dx = entity.getX() - entity.xo;
        double dy = entity.getY() - entity.yo;
        double dz = entity.getZ() - entity.zo;

        double speed = Math.sqrt(dx * dx + dz * dz);

        float targetLift = IDLE_LIFT;

        // Horizontal movement
        if (speed > MOVEMENT_THRESHOLD) {
            if (entity.isCrouching()) {
                targetLift = SNEAK_LIFT;
            } else if (entity.isSprinting()) {
                targetLift = SPRINT_LIFT;
            } else {
                targetLift = WALK_LIFT;
            }
        }

        // Vertical movement
        if (!entity.onGround()) {

            if (dy > 0.0) {
                float ascentReduction = Math.min(
                        (float) dy * ASCENT_MULTIPLIER,
                        MAX_ASCENT_REDUCTION);

                targetLift -= ascentReduction;

            } else if (dy < 0.0) {
                float descentLift = Math.min(
                        (float) -dy * DESCENT_MULTIPLIER,
                        MAX_DESCENT_LIFT);

                targetLift += descentLift;
            }
        }

        targetLift = Mth.clamp(
                targetLift, 0.0F, MAX_TOTAL_LIFT);

        // Body-relative movement
        float yaw = entity.yBodyRot * Mth.DEG_TO_RAD;

        double sideways =
                dx * Math.cos(yaw) +
                        dz * Math.sin(yaw);

        float targetSide = 0.0F;

        if (speed > MOVEMENT_THRESHOLD) {
            targetSide = Mth.clamp(
                    (float) sideways * SIDE_MULTIPLIER,
                    -MAX_SIDE_LEAN,
                    MAX_SIDE_LEAN);
        }

        // Body turning response
        float yawChange = Mth.wrapDegrees(
                entity.yBodyRot - entity.yBodyRotO);

        float targetTwist = Mth.clamp(
                -yawChange * TURN_MULTIPLIER,
                -MAX_TURN_TWIST,
                MAX_TURN_TWIST);

        // Smooth main cape movement
        float responseSpeed = targetLift > state.currentLift
                ? LIFT_SPEED
                : FALL_SPEED;

        state.currentLift = smooth(
                state.currentLift,
                targetLift,
                responseSpeed,
                deltaTime);

        state.currentSide = smooth(
                state.currentSide,
                targetSide,
                SIDE_SPEED,
                deltaTime);

        state.currentTwist = smooth(
                state.currentTwist,
                targetTwist,
                TURN_SPEED,
                deltaTime);

        // Apply main cape rotations
        applyRotation(
                capeBone,
                state.currentLift,
                state.currentSide,
                state.currentTwist);

        // Calculate additional segment rotations
        float segmentTargetLift = Mth.clamp(
                state.currentLift * SEGMENT_LIFT_FACTOR,
                0.0F,
                MAX_SEGMENT_LIFT);

        float segmentTargetSide = Mth.clamp(
                state.currentSide * SEGMENT_SIDE_FACTOR,
                -MAX_SEGMENT_SIDE,
                MAX_SEGMENT_SIDE);

        float segmentTargetTwist = Mth.clamp(
                state.currentTwist * SEGMENT_TWIST_FACTOR,
                -MAX_SEGMENT_TWIST,
                MAX_SEGMENT_TWIST);

        // Limit cumulative procedural lift
        segmentTargetLift = Math.min(
                segmentTargetLift,
                Math.max(0.0F,
                        MAX_TOTAL_LIFT - state.currentLift) / 3.0F);

        // Distribute movement across lower cape segments
        for (int i = 0; i < 3; i++) {

            float lift = i == 0
                    ? segmentTargetLift
                    : state.segmentLift[i - 1];

            float side = i == 0
                    ? segmentTargetSide
                    : state.segmentSide[i - 1];

            float twist = i == 0
                    ? segmentTargetTwist
                    : state.segmentTwist[i - 1];

            state.segmentLift[i] = smooth(
                    state.segmentLift[i],
                    lift,
                    SEGMENT_SPEEDS[i],
                    deltaTime);

            state.segmentSide[i] = smooth(
                    state.segmentSide[i],
                    side,
                    SEGMENT_SPEEDS[i],
                    deltaTime);

            state.segmentTwist[i] = smooth(
                    state.segmentTwist[i],
                    twist,
                    SEGMENT_SPEEDS[i],
                    deltaTime);
        }

        // Apply additional lower cape movement
        applyRotation(
                segment5,
                state.segmentLift[0],
                state.segmentSide[0],
                state.segmentTwist[0]);

        applyRotation(
                segment6,
                state.segmentLift[1],
                state.segmentSide[1],
                state.segmentTwist[1]);

        applyRotation(
                segment7,
                state.segmentLift[2],
                state.segmentSide[2],
                state.segmentTwist[2]);
    }

    private static void applyRotation(
            GeoBone bone,
            float lift,
            float side,
            float twist) {

        if (bone == null) return;

        bone.setRotX(bone.getRotX()
                - lift * Mth.DEG_TO_RAD);

        bone.setRotY(bone.getRotY()
                + twist * Mth.DEG_TO_RAD);

        bone.setRotZ(bone.getRotZ()
                + side * Mth.DEG_TO_RAD);
    }

    private static float smooth(
            float current,
            float target,
            float responseSpeed,
            float deltaTime) {

        float smoothing = 1.0F -
                (float) Math.exp(-responseSpeed * deltaTime);

        current += (target - current) * smoothing;

        if (Math.abs(target - current) < 0.01F) {
            current = target;
        }

        return current;
    }
}
