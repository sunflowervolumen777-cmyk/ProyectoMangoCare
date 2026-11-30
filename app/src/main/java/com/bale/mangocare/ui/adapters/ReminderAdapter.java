package com.bale.mangocare.ui.adapters;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.bale.mangocare.R;
import com.bale.mangocare.data.model.ReminderModel;
import java.util.ArrayList;
import java.util.List;

public class ReminderAdapter extends RecyclerView.Adapter<ReminderAdapter.ReminderViewHolder> {

    private List<ReminderModel> reminderList;
    private String currentDateKey;

    public ReminderAdapter(List<ReminderModel> reminderList, String currentDateKey) {
        this.reminderList = reminderList;
        this.currentDateKey = currentDateKey;
    }

    public void setCurrentDateKey(String currentDateKey) {
        this.currentDateKey = currentDateKey;
    }

    @NonNull
    @Override
    public ReminderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_reminder, parent, false);
        return new ReminderViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ReminderViewHolder holder, int position) {
        ReminderModel reminder = reminderList.get(position);

        String title = reminder.getTitle() != null ? reminder.getTitle() : "Sin Título";
        String petName = reminder.getPetName() != null ? reminder.getPetName() : "Mascota";
        String time = reminder.getTime() != null ? reminder.getTime() : "--:--";
        String type = reminder.getType() != null ? reminder.getType() : "";

        holder.tvTitle.setText(title);
        String suffix = reminder.isRepeating() ? " • " + reminder.getRepeatRule() : "";
        holder.tvDetails.setText(time + " • " + petName + suffix);

        if ("Medicamento".equalsIgnoreCase(type)) {
            holder.imgIcon.setImageResource(R.drawable.ic_pill);
        } else if ("Veterinario".equalsIgnoreCase(type) || "Consulta".equalsIgnoreCase(type)) {
            holder.imgIcon.setImageResource(R.drawable.ic_nav_heart);
            holder.imgIcon.setColorFilter(android.graphics.Color.parseColor("#2D1B36"));
        } else {
            holder.imgIcon.setImageResource(R.drawable.ic_paw_placeholder);
            holder.imgIcon.setColorFilter(android.graphics.Color.parseColor("#2D1B36"));
        }

        boolean doneOnThisDay = reminder.isCompletedOnDate(currentDateKey);
        holder.cbDone.setChecked(doneOnThisDay);
        actualizarTachado(holder.tvTitle, doneOnThisDay);

        holder.cbDone.setOnClickListener(v -> {
            boolean isChecked = holder.cbDone.isChecked();
            actualizarTachado(holder.tvTitle, isChecked);

            if (FirebaseAuth.getInstance().getCurrentUser() == null || reminder.getId() == null) return;
            String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();

            if (reminder.isRepeating()) {
                if (reminder.getCompletedDates() == null) {
                    reminder.setCompletedDates(new ArrayList<>());
                }
                if (isChecked) {
                    if (!reminder.getCompletedDates().contains(currentDateKey)) {
                        reminder.getCompletedDates().add(currentDateKey);
                    }
                    FirebaseFirestore.getInstance()
                            .collection("usuarios").document(userId)
                            .collection("recordatorios").document(reminder.getId())
                            .update("completedDates", FieldValue.arrayUnion(currentDateKey));
                } else {
                    reminder.getCompletedDates().remove(currentDateKey);
                    FirebaseFirestore.getInstance()
                            .collection("usuarios").document(userId)
                            .collection("recordatorios").document(reminder.getId())
                            .update("completedDates", FieldValue.arrayRemove(currentDateKey));
                }
            } else {
                reminder.setCompleted(isChecked);
                FirebaseFirestore.getInstance()
                        .collection("usuarios").document(userId)
                        .collection("recordatorios").document(reminder.getId())
                        .update("completed", isChecked);
            }
        });
    }

    private void actualizarTachado(TextView textView, boolean isCompleted) {
        if (isCompleted) {
            textView.setPaintFlags(textView.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            textView.setAlpha(0.55f);
        } else {
            textView.setPaintFlags(textView.getPaintFlags() & (~Paint.STRIKE_THRU_TEXT_FLAG));
            textView.setAlpha(1f);
        }
    }

    @Override
    public int getItemCount() {
        return reminderList.size();
    }

    public static class ReminderViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDetails;
        CheckBox cbDone;
        ImageView imgIcon;

        public ReminderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvReminderTitleItem);
            tvDetails = itemView.findViewById(R.id.tvReminderDetailsItem);
            cbDone = itemView.findViewById(R.id.cbReminderDone);
            imgIcon = itemView.findViewById(R.id.imgReminderIcon);
        }
    }
}