package com.bale.mangocare.ui.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bale.mangocare.R;
import com.bale.mangocare.data.model.PetModel;
import com.bale.mangocare.ui.pets.PetProfileActivity;
import com.google.android.material.imageview.ShapeableImageView;

import java.util.List;

public class PetAdapter extends RecyclerView.Adapter<PetAdapter.PetViewHolder> {

    private List<PetModel> petList;

    public PetAdapter(List<PetModel> petList) {
        this.petList = petList;
    }

    @NonNull
    @Override
    public PetViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_pet, parent, false);
        return new PetViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PetViewHolder holder, int position) {
        PetModel pet = petList.get(position);

        // Mostramos el nombre
        holder.tvName.setText(pet.getNombre());

        // Cargamos la foto de la mascota con Glide
        if (pet.getPhotoUrl() != null && !pet.getPhotoUrl().isEmpty()) {
            Glide.with(holder.itemView.getContext())
                    .load(pet.getPhotoUrl())
                    .into(holder.imgPet);
        } else {
            // Si no tiene foto, mostramos un ícono por defecto
            holder.imgPet.setImageResource(android.R.drawable.ic_menu_camera);
        }

        // Evento para abrir el perfil al tocar la tarjeta
        holder.itemView.setOnClickListener(v -> {
            Context context = v.getContext();
            Intent intent = new Intent(context, PetProfileActivity.class);
            intent.putExtra("pet_data", pet);
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return petList.size();
    }

    public static class PetViewHolder extends RecyclerView.ViewHolder {
        // Solo mantenemos el nombre y la imagen
        TextView tvName;
        ShapeableImageView imgPet;

        public PetViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvPetName);
            imgPet = itemView.findViewById(R.id.imgPet); // Vinculamos la imagen
        }
    }
}