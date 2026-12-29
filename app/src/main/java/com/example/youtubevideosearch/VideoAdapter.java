package com.example.youtubevideosearch;

import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

public class VideoAdapter extends RecyclerView.Adapter<VideoAdapter.VideoViewHolder> {

    private List<Video> videoList;

    public VideoAdapter(List<Video> videoList) {
        this.videoList = videoList;
    }

    @NonNull
    @Override
    public VideoViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_video, parent, false);

        return new VideoViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VideoViewHolder holder, int position) {

        Video video = videoList.get(position);

        holder.tvTitle.setText(video.getTitle());
        holder.tvDescription.setText(video.getDescription());
        holder.tvChannel.setText(video.getChannelTitle());
        holder.tvPublishTime.setText(video.getPublishTime());

        Glide.with(holder.itemView.getContext())
                .load(video.getThumbnailUrl())
                .centerCrop()
                .into(holder.ivThumbnail);

        // Open video on YouTube when clicked
        holder.itemView.setOnClickListener(v -> {

            String videoId = video.getVideoId();

            if (videoId == null || videoId.trim().isEmpty()) {
                Toast.makeText(
                        holder.itemView.getContext(),
                        "Video link is unavailable",
                        Toast.LENGTH_SHORT
                ).show();
                return;
            }

            String url = "https://www.youtube.com/watch?v=" + videoId;

            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));

            holder.itemView.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return videoList.size();
    }

    public static class VideoViewHolder extends RecyclerView.ViewHolder {

        ImageView ivThumbnail;
        TextView tvTitle;
        TextView tvDescription;
        TextView tvChannel;
        TextView tvPublishTime;

        public VideoViewHolder(@NonNull View itemView) {
            super(itemView);

            ivThumbnail = itemView.findViewById(R.id.ivThumbnail);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDescription = itemView.findViewById(R.id.tvDescription);
            tvChannel = itemView.findViewById(R.id.tvChannel);
            tvPublishTime = itemView.findViewById(R.id.tvPublishTime);
        }
    }
}