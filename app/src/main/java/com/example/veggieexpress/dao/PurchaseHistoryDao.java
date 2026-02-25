package com.example.veggieexpress.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;
import com.example.veggieexpress.model.PurchaseHistoryEntity;
import java.util.List;

@Dao
public interface PurchaseHistoryDao {
    @Insert
    void insert(PurchaseHistoryEntity purchaseHistory);

    @Update
    void update(PurchaseHistoryEntity purchaseHistory);

    @Delete
    void delete(PurchaseHistoryEntity purchaseHistory);

    @Query("SELECT * FROM purchase_history WHERE username = :username")
    List<PurchaseHistoryEntity> getPurchaseHistoryByUsername(String username);

    @Query("SELECT * FROM purchase_history")
    List<PurchaseHistoryEntity> getAllPurchaseHistory();
}
