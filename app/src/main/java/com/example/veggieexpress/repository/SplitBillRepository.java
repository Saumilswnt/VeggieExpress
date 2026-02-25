package com.example.veggieexpress.repository;

import android.content.Context;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.room.Room;
import com.example.veggieexpress.AppDatabase;
import com.example.veggieexpress.dao.SplitBillDao;
import com.example.veggieexpress.model.SplitBillEntity;
import java.util.List;

public class SplitBillRepository {
    private SplitBillDao splitBillDao;
    private static SplitBillRepository instance;

    private SplitBillRepository(Context context) {
        AppDatabase db = Room.databaseBuilder(context.getApplicationContext(), AppDatabase.class, "veggieexpress_db").build();
        splitBillDao = db.splitBillDao();
    }

    public static synchronized SplitBillRepository getInstance(Context context) {
        if (instance == null) {
            instance = new SplitBillRepository(context);
        }
        return instance;
    }

    public void insert(SplitBillEntity splitBill) {
        new Thread(() -> splitBillDao.insert(splitBill)).start();
    }

    public void update(SplitBillEntity splitBill) {
        new Thread(() -> splitBillDao.update(splitBill)).start();
    }

    public LiveData<SplitBillEntity> getSplitBillByOrderId(int orderId) {
        MutableLiveData<SplitBillEntity> data = new MutableLiveData<>();
        new Thread(() -> data.postValue(splitBillDao.getSplitBillByOrderId(orderId))).start();
        return data;
    }

    public LiveData<List<SplitBillEntity>> getAllSplitBills() {
        MutableLiveData<List<SplitBillEntity>> data = new MutableLiveData<>();
        new Thread(() -> data.postValue(splitBillDao.getAllSplitBills())).start();
        return data;
    }
}
