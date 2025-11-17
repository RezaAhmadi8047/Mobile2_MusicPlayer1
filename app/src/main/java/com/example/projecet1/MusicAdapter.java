package com.example.projecet1;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class MusicAdapter extends RecyclerView.Adapter<MusicAdapter.MyHolder> {

    Context context;
    String[] urls;

    public MusicAdapter(Context context, String[] urls) {
        this.context = context;
        this.urls = urls;
    }

    @NonNull
    @Override
    public MyHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.music_item, parent, false);
        return new MyHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MyHolder holder, int position) {
        String url = urls[position];


        String title = url.substring(url.lastIndexOf("/") + 1)
                .replace("%20", " ");

        holder.txtTitle.setText(title);

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, MusicActivity.class);
            intent.putExtra("index", position);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return urls.length;
    }

    class MyHolder extends RecyclerView.ViewHolder {

        TextView txtTitle;

        public MyHolder(@NonNull View itemView) {
            super(itemView);
            txtTitle = itemView.findViewById(R.id.txtMusicTitle);
        }
    }
}
