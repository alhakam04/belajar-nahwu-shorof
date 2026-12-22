package id.nahwusorof.app;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Mengambil daftar kosakata: HTTP GET, lalu JSON diubah menjadi objek Java. */
public class KosakataClient {

    // GANTI "USERNAME" dengan nama akun GitHub-mu.
    private static final String URL_DATA =
            "https://raw.githubusercontent.com/USERNAME/belajar-nahwu-shorof/main/data/kosakata.json";
    private static final String FILE_CADANGAN = "kosakata_contoh.json";
    private static final int BATAS_WAKTU_MS = 10_000;

    /** Hasil dikirim ke main thread. */
    public interface Pendengar {
        void selesai(String json, String sumber);
    }

    private final Context context;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    public KosakataClient(Context context) {
        this.context = context.getApplicationContext();
    }

    public void muat(final Pendengar pendengar) {
        // Jaringan dijalankan di thread latar supaya UI tidak membeku.
        executor.execute(() -> {
            List<Kosakata> daftar = new ArrayList<>();
            String sumber = "server";
            try {
                daftar = parse(ambilDariServer());
            } catch (IOException | JSONException e) {
                // Rencana cadangan: data contoh dari folder assets.
                sumber = "data contoh";
                try {
                    daftar = parse(ambilDariAssets());
                } catch (IOException | JSONException gagal) {
                    sumber = "gagal";
                }
            }
            final String json = keJson(daftar);
            final String asal = sumber;
            mainHandler.post(() -> pendengar.selesai(json, asal));
        });
    }

    public void tutup() {
        executor.shutdownNow();
    }

    private String ambilDariServer() throws IOException {
        HttpURLConnection koneksi = (HttpURLConnection) new URL(URL_DATA).openConnection();
        try {
            koneksi.setRequestMethod("GET");
            koneksi.setRequestProperty("Accept", "application/json");
            koneksi.setConnectTimeout(BATAS_WAKTU_MS);
            koneksi.setReadTimeout(BATAS_WAKTU_MS);
            int status = koneksi.getResponseCode();
            if (status != HttpURLConnection.HTTP_OK) {
                throw new IOException("Status HTTP " + status);
            }
            return baca(koneksi.getInputStream());
        } finally {
            koneksi.disconnect();
        }
    }

    private String ambilDariAssets() throws IOException {
        return baca(context.getAssets().open(FILE_CADANGAN));
    }

    private static String baca(InputStream masukan) throws IOException {
        try (InputStream in = masukan; ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] penampung = new byte[4096];
            int panjang;
            while ((panjang = in.read(penampung)) != -1) {
                out.write(penampung, 0, panjang);
            }
            return new String(out.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    private static List<Kosakata> parse(String teks) throws JSONException {
        JSONArray larik = new JSONArray(teks);
        List<Kosakata> daftar = new ArrayList<>();
        for (int i = 0; i < larik.length(); i++) {
            JSONObject o = larik.getJSONObject(i);
            daftar.add(new Kosakata(
                    o.getInt("id"),
                    o.getString("arab"),
                    o.getString("arti"),
                    o.optString("jenis", "isim")));
        }
        return daftar;
    }

    private static String keJson(List<Kosakata> daftar) {
        JSONArray larik = new JSONArray();
        for (Kosakata k : daftar) {
            try {
                larik.put(new JSONObject()
                        .put("id", k.id)
                        .put("arab", k.arab)
                        .put("arti", k.arti)
                        .put("jenis", k.jenis));
            } catch (JSONException e) {
                // Data sudah berupa teks dan angka biasa, jadi tidak diharapkan terjadi.
            }
        }
        return larik.toString();
    }
}
