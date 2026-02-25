package com.example.veggieexpress.viewmodel;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import com.example.veggieexpress.model.Feedback;
import com.example.veggieexpress.repository.FeedbackRepository;
import java.util.List;

public class FeedbackViewModel extends AndroidViewModel {
    private FeedbackRepository feedbackRepository;

    public FeedbackViewModel(@NonNull Application application) {
        super(application);
        feedbackRepository = FeedbackRepository.getInstance(application);
    }

    public void insert(Feedback feedback) {
        feedbackRepository.insert(feedback);
    }

    public void update(Feedback feedback) {
        feedbackRepository.update(feedback);
    }

    public LiveData<List<Feedback>> getFeedbackByUsername(String username) {
        return feedbackRepository.getFeedbackByUsername(username);
    }

    public LiveData<List<Feedback>> getAllFeedback() {
        return feedbackRepository.getAllFeedback();
    }
}