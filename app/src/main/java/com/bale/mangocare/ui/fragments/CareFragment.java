package com.bale.mangocare.ui.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.Source;
import com.bale.mangocare.R;
import com.bale.mangocare.data.model.ReminderModel;
import com.bale.mangocare.ui.adapters.ReminderAdapter;
import com.bale.mangocare.ui.pets.AddReminderActivity;
import java.util.ArrayList;
import java.util.List;

public class CareFragment extends Fragment {

    private RecyclerView recyclerView;
    private ReminderAdapter adapter;
    private List<ReminderModel> reminderList;
    private FirebaseFirestore db;
    private FirebaseAuth auth;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_care, container, false);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        recyclerView = view.findViewById(R.id.recyclerViewReminders);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        reminderList = new ArrayList<>();
        adapter = new ReminderAdapter(reminderList);
        recyclerView.setAdapter(adapter);

        view.findViewById(R.id.fabAddReminder).setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), AddReminderActivity.class);
            startActivity(intent);
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadReminders();
    }

    private void loadReminders() {
        if (auth.getCurrentUser() == null) return;
        String userId = auth.getCurrentUser().getUid();

        // Usamos Source.SERVER para forzar a que traiga los últimos datos guardados
        db.collection("usuarios").document(userId).collection("recordatorios")
                .get(Source.SERVER)
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    reminderList.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        ReminderModel reminder = doc.toObject(ReminderModel.class);
                        reminderList.add(reminder);
                    }
                    adapter.notifyDataSetChanged();
                });
    }
}