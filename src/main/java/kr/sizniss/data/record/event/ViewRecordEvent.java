package kr.sizniss.data.record.event;

import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import java.util.HashMap;

public class ViewRecordEvent extends Event implements Cancellable {

    private static final HandlerList handlers = new HandlerList();

    private boolean cancelled;

    private CommandSender viewer;
    private OfflinePlayer target;
    private HashMap<String, Integer> recordMap;


    public ViewRecordEvent(CommandSender viewer, OfflinePlayer target, HashMap<String, Integer> recordMap) {
        this.viewer = viewer;
        this.target = target;
        this.recordMap = recordMap;
    }


    public CommandSender getViewer() {
        return viewer;
    }
    public void setViewer(CommandSender viewer) {
        this.viewer = viewer;
    }

    public OfflinePlayer getTarget() {
        return target;
    }
    public void setTarget(OfflinePlayer target) {
        this.target = target;
    }

    public HashMap<String, Integer> getRecordMap() {
        return recordMap;
    }
    public void setRecordMap(HashMap<String, Integer> recordMap) {
        this.recordMap = recordMap;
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
