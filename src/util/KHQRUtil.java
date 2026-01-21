package util;

import kh.gov.nbc.bakong_khqr.BakongKHQR;
import kh.gov.nbc.bakong_khqr.model.KHQRResponse;
import kh.gov.nbc.bakong_khqr.model.MerchantInfo;
import kh.gov.nbc.bakong_khqr.model.KHQRData;

public class KHQRUtil {

    private static String lastMD5 = null;

    private static final String BAKONG_ACCOUNT   = "ratanak_thai@bkrt"; // Your registered Bakong account (keep this)
    private static final String MERCHANT_NAME    = "Ratanak Thai";
    private static final String MERCHANT_CITY    = "Phnom Penh";

    // IMPORTANT: Replace these with REAL values provided by your acquiring bank / NBC after merchant registration
    // Examples from official docs: merchantId = "123456" or "013345168", acquiringBank = "Dev Bank" or "ACLEDA Bank"
    // For testing/sandbox: use something like below; for production → contact your bank!
    private static final String MERCHANT_ID      = "827667";           // ← CHANGE THIS (your merchant ID, e.g. "013345168")
    private static final String ACQUIRING_BANK   = "ABA Bank";         // ← CHANGE THIS (e.g. "ACLEDA Bank", "ABA Bank")

    /**
     * Generates a dynamic Merchant KHQR payload string for the given amount.
     * Returns the QR string on success, null on failure.
     * Also updates lastMD5 for later payment verification.
     *
     * @param amountKHR the amount in KHR (e.g. 35.0)
     * @return QR payload string or null if failed
     */
    public static String generateKHQR(double amountKHR) {
        try {
            MerchantInfo info = new MerchantInfo();
            info.setBakongAccountId(BAKONG_ACCOUNT);
            info.setMerchantName(MERCHANT_NAME);
            info.setMerchantCity(MERCHANT_CITY);

            // Required for merchant-type QR (tag 30)
            info.setMerchantId(MERCHANT_ID);
            info.setAcquiringBank(ACQUIRING_BANK);

            info.setAmount(amountKHR);  // Fixed amount → dynamic QR

            // Optional: explicitly set currency (defaults to KHR in most cases)
            // info.setCurrency("KHR");  // or use enum if SDK has KHQRCurrency.KHR

            // REQUIRED for dynamic QR with amount > 0
            long expirationMs = System.currentTimeMillis() + (10 * 60 * 1000L); // 10 minutes from now
            info.setExpirationTimestamp(expirationMs);

            // Optional fields (uncomment and customize as needed)
            // info.setBillNumber("INV-" + System.currentTimeMillis()); // Unique invoice/ref
            // info.setMobileNumber("85512345678");
            // info.setStoreLabel("Main Shop");
            // info.setTerminalLabel("POS-01");
            // info.setPurposeOfTransaction("Payment for goods");
            // info.setMerchantAlternateLanguagePreference("km");
            // info.setMerchantNameAlternateLanguage("ថៃ រតនៈ"); // Khmer name
            // info.setMerchantCityAlternateLanguage("ភ្នំពេញ");

            KHQRResponse response = BakongKHQR.generateMerchant(info);

            // Check success (code == 0 is standard success per docs)
            if (response.getKHQRStatus() != null && response.getKHQRStatus().getCode() == 0) {
                KHQRData data = (KHQRData) response.getData();
                lastMD5 = data.getMd5();   // Some SDKs use getMd5(), others getMD5() — test & adjust if compile error
                // lastMD5 = data.getMD5(); // ← try this if above fails

                return data.getQr();       // The full payload string (starts with 000201...)
            } else {
                String errorMsg = (response.getKHQRStatus() != null)
                        ? response.getKHQRStatus().getMessage()
                        : "Unknown error";
                System.out.println("KHQR generation failed: " + errorMsg);
                return null;
            }
        } catch (Exception e) {
            System.out.println("KHQR generation error: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }


    public static String getLastGeneratedMD5() {
        return lastMD5;
    }
}