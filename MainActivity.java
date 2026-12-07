package com.ngawicyber.mobileshield;

import android.app.Activity;
import android.app.KeyguardManager;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends Activity {
    private LinearLayout report;
    private TextView status;
    private final int BG = Color.rgb(10, 14, 13);
    private final int PANEL = Color.rgb(22, 30, 27);
    private final int GREEN = Color.rgb(87, 230, 145);
    private final int WHITE = Color.rgb(235, 242, 237);

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        buildUi();
        runAudit();
    }

    private TextView text(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value); t.setTextSize(size); t.setTextColor(color);
        t.setPadding(0, 8, 0, 8);
        return t;
    }

    private void buildUi() {
        ScrollView scroll = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(32, 42, 32, 32);
        root.setBackgroundColor(BG);
        scroll.addView(root);

        TextView brand = text("@NC  /  NGAWI-CYBER", 14, GREEN);
        root.addView(brand);
        TextView title = text("MOBILE SHIELD", 30, WHITE);
        title.setTypeface(null, 1);
        root.addView(title);
        root.addView(text("PEMERIKSA KEAMANAN ANDROID • V1.0", 12, GREEN));

        status = text("Menyiapkan pemeriksaan…", 16, WHITE);
        status.setPadding(18, 22, 18, 22);
        status.setBackgroundColor(PANEL);
        root.addView(status);

        Button scan = new Button(this);
        scan.setText("PINDAI ULANG");
        scan.setOnClickListener(v -> runAudit());
        root.addView(scan);

        report = new LinearLayout(this);
        report.setOrientation(LinearLayout.VERTICAL);
        report.setPadding(0, 18, 0, 0);
        root.addView(report);

        root.addView(text(
            "CATATAN: Pemeriksaan ini bersifat pemeriksaan dasar. Aplikasi ini tidak dapat " +
            "memastikan sebuah aplikasi adalah malware, membaca data pribadi aplikasi lain, " +
            "atau menjamin HP bebas dari seluruh serangan. Hasil perlu ditinjau pengguna.",
            12, Color.LTGRAY));

        setContentView(scroll);
    }

    private void addCard(String heading, String body, int color) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(20, 14, 20, 14);
        card.setBackgroundColor(PANEL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, 14);
        card.setLayoutParams(lp);
        TextView h = text(heading, 16, color); h.setTypeface(null, 1);
        card.addView(h);
        card.addView(text(body, 13, WHITE));
        report.addView(card);
    }

    private void runAudit() {
        report.removeAllViews();
        int findings = 0;

        KeyguardManager km = (KeyguardManager) getSystemService(KEYGUARD_SERVICE);
        boolean secureLock = km != null && km.isDeviceSecure();
        addCard("KUNCI LAYAR",
            secureLock ? "Kunci layar aman terdeteksi (PIN/pola/sandi/biometrik terdaftar)."
                       : "Belum terdeteksi kunci layar yang aman. Aktifkan PIN, pola, atau sandi.",
            secureLock ? GREEN : Color.rgb(255, 190, 90));
        if (!secureLock) findings++;

        PackageManager pm = getPackageManager();
        List<ApplicationInfo> apps = pm.getInstalledApplications(PackageManager.GET_META_DATA);
        int total = 0, userApps = 0, riskyPermApps = 0;
        List<String> notable = new ArrayList<>();

        for (ApplicationInfo ai : apps) {
            total++;
            boolean system = (ai.flags & ApplicationInfo.FLAG_SYSTEM) != 0;
            if (!system) userApps++;

            try {
                PackageInfo pi = pm.getPackageInfo(ai.packageName, PackageManager.GET_PERMISSIONS);
                String[] requested = pi.requestedPermissions;
                if (requested == null) continue;
                List<String> sensitive = new ArrayList<>();
                for (String p : requested) {
                    if (p.equals("android.permission.READ_SMS") ||
                        p.equals("android.permission.RECEIVE_SMS") ||
                        p.equals("android.permission.SEND_SMS") ||
                        p.equals("android.permission.READ_CONTACTS") ||
                        p.equals("android.permission.RECORD_AUDIO") ||
                        p.equals("android.permission.CAMERA") ||
                        p.equals("android.permission.ACCESS_FINE_LOCATION") ||
                        p.equals("android.permission.READ_CALL_LOG") ||
                        p.equals("android.permission.READ_PHONE_STATE")) {
                        sensitive.add(shortPermission(p));
                    }
                }
                if (!sensitive.isEmpty()) {
                    riskyPermApps++;
                    if (notable.size() < 12) {
                        String label;
                        try { label = pm.getApplicationLabel(ai).toString(); }
                        catch (Exception e) { label = ai.packageName; }
                        notable.add(label + " — meminta: " + android.text.TextUtils.join(", ", sensitive));
                    }
                }
            } catch (Exception ignored) { }
        }

        addCard("APLIKASI TERPASANG",
            "Terlihat " + total + " aplikasi; " + userApps + " bukan aplikasi sistem.",
            GREEN);
        addCard("IZIN SENSITIF",
            riskyPermApps + " aplikasi meminta satu atau lebih izin sensitif. Ini bukan bukti malware. " +
            "Periksa apakah izinnya sesuai fungsi aplikasi.",
            riskyPermApps > 0 ? Color.rgb(255, 190, 90) : GREEN);
        if (riskyPermApps > 0) findings++;

        if (!notable.isEmpty()) {
            addCard("DAFTAR UNTUK DITINJAU", android.text.TextUtils.join("\n\n", notable),
                Color.rgb(255, 210, 120));
        }

        addCard("LANGKAH PENTING",
            "1. Buka Play Store → profil → Play Protect → Pindai.\n" +
            "2. Perbarui Android dan semua aplikasi.\n" +
            "3. Hapus aplikasi yang tidak dikenal atau tidak dipakai.\n" +
            "4. Tinjau izin SMS, kontak, mikrofon, kamera, dan lokasi.\n" +
            "5. Aktifkan autentikasi dua langkah untuk akun penting.",
            GREEN);

        status.setText(String.format(Locale.US,
            "PEMERIKSAAN SELESAI\n%d hal perlu ditinjau • %d aplikasi terdeteksi",
            findings, total));
    }

    private String shortPermission(String p) {
        if (p.endsWith("READ_SMS")) return "Baca SMS";
        if (p.endsWith("RECEIVE_SMS")) return "Terima SMS";
        if (p.endsWith("SEND_SMS")) return "Kirim SMS";
        if (p.endsWith("READ_CONTACTS")) return "Kontak";
        if (p.endsWith("RECORD_AUDIO")) return "Mikrofon";
        if (p.endsWith("CAMERA")) return "Kamera";
        if (p.endsWith("ACCESS_FINE_LOCATION")) return "Lokasi presisi";
        if (p.endsWith("READ_CALL_LOG")) return "Riwayat panggilan";
        if (p.endsWith("READ_PHONE_STATE")) return "Status telepon";
        return p;
    }
}
