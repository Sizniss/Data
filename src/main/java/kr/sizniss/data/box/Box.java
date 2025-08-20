package kr.sizniss.data.box;

import com.google.gson.JsonObject;
import kr.sizniss.data.box.event.*;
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

public class Box {

    private ArrayList<String> boxes;

    private final String serverTitle = config.getServerTitle();


    public Box() {

        boxes = new ArrayList<String>();

        boxes.add("Minelist Box");

        boxes.add("Gold Box");
        boxes.add("Diamond Box");
        boxes.add("Emerald Box");

        boxes.add("Flame Weapon Box");
        boxes.add("Freeze Weapon Box");
        boxes.add("Skull Weapon Box");
        boxes.add("Silver Weapon Box");
        boxes.add("Venom Weapon Box");
        boxes.add("Plasma Weapon Box");
        boxes.add("Photon Weapon Box");
        boxes.add("Wing Weapon Box");
        boxes.add("Gravity Weapon Box");
        boxes.add("Magnetic Weapon Box");

    }


    // box 명령어 입력
    public boolean BoxCommand(CommandSender sender, Command command, String label, String[] args) {

        // 'data.box.user' 권한이 없을 경우
        if (!sender.hasPermission("data.box.user")) {
            SendCommandMessage(sender, false, false, null);
            return false;
        }

        if (args.length > 0) {

            if (args[0].equalsIgnoreCase("admin")) {

                // 'data.box.admin' 권한이 없을 경우
                if (!sender.hasPermission("data.box.admin")) {
                    SendCommandMessage(sender, false, false, null);
                    return false;
                }

                if (args.length > 1) {

                    if (args[1].equalsIgnoreCase("view")) {

                        if (args.length > 2) {

                            OfflinePlayer target = Bukkit.getOfflinePlayer(args[2]);

                            // 대상이 서버에 접속한 이력이 없는 경우
                            if (!target.hasPlayedBefore() && !target.isOnline()) {
                                sender.sendMessage(serverTitle + " §f§l'§6" + args[2] + "§f§l' 플레이어를 찾을 수 없습니다!");
                                return false;
                            }

                            HashMap<String, Integer> amountMap = viewBoxAmount(sender, target); // 플레이어 상자 개수 조회
                            HashMap<String, Integer> openCountMap = viewBoxOpenCount(sender, target); // 플레이어 상자 개봉 횟수 조회

                            sender.sendMessage("");
                            sender.sendMessage(" " + serverTitle);
                            sender.sendMessage(" §fUUID: §7" + target.getUniqueId());
                            sender.sendMessage(" §fName: §6" + target.getName());
                            sender.sendMessage(" §fBox: {");

                            int index = 0;
                            int lastIndex = boxes.size();
                            for (String box : boxes) {
                                index++;
                                boolean isLast = index == lastIndex;
                                sender.sendMessage("  §f" + box + ": {");
                                sender.sendMessage("   §fAmount: §7" + new DecimalFormat("###,###").format(amountMap.get(box)) + "§f,");
                                sender.sendMessage("   §fOpenCount: §7" + new DecimalFormat("###,###").format(openCountMap.get(box)));
                                sender.sendMessage("  §f}" + (isLast ? "§f" : "§f,"));
                            }

                            sender.sendMessage(" §f}");

                        }

                        else {

                            sender.sendMessage("");
                            sender.sendMessage(" " + serverTitle);
                            SendCommandMessage(sender, true, false, "view");

                        }

                    }

                    else if (args[1].equalsIgnoreCase("set")) {

                        if (args.length > 2) {

                            OfflinePlayer target = Bukkit.getOfflinePlayer(args[2]);

                            // 대상이 서버에 접속한 이력이 없는 경우
                            if (!target.hasPlayedBefore() && !target.isOnline()) {
                                sender.sendMessage(serverTitle + " §f§l'§6" + args[2] + "§f§l' 플레이어를 찾을 수 없습니다!");
                                return false;
                            }

                            if (args.length > 3) {

                                String box = args[3].replace("_", " ");

                                // 존재하는 상자가 아닐 경우
                                if (!boxes.contains(box)) {
                                    sender.sendMessage(serverTitle + " §f§l'§e" + box + "§f§l'은(는) 존재하지 않습니다!");
                                    return false;
                                }

                                if (args.length > 4) {

                                    // 액수 값이 정수형이 아닐 경우
                                    if (!args[4].chars().allMatch(Character::isDigit)) {
                                        sender.sendMessage(serverTitle + " §f§l올바르지 않은 값(§e" + args[4] + "§f§l)을 입력하셨습니다!");
                                        return false;
                                    }

                                    int amount = Integer.parseInt(args[4]);

                                    int prevAmount = getBoxAmount(target, box);
                                    setBoxAmount(sender, target, box, amount); // 상자 개수 설정
                                    int newAmount = getBoxAmount(target, box);

                                    sender.sendMessage("");
                                    sender.sendMessage(" " + serverTitle);
                                    sender.sendMessage(" §fUUID: §7" + target.getUniqueId());
                                    sender.sendMessage(" §fName: §6" + target.getName());
                                    sender.sendMessage(" §fBox: {");
                                    sender.sendMessage("  §f" + box + ": {");
                                    sender.sendMessage("   §fAmount: §7" + new DecimalFormat("###,###").format(prevAmount) + " §f→ §a" + new DecimalFormat("###,###").format(newAmount));
                                    sender.sendMessage("  §f}");
                                    sender.sendMessage(" §f}");

                                }

                                else {

                                    sender.sendMessage("");
                                    sender.sendMessage(" " + serverTitle);
                                    SendCommandMessage(sender, true, false, "set");

                                }

                            }

                            else {

                                sender.sendMessage("");
                                sender.sendMessage(" " + serverTitle);
                                SendCommandMessage(sender, true, false, "set");

                            }

                        }

                        else {

                            sender.sendMessage("");
                            sender.sendMessage(" " + serverTitle);
                            SendCommandMessage(sender, true, false, "set");

                        }

                    }

                    else if (args[1].equalsIgnoreCase("add")) {

                        if (args.length > 2) {

                            OfflinePlayer target = Bukkit.getOfflinePlayer(args[2]);

                            // 대상이 서버에 접속한 이력이 없는 경우
                            if (!target.hasPlayedBefore() && !target.isOnline()) {
                                sender.sendMessage(serverTitle + " §f§l'§6" + args[2] + "§f§l' 플레이어를 찾을 수 없습니다!");
                                return false;
                            }

                            if (args.length > 3) {

                                String box = args[3].replace("_", " ");

                                // 존재하는 상자가 아닐 경우
                                if (!boxes.contains(box)) {
                                    sender.sendMessage(serverTitle + " §f§l'§e" + box + "§f§l'은(는) 존재하지 않습니다!");
                                    return false;
                                }

                                if (args.length > 4) {

                                    // 액수 값이 정수형이 아닐 경우
                                    if (!args[4].chars().allMatch(Character::isDigit)) {
                                        sender.sendMessage(serverTitle + " §f§l올바르지 않은 값(§e" + args[4] + "§f§l)을 입력하셨습니다!");
                                        return false;
                                    }

                                    int amount = Integer.parseInt(args[4]);

                                    int prevAmount = getBoxAmount(target, box);
                                    addBoxAmount(sender, target, box, amount); // 상자 개수 설정
                                    int newAmount = getBoxAmount(target, box);

                                    sender.sendMessage("");
                                    sender.sendMessage(" " + serverTitle);
                                    sender.sendMessage(" §fUUID: §7" + target.getUniqueId());
                                    sender.sendMessage(" §fName: §6" + target.getName());
                                    sender.sendMessage(" §fBox: {");
                                    sender.sendMessage("  §f" + box + ": {");
                                    sender.sendMessage("   §fAmount: §7" + new DecimalFormat("###,###").format(prevAmount) + " §f→ §7" + new DecimalFormat("###,###").format(newAmount) + " §f(§a+" + new DecimalFormat("###,###").format(amount) + "§f)");
                                    sender.sendMessage("  §f}");
                                    sender.sendMessage(" §f}");

                                }

                                else {

                                    sender.sendMessage("");
                                    sender.sendMessage(" " + serverTitle);
                                    SendCommandMessage(sender, true, false, "add");

                                }

                            }

                            else {

                                sender.sendMessage("");
                                sender.sendMessage(" " + serverTitle);
                                SendCommandMessage(sender, true, false, "add");

                            }

                        }

                        else {

                            sender.sendMessage("");
                            sender.sendMessage(" " + serverTitle);
                            SendCommandMessage(sender, true, false, "add");

                        }

                    }

                    else if (args[1].equalsIgnoreCase("subtract")) {

                        if (args.length > 2) {

                            OfflinePlayer target = Bukkit.getOfflinePlayer(args[2]);

                            // 대상이 서버에 접속한 이력이 없는 경우
                            if (!target.hasPlayedBefore() && !target.isOnline()) {
                                sender.sendMessage(serverTitle + " §f§l'§6" + args[2] + "§f§l' 플레이어를 찾을 수 없습니다!");
                                return false;
                            }

                            if (args.length > 3) {

                                String box = args[3].replace("_", " ");

                                // 존재하는 상자가 아닐 경우
                                if (!boxes.contains(box)) {
                                    sender.sendMessage(serverTitle + " §f§l'§e" + box + "§f§l'은(는) 존재하지 않습니다!");
                                    return false;
                                }

                                if (args.length > 4) {

                                    // 액수 값이 정수형이 아닐 경우
                                    if (!args[4].chars().allMatch(Character::isDigit)) {
                                        sender.sendMessage(serverTitle + " §f§l올바르지 않은 값(§e" + args[4] + "§f§l)을 입력하셨습니다!");
                                        return false;
                                    }

                                    int amount = Integer.parseInt(args[4]);

                                    int prevAmount = getBoxAmount(target, box);
                                    subtractBoxAmount(sender, target, box, amount); // 상자 개수 설정
                                    int newAmount = getBoxAmount(target, box);

                                    sender.sendMessage("");
                                    sender.sendMessage(" " + serverTitle);
                                    sender.sendMessage(" §fUUID: §7" + target.getUniqueId());
                                    sender.sendMessage(" §fName: §6" + target.getName());
                                    sender.sendMessage(" §fBox: {");
                                    sender.sendMessage("  §f" + box + ": {");
                                    sender.sendMessage("   §fAmount: §7" + new DecimalFormat("###,###").format(prevAmount) + " §f→ §7" + new DecimalFormat("###,###").format(newAmount) + " §f(§c-" + new DecimalFormat("###,###").format(amount) + "§f)");
                                    sender.sendMessage("  §f}");
                                    sender.sendMessage(" §f}");

                                }

                                else {

                                    sender.sendMessage("");
                                    sender.sendMessage(" " + serverTitle);
                                    SendCommandMessage(sender, true, false, "subtract");

                                }

                            }

                            else {

                                sender.sendMessage("");
                                sender.sendMessage(" " + serverTitle);
                                SendCommandMessage(sender, true, false, "subtract");

                            }

                        }

                        else {

                            sender.sendMessage("");
                            sender.sendMessage(" " + serverTitle);
                            SendCommandMessage(sender, true, false, "subtract");

                        }

                    }

                    else {

                        sender.sendMessage("");
                        sender.sendMessage(" " + serverTitle);
                        SendCommandMessage(sender, true, false, null);

                    }

                }

                else {

                    sender.sendMessage("");
                    sender.sendMessage(" " + serverTitle);
                    SendCommandMessage(sender, true, false, null);

                }

            }

            else if (args[0].equalsIgnoreCase("view")) {

                // 입력자가 플레이어가 아닐 경우
                if (!(sender instanceof Player)) {
                    sender.sendMessage(serverTitle + " §f§l플레이어만 입력 가능한 명령어입니다!");
                    return false;
                }

                OfflinePlayer target = ((Player) sender).getPlayer();

                HashMap<String, Integer> amountMap = viewBoxAmount(sender, target); // 플레이어 상자 개수 조회
                HashMap<String, Integer> openCountMap = viewBoxOpenCount(sender, target); // 플레이어 상자 개봉 횟수 조회

                sender.sendMessage("");
                sender.sendMessage(" " + serverTitle);
                sender.sendMessage(" §fUUID: §7" + target.getUniqueId());
                sender.sendMessage(" §fName: §6" + target.getName());
                sender.sendMessage(" §fBox: {");

                int index = 0;
                int lastIndex = boxes.size();
                for (String box : boxes) {
                    index++;
                    boolean isLast = index == lastIndex;
                    sender.sendMessage("  §f" + box + ": {");
                    sender.sendMessage("   §fAmount: §7" + new DecimalFormat("###,###").format(amountMap.get(box)) + "§f,");
                    sender.sendMessage("   §fOpenCount: §7" + new DecimalFormat("###,###").format(openCountMap.get(box)));
                    sender.sendMessage("  §f}" + (isLast ? "§f" : "§f,"));
                }

                sender.sendMessage(" §f}");

            }

            else if (args[0].equalsIgnoreCase("send")) {

                // 입력자가 플레이어가 아닐 경우
                if (!(sender instanceof Player)) {
                    sender.sendMessage(serverTitle + " §f§l플레이어만 입력 가능한 명령어입니다!");
                    return false;
                }

                OfflinePlayer sSender = ((Player) sender).getPlayer();

                if (args.length > 1) {

                    OfflinePlayer sReceiver = Bukkit.getOfflinePlayer(args[1]);

                    // 수신자가 서버에 접속한 이력이 없을 경우
                    if (!sReceiver.hasPlayedBefore() && !sReceiver.isOnline()) {
                        sender.sendMessage(serverTitle + " §f§l'§6" + args[1] + "§f§l' 플레이어를 찾을 수 없습니다!");
                        return false;
                    }

                    // 송신자와 수신자가 같을 경우
                    if (sSender == sReceiver) {
                        sender.sendMessage(serverTitle + " §f§l자기 자신에게는 전송할 수 없습니다!");
                        return false;
                    }

                    if (args.length > 2) {

                        String box = args[2].replace("_", " ");

                        // 존재하는 상자가 아닐 경우
                        if (!boxes.contains(box)) {
                            sender.sendMessage(serverTitle + " §f§l'§e" + box + "§f§l'은(는) 존재하지 않습니다!");
                            return false;
                        }

                        if (args.length > 3) {

                            // 액수 값이 정수형이 아닐 경우
                            if (!args[3].chars().allMatch(Character::isDigit)) {
                                sender.sendMessage(serverTitle + " §f§l올바르지 않은 값(§e" + args[3] + "§f§l)을 입력하셨습니다!");
                                return false;
                            }

                            int amount = Integer.parseInt(args[3]);

                            boolean sendSuccess = sendBoxAmount(sender, sSender, sReceiver, box, amount);
                            if (sendSuccess) { // 전송에 성공한 경우
                                sender.sendMessage(serverTitle + " §f§l'§6" + sReceiver.getName() + "§f§l' 플레이어에게 §e" + box + "§f§l(을)를 §e" + new DecimalFormat("###,###").format(amount) + "§f§l개 전송하였습니다.");
                            }
                            else { // 전송에 실패한 경우
                                sender.sendMessage(serverTitle + " §f§l수량이 부족합니다!");
                            }

                        }

                        else {

                            sender.sendMessage("");
                            sender.sendMessage(" " + serverTitle);
                            SendCommandMessage(sender, false, true, "send");

                        }

                    }

                    else {

                        sender.sendMessage("");
                        sender.sendMessage(" " + serverTitle);
                        SendCommandMessage(sender, false, true, "send");

                    }

                }

                else {

                    sender.sendMessage("");
                    sender.sendMessage(" " + serverTitle);
                    SendCommandMessage(sender, false, true, "send");

                }

            }

            else {

                sender.sendMessage("");
                sender.sendMessage(" " + serverTitle);

                // 'data.box.admin' 권한이 있을 경우
                if (sender.hasPermission("data.box.admin")) {
                    SendCommandMessage(sender, true, false, null);
                }

                SendCommandMessage(sender, false, true, null);

            }

        }

        else {

            sender.sendMessage("");
            sender.sendMessage(" " + serverTitle);

            // 'data.box.admin' 권한이 있을 경우
            if (sender.hasPermission("data.box.admin")) {
                SendCommandMessage(sender, true, false, null);
            }

            SendCommandMessage(sender, false, true, null);

        }

        return false;

    }

