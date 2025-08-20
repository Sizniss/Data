package kr.sizniss.data.record.event;

import org.bukkit.OfflinePlayer;

public class SubtractRecordEvent extends ChangeRecordEvent {

    private int value;


    public SubtractRecordEvent(OfflinePlayer player, String record, int currentValue, int value) {
        super(player, record, currentValue, currentValue - value);
        this.value = value;
    }


    public int getValue() {
        return value;
    }
    public void setValue(int value) {
        this.value = value;
    }

}

