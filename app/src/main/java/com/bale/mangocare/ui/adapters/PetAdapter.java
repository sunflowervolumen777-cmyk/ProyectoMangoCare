package com.bale.mangocare.ui.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.RatingBar;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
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

        String simbolo = "";
        if ("Hembra".equalsIgnoreCase(pet.getGender())) {
            simbolo = " ♀";
        } else if ("Macho".equalsIgnoreCase(pet.getGender())) {
            simbolo = " ♂";
        }
        holder.tvName.setText((pet.getNombre() != null ? pet.getNombre() : "Mascota") + simbolo);

        String especie = pet.getEspecie() != null && !pet.getEspecie().isEmpty() ? pet.getEspecie() : "Mascota";
        String edad = pet.getEdad() != null && !pet.getEdad().isEmpty() ? " • " + pet.getEdad() : "";
        holder.tvDetails.setText(especie + edad);

        holder.ratingEnergy.setRating(pet.getEnergyLevel());

        if (pet.getPhotoUrl() != null && !pet.getPhotoUrl().isEmpty()) {
            holder.imgPet.clearColorFilter();
            holder.imgPet.setImageTintList(null);
            holder.imgPet.setPadding(0, 0, 0, 0);
            Glide.with(holder.itemView.getContext())
                    .load(pet.getPhotoUrl())
                    .centerCrop()
                    .into(holder.imgPet);
        } else {
            int pad = (int) (24 * holder.itemView.getResources().getDisplayMetrics().density);
            holder.imgPet.setPadding(pad, pad, pad, pad);
            holder.imgPet.setImageResource(R.drawable.ic_paw_placeholder);
            holder.imgPet.setColorFilter(ContextCompat.getColor(holder.itemView.getContext(), R.color.vibrant_pink));
        }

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
        TextView tvName, tvDetails;
        ShapeableImageView imgPet;
        RatingBar ratingEnergy;

        public PetViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvPetName);
            tvDetails = itemView.findViewById(R.id.tvPetDetails);
            imgPet = itemView.findViewById(R.id.imgPet);
            ratingEnergy = itemView.findViewById(R.id.ratingPetEnergy);
        }
    }
}