    // box 명령어 탭 완성
    public List<String> BoxTabComplete(CommandSender sender, Command command, String label, String[] args) {

        List<String> tabList = null;

        // 'data.box.user' 권한이 없을 경우
        if (!sender.hasPermission("data.box.user")) {
            return null;
        }

        if (args.length == 1) {

            tabList = new ArrayList<String>();

            // 'data.box.admin' 권한이 있을 경우
            if (sender.hasPermission("data.box.admin")) {
                tabList.add("admin");
            }

            tabList.add("view");
            tabList.add("send");

            return tabList;

        }


        if (args[0].equalsIgnoreCase("admin")) {

            // 'data.box.admin' 권한이 없을 경우
            if (!sender.hasPermission("data.box.admin")) {
                return null;
            }

            if (args.length == 2) {

                tabList = new ArrayList<String>();

                tabList.add("view");
                tabList.add("set");
                tabList.add("add");
                tabList.add("subtract");

                return tabList;

            }


            if (args[1].equalsIgnoreCase("view")) {

                if (args.length == 3) {

                    tabList = new ArrayList<String>();

                    for (Player player : Bukkit.getOnlinePlayers()) {
                        tabList.add(player.getName());
                    }

                    return tabList;

                }

            }

            else if (args[1].equalsIgnoreCase("set")) {

                if (args.length == 3) {

                    tabList = new ArrayList<String>();

                    for (Player player : Bukkit.getOnlinePlayers()) {
                        tabList.add(player.getName());
                    }

                    return tabList;

                }

                if (args.length == 4) {

                    tabList = new ArrayList<String>();

                    for (String box : boxes) {
                        tabList.add(box.replace(" ", "_"));
                    }

                    return tabList;

                }

            }

            else if (args[1].equalsIgnoreCase("add")) {

                if (args.length == 3) {

                    tabList = new ArrayList<String>();

                    for (Player player : Bukkit.getOnlinePlayers()) {
                        tabList.add(player.getName());
                    }

                    return tabList;

                }

                if (args.length == 4) {

                    tabList = new ArrayList<String>();

                    for (String box : boxes) {
                        tabList.add(box.replace(" ", "_"));
                    }

                    return tabList;

                }

            }

            else if (args[1].equalsIgnoreCase("subtract")) {

                if (args.length == 3) {

                    tabList = new ArrayList<String>();

                    for (Player player : Bukkit.getOnlinePlayers()) {
                        tabList.add(player.getName());
                    }

                    return tabList;

                }

                if (args.length == 4) {

                    tabList = new ArrayList<String>();

                    for (String box : boxes) {
                        tabList.add(box.replace(" ", "_"));
                    }

                    return tabList;

                }

            }

        }

        else if (args[0].equalsIgnoreCase("send")) {

            if (args.length == 2) {

                tabList = new ArrayList<String>();

                for (Player player : Bukkit.getOnlinePlayers()) {
                    tabList.add(player.getName());
                }

                return tabList;

            }

            if (args.length == 3) {

                tabList = new ArrayList<String>();

                for (String box : boxes) {
                    tabList.add(box.replace(" ", "_"));
                }

                return tabList;

            }

        }

        return null;

    }


