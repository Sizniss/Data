package kr.sizniss.data.record.event;

import org.bukkit.OfflinePlayer;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class ChangeRecordEvent extends Event implements Cancellable {

    private static final HandlerList handlers = new HandlerList();

    private boolean cancelled;

    private OfflinePlayer player;
    private String record;
    private int currentValue;
    private int newValue;


    public ChangeRecordEvent(OfflinePlayer player, String record, int currentValue, int newValue) {
        this.player = player;
        this.record = record;
        this.currentValue = currentValue;
        this.newValue = newValue;
    }


    public OfflinePlayer getPlayer() {
        return player;
    }
    public void setPlayer(OfflinePlayer player) {
        this.player = player;
    }

    public String getRecord() {
        return record;
    }
    public void setRecord(String record) {
        this.record = record;
    }

    public int getCurrentValue() {
        return currentValue;
    }
    public void setCurrentValue(int currentValue) {
        this.currentValue = currentValue;
    }

    public int getNewValue() {
        return newValue;
    }
    public void setNewValue(int value) {
        this.newValue = value;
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