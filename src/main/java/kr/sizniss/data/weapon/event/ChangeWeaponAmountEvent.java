package kr.sizniss.data.weapon.event;

import org.bukkit.OfflinePlayer;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class ChangeWeaponAmountEvent extends Event implements Cancellable {

    private static final HandlerList handlers = new HandlerList();

    private boolean cancelled;

    private OfflinePlayer player;
    private String weapon;
    private int currentAmount;
    private int newAmount;


    public ChangeWeaponAmountEvent(OfflinePlayer player, String weapon, int currentAmount, int newAmount) {
        this.player = player;
        this.weapon = weapon;
        this.currentAmount = currentAmount;
        this.newAmount = newAmount;
    }


    public OfflinePlayer getPlayer() {
        return player;
    }
    public void setPlayer(OfflinePlayer player) {
        this.player = player;
    }

    public String getWeapon() {
        return weapon;
    }
    public void setWeapon(String weapon) {
        this.weapon = weapon;
    }

    public int getCurrentAmount() {
        return currentAmount;
    }
    public void setCurrentAmount(int currentAmount) {
        this.currentAmount = currentAmount;
    }

    public int getNewAmount() {
        return newAmount;
    }
    public void setNewAmount(int value) {
        this.newAmount = value;
    }

    public boolean isCancelled() {
        return cancelled;
    }
    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
    }

    public HandlerList getHandlers() {
        return handlers;
    }
    public static HandlerList getHandlerList() {
        return handlers;
    }

}