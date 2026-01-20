package util;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

public class TelegramBot {
    private static final String BOT_TOKEN = "8449767897:AAFKhYTP_MQU6iu8MagFamJ1kkrmF61FjgM";
    private static final String CHAT_ID = "-1003605291538";

    public static void sendMessage(String message) {
        try {
            String text = URLEncoder.encode(message, "UTF-8");
            String urlStr = "https://api.telegram.org/bot" + BOT_TOKEN + "/sendMessage?chat_id=" + CHAT_ID + "&text=" + text;
            URL url = new URL(urlStr);
            HttpURLConnection con = (HttpURLConnection) url.openConnection();
            con.setRequestMethod("GET");
            con.getInputStream().close(); // Send request
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}