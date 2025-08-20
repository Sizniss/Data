package kr.sizniss.data.record;

import com.google.gson.JsonObject;
import kr.sizniss.data.record.event.AddRecordEvent;
import kr.sizniss.data.record.event.ChangeRecordEvent;
import kr.sizniss.data.record.event.SubtractRecordEvent;
import kr.sizniss.data.record.event.ViewRecordEvent;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

import static kr.sizniss.data.Data.*;
import static kr.sizniss.data.Data.logger;

public class Record {

    private ArrayList<String> records;

    private final String serverTitle = config.getServerTitle();


    public Record() {

        records = new ArrayList<String>();
        records.add("Win");
        records.add("Lose");
        records.add("Escape");
        records.add("Kill");
        records.add("Cure");
        records.add("Death");

    }


    // record 명령어 입력
    public boolean RecordCommand(CommandSender sender, Command command, String label, String[] args) {

        // 'data.record.user' 권한이 없을 경우
        if (!sender.hasPermission("data.record.user")) {
            sender.sendMessage(serverTitle + " §f§l해당 명령어를 사용할 권한이 없습니다!");
            return false;
        }

        OfflinePlayer target;

        // 'data.record.op' 권한이 있을 경우
        if (sender.hasPermission("data.record.op")) {

            if (args.length > 0) {

                target = Bukkit.getOfflinePlayer(args[0]);

                // 대상이 서버에 접속한 이력이 없는 경우
                if (!target.hasPlayedBefore() && !target.isOnline()) {
                    sender.sendMessage(serverTitle + " §f§l'§6" + args[0] + "§f§l' 플레이어를 찾을 수 없습니다!");
                    return false;
                }

            }

            else {

                // 입력자가 플레이어가 아닐 경우
                if (!(sender instanceof Player)) {
                    sender.sendMessage(serverTitle + " §f§l플레이어만 입력 가능한 명령어입니다!");
                    return false;
                }

                target = ((Player) sender).getPlayer();

            }

        }

        else {

            target = ((Player) sender).getPlayer();

        }

        HashMap<String, Integer> recordMap = viewRecord(sender, target); // 플레이어 기록 조회

        sender.sendMessage("");
        sender.sendMessage(" " + serverTitle);
        sender.sendMessage(" §fUUID: §7" + target.getUniqueId());
        sender.sendMessage(" §fName: §6" + target.getName());
        sender.sendMessage(" §fRecord: {");

        int index = 0;
        int lastIndex = records.size();
        for (String record : records) {
            index++;
            boolean isLast = index == lastIndex;
            sender.sendMessage("  §f" + record + ": §7" + new DecimalFormat("###,###").format(recordMap.get(record)) + (isLast ? "§f" : "§f,"));
        }

        sender.sendMessage(" §f}");

        return false;

    }

    // record 명령어 탭 완성
    public List<String> RecordTabComplete(CommandSender sender, Command command, String label, String[] args) {

        List<String> tabList = null;

        // 'data.record.op' 권한이 없을 경우
        if (!sender.hasPermission("data.record.op")) {
            return null;
        }

        if (args.length == 1) {

            tabList = new ArrayList<String>();

            for (Player player : Bukkit.getOnlinePlayers()) {
                tabList.add(player.getName());
            }

            return tabList;

        }

        return null;

    }


    public JsonObject getRecord(OfflinePlayer player) {

        // 데이터가 없을 경우
        if (plugin.getPlayer(player).get("Record") == null) {

            // 데이터 생성
            JsonObject jsonObject = new JsonObject();
            for (String record : records) {
                jsonObject.addProperty(record, 0);
            }
            plugin.getPlayer(player).add("Record", jsonObject);

            plugin.SaveData(player); // 데이터 저장
        }

        return plugin.getPlayer(player).get("Record").getAsJsonObject();

    }
    public void setRecord(OfflinePlayer player, JsonObject jsonObject) {
        plugin.getPlayer(player).add("Record", jsonObject); // 데이터 변경
        plugin.SaveData(player); // 데이터 저장
    }
    public void removeRecord(OfflinePlayer player) {
        plugin.getPlayer(player).add("Record", null); // 데이터 제거
        plugin.SaveData(player); // 데이터 저장
    }