    private void SendCommandMessage(CommandSender sender, boolean isAdmin, boolean isUser, String part) {

        part = part == null ? "" : part;

        if (isAdmin) {

            switch (part) {

                case "view":
                    sender.sendMessage(" §f§l/Box Admin View §e§l<Player>§7§l: §f플레이어의 상자를 조회합니다.");
                    break;

                case "set":
                    sender.sendMessage(" §f§l/Box Admin Set §e§l<Player> <Box> <Amount>§7§l: §f플레이어의 상자를 설정합니다.");
                    break;

                case "add":
                    sender.sendMessage(" §f§l/Box Admin Add §e§l<Player> <Box> <Amount>§7§l: §f플레이어의 상자를 추가합니다.");
                    break;

                case "subtract":
                    sender.sendMessage(" §f§l/Box Admin Subtract §e§l<Player> <Box> <Amount>§7§l: §f플레이어의 상자를 차감합니다.");
                    break;

                default:
                    sender.sendMessage(" §f§l/Box Admin View §e§l<Player>§7§l: §f플레이어의 상자를 조회합니다.");
                    sender.sendMessage(" §f§l/Box Admin Set §e§l<Player> <Box> <Amount>§7§l: §f플레이어의 상자를 설정합니다.");
                    sender.sendMessage(" §f§l/Box Admin Add §e§l<Player> <Box> <Amount>§7§l: §f플레이어의 상자를 추가합니다.");
                    sender.sendMessage(" §f§l/Box Admin Subtract §e§l<Player> <Box> <Amount>§7§l: §f플레이어의 상자를 차감합니다.");

            }

        }

        else if (isUser) {

            switch (part) {

                case "view":
                    sender.sendMessage(" §f§l/Box View§7§l: §f자신의 상자를 조회합니다.");
                    break;

                case "send":
                    sender.sendMessage(" §f§l/Box Send §e§l<Player> <Box> <Amount>§7§l: §f플레이어에게 상자를 전송합니다.");
                    break;

                default:
                    sender.sendMessage(" §f§l/Box View§7§l: §f자신의 상자를 조회합니다.");
                    sender.sendMessage(" §f§l/Box Send §e§l<Player> <Box> <Amount>§7§l: §f플레이어에게 상자를 전송합니다.");

            }

        }

        else {

            sender.sendMessage(serverTitle + " §f§l해당 명령어를 사용할 권한이 없습니다!");

        }

    }


