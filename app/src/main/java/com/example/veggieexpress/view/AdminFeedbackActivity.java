package com.example.veggieexpress.view;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.veggieexpress.R;
import com.example.veggieexpress.viewmodel.FeedbackViewModel;

public class AdminFeedbackActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private AdminFeedbackAdapter feedbackAdapter;
    private FeedbackViewModel feedbackViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_feedback);

        recyclerView = findViewById(R.id.recyclerViewAdminFeedback);
        feedbackAdapter = new AdminFeedbackAdapter();
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(feedbackAdapter);

        feedbackViewModel = new ViewModelProvider(this).get(FeedbackViewModel.class);
        feedbackViewModel.getAllFeedback().observe(this, feedbackList -> {
            feedbackAdapter.setFeedbackList(feedbackList);
        });
    }
}
