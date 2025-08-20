package kr.sizniss.data.money.event;

import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class ViewDonationEvent extends Event implements Cancellable {

    private static final HandlerList handlers = new HandlerList();

    private boolean cancelled;

    private CommandSender viewer;
    private OfflinePlayer target;


    public ViewDonationEvent(CommandSender viewer, OfflinePlayer target) {
        this.viewer = viewer;
        this.target = target;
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