    public ArrayList<String> getBoxes() {
        return boxes;
    }
    public void setBoxes(ArrayList<String> boxes) {
        this.boxes = boxes;
    }


    public JsonObject getBox(OfflinePlayer player) {

        // 데이터가 없을 경우
        if (plugin.getPlayer(player).get("Box") == null) {

            // 데이터 생성
            JsonObject jsonObject = new JsonObject();
            for (String box : boxes) {
                jsonObject.add(box, new JsonObject());
            }
            plugin.getPlayer(player).add("Box", jsonObject);

            plugin.SaveData(player); // 데이터 저장

        }

        return plugin.getPlayer(player).get("Box").getAsJsonObject();

    }
    public void setBox(OfflinePlayer player, JsonObject jsonObject) {
        plugin.getPlayer(player).add("Box", jsonObject); // 데이터 변경
        plugin.SaveData(player); // 데이터 저장
    }
    public void removeBox(OfflinePlayer player) {
        plugin.getPlayer(player).add("Box", null); // 데이터 제거
        plugin.SaveData(player); // 데이터 저장
    }

    public JsonObject getBox(OfflinePlayer player, String box) {

        // 존재하지 않는 상자일 경우
        if (!boxes.contains(box)) {
            return null;
        }

        // 데이터가 없을 경우
        if (getBox(player).get(box) == null) {
            getBox(player).add(box, new JsonObject()); // 데이터 생성
            plugin.SaveData(player); // 데이터 저장
        }

        return getBox(player).get(box).getAsJsonObject();

    }
    public void setBox(OfflinePlayer player, String box, JsonObject jsonObject) {
        getBox(player).add(box, jsonObject); // 데이터 변경
        plugin.SaveData(player); // 데이터 저장
    }
    public void removeBox(OfflinePlayer player, String box) {
        getBox(player).add(box, null); // 데이터 제거
        plugin.SaveData(player); // 데이터 저장
    }

