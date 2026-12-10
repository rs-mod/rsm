package com.ricedotwho.rsm.utils;

import com.ricedotwho.rsm.type.Rotation;
import lombok.experimental.UtilityClass;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

@UtilityClass
public class RotationUtils {
    public Vec3 getVec(final Rotation rot) {
        return getVec(rot.getPitch(), rot.getYaw());
    }

    public Vec3 getVec(final float pitch, final float yaw) {
        double f = Math.cos(-yaw * 0.017453292 - Math.PI);
        double f1 = Math.sin(-yaw * 0.017453292 - Math.PI);
        double f2 = -Math.cos(-pitch * 0.017453292);
        double f3 = Math.sin(-pitch * 0.017453292);
        return new Vec3(f1*f2, f3, f*f2).normalize();
    }

    public Vec2 rotateVector(float x, float y, float deltaYaw) {
        double radians = Math.toRadians(deltaYaw);
        double sin = Math.sin(radians);
        double cos = Math.cos(radians);
        return new Vec2((float)(x * cos + y * sin), (float)(y * cos - x * sin));
    }

    public Vec2 constructMovementVector(Input input) {
        float f = calculateImpulse(input.forward(), input.backward());
        float g = calculateImpulse(input.left(), input.right());
        return new Vec2(f, g).normalized(); // Original function has f and g switched for some fuckass reason
    }

    public float calculateImpulse(boolean bl, boolean bl2) {
        if (bl == bl2) {
            return 0.0F;
        } else {
            return bl ? 1.0F : -1.0F;
        }
    }

    public float wrapAngleTo360(float angle) {
        angle %= 360;
        if(angle < 0) angle += 360;
        return angle;
    }

    public float wrapAngleTo180(float angle) {
        angle = angle % 360.0f;

        while (angle >= 180) {
            angle -= 360.0f;
        }
        while (angle < -180.0f) {
            angle += 360.0f;
        }
        return angle;
    }

    public double wrapAngleTo180(double angle) {
        angle = angle % 360.0;

        while (angle >= 180) {
            angle -= 360.0;
        }
        while (angle < -180.0) {
            angle += 360.0;
        };
        return angle;
    }

    public Rotation getRotation(final Vec3 from, final Vec3 to) {
        double diffX = to.x() - from.x();
        double diffY = to.y() - from.y();
        double diffZ = to.z() - from.z();
        double dist = Math.sqrt(diffX * diffX + diffZ * diffZ);

        float pitch = (float) -Math.atan2(dist, diffY);
        float yaw = (float) Math.atan2(diffZ, diffX);
        pitch = (float) wrapAngleTo180((pitch * 180F / Math.PI + 90) * -1);
        yaw = (float) wrapAngleTo180((yaw * 180 / Math.PI) - 90);

        return new Rotation(pitch, yaw);
    }
}
