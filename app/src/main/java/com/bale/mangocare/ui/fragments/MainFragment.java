package com.bale.mangocare.ui.fragments;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.bumptech.glide.Glide;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.Source;
import com.bale.mangocare.R;
import com.bale.mangocare.data.model.PetModel;
import com.bale.mangocare.data.model.ReminderModel;
import com.bale.mangocare.data.model.UserModel;
import com.bale.mangocare.ui.pets.AddPetActivity;
import com.bale.mangocare.ui.pets.PetProfileActivity;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class MainFragment extends Fragment {

    private TextView tvGreeting, tvPendingCareCount, tvPendingMedsCount, tvWalksCount;
    private TextView tvNextCareTitle, tvNextCareTime;
    private LinearLayout layoutPetsContainer;
    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_main, container, false);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        tvGreeting = view.findViewById(R.id.tvGreeting);
        tvPendingCareCount = view.findViewById(R.id.tvPendingCareCount);
        tvPendingMedsCount = view.findViewById(R.id.tvPendingMedsCount);
        tvWalksCount = view.findViewById(R.id.tvWalksCount);
        tvNextCareTitle = view.findViewById(R.id.tvNextCareTitle);
        tvNextCareTime = view.findViewById(R.id.tvNextCareTime);
        layoutPetsContainer = view.findViewById(R.id.layoutPetsContainer);

        view.findViewById(R.id.tvSeeAllPets).setOnClickListener(v -> {
            if (getActivity() != null) {
                BottomNavigationView bottomNav = getActivity().findViewById(R.id.bottomNavigation);
                if (bottomNav != null) {
                    bottomNav.setSelectedItemId(R.id.nav_pets);
                }
            }
        });

        View.OnClickListener goToCareTab = v -> {
            if (getActivity() != null) {
                BottomNavigationView bottomNav = getActivity().findViewById(R.id.bottomNavigation);
                if (bottomNav != null) {
                    bottomNav.setSelectedItemId(R.id.nav_care);
                }
            }
        };

        view.findViewById(R.id.cardResumen).setOnClickListener(goToCareTab);
        view.findViewById(R.id.cardMedicamentos).setOnClickListener(goToCareTab);
        view.findViewById(R.id.cardNextCare).setOnClickListener(goToCareTab);

        view.findViewById(R.id.cardPaseos).setOnClickListener(v -> {
            if (getActivity() != null) {
                BottomNavigationView bottomNav = getActivity().findViewById(R.id.bottomNavigation);
                if (bottomNav != null) {
                    bottomNav.setSelectedItemId(R.id.nav_walks);
                }
            }
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        cargarNombreUsuario();
        cargarEstadisticas();
        cargarMascotasHome();
    }

    private void cargarNombreUsuario() {
        if (auth.getCurrentUser() == null) return;
        String userId = auth.getCurrentUser().getUid();

        db.collection("usuarios").document(userId).get(Source.SERVER)
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        UserModel user = documentSnapshot.toObject(UserModel.class);
                        if (user != null && user.getNombre() != null) {
                            String primerNombre = user.getNombre().split(" ")[0];
                            tvGreeting.setText("Hola, " + primerNombre + " ♡");
                        }
                    }
                });
    }

    private void cargarEstadisticas() {
        if (auth.getCurrentUser() == null) return;
        String userId = auth.getCurrentUser().getUid();

        Calendar hoyCal = Calendar.getInstance();
        String hoy = new SimpleDateFormat("d/M/yyyy", Locale.getDefault()).format(new Date());

        db.collection("usuarios").document(userId).collection("recordatorios").get(Source.SERVER)
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    int pendientesTotales = 0;
                    int medicamentosPendientes = 0;
                    String proximoTitulo = null;
                    String proximaHora = null;

                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        ReminderModel r = doc.toObject(ReminderModel.class);

                        if (r.appliesOnDate(hoyCal) && !r.isCompletedOnDate(hoy)) {
                            pendientesTotales++;

                            if ("Medicamento".equals(r.getType())) {
                                medicamentosPendientes++;
                            }

                            String time = r.getTime();
                            if (proximoTitulo == null || (time != null && proximaHora != null && time.compareTo(proximaHora) < 0)) {
                                String title = r.getTitle() != null ? r.getTitle() : "Cuidado";
                                String petName = r.getPetName();
                                proximoTitulo = title + (petName != null ? " a " + petName : "");
                                proximaHora = time;
                            }
                        }
                    }

                    tvPendingCareCount.setText(pendientesTotales == 1
                            ? "1 cuidado pendiente" : pendientesTotales + " cuidados pendientes");
                    tvPendingMedsCount.setText(medicamentosPendientes == 1
                            ? "1 pendiente" : medicamentosPendientes + " pendientes");

                    if (proximoTitulo != null) {
                        tvNextCareTitle.setText(proximoTitulo);
                        tvNextCareTime.setText(proximaHora != null ? proximaHora : "--:--");
                    } else {
                        tvNextCareTitle.setText("Todo al día por hoy");
                        tvNextCareTime.setText("✓");
                    }
                });

        db.collection("usuarios").document(userId).collection("paseos").get(Source.SERVER)
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    int totalPaseos = queryDocumentSnapshots.size();
                    tvWalksCount.setText(totalPaseos + " registrados");
                });
    }

    private void cargarMascotasHome() {
        if (auth.getCurrentUser() == null || getContext() == null || layoutPetsContainer == null) return;
        String userId = auth.getCurrentUser().getUid();

        db.collection("usuarios").document(userId).collection("mascotas").get(Source.SERVER)
                .addOnSuccessListener(snapshots -> {
                    if (getContext() == null) return;
                    layoutPetsContainer.removeAllViews();

                    for (QueryDocumentSnapshot doc : snapshots) {
                        PetModel pet = doc.toObject(PetModel.class);
                        if (pet.getId() == null) {
                            pet.setId(doc.getId());
                        }

                        LinearLayout petCol = new LinearLayout(getContext());
                        petCol.setOrientation(LinearLayout.VERTICAL);
                        petCol.setGravity(Gravity.CENTER_HORIZONTAL);
                        LinearLayout.LayoutParams colParams = new LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.WRAP_CONTENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT);
                        colParams.setMarginEnd(44);
                        petCol.setLayoutParams(colParams);

                        MaterialCardView avatarCard = new MaterialCardView(getContext());
                        avatarCard.setLayoutParams(new LinearLayout.LayoutParams(220, 220));
                        avatarCard.setRadius(110f);
                        avatarCard.setCardBackgroundColor(Color.parseColor("#2A1647"));
                        avatarCard.setStrokeColor(Color.WHITE);
                        avatarCard.setStrokeWidth(4);

                        ImageView ivPhoto = new ImageView(getContext());
                        ivPhoto.setLayoutParams(new ViewGroup.LayoutParams(
                                ViewGroup.LayoutParams.MATCH_PARENT,
                                ViewGroup.LayoutParams.MATCH_PARENT));

                        String photoUrl = pet.getPhotoUrl();
                        if (photoUrl != null && !photoUrl.isEmpty()) {
                            ivPhoto.setScaleType(ImageView.ScaleType.CENTER_CROP);
                            Glide.with(this)
                                    .load(photoUrl)
                                    .centerCrop()
                                    .into(ivPhoto);
                        } else {
                            ivPhoto.setScaleType(ImageView.ScaleType.CENTER);
                            ivPhoto.setImageResource(R.drawable.ic_paw_placeholder);
                            ivPhoto.setColorFilter(Color.parseColor("#FF4081"));
                        }

                        avatarCard.addView(ivPhoto);

                        TextView tvName = new TextView(getContext());
                        String simbolo = "";
                        if ("Hembra".equalsIgnoreCase(pet.getGender())) {
                            simbolo = " ♀";
                        } else if ("Macho".equalsIgnoreCase(pet.getGender())) {
                            simbolo = " ♂";
                        }
                        String nombre = pet.getNombre() != null ? pet.getNombre() : "Mascota";
                        tvName.setText(nombre + simbolo);
                        tvName.setTextColor(Color.WHITE);
                        tvName.setTextSize(13f);
                        tvName.setTypeface(null, Typeface.BOLD);
                        tvName.setGravity(Gravity.CENTER);
                        LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(
                                LinearLayout.LayoutParams.WRAP_CONTENT,
                                LinearLayout.LayoutParams.WRAP_CONTENT);
                        nameParams.topMargin = 14;
                        tvName.setLayoutParams(nameParams);

                        petCol.addView(avatarCard);
                        petCol.addView(tvName);

                        petCol.setOnClickListener(v -> {
                            Intent intent = new Intent(getActivity(), PetProfileActivity.class);
                            intent.putExtra("pet_data", pet);
                            startActivity(intent);
                        });

                        layoutPetsContainer.addView(petCol);
                    }

                    agregarBotonNuevaMascota(layoutPetsContainer);
                });
    }

    private void agregarBotonNuevaMascota(LinearLayout container) {
        if (getContext() == null) return;

        LinearLayout addCol = new LinearLayout(getContext());
        addCol.setOrientation(LinearLayout.VERTICAL);
        addCol.setGravity(Gravity.CENTER_HORIZONTAL);

        FrameLayout circle = new FrameLayout(getContext());
        circle.setLayoutParams(new LinearLayout.LayoutParams(220, 220));
        circle.setBackgroundResource(R.drawable.bg_dashed_circle);

        ImageView ivPlus = new ImageView(getContext());
        FrameLayout.LayoutParams plusParams = new FrameLayout.LayoutParams(68, 68);
        plusParams.gravity = Gravity.CENTER;
        ivPlus.setLayoutParams(plusParams);
        ivPlus.setImageResource(android.R.drawable.ic_input_add);
        ivPlus.setColorFilter(Color.WHITE);
        circle.addView(ivPlus);

        TextView tvAdd = new TextView(getContext());
        tvAdd.setText("Agregar" + System.lineSeparator() + "mascota");
        tvAdd.setTextColor(Color.parseColor("#D1C4E9"));
        tvAdd.setTextSize(12f);
        tvAdd.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        textParams.topMargin = 14;
        tvAdd.setLayoutParams(textParams);

        addCol.addView(circle);
        addCol.addView(tvAdd);
        addCol.setOnClickListener(v -> startActivity(new Intent(getActivity(), AddPetActivity.class)));
        container.addView(addCol);
    }
}