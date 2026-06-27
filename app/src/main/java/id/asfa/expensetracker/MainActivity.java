package id.asfa.expensetracker;


import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.BitmapShader;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.animation.ValueAnimator;
import android.graphics.drawable.BitmapDrawable;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ProgressBar;
import android.Manifest;
import android.content.ContentValues;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Environment;
import android.provider.MediaStore;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import android.widget.ArrayAdapter;
import android.widget.RadioGroup;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import android.media.RingtoneManager;
import android.speech.tts.TextToSpeech;
import android.widget.FrameLayout;
import android.widget.Switch;
import android.widget.ImageView;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import com.google.android.material.chip.Chip;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import android.graphics.Color;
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

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStreamWriter;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class MainActivity extends AppCompatActivity
        implements PengeluaranAdapter.OnItemClickListener, TextToSpeech.OnInitListener {

    private static final String TAG = "MainActivity";
    private static final String FILE_NAME = "pengeluaran.json";
    private static final String CHANNEL_ID = "budget_channel";
    private static final String PREF_DARK = "dark_mode";
    private static final String PREF_BUDGET = "budget_prefs";
    private static final String PREF_LAST_TAB = "last_tab";

    private RecyclerView recyclerView;
    private PengeluaranAdapter adapter;
    private List<Pengeluaran> pengeluaranList;   // data asli
    private List<Pengeluaran> filteredList;       // data setelah filter
    private FloatingActionButton fabAdd;
    private TextView txtTotalBulan, txtTotalHari, txtJumlahTransaksi, txtRataRata;
    private TextInputEditText etSearch;
    private LinearLayout filterContainer;
    private Spinner spinnerPeriode;
    private TextView txtEmpty;
    private TextToSpeech tts;
    private boolean ttsReady = false;
    private BottomNavigationView bottomNav;
    private FrameLayout frameTabContent;
    private View scrollViewBeranda;
    private int currentTab = R.id.nav_beranda;
    private com.google.android.material.appbar.AppBarLayout appBarLayout;
    private ActivityResultLauncher<String> imagePickerLauncher;
    private ImageView imgProfilFoto;
    private TextView txtProfilAvatarOverlay;

    private NumberFormat rupiahFormat;
    private int nextId = 100;
    private String filterKategori = "Semua";
    private String filterPeriode  = "Bulan Ini";

    private static final String[] KATEGORI_LIST =
            {"Semua", "Makanan", "Transportasi", "Hiburan", "Belanja", "Kesehatan", "Lainnya"};
    private static final String[] PERIODE_LIST =
            {"Hari Ini", "Minggu Ini", "Bulan Ini", "Bulan Lalu", "Semua"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Dark mode
        SharedPreferences pref = getSharedPreferences(PREF_DARK, MODE_PRIVATE);
        if (pref.getBoolean("enabled", false)) {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        }

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        TextView txtToolbarTitle = findViewById(R.id.txtToolbarTitle);
        setupLuxuryTitleShimmer(txtToolbarTitle);

        rupiahFormat = NumberFormat.getNumberInstance(new Locale("id", "ID"));

        txtTotalBulan      = findViewById(R.id.txtTotalBulan);
        txtTotalHari       = findViewById(R.id.txtTotalHari);
        txtJumlahTransaksi = findViewById(R.id.txtJumlahTransaksi);
        txtRataRata        = findViewById(R.id.txtRataRata);
        recyclerView       = findViewById(R.id.recyclerView);
        fabAdd             = findViewById(R.id.fabAdd);
        etSearch           = findViewById(R.id.etSearch);
        filterContainer    = findViewById(R.id.filterContainer);
        spinnerPeriode     = findViewById(R.id.spinnerPeriode);
        txtEmpty           = findViewById(R.id.txtEmpty);
        bottomNav          = findViewById(R.id.bottomNav);
        frameTabContent    = findViewById(R.id.frameTabContent);
        scrollViewBeranda  = findViewById(R.id.scrollViewBeranda);
        appBarLayout       = findViewById(R.id.appBarLayout);

        // Adjust frameTabContent bottom margin dynamically to prevent content from being cut off behind bottomNav
        bottomNav.addOnLayoutChangeListener((v, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> {
            int navHeight = bottomNav.getHeight();
            if (navHeight > 0) {
                // Adjust frameTabContent
                ViewGroup.MarginLayoutParams params = (ViewGroup.MarginLayoutParams) frameTabContent.getLayoutParams();
                if (params.bottomMargin != navHeight) {
                    params.bottomMargin = navHeight;
                    frameTabContent.setLayoutParams(params);
                }
                // Adjust FAB to always sit 16dp above the nav bar
                ViewGroup.MarginLayoutParams fabParams = (ViewGroup.MarginLayoutParams) fabAdd.getLayoutParams();
                int desiredFabBottom = navHeight + 16;
                if (fabParams.bottomMargin != desiredFabBottom) {
                    fabParams.bottomMargin = desiredFabBottom;
                    fabAdd.setLayoutParams(fabParams);
                }
            }
        });

        pengeluaranList = new ArrayList<>();
        filteredList    = new ArrayList<>();
        adapter = new PengeluaranAdapter(this, filteredList, this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        tts = new TextToSpeech(this, this);
        createNotificationChannel();
        setupFilterChips();
        setupPeriodeSpinner();
        setupSearch();
        setupSwipeToDelete();
        copyJsonFromAssetsIfNeeded();
        loadData();
        checkNotificationPermission();
        setupImagePicker();
        setupBottomNav();

        // Restore last active tab after recreate (e.g. dark mode toggle)
        int savedTab = getSharedPreferences(PREF_LAST_TAB, MODE_PRIVATE)
                .getInt("tab_id", R.id.nav_beranda);
        if (savedTab != R.id.nav_beranda) {
            bottomNav.setSelectedItemId(savedTab);
        }

        fabAdd.setOnClickListener(v -> showAddEditDialog(-1));
    }

    private void setupImagePicker() {
        imagePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null && imgProfilFoto != null) {
                        try {
                            InputStream is = getContentResolver().openInputStream(uri);
                            Bitmap bitmap = BitmapFactory.decodeStream(is);
                            Bitmap circular = getCircularBitmap(bitmap);
                            imgProfilFoto.setImageBitmap(circular);
                            if (txtProfilAvatarOverlay != null) {
                                txtProfilAvatarOverlay.setVisibility(View.GONE);
                            }
                            // Save URI to prefs
                            getSharedPreferences("profil_prefs", MODE_PRIVATE)
                                    .edit().putString("foto_uri", uri.toString()).apply();
                        } catch (Exception e) {
                            Toast.makeText(this, "Gagal memuat foto", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
    }

    private Bitmap getCircularBitmap(Bitmap bitmap) {
        int size = Math.min(bitmap.getWidth(), bitmap.getHeight());
        Bitmap output = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(output);
        Paint paint = new Paint();
        paint.setAntiAlias(true);
        paint.setShader(new BitmapShader(
                Bitmap.createScaledBitmap(bitmap, size, size, true),
                Shader.TileMode.CLAMP, Shader.TileMode.CLAMP));
        canvas.drawCircle(size / 2f, size / 2f, size / 2f, paint);
        return output;
    }

    // ─── Dark Mode ────────────────────────────────────────────────────────────
    private void toggleDarkMode() {
        SharedPreferences pref = getSharedPreferences(PREF_DARK, MODE_PRIVATE);
        boolean current = pref.getBoolean("enabled", false);
        pref.edit().putBoolean("enabled", !current).apply();
        recreate(); // restart activity agar tema diterapkan
    }

    // ─── Filter Chips Kategori ────────────────────────────────────────────────
    private void setupFilterChips() {
        filterContainer.removeAllViews();
        for (String kat : KATEGORI_LIST) {
            Chip chip = new Chip(this);
            chip.setText(kat);
            chip.setCheckable(true);
            chip.setChecked(kat.equals(filterKategori));
            chip.setChipBackgroundColorResource(
                    kat.equals(filterKategori) ? R.color.colorPrimary : R.color.gray_light);
            chip.setTextColor(kat.equals(filterKategori)
                    ? getResources().getColor(R.color.white)
                    : getResources().getColor(R.color.gray_text));
            chip.setOnClickListener(v -> {
                filterKategori = kat;
                setupFilterChips();
                applyFilter();
            });
            filterContainer.addView(chip);
        }
    }

    // ─── Spinner Periode ──────────────────────────────────────────────────────
    private void setupPeriodeSpinner() {
        ArrayAdapter<String> spAdapter = new ArrayAdapter<>(
                this, R.layout.item_spinner, PERIODE_LIST);
        spAdapter.setDropDownViewResource(R.layout.item_spinner_dropdown);
        spinnerPeriode.setAdapter(spAdapter);
        spinnerPeriode.setSelection(2); // default "Bulan Ini"
        spinnerPeriode.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                filterPeriode = PERIODE_LIST[pos];
                applyFilter();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    // ─── Search ───────────────────────────────────────────────────────────────
    private void setupSearch() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                applyFilter();
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    // ─── Apply Filter (search + kategori + periode) ───────────────────────────
    private void applyFilter() {
        String query = etSearch.getText() != null
                ? etSearch.getText().toString().toLowerCase().trim() : "";

        Calendar cal = Calendar.getInstance();
        String hariIni   = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.getTime());
        String bulanIni  = new SimpleDateFormat("yyyy-MM",    Locale.getDefault()).format(cal.getTime());
        cal.add(Calendar.MONTH, -1);
        String bulanLalu = new SimpleDateFormat("yyyy-MM",    Locale.getDefault()).format(cal.getTime());
        cal = Calendar.getInstance();
        cal.set(Calendar.DAY_OF_WEEK, cal.getFirstDayOfWeek());
        String mingguStart = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.getTime());

        filteredList.clear();
        for (Pengeluaran p : pengeluaranList) {
            // Filter kategori
            if (!filterKategori.equals("Semua") && !p.getKategori().equals(filterKategori)) continue;
            // Filter periode
            switch (filterPeriode) {
                case "Hari Ini":   if (!p.getTanggal().equals(hariIni))        continue; break;
                case "Minggu Ini": if (p.getTanggal().compareTo(mingguStart) < 0) continue; break;
                case "Bulan Ini":  if (!p.getTanggal().startsWith(bulanIni))   continue; break;
                case "Bulan Lalu": if (!p.getTanggal().startsWith(bulanLalu))  continue; break;
            }
            // Filter search
            if (!query.isEmpty()
                    && !p.getJudul().toLowerCase().contains(query)
                    && !p.getKategori().toLowerCase().contains(query)
                    && !p.getCatatan().toLowerCase().contains(query)) continue;

            filteredList.add(p);
        }

        adapter.notifyDataSetChanged();
        txtEmpty.setVisibility(filteredList.isEmpty() ? View.VISIBLE : View.GONE);
        updateSummary();
    }

    // ─── Copy seed JSON ───────────────────────────────────────────────────────
    private void copyJsonFromAssetsIfNeeded() {
        File file = new File(getFilesDir(), FILE_NAME);
        if (!file.exists()) {
            try {
                AssetManager am = getAssets();
                InputStream is  = am.open(FILE_NAME);
                byte[] buf = new byte[is.available()];
                is.read(buf); is.close();
                FileOutputStream fos = openFileOutput(FILE_NAME, MODE_PRIVATE);
                fos.write(buf); fos.close();
            } catch (Exception e) { Log.e(TAG, e.getMessage(), e); }
        }
    }

    // ─── Load Data ────────────────────────────────────────────────────────────
    private void loadData() {
        pengeluaranList.clear();
        try {
            FileInputStream fis = openFileInput(FILE_NAME);
            byte[] buf = new byte[fis.available()];
            fis.read(buf); fis.close();
            JSONArray arr = new JSONArray(new String(buf, "UTF-8"));
            for (int i = 0; i < arr.length(); i++) {
                Pengeluaran p = Pengeluaran.fromJsonObject(arr.getJSONObject(i));
                pengeluaranList.add(p);
                if (p.getId() >= nextId) nextId = p.getId() + 1;
            }
        } catch (Exception e) { Log.e(TAG, e.getMessage(), e); }
        applyFilter();
    }

    // ─── Simpan Data ──────────────────────────────────────────────────────────
    public void saveData() {
        saveData(null);
    }

    public void saveData(String affectedCategory) {
        try {
            JSONArray arr = new JSONArray();
            for (Pengeluaran p : pengeluaranList) arr.put(p.toJsonObject());
            FileOutputStream fos = openFileOutput(FILE_NAME, MODE_PRIVATE);
            fos.write(arr.toString().getBytes("UTF-8")); fos.close();
        } catch (Exception e) { Log.e(TAG, e.getMessage(), e); }
        applyFilter();
        if (affectedCategory != null) {
            checkBudget(affectedCategory);
        }
    }

    // ─── Update Summary Header ────────────────────────────────────────────────
    private void updateSummary() {
        String bulanIni = new SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(new Date());
        String hariIni  = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        double totalBulan = 0, totalHari = 0;
        Set<String> hariUnik = new HashSet<>();

        for (Pengeluaran p : pengeluaranList) {
            if (p.getTanggal().startsWith(bulanIni)) {
                totalBulan += p.getJumlah();
                hariUnik.add(p.getTanggal());
            }
            if (p.getTanggal().equals(hariIni)) totalHari += p.getJumlah();
        }

        double rataRata = hariUnik.isEmpty() ? 0 : totalBulan / hariUnik.size();

        txtTotalBulan.setText("Rp " + rupiahFormat.format(totalBulan));
        txtTotalHari.setText("Rp " + rupiahFormat.format(totalHari));
        txtJumlahTransaksi.setText(String.valueOf(pengeluaranList.size()));
        txtRataRata.setText("Rp " + rupiahFormat.format(rataRata));
    }

    // ─── Budget Check & Notifikasi ────────────────────────────────────────────
    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel ch = new NotificationChannel(
                    CHANNEL_ID, "Budget Alert", NotificationManager.IMPORTANCE_HIGH);
            ch.setDescription("Notifikasi saat pengeluaran melebihi budget");
            ch.enableLights(true);
            ch.enableVibration(true);
            getSystemService(NotificationManager.class).createNotificationChannel(ch);
        }
    }

    public void checkBudget(String kat) {
        SharedPreferences pref = getSharedPreferences(PREF_BUDGET, MODE_PRIVATE);
        long limit = pref.getLong("budget_" + kat, 0);
        if (limit <= 0) return;

        String bulanIni = new SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(new Date());
        double total = 0;
        for (Pengeluaran p : pengeluaranList) {
            if (p.getKategori().equals(kat) && p.getTanggal().startsWith(bulanIni)) {
                total += p.getJumlah();
            }
        }

        SharedPreferences alertPref = getSharedPreferences("budget_alerts", MODE_PRIVATE);
        if (total > limit) {
            boolean alreadyAlerted = alertPref.getBoolean("alerted_" + kat, false);
            if (!alreadyAlerted) {
                // Set alerted flag
                alertPref.edit().putBoolean("alerted_" + kat, true).apply();

                Uri soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
                NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                        .setSmallIcon(android.R.drawable.ic_dialog_alert)
                        .setContentTitle("Budget " + kat + " Terlampaui!")
                        .setContentText("Pengeluaran Rp " + rupiahFormat.format(total)
                                + " melebihi budget Rp " + rupiahFormat.format(limit))
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setSound(soundUri)
                        .setDefaults(NotificationCompat.DEFAULT_ALL)
                        .setAutoCancel(true);

                if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
                    NotificationManagerCompat.from(this).notify(kat.hashCode(), builder.build());
                } else if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                    NotificationManagerCompat.from(this).notify(kat.hashCode(), builder.build());
                }

                // Speak budget alert using TTS in Indonesian
                if (ttsReady && tts != null) {
                    String pesan = "Budget " + kat + " terlampaui!";
                    tts.speak(pesan, TextToSpeech.QUEUE_FLUSH, null, "budget_" + kat);
                }
            }
        } else {
            // Reset alerted flag if it falls back under the limit
            alertPref.edit().putBoolean("alerted_" + kat, false).apply();
        }
    }

    private static final int REQUEST_NOTIFICATION_PERMISSION = 113;

    private void checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        REQUEST_NOTIFICATION_PERMISSION);
            }
        }
    }

    // ─── Export CSV ───────────────────────────────────────────────────────────
    private static final int REQUEST_WRITE_STORAGE = 112;

    private void exportCsv() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            saveCsvToDownloadsMediaStore();
        } else {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this,
                        new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE},
                        REQUEST_WRITE_STORAGE);
            } else {
                saveCsvToDownloadsLegacy();
            }
        }
    }

    private void saveCsvToDownloadsMediaStore() {
        try {
            String fileName = "pengeluaran_"
                    + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date())
                    + ".csv";

            ContentValues values = new ContentValues();
            values.put(MediaStore.Downloads.DISPLAY_NAME, fileName);
            values.put(MediaStore.Downloads.MIME_TYPE, "text/csv");
            values.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);

            Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
            if (uri != null) {
                try (java.io.OutputStream os = getContentResolver().openOutputStream(uri);
                     OutputStreamWriter writer = new OutputStreamWriter(os, "UTF-8")) {
                    
                    writer.write("ID,Judul,Kategori,Jumlah,Tanggal,Catatan\n");
                    for (Pengeluaran p : pengeluaranList) {
                        writer.write(p.getId() + ","
                                + "\"" + p.getJudul().replace("\"", "\"\"") + "\","
                                + p.getKategori() + ","
                                + (long) p.getJumlah() + ","
                                + p.getTanggal() + ","
                                + "\"" + p.getCatatan().replace("\"", "\"\"") + "\"\n");
                    }
                    writer.flush();
                }
                Toast.makeText(this, "CSV berhasil disimpan ke folder Download:\n" + fileName, Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, "Gagal membuat file CSV.", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Gagal export: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void saveCsvToDownloadsLegacy() {
        try {
            String fileName = "pengeluaran_"
                    + new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date())
                    + ".csv";
            
            File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
            if (!downloadsDir.exists()) {
                downloadsDir.mkdirs();
            }
            File file = new File(downloadsDir, fileName);
            FileOutputStream fos = new FileOutputStream(file);
            OutputStreamWriter writer = new OutputStreamWriter(fos, "UTF-8");

            writer.write("ID,Judul,Kategori,Jumlah,Tanggal,Catatan\n");
            for (Pengeluaran p : pengeluaranList) {
                writer.write(p.getId() + ","
                        + "\"" + p.getJudul().replace("\"", "\"\"") + "\","
                        + p.getKategori() + ","
                        + (long) p.getJumlah() + ","
                        + p.getTanggal() + ","
                        + "\"" + p.getCatatan().replace("\"", "\"\"") + "\"\n");
            }
            writer.close();

            Toast.makeText(this, "CSV disimpan ke folder Download:\n" + file.getAbsolutePath(), Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            Toast.makeText(this, "Gagal export: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_WRITE_STORAGE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                saveCsvToDownloadsLegacy();
            } else {
                Toast.makeText(this, "Izin penyimpanan ditolak. Gagal mengekspor CSV.", Toast.LENGTH_SHORT).show();
            }
        }
    }

    // ─── Swipe to Delete ──────────────────────────────────────────────────────
    private void setupSwipeToDelete() {
        new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(
                0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override public boolean onMove(@NonNull RecyclerView rv,
                                            @NonNull RecyclerView.ViewHolder vh,
                                            @NonNull RecyclerView.ViewHolder t) { return false; }
            @Override public void onSwiped(@NonNull RecyclerView.ViewHolder vh, int dir) {
                Pengeluaran toRemove = filteredList.get(vh.getAdapterPosition());
                pengeluaranList.remove(toRemove);
                saveData(toRemove.getKategori());
                Toast.makeText(MainActivity.this, "Dihapus", Toast.LENGTH_SHORT).show();
            }
        }).attachToRecyclerView(recyclerView);
    }

    // ─── Dialog Tambah / Edit ─────────────────────────────────────────────────
    private void showAddEditDialog(int positionInFiltered) {
        boolean isEdit = positionInFiltered >= 0;
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_pengeluaran, null);

        TextInputEditText etJudul   = view.findViewById(R.id.etJudul);
        TextInputEditText etJumlah  = view.findViewById(R.id.etJumlah);
        TextInputEditText etTanggal = view.findViewById(R.id.etTanggal);
        TextInputEditText etCatatan = view.findViewById(R.id.etCatatan);
        RadioGroup rg1 = view.findViewById(R.id.radioKategori);
        RadioGroup rg2 = view.findViewById(R.id.radioKategori2);

        rg1.setOnCheckedChangeListener((g, id) -> { if (id != -1) rg2.clearCheck(); });
        rg2.setOnCheckedChangeListener((g, id) -> { if (id != -1) rg1.clearCheck(); });

        String hariIni = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());

        Pengeluaran editTarget = null;
        if (isEdit) {
            editTarget = filteredList.get(positionInFiltered);
            etJudul.setText(editTarget.getJudul());
            etJumlah.setText(String.valueOf((long) editTarget.getJumlah()));
            etTanggal.setText(editTarget.getTanggal());
            etCatatan.setText(editTarget.getCatatan());
            setKategoriRadio(rg1, rg2, editTarget.getKategori());
        } else {
            etTanggal.setText(hariIni);
            rg1.check(R.id.rbMakanan);
        }

        final Pengeluaran finalEditTarget = editTarget;
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(isEdit ? "Edit Pengeluaran" : "Tambah Pengeluaran")
                .setView(view)
                .setPositiveButton("Simpan", null)
                .setNegativeButton("Batal", null)
                .create();

        dialog.setOnShowListener(d -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                String judul   = etJudul.getText()   != null ? etJudul.getText().toString().trim()   : "";
                String jumlahS = etJumlah.getText()  != null ? etJumlah.getText().toString().trim()  : "";
                String tanggal = etTanggal.getText() != null ? etTanggal.getText().toString().trim() : "";
                String catatan = etCatatan.getText() != null ? etCatatan.getText().toString().trim() : "";
                String kategori = getSelectedKategori(rg1, rg2);

                if (TextUtils.isEmpty(judul))  { etJudul.setError("Judul wajib diisi"); return; }
                if (TextUtils.isEmpty(jumlahS)){ etJumlah.setError("Jumlah wajib diisi"); return; }
                if (TextUtils.isEmpty(tanggal)){ etTanggal.setError("Tanggal wajib diisi"); return; }

                double jumlah;
                try { jumlah = evaluateExpression(jumlahS); }
                catch (Exception ex) { etJumlah.setError("Format angka/rumus tidak valid"); return; }

                if (isEdit && finalEditTarget != null) {
                    finalEditTarget.setJudul(judul);
                    finalEditTarget.setKategori(kategori);
                    finalEditTarget.setJumlah(jumlah);
                    finalEditTarget.setTanggal(tanggal);
                    finalEditTarget.setCatatan(catatan);
                    Toast.makeText(this, "Data diupdate", Toast.LENGTH_SHORT).show();
                } else {
                    Pengeluaran p = new Pengeluaran(nextId++, judul, kategori, jumlah, tanggal, catatan);
                    pengeluaranList.add(0, p);
                    Toast.makeText(this, "Ditambahkan", Toast.LENGTH_SHORT).show();
                }
                saveData(kategori);
                dialog.dismiss();
            });
        });
        dialog.show();
    }

    private String getSelectedKategori(RadioGroup rg1, RadioGroup rg2) {
        int id = rg1.getCheckedRadioButtonId() != -1
                ? rg1.getCheckedRadioButtonId() : rg2.getCheckedRadioButtonId();
        if (id == R.id.rbMakanan)      return "Makanan";
        if (id == R.id.rbTransportasi) return "Transportasi";
        if (id == R.id.rbHiburan)      return "Hiburan";
        if (id == R.id.rbBelanja)      return "Belanja";
        if (id == R.id.rbKesehatan)    return "Kesehatan";
        return "Lainnya";
    }

    private void setKategoriRadio(RadioGroup rg1, RadioGroup rg2, String kategori) {
        rg1.clearCheck(); rg2.clearCheck();
        switch (kategori) {
            case "Makanan":      rg1.check(R.id.rbMakanan);      break;
            case "Transportasi": rg1.check(R.id.rbTransportasi); break;
            case "Hiburan":      rg1.check(R.id.rbHiburan);      break;
            case "Belanja":      rg2.check(R.id.rbBelanja);      break;
            case "Kesehatan":    rg2.check(R.id.rbKesehatan);    break;
            default:             rg2.check(R.id.rbLainnya);      break;
        }
    }

    @Override public void onItemClick(int position) { showAddEditDialog(position); }

    @Override public void onItemLongClick(int position) {
        new AlertDialog.Builder(this)
                .setTitle("Hapus Pengeluaran")
                .setMessage("Yakin ingin menghapus?")
                .setPositiveButton("Ya", (d, w) -> {
                    Pengeluaran toRemove = filteredList.get(position);
                    pengeluaranList.remove(toRemove);
                    saveData(toRemove.getKategori());
                    Toast.makeText(this, "Dihapus", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Tidak", (d, w) -> {
                    adapter.notifyItemChanged(position);
                    d.dismiss();
                }).show();
    }

    private double evaluateExpression(String str) {
        if (str == null || str.trim().isEmpty()) return 0;
        // Clean spaces and replace common user mistakes
        final String s = str.replaceAll("\\s+", "").replace(',', '.');
        return new Object() {
            int pos = -1, ch;
            void nextChar() {
                ch = (++pos < s.length()) ? s.charAt(pos) : -1;
            }
            boolean eat(int charToEat) {
                while (ch == ' ') nextChar();
                if (ch == charToEat) {
                    nextChar();
                    return true;
                }
                return false;
            }
            double parse() {
                nextChar();
                double x = parseExpression();
                if (pos < s.length()) throw new RuntimeException("Unexpected: " + (char)ch);
                return x;
            }
            double parseExpression() {
                double x = parseTerm();
                for (;;) {
                    if      (eat('+')) x += parseTerm();
                    else if (eat('-')) x -= parseTerm();
                    else return x;
                }
            }
            double parseTerm() {
                double x = parseFactor();
                for (;;) {
                    if      (eat('*')) x *= parseFactor();
                    else if (eat('/')) {
                        double divisor = parseFactor();
                        if (divisor == 0) throw new ArithmeticException("Divide by zero");
                        x /= divisor;
                    }
                    else return x;
                }
            }
            double parseFactor() {
                if (eat('+')) return parseFactor();
                if (eat('-')) return -parseFactor();
                double x;
                int startPos = this.pos;
                if ((ch >= '0' && ch <= '9') || ch == '.') {
                    while ((ch >= '0' && ch <= '9') || ch == '.') nextChar();
                    x = Double.parseDouble(s.substring(startPos, this.pos));
                } else {
                    throw new RuntimeException("Unexpected: " + (char)ch);
                }
                return x;
            }
        }.parse();
    }

    // ─── Bottom Navigation (3 tabs: Beranda, Pengaturan, Profil) ──────────────
    private void setupBottomNav() {
        bottomNav.setSelectedItemId(R.id.nav_beranda);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_beranda) {
                currentTab = id;
                appBarLayout.setVisibility(View.VISIBLE);
                scrollViewBeranda.setVisibility(View.VISIBLE);
                frameTabContent.setVisibility(View.GONE);
                fabAdd.setVisibility(View.VISIBLE);
                if (getSupportActionBar() != null) getSupportActionBar().show();
                return true;
            } else if (id == R.id.nav_pengaturan) {
                currentTab = id;
                appBarLayout.setVisibility(View.GONE);
                scrollViewBeranda.setVisibility(View.GONE);
                frameTabContent.setVisibility(View.VISIBLE);
                fabAdd.setVisibility(View.GONE);
                if (getSupportActionBar() != null) getSupportActionBar().hide();
                showPengaturanTab();
                return true;
            } else if (id == R.id.nav_profil) {
                currentTab = id;
                appBarLayout.setVisibility(View.GONE);
                scrollViewBeranda.setVisibility(View.GONE);
                frameTabContent.setVisibility(View.VISIBLE);
                fabAdd.setVisibility(View.GONE);
                if (getSupportActionBar() != null) getSupportActionBar().hide();
                showProfilTab();
                return true;
            }
            return false;
        });
    }

    @Override
    public void onBackPressed() {
        if (bottomNav.getSelectedItemId() != R.id.nav_beranda) {
            bottomNav.setSelectedItemId(R.id.nav_beranda);
        } else {
            super.onBackPressed();
        }
    }

    // ─── Tab Pengaturan ────────────────────────────────────────────────────────
    private void showPengaturanTab() {
        frameTabContent.removeAllViews();
        View v = LayoutInflater.from(this).inflate(R.layout.fragment_pengaturan, frameTabContent, false);
        frameTabContent.addView(v);

        SharedPreferences prefDark = getSharedPreferences(PREF_DARK, MODE_PRIVATE);
        SharedPreferences prefProfil = getSharedPreferences("profil_prefs", MODE_PRIVATE);

        // Load profile photo/name into the header
        ImageView imgAvatar = v.findViewById(R.id.imgPengaturanAvatar);
        TextView txtInisial = v.findViewById(R.id.txtPengaturanInisial);
        TextView txtNamaPengaturan = v.findViewById(R.id.txtPengaturanNama);

        String savedNama = prefProfil.getString("nama", "");
        String savedFotoUri = prefProfil.getString("foto_uri", "");

        if (!savedNama.isEmpty()) {
            txtNamaPengaturan.setText(savedNama);
            txtInisial.setText(String.valueOf(savedNama.charAt(0)).toUpperCase());
        } else {
            txtNamaPengaturan.setText("Pengaturan");
            txtInisial.setText("⚙");
        }

        if (!savedFotoUri.isEmpty()) {
            try {
                InputStream isFoto = getContentResolver().openInputStream(android.net.Uri.parse(savedFotoUri));
                Bitmap bmp = BitmapFactory.decodeStream(isFoto);
                imgAvatar.setImageBitmap(getCircularBitmap(bmp));
                txtInisial.setVisibility(View.GONE);
            } catch (Exception ignored) {
                imgAvatar.setImageBitmap(null);
                txtInisial.setVisibility(View.VISIBLE);
            }
        } else {
            imgAvatar.setImageBitmap(null);
            txtInisial.setVisibility(View.VISIBLE);
        }

        // Statistik
        v.findViewById(R.id.rowStatistik).setOnClickListener(x -> showStatistikTab());

        // Budget
        v.findViewById(R.id.rowBudget).setOnClickListener(x -> showBudgetTab());

        // Target Tabungan
        v.findViewById(R.id.rowTargetTabunganPengaturan).setOnClickListener(x ->
                startActivity(new Intent(this, TabunganActivity.class)));

        // Export CSV
        v.findViewById(R.id.rowExportCsvPengaturan).setOnClickListener(x -> exportCsv());

        // Dark Mode switch
        Switch switchDark = v.findViewById(R.id.switchDarkModePengaturan);
        switchDark.setChecked(prefDark.getBoolean("enabled", false));
        v.findViewById(R.id.rowDarkModePengaturan).setOnClickListener(x -> {
            boolean cur = prefDark.getBoolean("enabled", false);
            prefDark.edit().putBoolean("enabled", !cur).apply();
            // Save current tab so it can be restored after recreate()
            getSharedPreferences(PREF_LAST_TAB, MODE_PRIVATE)
                    .edit().putInt("tab_id", currentTab).apply();
            recreate();
        });

        // Notifikasi Budget switch (info only / future use)
        Switch switchNotif = v.findViewById(R.id.switchNotifikasiBudget);
        SharedPreferences prefNotif = getSharedPreferences("notif_prefs", MODE_PRIVATE);
        switchNotif.setChecked(prefNotif.getBoolean("budget_notif", true));
        v.findViewById(R.id.rowNotifikasiBudget).setOnClickListener(x -> {
            boolean cur = prefNotif.getBoolean("budget_notif", true);
            prefNotif.edit().putBoolean("budget_notif", !cur).apply();
            switchNotif.setChecked(!cur);
            Toast.makeText(this,
                    !cur ? "Notifikasi budget diaktifkan" : "Notifikasi budget dinonaktifkan",
                    Toast.LENGTH_SHORT).show();
        });

        // Setup sparkling watermark
        TextView txtWatermark = v.findViewById(R.id.txtWatermarkTentang);
        setupSparklingWatermark(txtWatermark);
    }

    private void showStatistikTab() {
        frameTabContent.removeAllViews();
        View statView = LayoutInflater.from(this).inflate(R.layout.activity_statistik, frameTabContent, false);
        frameTabContent.addView(statView);

        // Hide back arrow in Toolbar
        Toolbar toolbar = statView.findViewById(R.id.toolbar);
        if (toolbar != null) {
            toolbar.setNavigationIcon(null);
        }

        TextView txtMingguIni     = statView.findViewById(R.id.txtMingguIni);
        TextView txtMingguLalu    = statView.findViewById(R.id.txtMingguLalu);
        TextView txtSelisihMinggu = statView.findViewById(R.id.txtSelisihMinggu);
        TextView txtBulanIni      = statView.findViewById(R.id.txtBulanIni);
        TextView txtBulanLalu     = statView.findViewById(R.id.txtBulanLalu);
        TextView txtSelisihBulan  = statView.findViewById(R.id.txtSelisihBulan);
        PieChart pieChart         = statView.findViewById(R.id.pieChart);
        BarChart barChart         = statView.findViewById(R.id.barChart);
        Spinner spinnerPeriodeStat = statView.findViewById(R.id.spinnerPeriode);

        // Update Ringkasan Minggu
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

        // Update Ringkasan Bulan
        String bulanIni  = new SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(new Date());
        cal = Calendar.getInstance();
        cal.add(Calendar.MONTH, -1);
        String bulanLalu = new SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(cal.getTime());

        double totalBulanIni = 0, totalBulanLalu = 0;
        for (Pengeluaran p : pengeluaranList) {
            if (p.getTanggal().startsWith(bulanIni))  totalBulanIni  += p.getJumlah();
            if (p.getTanggal().startsWith(bulanLalu)) totalBulanLalu += p.getJumlah();
        }
        double selisihBulan = totalBulanLalu == 0 ? 0 : ((totalBulanIni - totalBulanLalu) / totalBulanLalu) * 100;

        txtBulanIni.setText("Rp " + rupiahFormat.format(totalBulanIni));
        txtBulanLalu.setText("Rp " + rupiahFormat.format(totalBulanLalu));
        txtSelisihBulan.setText(String.format(Locale.getDefault(), "%+.1f%%", selisihBulan));

        // Update Bar Chart
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        SimpleDateFormat labelSdf = new SimpleDateFormat("dd/MM", Locale.getDefault());
        List<BarEntry> barEntries = new ArrayList<>();
        List<String> barLabels    = new ArrayList<>();

        for (int i = 6; i >= 0; i--) {
            cal = Calendar.getInstance();
            cal.add(Calendar.DAY_OF_YEAR, -i);
            String tanggal = sdf.format(cal.getTime());
            String label   = labelSdf.format(cal.getTime());
            barLabels.add(label);

            double total = 0;
            for (Pengeluaran p : pengeluaranList) {
                if (p.getTanggal().equals(tanggal)) total += p.getJumlah();
            }
            barEntries.add(new BarEntry(6 - i, (float) total));
        }

        boolean isDark = getSharedPreferences(PREF_DARK, MODE_PRIVATE).getBoolean("enabled", false);
        int textColor = isDark ? Color.WHITE : Color.BLACK;

        BarDataSet barDataSet = new BarDataSet(barEntries, "Pengeluaran (Rp)");
        barDataSet.setColor(Color.parseColor("#6200EE"));
        barDataSet.setValueTextSize(9f);
        barDataSet.setValueTextColor(textColor);

        barChart.setData(new BarData(barDataSet));
        barChart.getDescription().setEnabled(false);
        barChart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(barLabels));
        barChart.getXAxis().setPosition(XAxis.XAxisPosition.BOTTOM);
        barChart.getXAxis().setGranularity(1f);
        barChart.getXAxis().setTextColor(textColor);
        barChart.getAxisLeft().setTextColor(textColor);
        barChart.getLegend().setTextColor(textColor);
        barChart.getAxisRight().setEnabled(false);
        barChart.animateY(800);
        barChart.invalidate();

        // Helper to update Pie Chart
        java.util.function.Consumer<String> updatePie = (periode) -> {
            String bIni  = new SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(new Date());
            Calendar c = Calendar.getInstance();
            c.add(Calendar.MONTH, -1);
            String bLalu = new SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(c.getTime());
            c = Calendar.getInstance();
            c.set(Calendar.DAY_OF_WEEK, c.getFirstDayOfWeek());
            String mIniStart = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(c.getTime());

            java.util.Map<String, Double> dataKategori = new java.util.LinkedHashMap<>();
            for (Pengeluaran p : pengeluaranList) {
                boolean masuk = false;
                switch (periode) {
                    case "Bulan Ini":  masuk = p.getTanggal().startsWith(bIni); break;
                    case "Bulan Lalu": masuk = p.getTanggal().startsWith(bLalu); break;
                    case "Minggu Ini": masuk = p.getTanggal().compareTo(mIniStart) >= 0; break;
                    default:           masuk = true;
                }
                if (masuk) {
                    dataKategori.merge(p.getKategori(), p.getJumlah(), Double::sum);
                }
            }

            List<PieEntry> entries = new ArrayList<>();
            for (java.util.Map.Entry<String, Double> e : dataKategori.entrySet()) {
                entries.add(new PieEntry(e.getValue().floatValue(), e.getKey()));
            }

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
        };

        // Setup Spinner using custom spinner layouts to prevent white text issue!
        String[] periodeList = {"Minggu Ini", "Bulan Ini", "Bulan Lalu", "Semua"};
        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(
                this, R.layout.item_spinner, periodeList);
        spinnerAdapter.setDropDownViewResource(R.layout.item_spinner_dropdown);
        spinnerPeriodeStat.setAdapter(spinnerAdapter);
        spinnerPeriodeStat.setSelection(1); // default "Bulan Ini"
        spinnerPeriodeStat.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> p, android.view.View v, int pos, long id) {
                updatePie.accept(periodeList[pos]);
            }
            @Override public void onNothingSelected(AdapterView<?> p) {}
        });

        // Trigger initial pie chart draw
        updatePie.accept("Bulan Ini");
    }

    private void showBudgetTab() {
        frameTabContent.removeAllViews();
        View budgetView = LayoutInflater.from(this).inflate(R.layout.activity_budget, frameTabContent, false);
        frameTabContent.addView(budgetView);

        // Hide back arrow in Toolbar
        Toolbar toolbar = budgetView.findViewById(R.id.toolbar);
        if (toolbar != null) {
            toolbar.setNavigationIcon(null);
        }

        RecyclerView recyclerBudget = budgetView.findViewById(R.id.recyclerBudget);
        recyclerBudget.setLayoutManager(new LinearLayoutManager(this));

        // Use custom adapter or adapter class inside MainActivity
        recyclerBudget.setAdapter(new RecyclerView.Adapter<RecyclerView.ViewHolder>() {
            private final String[] KATEGORI_LIST =
                    {"Makanan","Transportasi","Hiburan","Belanja","Kesehatan","Lainnya"};
            private final String[] IKON_LIST =
                    {"M","T","H","B","K","L"};
            private final SharedPreferences prefBudget = getSharedPreferences(PREF_BUDGET, MODE_PRIVATE);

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

            @NonNull
            @Override
            public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
                View v = LayoutInflater.from(parent.getContext())
                        .inflate(R.layout.item_budget, parent, false);
                return new VH(v);
            }

            @Override
            public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int pos) {
                VH h = (VH) holder;
                String kat   = KATEGORI_LIST[pos];
                String ikon  = IKON_LIST[pos];
                long limit   = prefBudget.getLong("budget_" + kat, 0);
                
                // Get monthly total for category
                String bulanIni = new SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(new Date());
                double total = 0;
                for (Pengeluaran p : pengeluaranList) {
                    if (p.getKategori().equals(kat) && p.getTanggal().startsWith(bulanIni)) {
                        total += p.getJumlah();
                    }
                }

                int progress = (limit > 0) ? (int) Math.min((total / limit) * 100, 100) : 0;

                h.txtIkon.setText(ikon);
                h.txtKategori.setText(kat);
                h.txtTerpakai.setText("Rp " + rupiahFormat.format(total));
                h.txtLimit.setText(limit > 0
                        ? "Limit: Rp " + rupiahFormat.format(limit) : "Belum ada limit");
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

                h.btnSetBudget.setOnClickListener(v -> {
                    // Show Set Budget dialog
                    TextInputLayout til = new TextInputLayout(MainActivity.this);
                    til.setBoxBackgroundMode(TextInputLayout.BOX_BACKGROUND_OUTLINE);
                    til.setBoxStrokeColor(getResources().getColor(R.color.colorPrimary));
                    TextInputEditText etBudget = new TextInputEditText(MainActivity.this);
                    etBudget.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
                    etBudget.setHint("Budget (Rp)");
                    long current = prefBudget.getLong("budget_" + kat, 0);
                    if (current > 0) etBudget.setText(String.valueOf(current));
                    til.addView(etBudget);

                    new AlertDialog.Builder(MainActivity.this)
                            .setTitle("Set Budget: " + kat)
                            .setView(til)
                            .setPositiveButton("Simpan", (d, w) -> {
                                String val = etBudget.getText() != null
                                        ? etBudget.getText().toString().trim() : "";
                                if (!TextUtils.isEmpty(val)) {
                                    try {
                                        long newLimit = Long.parseLong(val);
                                        prefBudget.edit().putLong("budget_" + kat, newLimit).apply();
                                        
                                        // Reset alert state
                                        SharedPreferences alertPref = getSharedPreferences("budget_alerts", MODE_PRIVATE);
                                        alertPref.edit().putBoolean("alerted_" + kat, false).apply();
                                        
                                        notifyItemChanged(pos);
                                        Toast.makeText(MainActivity.this, "Budget disimpan", Toast.LENGTH_SHORT).show();
                                        
                                        // Trigger budget check immediately in case the new limit is lower
                                        checkBudget(kat);
                                    } catch (NumberFormatException ex) {
                                        Toast.makeText(MainActivity.this, "Angka tidak valid", Toast.LENGTH_SHORT).show();
                                    }
                                }
                            })
                            .setNegativeButton("Batal", null)
                            .show();
                });
            }

            @Override
            public int getItemCount() {
                return KATEGORI_LIST.length;
            }
        });
    }

    private void showProfilTab() {
        frameTabContent.removeAllViews();
        View profilView = LayoutInflater.from(this).inflate(R.layout.fragment_profil, frameTabContent, false);
        frameTabContent.addView(profilView);

        SharedPreferences prefProfil = getSharedPreferences("profil_prefs", MODE_PRIVATE);
        NumberFormat fmt = NumberFormat.getNumberInstance(new Locale("id", "ID"));

        // References
        com.google.android.material.textfield.TextInputEditText etNama = profilView.findViewById(R.id.etProfilNama);
        TextView txtNamaDisplay   = profilView.findViewById(R.id.txtProfilNama);
        imgProfilFoto             = profilView.findViewById(R.id.imgProfilFoto);
        txtProfilAvatarOverlay    = profilView.findViewById(R.id.txtProfilAvatar);

        // Load saved name
        String savedName = prefProfil.getString("nama", "");
        if (!savedName.isEmpty()) {
            etNama.setText(savedName);
            txtNamaDisplay.setText(savedName);
            txtProfilAvatarOverlay.setText(String.valueOf(savedName.charAt(0)).toUpperCase());
        }

        // Load saved photo
        String savedFotoUri = prefProfil.getString("foto_uri", "");
        if (!savedFotoUri.isEmpty()) {
            try {
                InputStream is = getContentResolver().openInputStream(android.net.Uri.parse(savedFotoUri));
                Bitmap bitmap = BitmapFactory.decodeStream(is);
                imgProfilFoto.setImageBitmap(getCircularBitmap(bitmap));
                txtProfilAvatarOverlay.setVisibility(View.GONE);
            } catch (Exception ignored) {}
        }

        // Tap avatar to pick photo
        profilView.findViewById(R.id.frameAvatarProfil).setOnClickListener(v ->
                imagePickerLauncher.launch("image/*"));

        // Stats
        String bulanIni = new SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(new Date());
        double totalBulan = 0;
        java.util.Map<String, Double> kategoriMap = new java.util.HashMap<>();
        for (Pengeluaran p : pengeluaranList) {
            if (p.getTanggal().startsWith(bulanIni)) totalBulan += p.getJumlah();
            kategoriMap.merge(p.getKategori(), p.getJumlah(), Double::sum);
        }
        String topKategori = kategoriMap.entrySet().stream()
                .max(java.util.Map.Entry.comparingByValue())
                .map(java.util.Map.Entry::getKey)
                .orElse("-");
        ((TextView) profilView.findViewById(R.id.txtProfilTotalTransaksi)).setText(String.valueOf(pengeluaranList.size()));
        ((TextView) profilView.findViewById(R.id.txtProfilTotalBulan)).setText("Rp " + fmt.format(totalBulan));
        ((TextView) profilView.findViewById(R.id.txtProfilKategoriTerbanyak)).setText(topKategori);

        // Save profil button
        profilView.findViewById(R.id.btnSimpanProfil).setOnClickListener(v -> {
            String nama = etNama.getText() != null ? etNama.getText().toString().trim() : "";
            if (nama.isEmpty()) { etNama.setError("Nama wajib diisi"); return; }
            prefProfil.edit().putString("nama", nama).apply();
            txtNamaDisplay.setText(nama);
            txtProfilAvatarOverlay.setText(String.valueOf(nama.charAt(0)).toUpperCase());
            Toast.makeText(this, "✅ Profil disimpan!", Toast.LENGTH_SHORT).show();
        });

        // Setup sparkling watermark
        TextView txtWatermark = profilView.findViewById(R.id.txtWatermarkProfil);
        setupSparklingWatermark(txtWatermark);
    }

    private void setupSparklingWatermark(TextView textView) {
        if (textView == null) return;
        textView.setText("asfa");
        textView.post(() -> {
            int measuredWidth = textView.getWidth();
            final int width = (measuredWidth <= 0) ? 200 : measuredWidth;
            
            // Define a premium multi-color gradient: Pink -> Purple -> Teal -> Pink
            final int[] colors = new int[]{
                    0xFFFF007F, // Deep Pink
                    0xFF7F00FF, // Royal Purple
                    0xFF00F5D4, // Teal
                    0xFFFF007F  // Deep Pink again for seamless looping
            };
            
            final LinearGradient shader = new LinearGradient(
                    0, 0, width, 0,
                    colors,
                    null,
                    Shader.TileMode.CLAMP
            );
            textView.getPaint().setShader(shader);
            
            // ValueAnimator to translate the gradient horizontally, creating a shimmering, sparkling effect
            ValueAnimator animator = ValueAnimator.ofFloat(0, 2 * width);
            animator.setDuration(2000); // 2 seconds loop
            animator.setRepeatCount(ValueAnimator.INFINITE);
            animator.setInterpolator(new android.view.animation.LinearInterpolator());
            animator.addUpdateListener(animation -> {
                float translate = (float) animation.getAnimatedValue();
                Matrix matrix = new Matrix();
                matrix.setTranslate(translate - width, 0);
                shader.setLocalMatrix(matrix);
                textView.invalidate();
            });
            animator.start();
        });
    }

    private void setupLuxuryTitleShimmer(TextView textView) {
        if (textView == null) return;
        textView.post(() -> {
            int measuredWidth = textView.getWidth();
            final int width = (measuredWidth <= 0) ? 350 : measuredWidth;
            
            // Premium Gold & Diamond Shimmer Gradient
            final int[] colors = new int[]{
                    0xFFFFD700, // Gold
                    0xFFFFE082, // Light Amber Gold
                    0xFFFFFFFF, // Sparkling White Diamond
                    0xFFFFB300, // Rich Dark Gold
                    0xFF03DAC5, // Premium Teal Accent
                    0xFFFFD700  // Gold loop
            };
            
            final LinearGradient shader = new LinearGradient(
                    0, 0, width, 0,
                    colors,
                    null,
                    Shader.TileMode.CLAMP
            );
            textView.getPaint().setShader(shader);
            
            ValueAnimator animator = ValueAnimator.ofFloat(0, 2 * width);
            animator.setDuration(2500); // Smooth majestic feel
            animator.setRepeatCount(ValueAnimator.INFINITE);
            animator.setInterpolator(new android.view.animation.LinearInterpolator());
            animator.addUpdateListener(animation -> {
                float translate = (float) animation.getAnimatedValue();
                Matrix matrix = new Matrix();
                matrix.setTranslate(translate - width, 0);
                shader.setLocalMatrix(matrix);
                textView.invalidate();
            });
            animator.start();
        });
    }

    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS) {
            Locale locale = new Locale("id", "ID");
            int result = tts.setLanguage(locale);
            if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts.setLanguage(Locale.getDefault());
            }
            tts.setSpeechRate(1.0f);
            tts.setPitch(1.0f);
            ttsReady = true;
        } else {
            ttsReady = false;
            Log.e(TAG, "TextToSpeech initialization failed");
        }
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }
}