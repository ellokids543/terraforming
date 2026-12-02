package com.terragen;

import com.terragen.core.BiomeDef;
import com.terragen.core.Biomes;
import com.terragen.core.TerrainShaper;
import org.bukkit.Location;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.World;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;

/** /terrain create | tp | biome | biomes | find | list */
public final class TerrainCommand implements CommandExecutor {
    private final TerraGenPlugin plugin;

    public TerrainCommand(TerraGenPlugin plugin) {
        this.plugin = plugin;
    }

    private static void msg(CommandSender s, String m) {
        s.sendMessage(ChatColor.GREEN + "[TerraGen] " + ChatColor.WHITE + m);
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (args.length == 0) {
            help(sender);
            return true;
        }
        switch (args[0].toLowerCase()) {
            case "create": {
                if (args.length < 2) {
                    msg(sender, "Usage: /terrain create <name> [seed]");
                    return true;
                }
                String name = args[1];
                if (Bukkit.getWorld(name) != null) {
                    msg(sender, "A world named '" + name + "' already exists.");
                    return true;
                }
                Long seed = null;
                if (args.length >= 3) {
                    try {
                        seed = Long.parseLong(args[2]);
                    } catch (NumberFormatException e) {
                        seed = (long) args[2].hashCode();
                    }
                }
                msg(sender, "Creating '" + name + "' - the server may lag for a moment...");
                World w = plugin.createTerraWorld(name, seed);
                if (w == null) {
                    msg(sender, ChatColor.RED + "World creation failed, check the console.");
                    return true;
                }
                plugin.rememberWorld(name);
                msg(sender, "World '" + name + "' ready (seed " + w.getSeed() + "). Use /terrain tp " + name);
                return true;
            }
            case "tp": {
                if (!(sender instanceof Player)) {
                    msg(sender, "Players only.");
                    return true;
                }
                if (args.length < 2) {
                    msg(sender, "Usage: /terrain tp <world>");
                    return true;
                }
                World w = Bukkit.getWorld(args[1]);
                if (w == null) {
                    msg(sender, "No world called '" + args[1] + "'.");
                    return true;
                }
                ((Player) sender).teleport(w.getSpawnLocation());
                return true;
            }
            case "biome": {
                if (!(sender instanceof Player)) {
                    msg(sender, "Players only.");
                    return true;
                }
                Player p = (Player) sender;
                World w = p.getWorld();
                if (!(w.getGenerator() instanceof TerraGenGenerator)) {
                    msg(sender, "This isn't a TerraGen world.");
                    return true;
                }
                TerrainShaper sh = ((TerraGenGenerator) w.getGenerator()).shaper(w);
                TerrainShaper.Column c = new TerrainShaper.Column();
                sh.sample(p.getLocation().getBlockX(), p.getLocation().getBlockZ(), c);
                msg(sender, "Biome: " + ChatColor.YELLOW + c.biome.name + ChatColor.WHITE
                        + "  |  ground height: " + c.height);
                return true;
            }
            case "biomes": {
                StringBuilder sb = new StringBuilder();
                for (BiomeDef d : Biomes.ALL) sb.append(sb.length() == 0 ? "" : ", ").append(d.name);
                msg(sender, Biomes.ALL.length + " biomes: " + sb);
                return true;
            }
            case "find": {
                if (!(sender instanceof Player) || args.length < 2) {
                    msg(sender, "Usage (players): /terrain find <biome name>");
                    return true;
                }
                Player p = (Player) sender;
                World w = p.getWorld();
                if (!(w.getGenerator() instanceof TerraGenGenerator)) {
                    msg(sender, "This isn't a TerraGen world.");
                    return true;
                }
                StringBuilder q = new StringBuilder();
                for (int i = 1; i < args.length; i++) q.append(i > 1 ? " " : "").append(args[i]);
                List<BiomeDef> hits = Biomes.find(q.toString());
                if (hits.isEmpty()) {
                    msg(sender, "No biome matches '" + q + "'. Try /terrain biomes");
                    return true;
                }
                BiomeDef target = hits.get(0);
                TerrainShaper sh = ((TerraGenGenerator) w.getGenerator()).shaper(w);
                int ox = p.getLocation().getBlockX(), oz = p.getLocation().getBlockZ();
                for (int r = 0; r <= 5000; r += 64) {
                    int n = Math.max(1, r / 32);
                    for (int i = 0; i < n; i++) {
                        double a = i * Math.PI * 2 / n;
                        int x = ox + (int) Math.round(Math.cos(a) * r), z = oz + (int) Math.round(Math.sin(a) * r);
                        if (sh.biomeAt(x, z) == target) {
                            TerrainShaper.Column c = new TerrainShaper.Column();
                            sh.sample(x, z, c);
                            int y = Math.max(c.height, TerrainShaper.SEA_LEVEL) + 1;
                            p.teleport(new Location(w, x + 0.5, y, z + 0.5));
                            msg(sender, "Teleported to " + ChatColor.YELLOW + target.name + ChatColor.WHITE + " at " + x + ", " + z);
                            return true;
                        }
                    }
                }
                msg(sender, "Couldn't find " + target.name + " within 5000 blocks.");
                return true;
            }
            case "list": {
                List<String> names = new ArrayList<>();
                for (World w : Bukkit.getWorlds()) {
                    if (w.getGenerator() instanceof TerraGenGenerator) names.add(w.getName());
                }
                msg(sender, names.isEmpty() ? "No TerraGen worlds loaded." : "TerraGen worlds: " + String.join(", ", names));
                return true;
            }
            default:
                help(sender);
                return true;
        }
    }

    private void help(CommandSender s) {
        msg(s, "Commands:");
        s.sendMessage(ChatColor.GRAY + "  /terrain create <name> [seed]" + ChatColor.WHITE + " - new custom-terrain world");
        s.sendMessage(ChatColor.GRAY + "  /terrain tp <world>" + ChatColor.WHITE + " - teleport to a world's spawn");
        s.sendMessage(ChatColor.GRAY + "  /terrain biome" + ChatColor.WHITE + " - show the biome you're standing in");
        s.sendMessage(ChatColor.GRAY + "  /terrain biomes" + ChatColor.WHITE + " - list all 50 biomes");
        s.sendMessage(ChatColor.GRAY + "  /terrain find <biome>" + ChatColor.WHITE + " - teleport to the nearest one");
        s.sendMessage(ChatColor.GRAY + "  /terrain list" + ChatColor.WHITE + " - list TerraGen worlds");
    }
}
