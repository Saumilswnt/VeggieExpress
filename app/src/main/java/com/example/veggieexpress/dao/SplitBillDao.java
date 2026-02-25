package com.example.veggieexpress.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;
import com.example.veggieexpress.model.SplitBillEntity;
import java.util.List;

@Dao
public interface SplitBillDao {
    @Insert
    void insert(SplitBillEntity splitBill);

    @Update
    void update(SplitBillEntity splitBill);

    @Delete
    void delete(SplitBillEntity splitBill);

    @Query("SELECT * FROM split_bills WHERE orderId = :orderId")
    SplitBillEntity getSplitBillByOrderId(int orderId);

    @Query("SELECT * FROM split_bills")
    List<SplitBillEntity> getAllSplitBills();
}
