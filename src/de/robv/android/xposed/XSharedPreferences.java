package de.robv.android.xposed;
import android.content.SharedPreferences;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
public class XSharedPreferences implements SharedPreferences {
    private final String group;
    public XSharedPreferences(String pkg, String name) { group = name; }
    private SharedPreferences remote() {
        try {
            if (XposedBridge.module != null) return XposedBridge.module.getRemotePreferences(group);
        } catch (Throwable ignored) {}
        return null;
    }
    public boolean reload() { return true; }
    public Map<String,?> getAll() { SharedPreferences r = remote(); return r != null ? r.getAll() : Collections.emptyMap(); }
    public String getString(String k, String d) { SharedPreferences r = remote(); return r != null ? r.getString(k, d) : d; }
    public Set<String> getStringSet(String k, Set<String> d) { SharedPreferences r = remote(); return r != null ? r.getStringSet(k, d) : d; }
    public int getInt(String k, int d) { SharedPreferences r = remote(); return r != null ? r.getInt(k, d) : d; }
    public long getLong(String k, long d) { SharedPreferences r = remote(); return r != null ? r.getLong(k, d) : d; }
    public float getFloat(String k, float d) { SharedPreferences r = remote(); return r != null ? r.getFloat(k, d) : d; }
    public boolean getBoolean(String k, boolean d) { SharedPreferences r = remote(); return r != null ? r.getBoolean(k, d) : d; }
    public boolean contains(String k) { SharedPreferences r = remote(); return r != null && r.contains(k); }
    public Editor edit() { SharedPreferences r = remote(); return r != null ? r.edit() : null; }
    public void registerOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {}
    public void unregisterOnSharedPreferenceChangeListener(OnSharedPreferenceChangeListener l) {}
}
