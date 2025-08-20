package kr.sizniss.data.codi.event;

import org.bukkit.OfflinePlayer;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class ChangeColorEvent extends Event implements Cancellable {

    private static final HandlerList handlers = new HandlerList();

    private boolean cancelled;

    private OfflinePlayer player;
    private String part;
    private String color;
    private boolean currentValue;
    private boolean newValue;


    public ChangeColorEvent(OfflinePlayer player, String part, String color, boolean currentValue, boolean newValue) {
        this.player = player;
        this.part = part;
        this.color = color;
        this.currentValue = currentValue;
        this.newValue = newValue;
    }


    public OfflinePlayer getPlayer() {
        return player;
    }
    public void setPlayer(OfflinePlayer player) {
        this.player = player;
    }

    public String getPart() {
        return part;
    }
    public void setPart(String part) {
        this.part = part;
    }

    public String getColor() {
        return color;
    }
    public void setColor(String color) {
        this.color = color;
    }

    public boolean isCurrentValue() {
        return currentValue;
    }
    public void setCurrentValue(boolean currentValue) {
        this.currentValue = currentValue;
    }

    public boolean isNewValue() {
        return newValue;
    }
    public void setNewValue(boolean newValue) {
        this.newValue = newValue;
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