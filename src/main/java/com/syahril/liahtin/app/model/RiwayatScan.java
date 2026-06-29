package com.syahril.liahtin.app.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "riwayat_scan")
public class RiwayatScan {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String fitur;      // "objek", "teks", "warna", "uang"
    public String hasil;      // hasil deteksi yang dibacakan
    public long timestamp;    // System.currentTimeMillis()

    public RiwayatScan(String fitur, String hasil, long timestamp) {
        this.fitur = fitur;
        this.hasil = hasil;
        this.timestamp = timestamp;
    }
}
