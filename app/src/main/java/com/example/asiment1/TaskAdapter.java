package com.example.asiment1;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bumptech.glide.Glide;
import java.util.List;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    private final List<TaskEntity> taskList;

    public TaskAdapter(List<TaskEntity> taskList) {
        this.taskList = taskList;
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_ticket, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        TaskEntity task = taskList.get(position);
        holder.bind(task);
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    public static class TaskViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvTitle;
        private final TextView tvLocation;
        private final TextView tvStatus;
        private final ImageView ivTicketImage;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvLocation = itemView.findViewById(R.id.tvLocation);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            ivTicketImage = itemView.findViewById(R.id.ivTicketImage);
        }

        public void bind(TaskEntity task) {
            tvTitle.setText(task.getTitle());
            tvLocation.setText("Site: " + task.getLocation());
            tvStatus.setText("Status: " + task.getStatus());

            if (task.getImageUri() != null && !task.getImageUri().isEmpty()) {
                Glide.with(itemView.getContext())
                        .load(Uri.parse(task.getImageUri()))
                        .into(ivTicketImage);
            }
        }
    }
}