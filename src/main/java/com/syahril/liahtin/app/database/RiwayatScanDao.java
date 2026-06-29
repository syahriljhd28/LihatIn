package com.syahril.liahtin.app.database;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import com.syahril.liahtin.app.model.RiwayatScan;
import java.util.List;

@Dao
public interface RiwayatScanDao {

    @Insert
    void insert(RiwayatScan riwayat);

    @Query("SELECT * FROM riwayat_scan ORDER BY timestamp DESC LIMIT 50")
    List<RiwayatScan> getAll();

    @Query("SELECT * FROM riwayat_scan WHERE fitur = :fitur ORDER BY timestamp DESC LIMIT 20")
    List<RiwayatScan> getByFitur(String fitur);

    @Query("DELETE FROM riwayat_scan")
    void deleteAll();
}
