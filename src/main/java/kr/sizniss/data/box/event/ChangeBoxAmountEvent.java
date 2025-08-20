package kr.sizniss.data.box.event;

import org.bukkit.OfflinePlayer;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class ChangeBoxAmountEvent extends Event implements Cancellable {

    private static final HandlerList handlers = new HandlerList();

    private boolean cancelled;

    private OfflinePlayer player;
    private String box;
    private int currentAmount;
    private int newAmount;


    public ChangeBoxAmountEvent(OfflinePlayer player, String box, int currentAmount, int newAmount) {
        this.player = player;
        this.box = box;
        this.currentAmount = currentAmount;
        this.newAmount = newAmount;
    }


    public OfflinePlayer getPlayer() {
        return player;
    }
    public void setPlayer(OfflinePlayer player) {
        this.player = player;
    }

    public String getBox() {
        return box;
    }
    public void setBox(String box) {
        this.box = box;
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