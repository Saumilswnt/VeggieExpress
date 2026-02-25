package com.example.veggieexpress.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.veggieexpress.model.SplitBillEntity;
import com.example.veggieexpress.repository.SplitBillRepository;
import java.util.List;

public class SplitBillViewModel extends AndroidViewModel {
    private SplitBillRepository splitBillRepository;

    public SplitBillViewModel(@NonNull Application application) {
        super(application);
        splitBillRepository = SplitBillRepository.getInstance(application);
    }

    public void insert(SplitBillEntity splitBill) {
        splitBillRepository.insert(splitBill);
    }

    public void update(SplitBillEntity splitBill) {
        splitBillRepository.update(splitBill);
    }

    public LiveData<SplitBillEntity> getSplitBillByOrderId(int orderId) {
        return splitBillRepository.getSplitBillByOrderId(orderId);
    }

    public LiveData<List<SplitBillEntity>> getAllSplitBills() {
        return splitBillRepository.getAllSplitBills();
    }
}
