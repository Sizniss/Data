package kr.sizniss.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import kr.sizniss.data.box.Box;
import kr.sizniss.data.codi.Codi;
import kr.sizniss.data.connection.Connection;
import kr.sizniss.data.money.Donation;
import kr.sizniss.data.money.Money;
import kr.sizniss.data.option.Option;
import kr.sizniss.data.warning.Warning;
import kr.sizniss.data.weapon.Weapon;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public final class Data extends JavaPlugin implements Listener {

    public static Data plugin;

    public static Config config;
    public static Logger logger;
    public static Utility utility;

    public static Connection connection;
    public static Warning warning;
    public static kr.sizniss.data.record.Record record;
    public static Money money;
    public static Donation donation;
    public static Box box;
    public static Weapon weapon;
    public static Codi codi;
    public static Option option;

    private HashMap<OfflinePlayer, JsonObject> data;

    private String serverTitle;


    public HashMap<OfflinePlayer, JsonObject> getData() {
        return data;
    }


    // 플러그인 활성화
    @Override
    public void onEnable() {

        plugin = this;
        Bukkit.getPluginManager().registerEvents(plugin, plugin);
        CreateFolder(); // 폴더 생성

        config = new Config();
        logger = new Logger();
        utility = new Utility();

        connection = new Connection();
        Bukkit.getPluginManager().registerEvents(connection, plugin);
        warning = new Warning();
        Bukkit.getPluginManager().registerEvents(warning, plugin);
        record = new kr.sizniss.data.record.Record();
        money = new Money();
        donation = new Donation();
        box = new Box();
        weapon = new Weapon();
        codi = new Codi();
        option = new Option();

        data = new HashMap<OfflinePlayer, JsonObject>();

        serverTitle = config.getServerTitle();

        GarbageCollect(); // 메모리 청소
        
        EnableDataLog(); // 로그 기록

    }
    
    // 플러그인 비활성화
    @Override
    public void onDisable() {
        DisableDataLog(); // 로그 기록
    }


    // 명령어 입력
    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {

        if (command.getName().equalsIgnoreCase("data")) {
            return DataCommand(sender, command, label, args); // data 명령어 입력
        }
        else if (command.getName().equalsIgnoreCase("conn")) {
            return connection.ConnCommand(sender, command, label, args); // conn 명령어 입력
        }
        else if (command.getName().equalsIgnoreCase("warn")) {
            return warning.WarnCommand(sender, command, label, args); // warn 명령어 입력
        }
        else if (command.getName().equalsIgnoreCase("record")) {
            return record.RecordCommand(sender, command, label, args); // record 명령어 입력
        }
        else if (command.getName().equalsIgnoreCase("money")) {
            return money.MoneyCommand(sender, command, label, args); // money 명령어 입력
        }
        else if (command.getName().equalsIgnoreCase("donation")) {
            return donation.DonationCommand(sender, command, label, args); // donation 명령어 입력
        }
        else if (command.getName().equalsIgnoreCase("box")) {
            return box.BoxCommand(sender, command, label, args); // box 명령어 입력
        }
        else if (command.getName().equalsIgnoreCase("weapon")) {
            return weapon.WeaponCommand(sender, command, label, args); // weapon 명령어 입력
        }

        return false;

    }

    // 명령어 탭 완성
    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {

        if (command.getName().equalsIgnoreCase("data")) {
            return DataTabComplete(sender, command, label, args); // data 명령어 탭 완성
        }
        else if (command.getName().equalsIgnoreCase("conn")) {
            return connection.ConnTabComplete(sender, command, label, args); // conn 명령어 탭 완성
        }
        else if (command.getName().equalsIgnoreCase("warn")) {
            return warning.WarnTabComplete(sender, command, label, args); // warn 명령어 탭 완성
        }
        else if (command.getName().equalsIgnoreCase("record")) {
            return record.RecordTabComplete(sender, command, label, args); // record 명령어 탭 완성
        }
        else if (command.getName().equalsIgnoreCase("money")) {
            return money.MoneyTabComplete(sender, command, label, args); // money 명령어 탭 완성
        }
        else if (command.getName().equalsIgnoreCase("donation")) {
            return donation.DonationTabComplete(sender, command, label, args); // donation 명령어 탭 완성
        }
        else if (command.getName().equalsIgnoreCase("box")) {
            return box.BoxTabComplete(sender, command, label, args); // box 명령어 탭 완성
        }
        else if (command.getName().equalsIgnoreCase("weapon")) {
            return weapon.WeaponTabComplete(sender, command, label, args); // weapon 명령어 탭 완성
        }
        
        return null;
        
    }


    @EventHandler(priority = EventPriority.LOW)
    private void PlayerLoginEvent(PlayerLoginEvent event) {

        OfflinePlayer player = (OfflinePlayer) event.getPlayer();

        connection.getConnection(player);
        warning.getWarning(player);
        record.getRecord(player);
        money.getMoney(player);
        box.getBox(player);
        weapon.getWeapon(player);
        codi.getCodi(player);
        option.getOption(player);

    }


    // 폴더 생성
    private void CreateFolder() {

        // 플러그인 폴더 생성
        File pluginFolder = new File(getDataFolder().toURI());
        if (!pluginFolder.exists()) { // 경로 폴더가 없을 경우
            pluginFolder.mkdirs(); // 경로 폴더 생성
        }

        // 로그 폴더 생성
        File logFolder = new File(pluginFolder.getPath() + File.separator + "log");
        if (!logFolder.exists()) { // 경로 폴더가 없을 경우
            logFolder.mkdirs(); // 경로 폴더 생성
        }

        // 유저 데이터 폴더 생성
        File userDataFolder = new File(pluginFolder.getPath() + File.separator + "userData");
        if (!userDataFolder.exists()) { // 경로 폴더가 없을 경우
            userDataFolder.mkdirs(); // 경로 폴더 생성
        }

        // 후원 내역 폴더 생성
        File donationFolder = new File(pluginFolder.getPath() + File.separator + "donation");
        if (!donationFolder.exists()) { // 경로 폴더가 없을 경우
            donationFolder.mkdirs(); // 경로 폴더 생성
        }

    }


    // data 명령어 입력
    public boolean DataCommand(CommandSender sender, Command command, String label, String[] args) {

        // 'data.admin' 권한이 없을 경우
        if (!sender.hasPermission("data.admin")) {
            SendCommandMessage(sender, true, null);
            return false;
        }

        if (args.length > 0) {

            if (args[0].equalsIgnoreCase("reload")) {

                Bukkit.getPluginManager().disablePlugin(plugin); // 플러그인 비활성화
                Bukkit.getPluginManager().enablePlugin(plugin); // 플러그인 활성화

                ReloadDataLog(sender); // 로그 기록

                sender.sendMessage(serverTitle + " §f§l플러그인을 리로드하였습니다.");

            }

            else if (args[0].equalsIgnoreCase("clean")) {

                // TODO

                sender.sendMessage(serverTitle + " §f§l데이터 파일을 청소하였습니다.");

            }

            else if (args[0].equalsIgnoreCase("Test")) {

                // 입력자가 플레이어가 아닐 경우
                if (!(sender instanceof Player)) {
                    sender.sendMessage(serverTitle + " §f§l플레이어만 입력 가능한 명령어입니다!");
                    return false;
                }

                OfflinePlayer player = ((Player) sender).getPlayer();

                sender.sendMessage(serverTitle + " §f§l테스트를 시작합니다.");

                int i = 0;

                i += 4;
                Bukkit.getScheduler().runTaskLater(plugin, () -> {
                    sender.sendMessage(serverTitle + " §f§l테스트를 종료합니다.");
                }, 20 * i);

            }

            else {

                sender.sendMessage("");
                sender.sendMessage(" " + serverTitle);
                SendCommandMessage(sender, false, null);

            }

        }

        else {

            sender.sendMessage("");
            sender.sendMessage(" " + serverTitle);
            SendCommandMessage(sender, false, null);

        }

        return false;

    }

    // data 명령어 탭 완성
    public List<String> DataTabComplete(CommandSender sender, Command command, String label, String[] args) {

        List<String> tabList = null;

        // 'data.admin' 권한이 없을 경우
        if (!sender.hasPermission("data.admin")) {
            return null;
        }

        if (args.length == 1) {

            tabList = new ArrayList<String>();

            tabList.add("reload");
            tabList.add("clean");

            return tabList;

        }

        return null;

    }


    private void SendCommandMessage(CommandSender sender, boolean isUser, String part) {

        part = part == null ? "" : part;

        if (isUser) {
            sender.sendMessage(serverTitle + " §f§l해당 명령어를 사용할 권한이 없습니다!");
            return;
        }

        switch (part) {

            case "reload":
                sender.sendMessage(" §f§l/Data Reload§7§l: §f플러그인을 리로드합니다.");
                break;

            case "clean":
                sender.sendMessage(" §f§l/Data Clean§7§l: §f데이터를 청소합니다.");
                break;

            case "test":
                sender.sendMessage(" §f§l/Data Test§7§l: §f기능 테스트를 진행합니다.");
                break;

            default:
                sender.sendMessage(" §f§l/Data Reload§7§l: §f플러그인을 리로드합니다.");
                sender.sendMessage(" §f§l/Data Clean§7§l: §f데이터를 청소합니다.");
                sender.sendMessage(" §f§l/Data Test§7§l: §f기능 테스트를 진행합니다.");

        }

    }


    // 데이터 불러오기
    public void LoadData(OfflinePlayer player) {

        File file = new File(plugin.getDataFolder() + File.separator + "userData", player.getUniqueId() + ".json");
        if (!file.exists()) {

            try {

                if (file.createNewFile()) {
                    FileWriter fileWriter = new FileWriter(file);
                    fileWriter.write("{}");
                    fileWriter.close();
                }

            }
            catch (IOException ex) {
                ex.printStackTrace();
            }

        }

        try {

            InputStream inputStream = new FileInputStream(file);
            Reader reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8);

            JsonParser parser = new JsonParser();
            data.put(player, parser.parse(reader).getAsJsonObject());

            reader.close();
            inputStream.close();

        }
        catch (FileNotFoundException ex) {
            ex.printStackTrace();
        }
        catch (IOException e) {
            throw new RuntimeException(e);
        }

    }

    // 데이터 저장
    public void SaveData(OfflinePlayer player) {

        File file = new File(plugin.getDataFolder() + File.separator + "userData", player.getUniqueId() + ".json");
        if (!file.exists()) {

            try {

                FileWriter fileWriter = new FileWriter(file);
                fileWriter.write("{}");
                fileWriter.close();

            }
            catch (IOException ex) {
                ex.printStackTrace();
            }

        }

        try {

            Writer writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8);

            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            gson.toJson(data.get(player), writer);
            writer.append(System.lineSeparator());
            writer.flush();

            writer.close();

        }
        catch (IOException ex) {
            ex.printStackTrace();
        }

    }

    // 데이터 제거
    public void RemoveData(OfflinePlayer player) {

        File file = new File(plugin.getDataFolder() + File.separator + "userData", player.getUniqueId().toString() + ".json");

        file.delete(); // 파일 제거

    }

    // 메모리 청소
    public void GarbageCollect() {

        int garbageCollection = config.getGarbageCollection();

        Bukkit.getScheduler().scheduleSyncRepeatingTask(plugin, () -> {
            data.clear(); // data 변수 초기화
        }, garbageCollection * 60 * 20L, garbageCollection * 60 * 20L);

    }


    public JsonObject getPlayer(OfflinePlayer player) {

        // 플레이어가 데이터에 없을 경우
        if (data.get(player) == null) {
            LoadData(player); // 플레이어 데이터 불러오기
        }

        return data.get(player);

    }
    public void removePlayer(OfflinePlayer player) {

        // 플레이어가 데이터에 있을 경우
        if (data.get(player) != null) {
            data.remove(player); // 플레이어 데이터 제거
        }

        RemoveData(player); // 플레이어 데이터 제거

    }


    public void EnableDataLog() {
        String commanderName = "CONSOLE";
        logger.Log(commanderName + ": Enable Data plugin");
    }
    public void DisableDataLog() {
        String commanderName = "CONSOLE";
        logger.Log(commanderName + ": Disable Data plugin");
    }
    public void ReloadDataLog(CommandSender commander) {
        String commanderName = commander != null ? commander.getName() : "CONSOLE";
        logger.Log(commanderName + ": Reload Data plugin");
    }

}
