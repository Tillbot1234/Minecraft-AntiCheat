package de.tillbot.anticheat.ai;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.UUID;
import net.citizensnpcs.api.CitizensAPI;
import net.citizensnpcs.api.event.NPCRightClickEvent;
import net.citizensnpcs.api.npc.NPC;
import net.citizensnpcs.api.npc.NPCRegistry;
import net.citizensnpcs.trait.SkinTrait;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

/** Creates, moves, and enables proactive conversations for the five Citizens player NPCs. */
public final class CitizensNpcManager implements Listener {
    private static final long THINK_INTERVAL_TICKS = 100L;
    private static final long PLAYER_GREETING_COOLDOWN_MS = 120_000L;
    private static final double WANDER_RADIUS = 12.0;
    private static final double GREETING_RADIUS_SQUARED = 36.0;

    private final JavaPlugin plugin;
    private final AiChatListener chatListener;
    private final NPCRegistry registry;
    private final Map<Integer, AiBotProfile> profilesByNpcId = new HashMap<>();
    private final Map<UUID, Long> lastGreetingAt = new HashMap<>();
    private final Random random = new Random();
    private Location wanderCenter;

    public CitizensNpcManager(JavaPlugin plugin, AiCore aiCore, AiChatListener chatListener) {
        this.plugin = plugin;
        this.chatListener = chatListener;
        this.registry = CitizensAPI.getNPCRegistry();
        plugin.getConfig().addDefault("npc-skin-player-name", "");
        plugin.getConfig().options().copyDefaults(true);
        plugin.saveConfig();
        if (!Bukkit.getWorlds().isEmpty()) wanderCenter = Bukkit.getWorlds().get(0).getSpawnLocation().clone();
        spawnProfiles(aiCore);
        Bukkit.getPluginManager().registerEvents(this, plugin);
        Bukkit.getScheduler().runTaskTimer(plugin, this::think, THINK_INTERVAL_TICKS, THINK_INTERVAL_TICKS);
    }

    private void spawnProfiles(AiCore aiCore) {
        if (wanderCenter == null) {
            plugin.getLogger().warning("No world is loaded; AI NPCs were not spawned.");
            return;
        }
        String skinPlayerName = plugin.getConfig().getString("npc-skin-player-name", "").trim();
        int index = 0;
        for (AiBotProfile profile : aiCore.getBotProfiles()) {
            String path = "npc-ids." + profile.getId();
            int storedId = plugin.getConfig().getInt(path, -1);
            NPC npc = storedId > 0 ? registry.getById(storedId) : null;
            boolean newlyCreated = npc == null;
            if (newlyCreated) {
                npc = registry.createNPC(EntityType.PLAYER, profile.getDisplayName());
                plugin.getConfig().set(path, npc.getId());
            }
            npc.setName(profile.getDisplayName());
            npc.setProtected(true);
            npc.setUseMinecraftAI(false);
            npc.getNavigator().getDefaultParameters().speedModifier(0.85f).range(16.0f);
            if (!skinPlayerName.isBlank()) npc.getOrAddTrait(SkinTrait.class).setSkinName(skinPlayerName, true);
            if (!npc.isSpawned()) {
                Location target = newlyCreated ? slotAround(wanderCenter, index) : npc.getStoredLocation();
                if (target == null) target = slotAround(wanderCenter, index);
                if (!npc.spawn(target)) plugin.getLogger().warning("Could not spawn NPC " + profile.getDisplayName() + ".");
            }
            profilesByNpcId.put(npc.getId(), profile);
            plugin.getLogger().info("AI NPC ready: " + profile.getDisplayName() + " (Citizens ID " + npc.getId() + ").");
            index++;
        }
        plugin.saveConfig();
        registry.saveToStore();
    }

    private Location slotAround(Location base, int index) {
        double angle = (Math.PI * 2.0 * index) / 5.0;
        Location location = base.clone().add(Math.cos(angle) * 2.5, 0, Math.sin(angle) * 2.5);
        location.setDirection(base.toVector().subtract(location.toVector()));
        return location;
    }