    public int getBoxAmount(OfflinePlayer player, String box) {

        // 데이터가 없을 경우
        if (getBox(player, box).get("Amount") == null) {
            getBox(player, box).addProperty("Amount", 0); // 데이터 생성
            plugin.SaveData(player); // 데이터 저장
        }

        return getBox(player, box).get("Amount").getAsInt();

    }
    public void setBoxAmount(OfflinePlayer player, String box, int amount) {
        setBoxAmount(null, player, box, amount);
    }
    public void setBoxAmount(CommandSender commander, OfflinePlayer player, String box, int amount) {

        int currentAmount = getBoxAmount(player, box);

        ChangeBoxAmountEvent changeBoxAmountEvent = new ChangeBoxAmountEvent(player, box, currentAmount, amount);
        Bukkit.getPluginManager().callEvent(changeBoxAmountEvent);

        if (!changeBoxAmountEvent.isCancelled()) {

            OfflinePlayer eventPlayer = changeBoxAmountEvent.getPlayer();
            String eventBox = changeBoxAmountEvent.getBox();
            int eventNewAmount = changeBoxAmountEvent.getNewAmount();

            getBox(eventPlayer, eventBox).addProperty("Amount", eventNewAmount); // 데이터 변경
            plugin.SaveData(eventPlayer); // 데이터 저장
            SetBoxAmountLog(commander, eventPlayer, eventBox, eventNewAmount); // 로그 기록

        }

    }
    public void addBoxAmount(OfflinePlayer player, String box, int amount) {
        addBoxAmount(null, player, box, amount);
    }
    public void addBoxAmount(CommandSender commander, OfflinePlayer player, String box, int amount) {

        int currentAmount = getBoxAmount(player, box);

        AddBoxAmountEvent addBoxAmountEvent = new AddBoxAmountEvent(player, box, currentAmount, amount);
        Bukkit.getPluginManager().callEvent(addBoxAmountEvent);

        if (!addBoxAmountEvent.isCancelled()) {

            OfflinePlayer eventPlayer = addBoxAmountEvent.getPlayer();
            String eventBox = addBoxAmountEvent.getBox();
            int eventNewAmount = addBoxAmountEvent.getNewAmount();
            int eventAmount = addBoxAmountEvent.getAmount();

            getBox(eventPlayer, eventBox).addProperty("Amount", eventNewAmount); // 데이터 변경
            plugin.SaveData(eventPlayer); // 데이터 저장
            AddBoxAmountLog(commander, eventPlayer, eventBox, eventAmount); // 로그 기록

        }
        
    }
    public void subtractBoxAmount(OfflinePlayer player, String box, int amount) {
        subtractBoxAmount(null, player, box, amount);
    }
    public void subtractBoxAmount(CommandSender commander, OfflinePlayer player, String box, int amount) {

        int currentAmount = getBoxAmount(player, box);

        SubtractBoxAmountEvent subtractBoxAmountEvent = new SubtractBoxAmountEvent(player, box, currentAmount, amount);
        Bukkit.getPluginManager().callEvent(subtractBoxAmountEvent);

        if (!subtractBoxAmountEvent.isCancelled()) {

            OfflinePlayer eventPlayer = subtractBoxAmountEvent.getPlayer();
            String eventBox = subtractBoxAmountEvent.getBox();
            int eventNewAmount = subtractBoxAmountEvent.getNewAmount();
            int eventAmount = subtractBoxAmountEvent.getAmount();

            getBox(eventPlayer, eventBox).addProperty("Amount", eventNewAmount); // 데이터 변경
            plugin.SaveData(eventPlayer); // 데이터 저장
            SubtractBoxAmountLog(commander, eventPlayer, eventBox, eventAmount); // 로그 기록

        }

    }

