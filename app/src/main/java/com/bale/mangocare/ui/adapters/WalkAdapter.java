package com.bale.mangocare.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.bale.mangocare.R;
import com.bale.mangocare.data.model.WalkModel;
import java.util.List;

public class WalkAdapter extends RecyclerView.Adapter<WalkAdapter.WalkViewHolder> {

    private List<WalkModel> walkList;
    private OnWalkClickListener listener;

    public interface OnWalkClickListener {
        void onWalkClick(WalkModel walk);
        void onWalkLongClick(WalkModel walk);
    }

    public WalkAdapter(List<WalkModel> walkList, OnWalkClickListener listener) {
        this.walkList = walkList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public WalkViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_walk, parent, false);
        return new WalkViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull WalkViewHolder holder, int position) {
        WalkModel walk = walkList.get(position);
        holder.tvPet.setText(walk.getPetName() + " - " + walk.getDate());

        String stats = "⏱️ " + walk.getDurationSeconds() + "s | 📍 " + String.format("%.2f", walk.getDistanceMeters() / 1000) + " km";
        holder.tvStats.setText(stats);

        holder.itemView.setOnClickListener(v -> listener.onWalkClick(walk));
        holder.itemView.setOnLongClickListener(v -> {
            listener.onWalkLongClick(walk);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return walkList.size();
    }

    public static class WalkViewHolder extends RecyclerView.ViewHolder {
        TextView tvPet, tvStats;

        public WalkViewHolder(@NonNull View itemView) {
            super(itemView);
            tvPet = itemView.findViewById(R.id.tvWalkItemPet);
            tvStats = itemView.findViewById(R.id.tvWalkItemStats);
        }
    }
}