    public int getRecord(OfflinePlayer player, String record) {

        // 존재하지 않는 기록일 경우
        if (!records.contains(record)) {
            return 0;
        }

        // 데이터가 없을 경우
        if (getRecord(player).get(record) == null) {
            getRecord(player).addProperty(record, 0); // 데이터 생성
            plugin.SaveData(player); // 데이터 저장
        }

        return getRecord(player).get(record).getAsInt();

    }
    public void setRecord(OfflinePlayer player, String record, int value) {
        setRecord(null, player, record, value);
    }
    public void setRecord(CommandSender commander, OfflinePlayer player, String record, int value) {

        int currentValue = getRecord(player, record);

        ChangeRecordEvent changeRecordEvent = new ChangeRecordEvent(player, record, currentValue, value);
        Bukkit.getPluginManager().callEvent(changeRecordEvent);

        if (!changeRecordEvent.isCancelled()) {

            OfflinePlayer eventPlayer = changeRecordEvent.getPlayer();
            String eventRecord = changeRecordEvent.getRecord();
            int eventNewValue = changeRecordEvent.getNewValue();

            getRecord(eventPlayer).addProperty(eventRecord, eventNewValue); // 데이터 변경
            plugin.SaveData(eventPlayer); // 데이터 저장
            SetRecordLog(commander, eventPlayer, eventRecord, eventNewValue); // 로그 기록

        }

    }
    public void addRecord(OfflinePlayer player, String record, int value) {
        addRecord(null, player, record, value);
    }
    public void addRecord(CommandSender commander, OfflinePlayer player, String record, int value) {

        int currentValue = getRecord(player, record);

        AddRecordEvent addRecordEvent = new AddRecordEvent(player, record, currentValue, value);
        Bukkit.getPluginManager().callEvent(addRecordEvent);

        if (!addRecordEvent.isCancelled()) {

            OfflinePlayer eventPlayer = addRecordEvent.getPlayer();
            String eventRecord = addRecordEvent.getRecord();
            int eventNewValue = addRecordEvent.getNewValue();
            int eventValue = addRecordEvent.getValue();

            getRecord(eventPlayer).addProperty(eventRecord, eventNewValue); // 데이터 변경
            plugin.SaveData(eventPlayer); // 데이터 저장
            AddRecordLog(commander, eventPlayer, eventRecord, eventValue); // 로그 기록

        }

    }
    public void subtractRecord(OfflinePlayer player, String record, int value) {
        subtractRecord(null, player, record, value);
    }
    public void subtractRecord(CommandSender commander, OfflinePlayer player, String record, int value) {

        int currentValue = getRecord(player, record);

        SubtractRecordEvent subtractRecordEvent = new SubtractRecordEvent(player, record, currentValue, value);
        Bukkit.getPluginManager().callEvent(subtractRecordEvent);

        if(!subtractRecordEvent.isCancelled()) {

            OfflinePlayer eventPlayer = subtractRecordEvent.getPlayer();
            String eventRecord = subtractRecordEvent.getRecord();
            int eventNewValue = subtractRecordEvent.getNewValue();
            int eventValue = subtractRecordEvent.getValue();

            getRecord(eventPlayer).addProperty(eventRecord, eventNewValue); // 데이터 변경
            plugin.SaveData(eventPlayer); // 데이터 저장
            SubtractRecordLog(commander, eventPlayer, eventRecord, eventValue); // 로그 기록

        }

    }

    public HashMap<String, Integer> viewRecord(OfflinePlayer target) {
        return viewRecord(null, target);
    }
    public HashMap<String, Integer> viewRecord(CommandSender viewer, OfflinePlayer target) {

        HashMap<String, Integer> recordMap = new HashMap<String, Integer>();

        for (String record : records) {
            recordMap.put(record, getRecord(target, record));
        }

        ViewRecordEvent viewRecordEvent = new ViewRecordEvent(viewer, target, recordMap);
        Bukkit.getPluginManager().callEvent(viewRecordEvent);

        if (!viewRecordEvent.isCancelled()) {

            CommandSender eventViewer = viewRecordEvent.getViewer();
            OfflinePlayer eventTarget = viewRecordEvent.getTarget();
            HashMap<String, Integer> eventRecordMap = viewRecordEvent.getRecordMap();

            ViewRecordLog(eventViewer, eventTarget); // 로그 기록

            return eventRecordMap;

        }

        return null;

    }


    public void ViewRecordLog(CommandSender viewer, OfflinePlayer target) {
        String viewerName = viewer != null ? viewer.getName() : "CONSOLE";
        logger.Log(viewerName + ": View " + target.getName() + "'s record");
    }

    public void SetRecordLog(CommandSender commander, OfflinePlayer target, String record, int value) {
        String commanderName = commander != null ? commander.getName() : "CONSOLE";
        logger.Log(commanderName + ": Set " + target.getName() + "'s " + record + " to " + new DecimalFormat("###,###").format(value));
    }
    public void AddRecordLog(CommandSender commander, OfflinePlayer target, String record, int value) {
        String commanderName = commander != null ? commander.getName() : "CONSOLE";
        logger.Log(commanderName + ": Add " + new DecimalFormat("###,###").format(value) + " to " + target.getName() + "'s " + record);
    }
    public void SubtractRecordLog(CommandSender commander, OfflinePlayer target, String record, int value) {
        String commanderName = commander != null ? commander.getName() : "CONSOLE";
        logger.Log(commanderName + ": Subtract " + new DecimalFormat("###,###").format(value) + " from " + target.getName() + "'s " + record);
    }

}
