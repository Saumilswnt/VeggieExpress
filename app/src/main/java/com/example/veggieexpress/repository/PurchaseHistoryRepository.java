package com.example.veggieexpress.repository;

import android.content.Context;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.room.Room;
import com.example.veggieexpress.AppDatabase;
import com.example.veggieexpress.dao.PurchaseHistoryDao;
import com.example.veggieexpress.model.PurchaseHistoryEntity;
import java.util.List;

public class PurchaseHistoryRepository {
    private PurchaseHistoryDao purchaseHistoryDao;
    private static PurchaseHistoryRepository instance;

    private PurchaseHistoryRepository(Context context) {
        AppDatabase db = Room.databaseBuilder(context.getApplicationContext(), AppDatabase.class, "veggieexpress_db").build();
        purchaseHistoryDao = db.purchaseHistoryDao();
    }

    public static synchronized PurchaseHistoryRepository getInstance(Context context) {
        if (instance == null) {
            instance = new PurchaseHistoryRepository(context);
        }
        return instance;
    }

    public void insert(PurchaseHistoryEntity purchaseHistory) {
        new Thread(() -> purchaseHistoryDao.insert(purchaseHistory)).start();
    }

    public void update(PurchaseHistoryEntity purchaseHistory) {
        new Thread(() -> purchaseHistoryDao.update(purchaseHistory)).start();
    }

    public LiveData<List<PurchaseHistoryEntity>> getPurchaseHistoryByUsername(String username) {
        MutableLiveData<List<PurchaseHistoryEntity>> data = new MutableLiveData<>();
        new Thread(() -> data.postValue(purchaseHistoryDao.getPurchaseHistoryByUsername(username))).start();
        return data;
    }

    public LiveData<List<PurchaseHistoryEntity>> getAllPurchaseHistory() {
        MutableLiveData<List<PurchaseHistoryEntity>> data = new MutableLiveData<>();
        new Thread(() -> data.postValue(purchaseHistoryDao.getAllPurchaseHistory())).start();
        return data;
    }
}
