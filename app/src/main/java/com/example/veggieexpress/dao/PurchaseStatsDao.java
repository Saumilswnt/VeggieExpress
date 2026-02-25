package com.example.veggieexpress.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;
import com.example.veggieexpress.model.PurchaseStatsEntity;
import java.util.List;

@Dao
public interface PurchaseStatsDao {
    @Insert
    void insert(PurchaseStatsEntity purchaseStats);

    @Update
    void update(PurchaseStatsEntity purchaseStats);

    @Delete
    void delete(PurchaseStatsEntity purchaseStats);

    @Query("SELECT * FROM purchase_stats WHERE date = :date")
    PurchaseStatsEntity getStatsByDate(long date);

    @Query("SELECT * FROM purchase_stats")
    List<PurchaseStatsEntity> getAllStats();
}
