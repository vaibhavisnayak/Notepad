package com.example.notepad;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

// Import ThemeHelper, adjust package if necessary
import com.example.notepad.ThemeHelper;

public class SplashActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Check the database to see if setup is complete
        DBHelper dbHelper = new DBHelper(this);
        boolean isSetupComplete = dbHelper.isSetupComplete();

        // ⭐ Apply the saved theme settings to this activity's UI
        // Although this screen is brief, applying the theme here ensures the background
        // and any UI elements (if any were present) adhere to preferences before finishing.
        ThemeHelper.applyTheme(this);

        Intent intent;
        if (isSetupComplete) {
            // Setup is done, go to the regular PIN entry screen.
            intent = new Intent(this, EnterPinActivity.class);
        } else {
            // First time launch, start the onboarding flow.
            intent = new Intent(this, SecurityQuestionActivity.class);
        }
        startActivity(intent);
        finish();
    }
}