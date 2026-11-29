package de.tillbot.anticheat;

import de.tillbot.anticheat.core.DetectionEngine;
import de.tillbot.anticheat.core.MovementDetector;
import de.tillbot.anticheat.core.ReachDetector;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Paper 26.3 entry point. Detection adapters/listeners are intentionally not
 * registered until their movement and combat measurements are validated.
 */
public final class MinecraftAntiCheatPlugin extends JavaPlugin {
    private DetectionEngine detectionEngine;
    private MovementDetector movementDetector;
    private ReachDetector reachDetector;

    @Override
    public void onEnable() {
        this.detectionEngine = new DetectionEngine(false);
        // Initial thresholds only; they must be calibrated with real server observations.
        this.movementDetector = new MovementDetector(0.75, 0.65, 3);
        this.reachDetector = new ReachDetector(3);

        getLogger().info("Minecraft-AntiCheat core enabled for Paper 26.3.");
        getLogger().info("Detection is not connected to player events yet; no kicks or bans are performed.");
    }

    public DetectionEngine getDetectionEngine() {
        return detectionEngine;
    }

    public MovementDetector getMovementDetector() {
        return movementDetector;
    }

    public ReachDetector getReachDetector() {
        return reachDetector;
    }
}
