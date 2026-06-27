package id.asfa.expensetracker;


import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import android.graphics.Color;
import android.os.Bundle;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TextView;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.utils.ColorTemplate;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.FileInputStream;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class StatistikActivity extends AppCompatActivity {

    private PieChart pieChart;
    private BarChart barChart;
    private TextView txtMingguIni, txtMingguLalu, txtSelisihMinggu;
    private TextView txtBulanIni, txtBulanLalu, txtSelisihBulan;
    private Spinner spinnerPeriode;

    private List<Pengeluaran> pengeluaranList = new ArrayList<>();
    private NumberFormat rupiahFormat;
    private static final String FILE_NAME = "pengeluaran.json";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistik);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        rupiahFormat = NumberFormat.getNumberInstance(new Locale("id", "ID"));

        txtMingguIni     = findViewById(R.id.txtMingguIni);
        txtMingguLalu    = findViewById(R.id.txtMingguLalu);
        txtSelisihMinggu = findViewById(R.id.txtSelisihMinggu);
        txtBulanIni      = findViewById(R.id.txtBulanIni);
        txtBulanLalu     = findViewById(R.id.txtBulanLalu);
        txtSelisihBulan  = findViewById(R.id.txtSelisihBulan);
        pieChart         = findViewById(R.id.pieChart);
        barChart         = findViewById(R.id.barChart);
        spinnerPeriode   = findViewById(R.id.spinnerPeriode);

        loadData();
        setupSpinner();
        updateRingkasanMinggu();
        updateRingkasanBulan();
        updatePieChart("Bulan Ini");
        updateBarChart();
    }

    private void loadData() {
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

    private void setupSpinner() {
        String[] periodeList = {"Minggu Ini", "Bulan Ini", "Bulan Lalu", "Semua"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, periodeList);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPeriode.setAdapter(adapter);
        spinnerPeriode.setSelection(1);
        spinnerPeriode.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> p, android.view.View v, int pos, long id) {
                updatePieChart(periodeList[pos]);
            }
            @Override public void onNothingSelected(AdapterView<?> p) {}
        });
    }

    private void updateRingkasanMinggu() {
        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.DAY_OF_WEEK, cal.getFirstDayOfWeek());
        String mingguIniStart = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.getTime());
        cal.add(Calendar.WEEK_OF_YEAR, -1);
        String mingguLaluStart = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.getTime());
        cal.add(Calendar.WEEK_OF_YEAR, 1);
        cal.add(Calendar.DAY_OF_YEAR, -1);
        String mingguLaluEnd = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.getTime());

        double totalIni = 0, totalLalu = 0;
        for (Pengeluaran p : pengeluaranList) {
            if (p.getTanggal().compareTo(mingguIniStart) >= 0) totalIni += p.getJumlah();
            else if (p.getTanggal().compareTo(mingguLaluStart) >= 0
                    && p.getTanggal().compareTo(mingguLaluEnd) <= 0) totalLalu += p.getJumlah();
        }
        double selisih = totalLalu == 0 ? 0 : ((totalIni - totalLalu) / totalLalu) * 100;

        txtMingguIni.setText("Rp " + rupiahFormat.format(totalIni));
        txtMingguLalu.setText("Rp " + rupiahFormat.format(totalLalu));
        txtSelisihMinggu.setText(String.format(Locale.getDefault(), "%+.1f%%", selisih));
    }

    private void updateRingkasanBulan() {
        String bulanIni  = new SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(new Date());
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.MONTH, -1);
        String bulanLalu = new SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(cal.getTime());

        double totalIni = 0, totalLalu = 0;
        for (Pengeluaran p : pengeluaranList) {
            if (p.getTanggal().startsWith(bulanIni))  totalIni  += p.getJumlah();
            if (p.getTanggal().startsWith(bulanLalu)) totalLalu += p.getJumlah();
        }
        double selisih = totalLalu == 0 ? 0 : ((totalIni - totalLalu) / totalLalu) * 100;

        txtBulanIni.setText("Rp " + rupiahFormat.format(totalIni));
        txtBulanLalu.setText("Rp " + rupiahFormat.format(totalLalu));
        txtSelisihBulan.setText(String.format(Locale.getDefault(), "%+.1f%%", selisih));
    }

    private void updatePieChart(String periode) {
        String bulanIni  = new SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(new Date());
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.MONTH, -1);
        String bulanLalu = new SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(cal.getTime());
        cal = Calendar.getInstance();
        cal.set(Calendar.DAY_OF_WEEK, cal.getFirstDayOfWeek());
        String mingguIniStart = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.getTime());

        Map<String, Double> dataKategori = new LinkedHashMap<>();
        for (Pengeluaran p : pengeluaranList) {
            boolean masuk = false;
            switch (periode) {
                case "Bulan Ini":  masuk = p.getTanggal().startsWith(bulanIni); break;
                case "Bulan Lalu": masuk = p.getTanggal().startsWith(bulanLalu); break;
                case "Minggu Ini": masuk = p.getTanggal().compareTo(mingguIniStart) >= 0; break;
                default:           masuk = true;
            }
            if (masuk) {
                dataKategori.merge(p.getKategori(), p.getJumlah(), Double::sum);
            }
        }

        List<PieEntry> entries = new ArrayList<>();
        for (Map.Entry<String, Double> e : dataKategori.entrySet()) {
            entries.add(new PieEntry(e.getValue().floatValue(), e.getKey()));
        }

        boolean isDark = getSharedPreferences("dark_mode", MODE_PRIVATE).getBoolean("enabled", false);
        int textColor = isDark ? Color.WHITE : Color.BLACK;

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(ColorTemplate.MATERIAL_COLORS);
        dataSet.setValueTextSize(11f);
        dataSet.setValueTextColor(Color.WHITE);

        pieChart.setData(new PieData(dataSet));
        pieChart.setUsePercentValues(true);
        pieChart.getDescription().setEnabled(false);
        pieChart.setEntryLabelColor(isDark ? Color.WHITE : Color.BLACK);
        pieChart.getLegend().setTextColor(textColor);
        pieChart.setHoleColor(Color.TRANSPARENT);
        pieChart.setHoleRadius(40f);
        pieChart.setTransparentCircleRadius(45f);
        pieChart.animateY(800);
        pieChart.invalidate();
    }

    private void updateBarChart() {
        // 7 hari terakhir
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        SimpleDateFormat labelSdf = new SimpleDateFormat("dd/MM", Locale.getDefault());
        Calendar cal = Calendar.getInstance();

        List<BarEntry> entries = new ArrayList<>();
        List<String> labels    = new ArrayList<>();

        for (int i = 6; i >= 0; i--) {
            cal = Calendar.getInstance();
            cal.add(Calendar.DAY_OF_YEAR, -i);
            String tanggal = sdf.format(cal.getTime());
            String label   = labelSdf.format(cal.getTime());
            labels.add(label);

            double total = 0;
            for (Pengeluaran p : pengeluaranList) {
                if (p.getTanggal().equals(tanggal)) total += p.getJumlah();
            }
            entries.add(new BarEntry(6 - i, (float) total));
        }

        boolean isDark = getSharedPreferences("dark_mode", MODE_PRIVATE).getBoolean("enabled", false);
        int textColor = isDark ? Color.WHITE : Color.BLACK;

        BarDataSet dataSet = new BarDataSet(entries, "Pengeluaran (Rp)");
        dataSet.setColor(Color.parseColor("#6200EE"));
        dataSet.setValueTextSize(9f);
        dataSet.setValueTextColor(textColor);

        barChart.setData(new BarData(dataSet));
        barChart.getDescription().setEnabled(false);
        barChart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(labels));
        barChart.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);
        barChart.getXAxis().setGranularity(1f);
        barChart.getXAxis().setTextColor(textColor);
        barChart.getAxisLeft().setTextColor(textColor);
        barChart.getLegend().setTextColor(textColor);
        barChart.getAxisRight().setEnabled(false);
        barChart.animateY(800);
        barChart.invalidate();
    }

    @Override
    public boolean onSupportNavigateUp() { finish(); return true; }
}