package jp.local.fax2840usb;

import android.content.Context;
import android.content.SharedPreferences;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

final class PrintDiagnostics {
    private static final String PREFS = "fax2840_diagnostics";
    private static final String KEY_LOG = "last_log";
    private static final String KEY_HISTORY = "log_history";
    private static final String HISTORY_SEPARATOR = "\n\n----- previous print -----\n\n";
    static final int MAX_HISTORY_ENTRIES = 8;

    private final Context context;
    private final StringBuilder log = new StringBuilder();

    PrintDiagnostics(Context context, String title) {
        this.context = context.getApplicationContext();
        archivePreviousSession();
        log.append("=== ").append(title).append(" ===\n");
        log.append(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.JAPAN)
                .format(new Date())).append('\n');
        save();
    }

    synchronized void add(String message) {
        log.append(message).append('\n');
        save();
    }

    synchronized String text() { return log.toString(); }

    private void save() {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_LOG, log.toString())
                .apply();
    }

    private void archivePreviousSession() {
        SharedPreferences p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String previous = p.getString(KEY_LOG, "");
        if (previous == null || previous.trim().isEmpty()) return;

        List<String> entries = new ArrayList<>();
        entries.add(previous.trim());
        String oldHistory = p.getString(KEY_HISTORY, "");
        if (oldHistory != null && !oldHistory.trim().isEmpty()) {
            String[] oldEntries = oldHistory.split(java.util.regex.Pattern.quote(HISTORY_SEPARATOR));
            for (String entry : oldEntries) {
                if (!entry.trim().isEmpty() && entries.size() < MAX_HISTORY_ENTRIES - 1) {
                    entries.add(entry.trim());
                }
            }
        }

        p.edit().putString(KEY_HISTORY, join(entries)).apply();
    }

    private static String join(List<String> entries) {
        StringBuilder out = new StringBuilder();
        for (String entry : entries) {
            if (out.length() > 0) out.append(HISTORY_SEPARATOR);
            out.append(entry);
        }
        return out.toString();
    }

    static String last(Context context) {
        SharedPreferences p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return p.getString(KEY_LOG, "診断ログはまだありません。");
    }

    static String history(Context context) {
        SharedPreferences p = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        String current = p.getString(KEY_LOG, "");
        String previous = p.getString(KEY_HISTORY, "");
        if ((current == null || current.trim().isEmpty())
                && (previous == null || previous.trim().isEmpty())) {
            return "診断ログはまだありません。";
        }
        if (current == null || current.trim().isEmpty()) return previous;
        if (previous == null || previous.trim().isEmpty()) return current;
        return current.trim() + HISTORY_SEPARATOR + previous.trim();
    }
}
