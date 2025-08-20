package kr.sizniss.data.weapon;

import com.google.gson.JsonObject;
import kr.sizniss.data.weapon.event.*;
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

public class Weapon {

    private ArrayList<String> weapons;

    private final String serverTitle = config.getServerTitle();


    public Weapon() {

        weapons = new ArrayList<String>();
        weapons.add("MP5");

    }


    // weapon 명령어 입력
    public boolean WeaponCommand(CommandSender sender, Command command, String label, String[] args) {

        // 'data.weapon.user' 권한이 없을 경우
        if (!sender.hasPermission("data.weapon.user")) {
            SendCommandMessage(sender, false, false, null);
            return false;
        }

        if (args.length > 0) {

            if (args[0].equalsIgnoreCase("admin")) {

                // 'data.weapon.admin' 권한이 없을 경우
                if (!sender.hasPermission("data.weapon.admin")) {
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

                            HashMap<String, Integer> amountMap = viewWeaponAmount(sender, target); // 플레이어 무기 개수 조회

                            sender.sendMessage("");
                            sender.sendMessage(" " + serverTitle);
                            sender.sendMessage(" §fUUID: §7" + target.getUniqueId());
                            sender.sendMessage(" §fName: §6" + target.getName());
                            sender.sendMessage(" §fWeapon: {");

                            int index = 0;
                            int lastIndex = weapons.size();
                            for (String weapon : weapons) {
                                index++;
                                boolean isLast = index == lastIndex;
                                sender.sendMessage("  §f" + weapon + ": {");
                                sender.sendMessage("   §fAmount: §7" + new DecimalFormat("###,###").format(amountMap.get(weapon)));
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

                                String weapon = args[3].replace("_", " ");

                                // 존재하는 무기가 아닐 경우
                                if (!weapons.contains(weapon)) {
                                    sender.sendMessage(serverTitle + " §f§l'§e" + weapon + "§f§l'은(는) 존재하지 않습니다!");
                                    return false;
                                }

                                if (args.length > 4) {

                                    // 액수 값이 정수형이 아닐 경우
                                    if (!args[4].chars().allMatch(Character::isDigit)) {
                                        sender.sendMessage(serverTitle + " §f§l올바르지 않은 값(§e" + args[4] + "§f§l)을 입력하셨습니다!");
                                        return false;
                                    }

                                    int amount = Integer.parseInt(args[4]);

                                    int prevAmount = getWeaponAmount(target, weapon);
                                    setWeaponAmount(sender, target, weapon, amount); // 무기 개수 설정
                                    int newAmount = getWeaponAmount(target, weapon);

                                    sender.sendMessage("");
                                    sender.sendMessage(" " + serverTitle);
                                    sender.sendMessage(" §fUUID: §7" + target.getUniqueId());
                                    sender.sendMessage(" §fName: §6" + target.getName());
                                    sender.sendMessage(" §fWeapon: {");
                                    sender.sendMessage("  §f" + weapon + ": {");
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

                                String weapon = args[3].replace("_", " ");

                                // 존재하는 무기가 아닐 경우
                                if (!weapons.contains(weapon)) {
                                    sender.sendMessage(serverTitle + " §f§l'§e" + weapon + "§f§l'은(는) 존재하지 않습니다!");
                                    return false;
                                }

                                if (args.length > 4) {

                                    // 액수 값이 정수형이 아닐 경우
                                    if (!args[4].chars().allMatch(Character::isDigit)) {
                                        sender.sendMessage(serverTitle + " §f§l올바르지 않은 값(§e" + args[4] + "§f§l)을 입력하셨습니다!");
                                        return false;
                                    }

                                    int amount = Integer.parseInt(args[4]);

                                    int prevAmount = getWeaponAmount(target, weapon);
                                    addWeaponAmount(sender, target, weapon, amount); // 무기 개수 설정
                                    int newAmount = getWeaponAmount(target, weapon);

                                    sender.sendMessage("");
                                    sender.sendMessage(" " + serverTitle);
                                    sender.sendMessage(" §fUUID: §7" + target.getUniqueId());
                                    sender.sendMessage(" §fName: §6" + target.getName());
                                    sender.sendMessage(" §fWeapon: {");
                                    sender.sendMessage("  §f" + weapon + ": {");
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

                                String weapon = args[3].replace("_", " ");

                                // 존재하는 무기가 아닐 경우
                                if (!weapons.contains(weapon)) {
                                    sender.sendMessage(serverTitle + " §f§l'§e" + weapon + "§f§l'은(는) 존재하지 않습니다!");
                                    return false;
                                }

                                if (args.length > 4) {

                                    // 액수 값이 정수형이 아닐 경우
                                    if (!args[4].chars().allMatch(Character::isDigit)) {
                                        sender.sendMessage(serverTitle + " §f§l올바르지 않은 값(§e" + args[4] + "§f§l)을 입력하셨습니다!");
                                        return false;
                                    }

                                    int amount = Integer.parseInt(args[4]);

                                    int prevAmount = getWeaponAmount(target, weapon);
                                    subtractWeaponAmount(sender, target, weapon, amount); // 무기 개수 설정
                                    int newAmount = getWeaponAmount(target, weapon);

                                    sender.sendMessage("");
                                    sender.sendMessage(" " + serverTitle);
                                    sender.sendMessage(" §fUUID: §7" + target.getUniqueId());
                                    sender.sendMessage(" §fName: §6" + target.getName());
                                    sender.sendMessage(" §fWeapon: {");
                                    sender.sendMessage("  §f" + weapon + ": {");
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

                HashMap<String, Integer> amountMap = viewWeaponAmount(sender, target); // 플레이어 무기 개수 조회

                sender.sendMessage("");
                sender.sendMessage(" " + serverTitle);
                sender.sendMessage(" §fUUID: §7" + target.getUniqueId());
                sender.sendMessage(" §fName: §6" + target.getName());
                sender.sendMessage(" §fWeapon: {");

                int index = 0;
                int lastIndex = weapons.size();
                for (String weapon : weapons) {
                    index++;
                    boolean isLast = index == lastIndex;
                    sender.sendMessage("  §f" + weapon + ": {");
                    sender.sendMessage("   §fAmount: §7" + new DecimalFormat("###,###").format(amountMap.get(weapon)));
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

                        String weapon = args[2].replace("_", " ");

                        // 존재하는 무기가 아닐 경우
                        if (!weapons.contains(weapon)) {
                            sender.sendMessage(serverTitle + " §f§l'§e" + weapon + "§f§l'은(는) 존재하지 않습니다!");
                            return false;
                        }

                        if (args.length > 3) {

                            // 액수 값이 정수형이 아닐 경우
                            if (!args[3].chars().allMatch(Character::isDigit)) {
                                sender.sendMessage(serverTitle + " §f§l올바르지 않은 값(§e" + args[3] + "§f§l)을 입력하셨습니다!");
                                return false;
                            }

                            int amount = Integer.parseInt(args[3]);

                            boolean sendSuccess = sendWeaponAmount(sender, sSender, sReceiver, weapon, amount);
                            if (sendSuccess) { // 전송에 성공한 경우
                                sender.sendMessage(serverTitle + " §f§l'§6" + sReceiver.getName() + "§f§l' 플레이어에게 §e" + weapon + "§f§l(을)를 §e" + new DecimalFormat("###,###").format(amount) + "§f§l개 전송하였습니다.");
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

                // 'data.weapon.admin' 권한이 있을 경우
                if (sender.hasPermission("data.weapon.admin")) {
                    SendCommandMessage(sender, true, false, null);
                }

                SendCommandMessage(sender, false, true, null);

            }

        }

        else {

            sender.sendMessage("");
            sender.sendMessage(" " + serverTitle);

            // 'data.weapon.admin' 권한이 있을 경우
            if (sender.hasPermission("data.weapon.admin")) {
                SendCommandMessage(sender, true, false, null);
            }

            SendCommandMessage(sender, false, true, null);

        }

        return false;

    }

    // weapon 명령어 탭 완성
    public List<String> WeaponTabComplete(CommandSender sender, Command command, String label, String[] args) {

        List<String> tabList = null;

        // 'data.weapon.user' 권한이 없을 경우
        if (!sender.hasPermission("data.weapon.user")) {
            return null;
        }

        if (args.length == 1) {

            tabList = new ArrayList<String>();

            // 'data.weapon.admin' 권한이 있을 경우
            if (sender.hasPermission("data.weapon.admin")) {
                tabList.add("admin");
            }

            tabList.add("view");
            tabList.add("send");

            return tabList;

        }


        if (args[0].equalsIgnoreCase("admin")) {

            // 'data.weapon.admin' 권한이 없을 경우
            if (!sender.hasPermission("data.weapon.admin")) {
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

                    for (String weapon : weapons) {
                        tabList.add(weapon.replace(" ", "_"));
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

                    for (String weapon : weapons) {
                        tabList.add(weapon.replace(" ", "_"));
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

                    for (String weapon : weapons) {
                        tabList.add(weapon.replace(" ", "_"));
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

                for (String weapon : weapons) {
                    tabList.add(weapon.replace(" ", "_"));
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
                    sender.sendMessage(" §f§l/Weapon Admin View §e§l<Player>§7§l: §f플레이어의 무기를 조회합니다.");
                    break;

                case "set":
                    sender.sendMessage(" §f§l/Weapon Admin Set §e§l<Player> <Weapon> <Amount>§7§l: §f플레이어의 무기를 설정합니다.");
                    break;

                case "add":
                    sender.sendMessage(" §f§l/Weapon Admin Add §e§l<Player> <Weapon> <Amount>§7§l: §f플레이어의 무기를 추가합니다.");
                    break;

                case "subtract":
                    sender.sendMessage(" §f§l/Weapon Admin Subtract §e§l<Player> <Weapon> <Amount>§7§l: §f플레이어의 무기를 차감합니다.");
                    break;

                default:
                    sender.sendMessage(" §f§l/Weapon Admin View §e§l<Player>§7§l: §f플레이어의 무기를 조회합니다.");
                    sender.sendMessage(" §f§l/Weapon Admin Set §e§l<Player> <Weapon> <Amount>§7§l: §f플레이어의 무기를 설정합니다.");
                    sender.sendMessage(" §f§l/Weapon Admin Add §e§l<Player> <Weapon> <Amount>§7§l: §f플레이어의 무기를 추가합니다.");
                    sender.sendMessage(" §f§l/Weapon Admin Subtract §e§l<Player> <Weapon> <Amount>§7§l: §f플레이어의 무기를 차감합니다.");

            }

        }

        else if (isUser) {

            switch (part) {

                case "view":
                    sender.sendMessage(" §f§l/Weapon View§7§l: §f자신의 무기를 조회합니다.");
                    break;

                case "send":
                    sender.sendMessage(" §f§l/Weapon Send §e§l<Player> <Weapon> <Amount>§7§l: §f플레이어에게 무기를 전송합니다.");
                    break;

                default:
                    sender.sendMessage(" §f§l/Weapon View§7§l: §f자신의 무기를 조회합니다.");
                    sender.sendMessage(" §f§l/Weapon Send §e§l<Player> <Weapon> <Amount>§7§l: §f플레이어에게 무기를 전송합니다.");

            }

        }

        else {

            sender.sendMessage(serverTitle + " §f§l해당 명령어를 사용할 권한이 없습니다!");

        }

    }


    public ArrayList<String> getWeapons() {
        return weapons;
    }
    public void setWeapons(ArrayList<String> weapons) {
        this.weapons = weapons;
    }


    public JsonObject getWeapon(OfflinePlayer player) {

        // 데이터가 없을 경우
        if (plugin.getPlayer(player).get("Weapon") == null) {

            // 데이터 생성
            JsonObject jsonObject = new JsonObject();
            for (String weapon : weapons) {
                jsonObject.add(weapon, new JsonObject());
            }
            plugin.getPlayer(player).add("Weapon", jsonObject);

            plugin.SaveData(player); // 데이터 저장

        }

        return plugin.getPlayer(player).get("Weapon").getAsJsonObject();

    }
    public void setWeapon(OfflinePlayer player, JsonObject jsonObject) {
        plugin.getPlayer(player).add("Weapon", jsonObject); // 데이터 변경
        plugin.SaveData(player); // 데이터 저장
    }
    public void removeWeapon(OfflinePlayer player) {
        plugin.getPlayer(player).add("Weapon", null); // 데이터 제거
        plugin.SaveData(player); // 데이터 저장
    }

    public JsonObject getWeapon(OfflinePlayer player, String weapon) {

        // 존재하지 않는 무기일 경우
        if (!weapons.contains(weapon)) {
            return null;
        }

        // 데이터가 없을 경우
        if (getWeapon(player).get(weapon) == null) {
            getWeapon(player).add(weapon, new JsonObject()); // 데이터 생성
            plugin.SaveData(player); // 데이터 저장
        }

        return getWeapon(player).get(weapon).getAsJsonObject();

    }
    public void setWeapon(OfflinePlayer player, String weapon, JsonObject jsonObject) {
        getWeapon(player).add(weapon, jsonObject); // 데이터 변경
        plugin.SaveData(player); // 데이터 저장
    }
    public void removeWeapon(OfflinePlayer player, String weapon) {
        getWeapon(player).add(weapon, null); // 데이터 제거
        plugin.SaveData(player); // 데이터 저장
    }

    public int getWeaponAmount(OfflinePlayer player, String weapon) {

        // 데이터가 없을 경우
        if (getWeapon(player, weapon).get("Amount") == null) {
            getWeapon(player, weapon).addProperty("Amount", 0); // 데이터 생성
            plugin.SaveData(player); // 데이터 저장
        }

        return getWeapon(player, weapon).get("Amount").getAsInt();

    }
    public void setWeaponAmount(OfflinePlayer player, String weapon, int amount) {
        setWeaponAmount(null, player, weapon, amount);
    }
    public void setWeaponAmount(CommandSender commander, OfflinePlayer player, String weapon, int amount) {

        int currentAmount = getWeaponAmount(player, weapon);

        ChangeWeaponAmountEvent changeWeaponAmountEvent = new ChangeWeaponAmountEvent(player, weapon, currentAmount, amount);
        Bukkit.getPluginManager().callEvent(changeWeaponAmountEvent);

        if (!changeWeaponAmountEvent.isCancelled()) {

            OfflinePlayer eventPlayer = changeWeaponAmountEvent.getPlayer();
            String eventWeapon = changeWeaponAmountEvent.getWeapon();
            int eventNewAmount = changeWeaponAmountEvent.getNewAmount();

            getWeapon(eventPlayer, eventWeapon).addProperty("Amount", eventNewAmount); // 데이터 변경
            plugin.SaveData(eventPlayer); // 데이터 저장
            SetWeaponAmountLog(commander, eventPlayer, eventWeapon, eventNewAmount); // 로그 기록

        }

    }
    public void addWeaponAmount(OfflinePlayer player, String weapon, int amount) {
        addWeaponAmount(null, player, weapon, amount);
    }
    public void addWeaponAmount(CommandSender commander, OfflinePlayer player, String weapon, int amount) {

        int currentAmount = getWeaponAmount(player, weapon);

        AddWeaponAmountEvent addWeaponAmountEvent = new AddWeaponAmountEvent(player, weapon, currentAmount, amount);
        Bukkit.getPluginManager().callEvent(addWeaponAmountEvent);

        if (!addWeaponAmountEvent.isCancelled()) {

            OfflinePlayer eventPlayer = addWeaponAmountEvent.getPlayer();
            String eventWeapon = addWeaponAmountEvent.getWeapon();
            int eventNewAmount = addWeaponAmountEvent.getNewAmount();
            int eventAmount = addWeaponAmountEvent.getAmount();

            getWeapon(eventPlayer, eventWeapon).addProperty("Amount", eventNewAmount); // 데이터 변경
            plugin.SaveData(eventPlayer); // 데이터 저장
            AddWeaponAmountLog(commander, eventPlayer, eventWeapon, eventAmount); // 로그 기록

        }

    }
    public void subtractWeaponAmount(OfflinePlayer player, String weapon, int amount) {
        subtractWeaponAmount(null, player, weapon, amount);
    }
    public void subtractWeaponAmount(CommandSender commander, OfflinePlayer player, String weapon, int amount) {

        int currentAmount = getWeaponAmount(player, weapon);

        SubtractWeaponAmountEvent subtractWeaponAmountEvent = new SubtractWeaponAmountEvent(player, weapon, currentAmount, amount);
        Bukkit.getPluginManager().callEvent(subtractWeaponAmountEvent);

        if (!subtractWeaponAmountEvent.isCancelled()) {

            OfflinePlayer eventPlayer = subtractWeaponAmountEvent.getPlayer();
            String eventWeapon = subtractWeaponAmountEvent.getWeapon();
            int eventNewAmount = subtractWeaponAmountEvent.getNewAmount();
            int eventAmount = subtractWeaponAmountEvent.getAmount();

            getWeapon(eventPlayer, eventWeapon).addProperty("Amount", eventNewAmount); // 데이터 변경
            plugin.SaveData(eventPlayer); // 데이터 저장
            SubtractWeaponAmountLog(commander, eventPlayer, eventWeapon, eventAmount); // 로그 기록

        }

    }

    public HashMap<String, Integer> viewWeaponAmount(OfflinePlayer target) {
        return viewWeaponAmount(null, target);
    }
    public HashMap<String, Integer> viewWeaponAmount(CommandSender viewer, OfflinePlayer target) {

        HashMap<String, Integer> weaponAmountMap = new HashMap<String, Integer>();

        for (String weapon : weapons) {
            weaponAmountMap.put(weapon, getWeaponAmount(target, weapon));
        }

        ViewWeaponAmountEvent viewWeaponAmountEvent = new ViewWeaponAmountEvent(viewer, target, weaponAmountMap);
        Bukkit.getPluginManager().callEvent(viewWeaponAmountEvent);

        if (!viewWeaponAmountEvent.isCancelled()) {

            CommandSender eventViewer = viewWeaponAmountEvent.getViewer();
            OfflinePlayer eventTarget = viewWeaponAmountEvent.getTarget();
            HashMap<String, Integer> eventWeaponAmountMap = viewWeaponAmountEvent.getWeaponAmountMap();

            ViewWeaponAmountLog(eventViewer, eventTarget); // 로그 기록

            return eventWeaponAmountMap;

        }

        return null;

    }

    public boolean sendWeaponAmount(OfflinePlayer sender, OfflinePlayer receiver, String weapon, int amount) {
        return sendWeaponAmount(null, sender, receiver, weapon, amount);
    }
    public boolean sendWeaponAmount(CommandSender commander, OfflinePlayer sender, OfflinePlayer receiver, String weapon, int amount) {

        // 무기 수량이 부족할 경우
        if (getWeaponAmount(sender, weapon) < amount) {
            SendWeaponAmountFailureLog(commander, sender, receiver, weapon, amount); // 로그 기록
            return false;
        }

        SendWeaponAmountEvent sendWeaponAmountEvent = new SendWeaponAmountEvent(sender, receiver, weapon, amount);
        Bukkit.getPluginManager().callEvent(sendWeaponAmountEvent);

        OfflinePlayer eventSender = sendWeaponAmountEvent.getSender();
        OfflinePlayer eventReceiver = sendWeaponAmountEvent.getReceiver();
        String eventWeapon = sendWeaponAmountEvent.getWeapon();
        int eventAmount = sendWeaponAmountEvent.getAmount();

        if (!sendWeaponAmountEvent.isCancelled()) {

            subtractWeaponAmount(commander, eventSender, eventWeapon, eventAmount); // 무기 차감
            addWeaponAmount(commander, eventReceiver, eventWeapon, eventAmount); // 무기 추가

            SendWeaponAmountSuccessLog(commander, eventSender, eventReceiver, eventWeapon, eventAmount); // 로그 기록
            return true;

        }

        SendWeaponAmountFailureLog(commander, eventSender, eventReceiver, eventWeapon, eventAmount); // 로그 기록
        return false;

    }


    public void ViewWeaponAmountLog(CommandSender viewer, OfflinePlayer target) {
        String viewerName = viewer != null ? viewer.getName() : "CONSOLE";
        logger.Log(viewerName + ": View " + target.getName() + "'s weapon amount");
    }

    public void SetWeaponAmountLog(CommandSender commander, OfflinePlayer target, String weapon, int amount) {
        String commanderName = commander != null ? commander.getName() : "CONSOLE";
        logger.Log(commanderName + ": Set " + target.getName() + "'s " + weapon + " amount to " + new DecimalFormat("###,###").format(amount));
    }
    public void AddWeaponAmountLog(CommandSender commander, OfflinePlayer target, String weapon, int amount) {
        String commanderName = commander != null ? commander.getName() : "CONSOLE";
        logger.Log(commanderName + ": Add " + new DecimalFormat("###,###").format(amount) + " to " + target.getName() + "'s " + weapon + " amount");
    }
    public void SubtractWeaponAmountLog(CommandSender commander, OfflinePlayer target, String weapon, int amount) {
        String commanderName = commander != null ? commander.getName() : "CONSOLE";
        logger.Log(commanderName + ": Subtract " + new DecimalFormat("###,###").format(amount) + " from " + target.getName() + "'s " + weapon + " amount");
    }

    public void SendWeaponAmountSuccessLog(CommandSender commander, OfflinePlayer sender, OfflinePlayer receiver, String weapon, int amount) {
        String commanderName = commander != null ? commander.getName() : "CONSOLE";
        logger.Log(commanderName + ": " + sender.getName() + " sends " + new DecimalFormat("###,###").format(amount) + " " + weapon + " amount to " + receiver.getName());
    }
    public void SendWeaponAmountFailureLog(CommandSender commander, OfflinePlayer sender, OfflinePlayer receiver, String weapon, int amount) {
        String commanderName = commander != null ? commander.getName() : "CONSOLE";
        logger.Log(commanderName + ": " + sender.getName() + " fails to sends " + new DecimalFormat("###,###").format(amount) + " " + weapon + " amount to " + receiver.getName());
    }

}
