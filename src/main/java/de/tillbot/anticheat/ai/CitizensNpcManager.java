package de.tillbot.anticheat.ai;

import java.util.HashMap;
import java.util.Map;
import net.citizensnpcs.api.CitizensAPI;
import net.citizensnpcs.api.event.NPCRightClickEvent;
import net.citizensnpcs.api.npc.NPC;
import net.citizensnpcs.api.npc.NPCRegistry;
import net.citizensnpcs.trait.SkinTrait;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.EntityType;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

/** Creates persistent Citizens player NPCs for the five AI profiles. */
public final class CitizensNpcManager implements Listener {
    private final JavaPlugin plugin;
    private final AiChatListener chatListener;
    private final NPCRegistry registry;
    private final Map<Integer, AiBotProfile> profilesByNpcId = new HashMap<>();

    public CitizensNpcManager(JavaPlugin plugin, AiCore aiCore, AiChatListener chatListener) {
        this.plugin = plugin;
        this.chatListener = chatListener;
        this.registry = CitizensAPI.getNPCRegistry();
        plugin.getConfig().addDefault("npc-skin-player-name", "");
        plugin.getConfig().options().copyDefaults(true);
        plugin.saveConfig();
        spawnProfiles(aiCore);
        Bukkit.getPluginManager().registerEvents(this, plugin);
    }

    private void spawnProfiles(AiCore aiCore) {
        if (Bukkit.getWorlds().isEmpty()) {
            plugin.getLogger().warning("No world is loaded; AI NPCs were not spawned.");
            return;
        }
        Location base = Bukkit.getWorlds().get(0).getSpawnLocation();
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
            if (!skinPlayerName.isBlank()) {
                npc.getOrAddTrait(SkinTrait.class).setSkinName(skinPlayerName, true);
            }
            if (!npc.isSpawned()) {
                Location target = newlyCreated ? slotAround(base, index) : npc.getStoredLocation();
                if (target == null) target = slotAround(base, index);
                if (!npc.spawn(target)) {
                    plugin.getLogger().warning("Could not spawn NPC " + profile.getDisplayName() + ".");
                }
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