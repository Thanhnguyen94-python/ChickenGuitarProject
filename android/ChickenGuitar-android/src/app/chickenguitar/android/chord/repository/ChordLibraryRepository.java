package app.chickenguitar.android.chord.repository;

import android.content.Context;
import android.net.Uri;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
import java.util.List;

public class ChordLibraryRepository {

    public static class ChordEntry {
        public String name;
        public int firstFret;
        /**
         * CHU Y: mang nay theo quy uoc CUA GIAO DIEN, giong ChordShape.columns:
         * phan tu 0 = day 6 (Mi tram, cot ngoai cung BEN TRAI tren so do).
         * KHONG phai thu tu cua TGChord.strings[] (nguoc lai). Viec lat thu tu
         * chi lam duy nhat o ChordShape.toChordStrings().
         */
        public int[] strings;  // 6 strings

        public ChordEntry(String name, int firstFret, int[] strings) {
            this.name = name;
            this.firstFret = firstFret;
            this.strings = new int[6];
            System.arraycopy(strings, 0, this.strings, 0, Math.min(6, strings.length));
        }

        public ChordEntry(String name, int firstFret) {
            this.name = name;
            this.firstFret = firstFret;
            this.strings = new int[]{-1, -1, -1, -1, -1, -1};
        }

        public JSONObject toJson() throws Exception {
            JSONObject obj = new JSONObject();
            obj.put("name", name);
            obj.put("firstFret", firstFret);
            JSONArray arr = new JSONArray();
            for (int s : strings) {
                arr.put(s);
            }
            obj.put("strings", arr);
            return obj;
        }

        public static ChordEntry fromJson(JSONObject obj) throws Exception {
            String name = obj.getString("name");
            int firstFret = obj.getInt("firstFret");
            JSONArray arr = obj.getJSONArray("strings");
            int[] strings = new int[6];
            for (int i = 0; i < Math.min(6, arr.length()); i++) {
                strings[i] = arr.getInt(i);
            }
            ChordEntry entry = new ChordEntry(name, firstFret);
            entry.strings = strings;
            return entry;
        }
    }

    private Context context;
    private Uri libraryUri;
    private List<ChordEntry> cachedChords;
    private static final String PREFS_NAME = "ChordLibrary";
    private static final String PREF_LIBRARY_URI = "library_uri";

    public ChordLibraryRepository(Context context) {
        this.context = context;
        this.cachedChords = new ArrayList<>();
        loadLibraryUri();
    }

    private void loadLibraryUri() {
        android.content.SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String uriString = prefs.getString(PREF_LIBRARY_URI, null);
        if (uriString != null) {
            try {
                this.libraryUri = Uri.parse(uriString);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    public void setLibraryUri(Uri uri) {
        this.libraryUri = uri;
        android.content.SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(PREF_LIBRARY_URI, uri != null ? uri.toString() : null).apply();
        cachedChords.clear();
    }

    public Uri getLibraryUri() {
        return libraryUri;
    }

    /**
     * File mac dinh nam trong bo nho rieng cua app. Nho no ma thu vien chay duoc
     * ngay tu lan mo dau tien, nguoi dung khong phai di chon file JSON o dau ca.
     * Van giu libraryUri de ai muon de thu vien ra file ngoai thi van dung duoc.
     */
    private java.io.File defaultFile() {
        return new java.io.File(context.getFilesDir(), "chord-library.json");
    }

    private java.io.InputStream openIn() throws IOException {
        if (libraryUri != null) {
            return context.getContentResolver().openInputStream(libraryUri);
        }
        java.io.File f = defaultFile();
        return f.exists() ? new java.io.FileInputStream(f) : null;
    }

    private java.io.OutputStream openOut() throws IOException {
        if (libraryUri != null) {
            return context.getContentResolver().openOutputStream(libraryUri);
        }
        return new java.io.FileOutputStream(defaultFile());
    }

    /** Xoa mot the bam khoi thu vien theo ten. Tra ve true neu co xoa duoc. */
    public boolean removeChord(String name) {
        try {
            List<ChordEntry> chords = loadChords();
            List<ChordEntry> kept = new ArrayList<>();
            boolean removed = false;
            for (ChordEntry c : chords) {
                if (!removed && c.name.equalsIgnoreCase(name)) {
                    removed = true;
                } else {
                    kept.add(c);
                }
            }
            if (removed) {
                saveChords(kept);
            }
            return removed;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public void addChord(ChordEntry chord) {
        try {
            List<ChordEntry> chords = loadChords();
            chords.add(chord);
            saveChords(chords);
            cachedChords = chords;
        } catch (Exception e) {
            e.printStackTrace();
            cachedChords.add(chord);
        }
    }

    public List<ChordEntry> loadChords() {
        if (!cachedChords.isEmpty()) {
            return cachedChords;
        }

        try {
            java.io.InputStream in = openIn();
            if (in == null) {
                return new ArrayList<>();
            }
            BufferedReader reader = new BufferedReader(new InputStreamReader(in));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
            reader.close();

            List<ChordEntry> chords = new ArrayList<>();
            JSONArray arr = new JSONArray(sb.toString());
            for (int i = 0; i < arr.length(); i++) {
                ChordEntry entry = ChordEntry.fromJson(arr.getJSONObject(i));
                chords.add(entry);
            }
            cachedChords = chords;
            return chords;
        } catch (Exception e) {
            e.printStackTrace();
            return new ArrayList<>();
        }
    }

    public void saveChords(List<ChordEntry> chords) throws Exception {
        JSONArray arr = new JSONArray();
        for (ChordEntry chord : chords) {
            arr.put(chord.toJson());
        }

        BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(openOut()));
        writer.write(arr.toString());
        writer.close();

        cachedChords = new ArrayList<>(chords);
    }

    public ChordEntry findChord(String name) {
        List<ChordEntry> chords = loadChords();
        for (ChordEntry chord : chords) {
            if (chord.name.equalsIgnoreCase(name)) {
                return chord;
            }
        }
        return null;
    }

    /** Doi tu the bam tren giao dien sang ban ghi de luu xuong JSON. */
    public static ChordEntry toEntry(app.chickenguitar.android.chord.ChordShape shape) {
        return new ChordEntry(shape.name, shape.computeFirstFret(), shape.columns);
    }

    /** Doi nguoc tu ban ghi JSON ve the bam tren giao dien. */
    public static app.chickenguitar.android.chord.ChordShape toShape(ChordEntry entry) {
        app.chickenguitar.android.chord.ChordShape shape =
                new app.chickenguitar.android.chord.ChordShape(entry.name, entry.strings);
        shape.userDefined = true;
        return shape;
    }

    public void clearCache() {
        cachedChords.clear();
    }

    public static ChordLibraryRepository getInstance(Context context) {
        // Simple singleton-like getter, caller should manage instances
        return new ChordLibraryRepository(context);
    }
}

