package id.asfa.expensetracker;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import org.json.JSONArray;

import java.io.FileInputStream;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class BudgetActivity extends AppCompatActivity {

    private static final String PREF_BUDGET = "budget_prefs";
    private static final String FILE_NAME   = "pengeluaran.json";

    private RecyclerView recyclerBudget;
    private SharedPreferences pref;
    private List<Pengeluaran> pengeluaranList = new ArrayList<>();
    private NumberFormat rupiahFormat;

    private static final String[] KATEGORI_LIST =
            {"Makanan","Transportasi","Hiburan","Belanja","Kesehatan","Lainnya"};
    private static final String[] IKON_LIST =
            {"M","T","H","B","K","L"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_budget);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        pref = getSharedPreferences(PREF_BUDGET, MODE_PRIVATE);
        rupiahFormat = NumberFormat.getNumberInstance(new Locale("id", "ID"));
        recyclerBudget = findViewById(R.id.recyclerBudget);

        loadPengeluaran();
        recyclerBudget.setLayoutManager(new LinearLayoutManager(this));
        recyclerBudget.setAdapter(new BudgetAdapter());
    }

    private void loadPengeluaran() {
        pengeluaranList.clear();
        try {
            FileInputStream fis = openFileInput(FILE_NAME);
            byte[] buf = new byte[fis.available()];
            fis.read(buf); fis.close();
            JSONArray arr = new JSONArray(new String(buf, "UTF-8"));
            for (int i = 0; i < arr.length(); i++) {
                pengeluaranList.add(Pengeluaran.fromJsonObject(arr.getJSONObject(i)));
            }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private double getTotalKategoriBulanIni(String kategori) {
        String bulanIni = new SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(new Date());
        double total = 0;
        for (Pengeluaran p : pengeluaranList) {
            if (p.getKategori().equals(kategori) && p.getTanggal().startsWith(bulanIni)) {
                total += p.getJumlah();
            }
        }
        return total;
    }

    private void showSetBudgetDialog(String kategori, int adapterPosition) {
        View view = LayoutInflater.from(this).inflate(android.R.layout.simple_list_item_1, null);
        TextInputLayout til = new TextInputLayout(this);
        TextInputEditText etBudget = new TextInputEditText(this);
        etBudget.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        etBudget.setHint("Budget (Rp)");
        long current = pref.getLong("budget_" + kategori, 0);
        if (current > 0) etBudget.setText(String.valueOf(current));
        til.addView(etBudget);

        new AlertDialog.Builder(this)
                .setTitle("Set Budget: " + kategori)
                .setView(til)
                .setPositiveButton("Simpan", (d, w) -> {
                    String val = etBudget.getText() != null
                            ? etBudget.getText().toString().trim() : "";
                    if (!TextUtils.isEmpty(val)) {
                        try {
                             long budget = Long.parseLong(val);
                             pref.edit().putLong("budget_" + kategori, budget).apply();
                             
                             // Reset alert state
                             SharedPreferences alertPref = getSharedPreferences("budget_alerts", MODE_PRIVATE);
                             alertPref.edit().putBoolean("alerted_" + kategori, false).apply();

                             recyclerBudget.getAdapter().notifyItemChanged(adapterPosition);
                             Toast.makeText(this, "Budget disimpan", Toast.LENGTH_SHORT).show();
                        } catch (NumberFormatException ex) {
                            Toast.makeText(this, "Angka tidak valid", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    // ─── Inner Adapter ────────────────────────────────────────────────────────
    class BudgetAdapter extends RecyclerView.Adapter<BudgetAdapter.VH> {

        class VH extends RecyclerView.ViewHolder {
            TextView txtIkon, txtKategori, txtStatus, txtTerpakai, txtLimit;
            ProgressBar progressBudget;
            android.widget.Button btnSetBudget;

            VH(View v) {
                super(v);
                txtIkon       = v.findViewById(R.id.txtIkon);
                txtKategori   = v.findViewById(R.id.txtKategori);
                txtStatus     = v.findViewById(R.id.txtStatus);
                txtTerpakai   = v.findViewById(R.id.txtTerpakai);
                txtLimit      = v.findViewById(R.id.txtLimit);
                progressBudget = v.findViewById(R.id.progressBudget);
                btnSetBudget  = v.findViewById(R.id.btnSetBudget);
            }
        }

        @Override
        public VH onCreateViewHolder(ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_budget, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(VH h, int pos) {
            String kat   = KATEGORI_LIST[pos];
            String ikon  = IKON_LIST[pos];
            long limit   = pref.getLong("budget_" + kat, 0);
            double total = getTotalKategoriBulanIni(kat);
            int progress = (limit > 0) ? (int) Math.min((total / limit) * 100, 100) : 0;

            h.txtIkon.setText(ikon);
            h.txtKategori.setText(kat);
            h.txtTerpakai.setText("Rp " + rupiahFormat.format(total));
            h.txtLimit.setText(limit > 0
                    ? "Limit: Rp " + rupiahFormat.format(limit) : "Belum ada limit");
            h.progressBudget.setProgress(progress);

            h.progressBudget.setProgress(progress);

            if (limit > 0 && total > limit) {
                h.txtStatus.setText("MELEBIHI BUDGET!");
                h.txtStatus.setTextColor(0xFFF44336);
                h.progressBudget.setProgressTintList(
                        android.content.res.ColorStateList.valueOf(0xFFF44336));
            } else if (limit > 0 && total >= limit * 0.8) {
                h.txtStatus.setText("Mendekati limit (" + progress + "%)");
                h.txtStatus.setTextColor(0xFFFF9800);
                h.progressBudget.setProgressTintList(
                        android.content.res.ColorStateList.valueOf(0xFFFF9800));
            } else {
                h.txtStatus.setText(limit > 0 ? progress + "% terpakai" : "Tap untuk set budget");
                h.txtStatus.setTextColor(h.itemView.getContext().getResources().getColor(R.color.gray_text));
                h.progressBudget.setProgressTintList(
                        android.content.res.ColorStateList.valueOf(h.itemView.getContext().getResources().getColor(R.color.colorPrimary)));
            }

            h.btnSetBudget.setOnClickListener(v ->
                    showSetBudgetDialog(kat, h.getAdapterPosition()));
        }

        @Override public int getItemCount() { return KATEGORI_LIST.length; }
    }

    @Override public boolean onSupportNavigateUp() { finish(); return true; }
}