    public HashMap<String, Integer> viewBoxAmount(OfflinePlayer target) {
        return viewBoxAmount(null, target);
    }
    public HashMap<String, Integer> viewBoxAmount(CommandSender viewer, OfflinePlayer target) {

        HashMap<String, Integer> boxAmountMap = new HashMap<String, Integer>();

        for (String box : boxes) {
            boxAmountMap.put(box, getBoxAmount(target, box));
        }

        ViewBoxAmountEvent viewBoxAmountEvent = new ViewBoxAmountEvent(viewer, target, boxAmountMap);
        Bukkit.getPluginManager().callEvent(viewBoxAmountEvent);

        if (!viewBoxAmountEvent.isCancelled()) {

            CommandSender eventViewer = viewBoxAmountEvent.getViewer();
            OfflinePlayer eventTarget = viewBoxAmountEvent.getTarget();
            HashMap<String, Integer> eventBoxAmountMap = viewBoxAmountEvent.getBoxAmountMap();

            ViewBoxAmountLog(eventViewer, eventTarget); // 로그 기록

            return eventBoxAmountMap;

        }

        return null;

    }

    public boolean sendBoxAmount(OfflinePlayer sender, OfflinePlayer receiver, String box, int amount) {
        return sendBoxAmount(null, sender, receiver, box, amount);
    }
    public boolean sendBoxAmount(CommandSender commander, OfflinePlayer sender, OfflinePlayer receiver, String box, int amount) {

        // 상자 수량이 부족할 경우
        if (getBoxAmount(sender, box) < amount) {
            SendBoxAmountFailureLog(commander, sender, receiver, box, amount); // 로그 기록
            return false;
        }

        SendBoxAmountEvent sendBoxAmountEvent = new SendBoxAmountEvent(sender, receiver, box, amount);
        Bukkit.getPluginManager().callEvent(sendBoxAmountEvent);

        OfflinePlayer eventSender = sendBoxAmountEvent.getSender();
        OfflinePlayer eventReceiver = sendBoxAmountEvent.getReceiver();
        String eventBox = sendBoxAmountEvent.getBox();
        int eventAmount = sendBoxAmountEvent.getAmount();

        if (!sendBoxAmountEvent.isCancelled()) {

            subtractBoxAmount(commander, eventSender, eventBox, eventAmount); // 상자 차감
            addBoxAmount(commander, eventReceiver, eventBox, eventAmount); // 상자 추가

            SendBoxAmountSuccessLog(commander, eventSender, eventReceiver, eventBox, eventAmount); // 로그 기록
            return true;

        }
        
        SendBoxAmountFailureLog(commander, eventSender, eventReceiver, eventBox, eventAmount); // 로그 기록
        return false;

    }

