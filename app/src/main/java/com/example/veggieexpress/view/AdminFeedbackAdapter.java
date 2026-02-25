package com.example.veggieexpress.view;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.veggieexpress.R;
import com.example.veggieexpress.model.Feedback;
import java.util.ArrayList;
import java.util.List;

public class AdminFeedbackAdapter extends RecyclerView.Adapter<AdminFeedbackAdapter.FeedbackViewHolder> {
    private List<Feedback> feedbackList = new ArrayList<>();

    public void setFeedbackList(List<Feedback> feedbackList) {
        this.feedbackList = feedbackList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public FeedbackViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_admin_feedback, parent, false);
        return new FeedbackViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FeedbackViewHolder holder, int position) {
        Feedback feedback = feedbackList.get(position);
        holder.tvMessage.setText(feedback.getMessage());
        holder.tvUser.setText("User: " + feedback.getUsername());
        holder.tvTimestamp.setText(android.text.format.DateFormat.format("dd MMM yyyy HH:mm", feedback.getDate()));
    }

    @Override
    public int getItemCount() {
        return feedbackList != null ? feedbackList.size() : 0;
    }

    static class FeedbackViewHolder extends RecyclerView.ViewHolder {
        TextView tvMessage, tvUser, tvTimestamp;
        FeedbackViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMessage = itemView.findViewById(R.id.tvAdminFeedbackMessage);
            tvUser = itemView.findViewById(R.id.tvAdminFeedbackUser);
            tvTimestamp = itemView.findViewById(R.id.tvAdminFeedbackTimestamp);
        }
    }
}
