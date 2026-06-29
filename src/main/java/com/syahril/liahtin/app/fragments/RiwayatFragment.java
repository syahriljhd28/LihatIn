package com.syahril.liahtin.app.fragments;

import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.annotation.*;
import androidx.fragment.app.Fragment;
import com.syahril.liahtin.app.R;
import com.syahril.liahtin.app.database.AppDatabase;
import com.syahril.liahtin.app.helper.TTSHelper;
import com.syahril.liahtin.app.helper.VibrasiHelper;
import com.syahril.liahtin.app.model.RiwayatScan;
import java.text.SimpleDateFormat;
import java.util.*;

public class RiwayatFragment extends Fragment {

    private ListView listView;
    private View viewKosong;
    private TTSHelper tts;
    private VibrasiHelper vibrasi;
    private List<RiwayatScan> dataRiwayat = new ArrayList<>();
    private RiwayatAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_riwayat, container, false);

        listView   = view.findViewById(R.id.listRiwayat);
        viewKosong = view.findViewById(R.id.tvKosong);
        tts        = new TTSHelper(requireContext());
        vibrasi    = new VibrasiHelper(requireContext());

        Button btnHapus = view.findViewById(R.id.btnHapusSemua);
        btnHapus.setOnClickListener(v -> hapusSemua());

        adapter = new RiwayatAdapter();
        listView.setAdapter(adapter);

        // Tap item → bacakan ulang hasil
        listView.setOnItemClickListener((parent, itemView, position, id) -> {
            RiwayatScan item = dataRiwayat.get(position);
            vibrasi.konfirmasi();
            tts.speak(item.fitur + ". " + item.hasil);
        });

        muatData();
        return view;
    }

    private void muatData() {
        dataRiwayat = AppDatabase.getInstance(requireContext())
            .riwayatScanDao().getAll();

        if (dataRiwayat.isEmpty()) {
            viewKosong.setVisibility(View.VISIBLE);
            listView.setVisibility(View.GONE);
            tts.speak("Riwayat scan masih kosong.");
        } else {
            viewKosong.setVisibility(View.GONE);
            listView.setVisibility(View.VISIBLE);
            adapter.notifyDataSetChanged();
            tts.speak("Riwayat scan. " + dataRiwayat.size() + " hasil. Ketuk untuk mendengar ulang.");
        }
    }

    private void hapusSemua() {
        AppDatabase.getInstance(requireContext()).riwayatScanDao().deleteAll();
        dataRiwayat.clear();
        adapter.notifyDataSetChanged();
        viewKosong.setVisibility(View.VISIBLE);
        listView.setVisibility(View.GONE);
        vibrasi.error();
        tts.speak("Semua riwayat telah dihapus.");
    }

    // ── Adapter ──────────────────────────────────────────────
    private class RiwayatAdapter extends BaseAdapter {

        private final SimpleDateFormat sdf =
            new SimpleDateFormat("dd MMM, HH:mm", new Locale("id", "ID"));

        @Override public int getCount()              { return dataRiwayat.size(); }
        @Override public Object getItem(int pos)     { return dataRiwayat.get(pos); }
        @Override public long getItemId(int pos)     { return dataRiwayat.get(pos).id; }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(requireContext())
                    .inflate(R.layout.item_riwayat, parent, false);
            }

            RiwayatScan item = dataRiwayat.get(position);

            TextView tvFitur  = convertView.findViewById(R.id.tvFitur);
            TextView tvHasil  = convertView.findViewById(R.id.tvHasilItem);
            TextView tvWaktu  = convertView.findViewById(R.id.tvWaktu);

            tvFitur.setText(item.fitur);
            tvHasil.setText(item.hasil);
            tvWaktu.setText(sdf.format(new Date(item.timestamp)));

            // Warna badge sesuai fitur
            int warna;
            switch (item.fitur) {
                case "Deteksi Objek": warna = 0xFF1A7FE0; break;
                case "Baca Teks":     warna = 0xFF1D9E75; break;
                case "Deteksi Warna": warna = 0xFFE0891A; break;
                case "Kenali Uang":   warna = 0xFFE24B4A; break;
                default:              warna = 0xFF888888;
            }
            tvFitur.setBackgroundColor(warna);

            return convertView;
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (tts != null) tts.shutdown();
    }
}