    public int getBoxOpenCount(OfflinePlayer player, String box) {

        // 데이터가 없을 경우
        if (getBox(player, box).get("OpenCount") == null) {
            getBox(player, box).addProperty("OpenCount", 0); // 데이터 생성
            plugin.SaveData(player); // 데이터 저장
        }

        return getBox(player, box).get("OpenCount").getAsInt();

    }
    public void setBoxOpenCount(OfflinePlayer player, String box, int openCount) {
        setBoxOpenCount(null, player, box, openCount);
    }
    public void setBoxOpenCount(CommandSender commander, OfflinePlayer player, String box, int openCount) {

        int currentOpenCount = getBoxOpenCount(player, box);

        ChangeBoxOpenCountEvent changeBoxOpenCountEvent = new ChangeBoxOpenCountEvent(player, box, currentOpenCount, openCount);
        Bukkit.getPluginManager().callEvent(changeBoxOpenCountEvent);

        if (!changeBoxOpenCountEvent.isCancelled()) {

            OfflinePlayer eventPlayer = changeBoxOpenCountEvent.getPlayer();
            String eventBox = changeBoxOpenCountEvent.getBox();
            int eventNewOpenCount = changeBoxOpenCountEvent.getNewOpenCount();

            getBox(eventPlayer, eventBox).addProperty("OpenCount", eventNewOpenCount); // 데이터 변경
            plugin.SaveData(eventPlayer); // 데이터 저장
            SetBoxOpenCountLog(commander, eventPlayer, eventBox, eventNewOpenCount); // 로그 기록

        }

    }
    public void addBoxOpenCount(OfflinePlayer player, String box, int openCount) {
        addBoxOpenCount(null, player, box, openCount);
    }
    public void addBoxOpenCount(CommandSender commander, OfflinePlayer player, String box, int openCount) {

        int currentOpenCount = getBoxOpenCount(player, box);

        AddBoxOpenCountEvent addBoxOpenCountEvent = new AddBoxOpenCountEvent(player, box, currentOpenCount, openCount);
        Bukkit.getPluginManager().callEvent(addBoxOpenCountEvent);

        if (!addBoxOpenCountEvent.isCancelled()) {

            OfflinePlayer eventPlayer = addBoxOpenCountEvent.getPlayer();
            String eventBox = addBoxOpenCountEvent.getBox();
            int eventNewOpenCount = addBoxOpenCountEvent.getNewOpenCount();
            int eventOpenCount = addBoxOpenCountEvent.getOpenCount();

            getBox(eventPlayer, eventBox).addProperty("OpenCount", eventNewOpenCount); // 데이터 변경
            plugin.SaveData(eventPlayer); // 데이터 저장
            AddBoxOpenCountLog(commander, eventPlayer, eventBox, eventOpenCount); // 로그 기록

        }

    }
    public void subtractBoxOpenCount(OfflinePlayer player, String box, int openCount) {
        subtractBoxOpenCount(null, player, box, openCount);
    }
    public void subtractBoxOpenCount(CommandSender commander, OfflinePlayer player, String box, int openCount) {

        int currentOpenCount = getBoxOpenCount(player, box);

        SubtractBoxOpenCountEvent subtractBoxOpenCountEvent = new SubtractBoxOpenCountEvent(player, box, currentOpenCount, openCount);
        Bukkit.getPluginManager().callEvent(subtractBoxOpenCountEvent);

        if (!subtractBoxOpenCountEvent.isCancelled()) {

            OfflinePlayer eventPlayer = subtractBoxOpenCountEvent.getPlayer();
            String eventBox = subtractBoxOpenCountEvent.getBox();
            int eventNewOpenCount = subtractBoxOpenCountEvent.getNewOpenCount();
            int eventOpenCount = subtractBoxOpenCountEvent.getOpenCount();

            getBox(eventPlayer, eventBox).addProperty("OpenCount", eventNewOpenCount); // 데이터 변경
            plugin.SaveData(eventPlayer); // 데이터 저장
            SubtractBoxOpenCountLog(commander, eventPlayer, eventBox, eventOpenCount); // 로그 기록

        }

    }

