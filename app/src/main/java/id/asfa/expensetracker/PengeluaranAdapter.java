package id.asfa.expensetracker;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class PengeluaranAdapter extends RecyclerView.Adapter<PengeluaranAdapter.ViewHolder> {

    public interface OnItemClickListener {
        void onItemClick(int position);
        void onItemLongClick(int position);
    }

    private Context context;
    private List<Pengeluaran> list;
    private OnItemClickListener listener;
    private NumberFormat rupiahFormat;

    public PengeluaranAdapter(Context context, List<Pengeluaran> list,
                              OnItemClickListener listener) {
        this.context = context;
        this.list = list;
        this.listener = listener;
        rupiahFormat = NumberFormat.getNumberInstance(new Locale("id", "ID"));
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView txtIkon, txtJudul, txtKategori, txtTanggal, txtCatatan, txtJumlah;

        public ViewHolder(View itemView) {
            super(itemView);
            txtIkon      = itemView.findViewById(R.id.txtIkon);
            txtJudul     = itemView.findViewById(R.id.txtJudul);
            txtKategori  = itemView.findViewById(R.id.txtKategori);
            txtTanggal   = itemView.findViewById(R.id.txtTanggal);
            txtCatatan   = itemView.findViewById(R.id.txtCatatan);
            txtJumlah    = itemView.findViewById(R.id.txtJumlah);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context)
                .inflate(R.layout.item_pengeluaran, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Pengeluaran p = list.get(position);

        holder.txtJudul.setText(p.getJudul());
        holder.txtKategori.setText(p.getKategori());
        holder.txtTanggal.setText(p.getTanggal());
        holder.txtCatatan.setText(p.getCatatan() == null || p.getCatatan().isEmpty() ? "-" : p.getCatatan());
        holder.txtJumlah.setText("Rp " + rupiahFormat.format(p.getJumlah()));
        holder.txtIkon.setText(getIkon(p.getKategori()));

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                int pos = holder.getAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) {
                    listener.onItemClick(pos);
                }
            }
        });
        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) {
                int pos = holder.getAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) {
                    listener.onItemLongClick(pos);
                }
            }
            return true;
        });
    }

    private String getIkon(String kategori) {
        switch (kategori) {
            case "Makanan":      return "M";
            case "Transportasi": return "T";
            case "Hiburan":      return "H";
            case "Belanja":      return "B";
            case "Kesehatan":    return "K";
            default:             return "L";
        }
    }

    @Override
    public int getItemCount() { return list.size(); }
}