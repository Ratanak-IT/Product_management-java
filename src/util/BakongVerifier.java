package util;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.json.JSONObject;

public class BakongVerifier {

    // IMPORTANT: Replace with your CURRENT valid token
    // Tokens expire — renew at https://api-bakong.nbc.gov.kh/
    private static final String ACCESS_TOKEN = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJkYXRhIjp7ImlkIjoiMGQwMzk2NThkZDM4NDgwNCJ9LCJpYXQiOjE3Njg5MjQ5MDAsImV4cCI6MTc3NjcwMDkwMH0.hKN5kliRn7Ylu40nynam_diaQDwM4MqhBdguO0Vi1zU";

    private static final String BASE_URL = "https://api-bakong.nbc.gov.kh/v1/";

    public static boolean checkPaymentByMD5(String md5) {
        if (md5 == null || md5.trim().isEmpty() || md5.length() != 32) {
            System.out.println("× Invalid MD5 hash: " + md5);
            return false;
        }

        if (ACCESS_TOKEN == null || ACCESS_TOKEN.trim().isEmpty()) {
            System.out.println("× No valid access token provided");
            return false;
        }

        try {
            HttpClient client = HttpClient.newHttpClient();

            String body = new JSONObject().put("md5", md5).toString();

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(BASE_URL + "check_transaction_by_md5"))
                    .header("Content-Type", "application/json")
                    .header("Authorization", "Bearer " + ACCESS_TOKEN)
                    .POST(HttpRequest.BodyPublishers.ofString(body))
                    .build();

            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

            System.out.println("Bakong API response code: " + response.statusCode());

            if (response.statusCode() != 200) {
                System.out.println("HTTP error: " + response.statusCode() + " - " + response.body());
                return false;
            }

            JSONObject json = new JSONObject(response.body());
            int responseCode = json.optInt("responseCode", -1);
//            String message = json.optString("responseMessage", "No message");

            if (responseCode == 0) {
                JSONObject data = json.optJSONObject("data");
                if (data != null && !data.isEmpty()) {
                    double amount = data.optDouble("amount", 0);
                    String currency = data.optString("currency", "Unknown");
                    String fromAccount = data.optString("fromAccountId", "Unknown");
                    System.out.println("PAYMENT CONFIRMED!");
                    System.out.println("  Amount   : " + amount + " " + currency);
                    System.out.println("  From     : " + fromAccount);
                    return true;
                }
            } else if (responseCode == 1) {
//                System.out.println("Not paid yet: " + message);
                return false;
            } else {
                System.out.println("Unexpected Bakong response: " + json.toString(2));
                return false;
            }

            return false;

        } catch (Exception e) {
            System.out.println("Bakong verification error: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}