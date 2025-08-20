package kr.sizniss.data.money.event;

import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

import java.util.HashMap;

public class ViewMoneyEvent extends Event implements Cancellable {

    private static final HandlerList handlers = new HandlerList();

    private boolean cancelled;

    private CommandSender viewer;
    private OfflinePlayer target;
    private HashMap<String, Integer> moneyMap;


    public ViewMoneyEvent(CommandSender viewer, OfflinePlayer target, HashMap<String, Integer> moneyMap) {
        this.viewer = viewer;
        this.target = target;
        this.moneyMap = moneyMap;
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

    public HashMap<String, Integer> getMoneyMap() {
        return moneyMap;
    }
    public void setMoneyMap(HashMap<String, Integer> moneyMap) {
        this.moneyMap = moneyMap;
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
