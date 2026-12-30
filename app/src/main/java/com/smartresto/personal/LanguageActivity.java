package com.smartresto.personal;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.GridView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LanguageActivity extends AppCompatActivity {

    public final String[] languageNames = {
            "English", "हिन्दी (Hindi)", "मराठी (Marathi)", "ગુજરાતી (Gujarati)",
            "தமிழ் (Tamil)", "తెలుగు (Telugu)", "ಕನ್ನಡ (Kannada)", "മലയാളം (Malayalam)",
            "ਪੰਜਾਬੀ (Punjabi)", "বাংলা (Bengali)", "ଓଡ଼ਿਆ (Odia)", "اردو (Urdu)"
    };

    public final String[] languageCodes = {
            "en", "hi", "mr", "gu", "ta", "te", "kn", "ml", "pa", "bn", "or", "ur"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        SharedPreferences prefs = getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        boolean isLanguageSet = prefs.getBoolean("isLanguageSet", false);
        boolean fromSettings = getIntent().getBooleanExtra("fromSettings", false);

        if (isLanguageSet && !fromSettings) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        setContentView(R.layout.activity_language);

        GridView gvLanguages = findViewById(R.id.gvLanguages);
        gvLanguages.setAdapter(new LanguageAdapter());
        gvLanguages.setOnItemClickListener((parent, view, position, id) -> {
            prefs.edit()
                    .putBoolean("isLanguageSet", true)
                    .putString("selected_language", languageCodes[position])
                    .putString("selected_language_name", languageNames[position])
                    .apply();

            Toast.makeText(this, languageNames[position] + " Selected!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, MainActivity.class));
            finish();
        });
    }

    private class LanguageAdapter extends BaseAdapter {
        @Override
        public int getCount() {
            return languageNames.length;
        }

        @Override
        public Object getItem(int position) {
            return languageNames[position];
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(LanguageActivity.this).inflate(R.layout.item_language, parent, false);
            }
            TextView tvLangName = convertView.findViewById(R.id.tvLangName);
            tvLangName.setText(languageNames[position]);
            return convertView;
        }
    }
}