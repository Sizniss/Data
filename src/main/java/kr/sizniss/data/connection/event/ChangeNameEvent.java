package kr.sizniss.data.connection.event;

import org.bukkit.OfflinePlayer;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class ChangeNameEvent extends Event {

    private static final HandlerList handlers = new HandlerList();

    private OfflinePlayer player;
    private String prevName;
    private String newName;


    public ChangeNameEvent(OfflinePlayer player, String prevName, String newName) {
        this.player = player;
        this.prevName = prevName;
        this.newName = newName;
    }


    public OfflinePlayer getPlayer() {
        return player;
    }

    public String getPrevName() {
        return prevName;
    }

    public String getNewName() {
        return newName;
    }

    public HandlerList getHandlers() {
        return handlers;
    }
    public static HandlerList getHandlerList() {
        return handlers;
    }

}