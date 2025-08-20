package kr.sizniss.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.*;
import java.nio.charset.StandardCharsets;

import static kr.sizniss.data.Data.plugin;

public class Config {

    private JsonObject config;

    private String serverTitle;
    private int garbageCollection;


    public Config() {

        LoadConfig(); // 콘피그 불러오기

        serverTitle = config.get("ServerTitle").getAsString();
        garbageCollection = config.get("GarbageCollection").getAsInt();

    }


    public JsonObject getConfig() {
        return config;
    }

    public String getServerTitle() {
        return serverTitle;
    }

    public int getGarbageCollection() {
        return garbageCollection;
    }

    public boolean isWarnBroadcast() {
        return config.get("WarnBroadcast").getAsBoolean();
    }

    public int getWarnCount() {
        return config.get("WarnCount").getAsInt();
    }

    public int getExpirePeriod() {
        return config.get("ExpirePeriod").getAsInt();
    }


    // 콘피그 불러오기
    public void LoadConfig() {

        File file = new File(plugin.getDataFolder(), "config.json");
        if (!file.exists()) {
            plugin.saveResource("config.json", false);
        }

        try {

            InputStream inputStream = new FileInputStream(file);
            Reader reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8);

            JsonParser parser = new JsonParser();
            config = parser.parse(reader).getAsJsonObject();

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

    // 콘피그 저장
    public void SaveConfig() {

        File file = new File(plugin.getDataFolder(), "config.json");
        if (!file.exists()) {
            plugin.saveResource("config.json", false);
        }

        try {

            Writer writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8);

            Gson gson = new GsonBuilder().setPrettyPrinting().create();
            gson.toJson(config, writer);
            writer.append(System.lineSeparator());
            writer.flush();

            writer.close();

        }
        catch (IOException ex) {
            ex.printStackTrace();
        }

    }

}