    /** Periodically chooses safe nearby destinations and starts occasional player greetings. */
    private void think() {
        if (!plugin.isEnabled() || wanderCenter == null) return;
        long now = System.currentTimeMillis();
        for (Map.Entry<Integer, AiBotProfile> entry : profilesByNpcId.entrySet()) {
            NPC npc = registry.getById(entry.getKey());
            if (npc == null || !npc.isSpawned() || npc.getEntity() == null) continue;
            Player nearby = findNearbyPlayer(npc.getEntity().getLocation());
            if (nearby != null && now - lastGreetingAt.getOrDefault(nearby.getUniqueId(), 0L) >= PLAYER_GREETING_COOLDOWN_MS) {
                lastGreetingAt.put(nearby.getUniqueId(), now);
                beginGreeting(nearby, entry.getValue());
            }
            if (!npc.getNavigator().isNavigating()) {
                Location destination = chooseSafeDestination(npc.getEntity().getLocation());
                if (destination != null && npc.getNavigator().canNavigateTo(destination)) npc.getNavigator().setTarget(destination);
            }
        }
        lastGreetingAt.entrySet().removeIf(entry -> now - entry.getValue() > PLAYER_GREETING_COOLDOWN_MS * 3);
    }

    private Player findNearbyPlayer(Location location) {
        Player closest = null;
        double closestDistance = GREETING_RADIUS_SQUARED;
        for (Player player : location.getWorld().getPlayers()) {
            if (!player.isOnline() || player.isDead()) continue;
            double distance = player.getLocation().distanceSquared(location);
            if (distance <= closestDistance) {
                closest = player;
                closestDistance = distance;
            }
        }
        return closest;
    }

    private void beginGreeting(Player player, AiBotProfile profile) {
        chatListener.startConversation(player, profile);
        String greeting = switch (profile.getId()) {
            case "ai-01" -> "Hey " + player.getName() + "! Wie läuft dein Abenteuer bisher?";
            case "ai-02" -> "Hallo " + player.getName() + ". Kann ich dir bei etwas helfen?";
            case "ai-03" -> "Hi " + player.getName() + "! Was baust oder erkundest du gerade?";
            case "ai-04" -> "Na " + player.getName() + "! Schon etwas Spannendes entdeckt?";
            default -> "Hallo " + player.getName() + "! Hast du Lust, über Technik oder Minecraft zu reden?";
        };
        player.sendMessage("[" + profile.getDisplayName() + "] " + greeting);
    }

    private Location chooseSafeDestination(Location current) {
        World world = current.getWorld();
        if (world == null || !world.equals(wanderCenter.getWorld())) return null;
        for (int attempt = 0; attempt < 8; attempt++) {
            double angle = random.nextDouble() * Math.PI * 2.0;
            double radius = 3.0 + random.nextDouble() * (WANDER_RADIUS - 3.0);
            int x = wanderCenter.getBlockX() + (int) Math.round(Math.cos(angle) * radius);
            int z = wanderCenter.getBlockZ() + (int) Math.round(Math.sin(angle) * radius);
            if (!world.isChunkLoaded(x >> 4, z >> 4)) continue;
            int y = world.getHighestBlockYAt(x, z) + 1;
            Location target = new Location(world, x + 0.5, y, z + 0.5);
            if (!target.getBlock().isPassable()) continue;
            if (!target.clone().add(0, 1, 0).getBlock().isPassable()) continue;
            if (!target.clone().add(0, -1, 0).getBlock().getType().isSolid()) continue;
            return target;
        }
        return null;
    }

    @EventHandler
    public void onNpcRightClick(NPCRightClickEvent event) {
        AiBotProfile profile = profilesByNpcId.get(event.getNPC().getId());
        if (profile == null) return;
        chatListener.startConversation(event.getClicker(), profile);
        event.getClicker().sendMessage("[" + profile.getDisplayName() + "] Hallo! Schreib mir einfach im Chat, was du wissen möchtest.");
    }

    public void save() {
        registry.saveToStore();
        plugin.saveConfig();
    }
}