package com.example.veggieexpress.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.veggieexpress.model.PurchaseHistoryEntity;
import com.example.veggieexpress.repository.PurchaseHistoryRepository;
import java.util.List;

public class PurchaseHistoryViewModel extends AndroidViewModel {
    private PurchaseHistoryRepository purchaseHistoryRepository;

    public PurchaseHistoryViewModel(@NonNull Application application) {
        super(application);
        purchaseHistoryRepository = PurchaseHistoryRepository.getInstance(application);
    }

    public void insert(PurchaseHistoryEntity purchaseHistory) {
        purchaseHistoryRepository.insert(purchaseHistory);
    }

    public void update(PurchaseHistoryEntity purchaseHistory) {
        purchaseHistoryRepository.update(purchaseHistory);
    }

    public LiveData<List<PurchaseHistoryEntity>> getPurchaseHistoryByUsername(String username) {
        return purchaseHistoryRepository.getPurchaseHistoryByUsername(username);
    }

    public LiveData<List<PurchaseHistoryEntity>> getAllPurchaseHistory() {
        return purchaseHistoryRepository.getAllPurchaseHistory();
    }
}
