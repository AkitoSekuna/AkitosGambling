package com.akito_sekuna.gambling.listeners;

import com.akito_sekuna.gambling.Main;
import com.akito_sekuna.gambling.roulette.RouletteMenu;
import com.akito_sekuna.gambling.roulette.RouletteWheel;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class RouletteListener implements Listener {

    private final Main plugin;
    private final Map<UUID, Long> cooldowns = new HashMap<>();

    public RouletteListener(Main plugin) { this.plugin = plugin; }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (!event.getView().title().equals(RouletteMenu.TITLE)) return;

        event.setCancelled(true);
        if (RouletteMenu.isSpinning(player.getUniqueId())) return; // the bet is locked until the spin ends
        ItemStack clicked = event.getCurrentItem();
        if (clicked == null) return;

        int slot = event.getRawSlot();

        if (slot == 20) { RouletteMenu.cycleBetType(player, event.getView().getTopInventory(), plugin); return; }
        if (slot == 29) { RouletteMenu.adjustBet(player, event.getView().getTopInventory(), true, plugin); return; }
        if (slot == 33) { RouletteMenu.adjustBet(player, event.getView().getTopInventory(), false, plugin); return; }

        if (slot == 24) {
            UUID uuid = player.getUniqueId();
            long now = System.currentTimeMillis();
            long cooldownMs = (long) plugin.getConfigManager().getRouletteCooldown() * 1000L;
            if (cooldowns.containsKey(uuid) && now - cooldowns.get(uuid) < cooldownMs) {
                long remaining = (cooldownMs - (now - cooldowns.get(uuid))) / 1000L + 1L;
                player.sendActionBar(Component.text()
                        .append(Component.text("Wait ", NamedTextColor.RED))
                        .append(Component.text(remaining + "s", NamedTextColor.WHITE))
                        .append(Component.text(" before spinning again!", NamedTextColor.RED))
                        .build());
                return;
            }
            cooldowns.put(uuid, now);
            RouletteMenu.spin(player, event.getView().getTopInventory(), plugin);
            return;
        }

        for (int i = 0; i < RouletteMenu.WHEEL_SLOTS.length; ++i) {
            if (slot == RouletteMenu.WHEEL_SLOTS[i]) {
                int number = RouletteWheel.WHEEL.get(i).number();
                RouletteMenu.setBetNumber(player, event.getView().getTopInventory(), number, plugin);
                return;
            }
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (!(event.getPlayer() instanceof Player player)) return;
        if (!event.getView().title().equals(RouletteMenu.TITLE)) return;
        cooldowns.remove(player.getUniqueId());
    }

    /**
     * Refunds the wager if the player disconnects mid-spin: the spin has no result then.
     * Closing the menu is different, the spin goes on and is paid out as usual.
     */
    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        UUID uuid = event.getPlayer().getUniqueId();
        RouletteMenu.refundActiveSpin(uuid, plugin);
        RouletteMenu.clearAll(uuid);
        cooldowns.remove(uuid);
    }
}
