package dev.gorilla.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

public final class CombatTargeting {
    private CombatTargeting() {}

    public static PlayerEntity selectVisiblePlayer(MinecraftClient client) {
        if (client == null || client.player == null || client.world == null) return null;

        PlayerEntity localPlayer = client.player;
        Vec3d localPosition = new Vec3d(localPlayer.getX(), localPlayer.getY(), localPlayer.getZ());
        Vec3d lookDirection = localPlayer.getRotationVec(1.0F).normalize();
        double maxRange = CombatSettings.targetRange();
        double maxAngle = CombatSettings.targetFov() * 0.5;
        PlayerEntity bestTarget = null;
        double bestAngle = Double.MAX_VALUE;
        double bestDistance = Double.MAX_VALUE;

        for (PlayerEntity candidate : client.world.getPlayers()) {
            if (candidate == localPlayer || !candidate.isAlive()
                    || candidate.isSpectator() || candidate.isInvisible()
                    || !localPlayer.canSee(candidate)) {
                continue;
            }

            Vec3d candidatePosition = new Vec3d(candidate.getX(), candidate.getY(), candidate.getZ());
            double distance = localPosition.distanceTo(candidatePosition);
            if (!Double.isFinite(distance) || distance > maxRange) continue;

            Vec3d targetPoint = candidatePosition.add(0.0, candidate.getHeight() * 0.5, 0.0);
            Vec3d direction = targetPoint.subtract(localPlayer.getEyePos());
            double length = direction.length();
            if (!Double.isFinite(length) || length < 1.0E-6) continue;

            double dot = lookDirection.dotProduct(direction.multiply(1.0 / length));
            dot = Math.max(-1.0, Math.min(1.0, dot));
            double angle = Math.toDegrees(Math.acos(dot));
            if (!Double.isFinite(angle) || angle > maxAngle) continue;

            if (angle < bestAngle || (Math.abs(angle - bestAngle) < 1.0E-6 && distance < bestDistance)) {
                bestTarget = candidate;
                bestAngle = angle;
                bestDistance = distance;
            }
        }

        return bestTarget;
    }
}
