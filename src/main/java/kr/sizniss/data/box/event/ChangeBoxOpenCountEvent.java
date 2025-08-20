package kr.sizniss.data.box.event;

import org.bukkit.OfflinePlayer;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class ChangeBoxOpenCountEvent extends Event implements Cancellable {

    private static final HandlerList handlers = new HandlerList();

    private boolean cancelled;

    private OfflinePlayer player;
    private String box;
    private int currentOpenCount;
    private int newOpenCount;


    public ChangeBoxOpenCountEvent(OfflinePlayer player, String box, int currentOpenCount, int newOpenCount) {
        this.player = player;
        this.box = box;
        this.currentOpenCount = currentOpenCount;
        this.newOpenCount = newOpenCount;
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

    public int getCurrentOpenCount() {
        return currentOpenCount;
    }
    public void setCurrentOpenCount(int currentOpenCount) {
        this.currentOpenCount = currentOpenCount;
    }

    public int getNewOpenCount() {
        return newOpenCount;
    }
    public void setNewOpenCount(int value) {
        this.newOpenCount = value;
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