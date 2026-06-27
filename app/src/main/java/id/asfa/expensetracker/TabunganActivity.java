package id.asfa.expensetracker;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONArray;

import java.io.FileInputStream;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class TabunganActivity extends AppCompatActivity {

    private static final String PREF_TABUNGAN = "tabungan_prefs";
    private static final String FILE_NAME = "pengeluaran.json";

    private TextInputEditText etPemasukan, etTargetTabungan;
    private Button btnSimpanTarget;
    private TextView txtStatusProgres, txtValPemasukan, txtValPengeluaran, txtValSisaTabungan, txtValTarget;
    private ProgressBar progressTabungan;

    private SharedPreferences pref;
    private NumberFormat rupiahFormat;
    private double totalPengeluaranBulanIni = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tabungan);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        pref = getSharedPreferences(PREF_TABUNGAN, MODE_PRIVATE);
        rupiahFormat = NumberFormat.getNumberInstance(new Locale("id", "ID"));

        etPemasukan = findViewById(R.id.etPemasukan);
        etTargetTabungan = findViewById(R.id.etTargetTabungan);
        btnSimpanTarget = findViewById(R.id.btnSimpanTarget);
        txtStatusProgres = findViewById(R.id.txtStatusProgres);
        txtValPemasukan = findViewById(R.id.txtValPemasukan);
        txtValPengeluaran = findViewById(R.id.txtValPengeluaran);
        txtValSisaTabungan = findViewById(R.id.txtValSisaTabungan);
        txtValTarget = findViewById(R.id.txtValTarget);
        progressTabungan = findViewById(R.id.progressTabungan);

        loadPengeluaranBulanIni();
        loadSavedTargets();

        btnSimpanTarget.setOnClickListener(v -> saveTargets());
    }

    private void loadPengeluaranBulanIni() {
        totalPengeluaranBulanIni = 0;
        String bulanIni = new SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(new Date());
        try {
            FileInputStream fis = openFileInput(FILE_NAME);
            byte[] buf = new byte[fis.available()];
            fis.read(buf); fis.close();
            JSONArray arr = new JSONArray(new String(buf, "UTF-8"));
            for (int i = 0; i < arr.length(); i++) {
                Pengeluaran p = Pengeluaran.fromJsonObject(arr.getJSONObject(i));
                if (p.getTanggal().startsWith(bulanIni)) {
                    totalPengeluaranBulanIni += p.getJumlah();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        txtValPengeluaran.setText("Rp " + rupiahFormat.format(totalPengeluaranBulanIni));
    }

    private void loadSavedTargets() {
        long pemasukan = pref.getLong("pemasukan", 0);
        long targetTabungan = pref.getLong("target_tabungan", 0);

        if (pemasukan > 0) {
            etPemasukan.setText(String.valueOf(pemasukan));
            txtValPemasukan.setText("Rp " + rupiahFormat.format(pemasukan));
        } else {
            txtValPemasukan.setText("Rp 0");
        }

        if (targetTabungan > 0) {
            etTargetTabungan.setText(String.valueOf(targetTabungan));
            txtValTarget.setText("Rp " + rupiahFormat.format(targetTabungan));
        } else {
            txtValTarget.setText("Rp 0");
        }

        calculateProgress(pemasukan, targetTabungan);
    }

    private void saveTargets() {
        String pemS = etPemasukan.getText() != null ? etPemasukan.getText().toString().trim() : "";
        String tarS = etTargetTabungan.getText() != null ? etTargetTabungan.getText().toString().trim() : "";

        if (TextUtils.isEmpty(pemS) || TextUtils.isEmpty(tarS)) {
            Toast.makeText(this, "Semua kolom input wajib diisi", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            long pemasukan = Long.parseLong(pemS);
            long targetTabungan = Long.parseLong(tarS);

            pref.edit()
                    .putLong("pemasukan", pemasukan)
                    .putLong("target_tabungan", targetTabungan)
                    .apply();

            txtValPemasukan.setText("Rp " + rupiahFormat.format(pemasukan));
            txtValTarget.setText("Rp " + rupiahFormat.format(targetTabungan));

            calculateProgress(pemasukan, targetTabungan);
            Toast.makeText(this, "Target finansial diperbarui", Toast.LENGTH_SHORT).show();

        } catch (NumberFormatException e) {
            Toast.makeText(this, "Format angka tidak valid", Toast.LENGTH_SHORT).show();
        }
    }

    private void calculateProgress(long pemasukan, long targetTabungan) {
        double sisaTabungan = pemasukan - totalPengeluaranBulanIni;
        txtValSisaTabungan.setText("Rp " + rupiahFormat.format(sisaTabungan));

        if (targetTabungan <= 0) {
            txtStatusProgres.setText("0% Tercapai");
            progressTabungan.setProgress(0);
            return;
        }

        double persentase = (sisaTabungan / targetTabungan) * 100;
        if (persentase < 0) {
            persentase = 0;
        }

        txtStatusProgres.setText(String.format(Locale.getDefault(), "%.1f%% Tercapai", persentase));
        progressTabungan.setProgress((int) Math.min(persentase, 100));
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}
