package id.asfa.expensetracker;


import org.json.JSONException;
import org.json.JSONObject;

public class Pengeluaran {
    private int id;
    private String judul;
    private String kategori;
    private double jumlah;
    private String tanggal;
    private String catatan;

    public Pengeluaran(int id, String judul, String kategori,
                       double jumlah, String tanggal, String catatan) {
        this.id = id;
        this.judul = judul;
        this.kategori = kategori;
        this.jumlah = jumlah;
        this.tanggal = tanggal;
        this.catatan = catatan;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getJudul() { return judul; }
    public void setJudul(String judul) { this.judul = judul; }

    public String getKategori() { return kategori; }
    public void setKategori(String kategori) { this.kategori = kategori; }

    public double getJumlah() { return jumlah; }
    public void setJumlah(double jumlah) { this.jumlah = jumlah; }

    public String getTanggal() { return tanggal; }
    public void setTanggal(String tanggal) { this.tanggal = tanggal; }

    public String getCatatan() { return catatan; }
    public void setCatatan(String catatan) { this.catatan = catatan; }

    public JSONObject toJsonObject() {
        JSONObject obj = new JSONObject();
        try {
            obj.put("id", id);
            obj.put("judul", judul);
            obj.put("kategori", kategori);
            obj.put("jumlah", jumlah);
            obj.put("tanggal", tanggal);
            obj.put("catatan", catatan);
        } catch (JSONException e) {
            e.printStackTrace();
        }
        return obj;
    }

    public static Pengeluaran fromJsonObject(JSONObject obj) {
        int id = obj.optInt("id", 0);
        String judul = obj.optString("judul", "");
        String kategori = obj.optString("kategori", "Lainnya");
        double jumlah = obj.optDouble("jumlah", 0);
        String tanggal = obj.optString("tanggal", "");
        String catatan = obj.optString("catatan", "");
        return new Pengeluaran(id, judul, kategori, jumlah, tanggal, catatan);
    }
}