package com.smartresto.personal;

import android.graphics.Color;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class TutorialsActivity extends AppCompatActivity {

    private Toolbar toolbarTutorials;
    private LinearLayout llTutorialsList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tutorials);

        getWindow().addFlags(Integer.MIN_VALUE);
        getWindow().setStatusBarColor(Color.parseColor("#1565C0"));

        initViews();
        setupToolbar();
        populateTutorials();
    }

    private void initViews() {
        toolbarTutorials = findViewById(R.id.toolbarTutorials);
        llTutorialsList = findViewById(R.id.llTutorialsList);
    }

    private void setupToolbar() {
        if (toolbarTutorials != null) {
            setSupportActionBar(toolbarTutorials);
            if (getSupportActionBar() != null) {
                getSupportActionBar().setDisplayHomeAsUpEnabled(true);
                getSupportActionBar().setTitle("Video Tutorials & Manuals");
            }
        }
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void populateTutorials() {
        if (llTutorialsList == null) return;
        llTutorialsList.removeAllViews();

        String[] topics = new String[]{
                "▶ How to Take Dine-In Orders & Print KOT Slips",
                "▶ How to Setup Menu Categories & Dish Prices",
                "▶ How to Track Customer Khata & Record Payments",
                "▶ How to Connect Bluetooth Thermal Printer",
                "▶ How to Manage Hotel Rooms & Guest Check-In",
                "▶ How to Export GSTR-1 Tax Reports & PDFs"
        };

        for (String topic : topics) {
            TextView card = new TextView(this);
            card.setText(topic);
            card.setTextColor(Color.parseColor("#0f172a"));
            card.setTextSize(15f);
            card.setBackgroundColor(Color.parseColor("#ffffff"));
            card.setPadding(30, 30, 30, 30);

            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 0, 0, 20);
            card.setLayoutParams(lp);

            card.setOnClickListener(v ->
                Toast.makeText(this, "Opening Tutorial: " + topic, Toast.LENGTH_SHORT).show()
            );

            llTutorialsList.addView(card);
        }
    }
}