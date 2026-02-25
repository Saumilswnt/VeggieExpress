package com.example.veggieexpress.repository;

import android.content.Context;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.room.Room;
import com.example.veggieexpress.AppDatabase;
import com.example.veggieexpress.dao.FeedbackDao;
import com.example.veggieexpress.model.Feedback;
import java.util.List;

public class FeedbackRepository {
    private FeedbackDao feedbackDao;
    private static FeedbackRepository instance;

    private FeedbackRepository(Context context) {
        AppDatabase db = Room.databaseBuilder(context.getApplicationContext(), AppDatabase.class, "veggieexpress_db").build();
        feedbackDao = db.feedbackDao();
    }

    public static synchronized FeedbackRepository getInstance(Context context) {
        if (instance == null) {
            instance = new FeedbackRepository(context);
        }
        return instance;
    }

    public void insert(Feedback feedback) {
        new Thread(() -> feedbackDao.insert(feedback)).start();
    }

    public void update(Feedback feedback) {
        new Thread(() -> feedbackDao.update(feedback)).start();
    }

    public LiveData<List<Feedback>> getFeedbackByUsername(String username) {
        MutableLiveData<List<Feedback>> data = new MutableLiveData<>();
        new Thread(() -> data.postValue(feedbackDao.getFeedbackByUsername(username))).start();
        return data;
    }

    public LiveData<List<Feedback>> getAllFeedback() {
        MutableLiveData<List<Feedback>> data = new MutableLiveData<>();
        new Thread(() -> data.postValue(feedbackDao.getAllFeedback())).start();
        return data;
    }
}