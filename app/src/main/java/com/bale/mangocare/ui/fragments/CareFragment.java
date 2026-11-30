package com.bale.mangocare.ui.fragments;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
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
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class CareFragment extends Fragment {

    private RecyclerView recyclerView;
    private ReminderAdapter adapter;
    private List<ReminderModel> allRemindersList;
    private List<ReminderModel> filteredRemindersList;

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    private LinearLayout layoutWeekDays;
    private TextView tvCalendarMonthYear, tvDaySectionTitle;
    private Calendar currentWeekStart;
    private Calendar selectedDate;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_care, container, false);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        layoutWeekDays = view.findViewById(R.id.layoutWeekDays);
        tvCalendarMonthYear = view.findViewById(R.id.tvCalendarMonthYear);
        tvDaySectionTitle = view.findViewById(R.id.tvMonthYear);

        selectedDate = Calendar.getInstance();
        currentWeekStart = (Calendar) selectedDate.clone();
        currentWeekStart.setFirstDayOfWeek(Calendar.MONDAY);
        currentWeekStart.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY);

        recyclerView = view.findViewById(R.id.recyclerViewReminders);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        allRemindersList = new ArrayList<>();
        filteredRemindersList = new ArrayList<>();

        adapter = new ReminderAdapter(filteredRemindersList, formatDateKey(selectedDate));
        recyclerView.setAdapter(adapter);

        view.findViewById(R.id.btnPrevWeek).setOnClickListener(v -> {
            currentWeekStart.add(Calendar.DAY_OF_MONTH, -7);
            renderWeekStrip();
        });

        view.findViewById(R.id.btnNextWeek).setOnClickListener(v -> {
            currentWeekStart.add(Calendar.DAY_OF_MONTH, 7);
            renderWeekStrip();
        });

        view.findViewById(R.id.fabAddReminder).setOnClickListener(v ->
                startActivity(new Intent(getActivity(), AddReminderActivity.class)));

        renderWeekStrip();
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadReminders();
    }

    private String formatDateKey(Calendar cal) {
        int day = cal.get(Calendar.DAY_OF_MONTH);
        int month = cal.get(Calendar.MONTH) + 1;
        int year = cal.get(Calendar.YEAR);
        return day + "/" + month + "/" + year;
    }

    private void loadReminders() {
        if (auth.getCurrentUser() == null) return;
        String userId = auth.getCurrentUser().getUid();

        db.collection("usuarios").document(userId).collection("recordatorios")
                .get(Source.SERVER)
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    allRemindersList.clear();

                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        ReminderModel reminder = doc.toObject(ReminderModel.class);
                        if (reminder.getId() == null) {
                            reminder.setId(doc.getId());
                        }
                        allRemindersList.add(reminder);
                    }

                    renderWeekStrip();
                    filterRemindersForSelectedDate();
                });
    }

    private void filterRemindersForSelectedDate() {
        adapter.setCurrentDateKey(formatDateKey(selectedDate));
        filteredRemindersList.clear();

        for (ReminderModel reminder : allRemindersList) {
            if (reminder.appliesOnDate(selectedDate)) {
                filteredRemindersList.add(reminder);
            }
        }

        Collections.sort(filteredRemindersList, (r1, r2) -> {
            String t1 = r1.getTime() != null ? r1.getTime() : "99:99";
            String t2 = r2.getTime() != null ? r2.getTime() : "99:99";
            return t1.compareTo(t2);
        });

        if (isSameDay(selectedDate, Calendar.getInstance())) {
            tvDaySectionTitle.setText("Cuidados de hoy");
        } else {
            SimpleDateFormat dayFmt = new SimpleDateFormat("d MMM", new Locale("es", "ES"));
            tvDaySectionTitle.setText("Cuidados del " + dayFmt.format(selectedDate.getTime()));
        }

        adapter.notifyDataSetChanged();
    }

    private void renderWeekStrip() {
        if (getContext() == null) return;
        layoutWeekDays.removeAllViews();

        SimpleDateFormat monthFmt = new SimpleDateFormat("MMMM yyyy", new Locale("es", "ES"));
        String title = monthFmt.format(currentWeekStart.getTime());
        tvCalendarMonthYear.setText(title.substring(0, 1).toUpperCase() + title.substring(1));

        String[] dayLetters = {"L", "M", "X", "J", "V", "S", "D"};
        Calendar iter = (Calendar) currentWeekStart.clone();

        for (int i = 0; i < 7; i++) {
            final Calendar dayCal = (Calendar) iter.clone();
            boolean isSelected = isSameDay(dayCal, selectedDate);
            boolean hasEvents = false;
            for (ReminderModel r : allRemindersList) {
                if (r.appliesOnDate(dayCal)) {
                    hasEvents = true;
                    break;
                }
            }

            LinearLayout col = new LinearLayout(getContext());
            col.setOrientation(LinearLayout.VERTICAL);
            col.setGravity(Gravity.CENTER);
            col.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            TextView tvLetter = new TextView(getContext());
            tvLetter.setText(dayLetters[i]);
            tvLetter.setTextColor(Color.parseColor("#5C4A66"));
            tvLetter.setTextSize(13f);
            tvLetter.setGravity(Gravity.CENTER);

            TextView tvNum = new TextView(getContext());
            tvNum.setText(String.valueOf(dayCal.get(Calendar.DAY_OF_MONTH)));
            tvNum.setTextSize(14f);
            tvNum.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams numParams = new LinearLayout.LayoutParams(92, 92);
            numParams.topMargin = 12;
            tvNum.setLayoutParams(numParams);

            if (isSelected) {
                GradientDrawable circle = new GradientDrawable();
                circle.setShape(GradientDrawable.OVAL);
                circle.setColor(Color.parseColor("#FF4081"));
                tvNum.setBackground(circle);
                tvNum.setTextColor(Color.WHITE);
                tvNum.setTypeface(null, Typeface.BOLD);
            } else {
                tvNum.setTextColor(Color.parseColor("#2D1B36"));
            }

            View dot = new View(getContext());
            LinearLayout.LayoutParams dotParams = new LinearLayout.LayoutParams(12, 12);
            dotParams.topMargin = 8;
            dot.setLayoutParams(dotParams);
            if (hasEvents) {
                GradientDrawable dotBg = new GradientDrawable();
                dotBg.setShape(GradientDrawable.OVAL);
                dotBg.setColor(Color.parseColor("#FF4081"));
                dot.setBackground(dotBg);
            }

            col.addView(tvLetter);
            col.addView(tvNum);
            col.addView(dot);

            col.setOnClickListener(v -> {
                selectedDate = dayCal;
                renderWeekStrip();
                filterRemindersForSelectedDate();
            });

            layoutWeekDays.addView(col);
            iter.add(Calendar.DAY_OF_MONTH, 1);
        }
    }

    private boolean isSameDay(Calendar c1, Calendar c2) {
        return c1.get(Calendar.YEAR) == c2.get(Calendar.YEAR)
                && c1.get(Calendar.DAY_OF_YEAR) == c2.get(Calendar.DAY_OF_YEAR);
    }
}