package kr.sizniss.data;

import org.bukkit.Bukkit;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;

import static kr.sizniss.data.Data.plugin;

public class Logger {

    // 로그
    public void Log(String message) {

        Bukkit.getConsoleSender().sendMessage("[" + message + "]");

        try (FileWriter writer = new FileWriter(plugin.getDataFolder() + File.separator + "log" + File.separator + new SimpleDateFormat("yyyy-MM-dd").format(new Date()), true)) {

            // 현재 시간을 포맷팅하여 로그 메시지 앞에 추가
            String timestamp = new SimpleDateFormat("HH:mm:ss").format(new Date());
            String formattedMessage = "[" + timestamp + "] " + message + "\n";

            // 로그 파일에 메시지 작성
            writer.write(formattedMessage);

        }
        catch (IOException e) {
            e.printStackTrace();
        }

    }

}
