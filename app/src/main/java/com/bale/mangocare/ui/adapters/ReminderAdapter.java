package com.bale.mangocare.ui.adapters;

import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.bale.mangocare.R;
import com.bale.mangocare.data.model.ReminderModel;
import java.util.List;

public class ReminderAdapter extends RecyclerView.Adapter<ReminderAdapter.ReminderViewHolder> {

    private List<ReminderModel> reminderList;

    public ReminderAdapter(List<ReminderModel> reminderList) {
        this.reminderList = reminderList;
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

        // Agregamos textos por defecto en caso de que vengan vacíos
        String title = reminder.getTitle() != null ? reminder.getTitle() : "Sin Título";
        String petName = reminder.getPetName() != null ? reminder.getPetName() : "Mascota";
        String time = reminder.getTime() != null ? reminder.getTime() : "--:--";
        String type = reminder.getType() != null ? reminder.getType() : "Tipo";

        holder.tvTitle.setText(title);
        holder.tvDetails.setText(petName + " • " + time + " (" + type + ")");

        // Estado del checkbox
        holder.cbDone.setChecked(reminder.isCompleted());
        actualizarTachado(holder.tvTitle, reminder.isCompleted());

        // Acción al marcar/desmarcar
        holder.cbDone.setOnClickListener(v -> {
            boolean isChecked = holder.cbDone.isChecked();
            reminder.setCompleted(isChecked);
            actualizarTachado(holder.tvTitle, isChecked);

            // Actualizar en Firestore
            String userId = FirebaseAuth.getInstance().getCurrentUser().getUid();
            FirebaseFirestore.getInstance()
                    .collection("usuarios").document(userId)
                    .collection("recordatorios").document(reminder.getId())
                    .update("completed", isChecked);
        });
    }

    private void actualizarTachado(TextView textView, boolean isCompleted) {
        if (isCompleted) {
            textView.setPaintFlags(textView.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            textView.setAlpha(0.5f);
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
        MaterialCheckBox cbDone;

        public ReminderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvReminderTitleItem);
            tvDetails = itemView.findViewById(R.id.tvReminderDetailsItem);
            cbDone = itemView.findViewById(R.id.cbReminderDone);
        }
    }
}