    public HashMap<String, Integer> viewBoxOpenCount(OfflinePlayer target) {
        return viewBoxOpenCount(null, target);
    }
    public HashMap<String, Integer> viewBoxOpenCount(CommandSender viewer, OfflinePlayer target) {

        HashMap<String, Integer> boxOpenCountMap = new HashMap<String, Integer>();

        for (String box : boxes) {
            boxOpenCountMap.put(box, getBoxOpenCount(target, box));
        }

        ViewBoxOpenCountEvent viewBoxOpenCountEvent = new ViewBoxOpenCountEvent(viewer, target, boxOpenCountMap);
        Bukkit.getPluginManager().callEvent(viewBoxOpenCountEvent);

        if (!viewBoxOpenCountEvent.isCancelled()) {

            CommandSender eventViewer = viewBoxOpenCountEvent.getViewer();
            OfflinePlayer eventTarget = viewBoxOpenCountEvent.getTarget();
            HashMap<String, Integer> eventBoxOpenCountMap = viewBoxOpenCountEvent.getBoxOpenCountMap();

            ViewBoxOpenCountLog(eventViewer, eventTarget); // 로그 기록

            return eventBoxOpenCountMap;

        }

        return null;

    }


    public void ViewBoxAmountLog(CommandSender viewer, OfflinePlayer target) {
        String viewerName = viewer != null ? viewer.getName() : "CONSOLE";
        logger.Log(viewerName + ": View " + target.getName() + "'s box amount");
    }

    public void SetBoxAmountLog(CommandSender commander, OfflinePlayer target, String box, int amount) {
        String commanderName = commander != null ? commander.getName() : "CONSOLE";
        logger.Log(commanderName + ": Set " + target.getName() + "'s " + box + " amount to " + new DecimalFormat("###,###").format(amount));
    }
    public void AddBoxAmountLog(CommandSender commander, OfflinePlayer target, String box, int amount) {
        String commanderName = commander != null ? commander.getName() : "CONSOLE";
        logger.Log(commanderName + ": Add " + new DecimalFormat("###,###").format(amount) + " to " + target.getName() + "'s " + box + " amount");
    }
    public void SubtractBoxAmountLog(CommandSender commander, OfflinePlayer target, String box, int amount) {
        String commanderName = commander != null ? commander.getName() : "CONSOLE";
        logger.Log(commanderName + ": Subtract " + new DecimalFormat("###,###").format(amount) + " from " + target.getName() + "'s " + box + " amount");
    }

    public void ViewBoxOpenCountLog(CommandSender viewer, OfflinePlayer target) {
        String viewerName = viewer != null ? viewer.getName() : "CONSOLE";
        logger.Log(viewerName + ": View " + target.getName() + "'s box open count");
    }

    public void SetBoxOpenCountLog(CommandSender commander, OfflinePlayer target, String box, int openCount) {
        String commanderName = commander != null ? commander.getName() : "CONSOLE";
        logger.Log(commanderName + ": Set " + target.getName() + "'s " + box + " open count to " + new DecimalFormat("###,###").format(openCount));
    }
    public void AddBoxOpenCountLog(CommandSender commander, OfflinePlayer target, String box, int openCount) {
        String commanderName = commander != null ? commander.getName() : "CONSOLE";
        logger.Log(commanderName + ": Add " + new DecimalFormat("###,###").format(openCount) + " to " + target.getName() + "'s " + box + " open count");
    }
    public void SubtractBoxOpenCountLog(CommandSender commander, OfflinePlayer target, String box, int openCount) {
        String commanderName = commander != null ? commander.getName() : "CONSOLE";
        logger.Log(commanderName + ": Subtract " + new DecimalFormat("###,###").format(openCount) + " from " + target.getName() + "'s " + box + " open count");
    }

    public void SendBoxAmountSuccessLog(CommandSender commander, OfflinePlayer sender, OfflinePlayer receiver, String box, int amount) {
        String commanderName = commander != null ? commander.getName() : "CONSOLE";
        logger.Log(commanderName + ": " + sender.getName() + " sends " + new DecimalFormat("###,###").format(amount) + " " + box + " amount to " + receiver.getName());
    }
    public void SendBoxAmountFailureLog(CommandSender commander, OfflinePlayer sender, OfflinePlayer receiver, String box, int amount) {
        String commanderName = commander != null ? commander.getName() : "CONSOLE";
        logger.Log(commanderName + ": " + sender.getName() + " fails to sends " + new DecimalFormat("###,###").format(amount) + " " + box + " amount to " + receiver.getName());
    }

}
