package com.example.punemetro;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;

public class ConfirmPage extends AppCompatActivity {

    ImageButton homeButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.confirm_page);  // Ensure this matches your layout file name

        homeButton = findViewById(R.id.homebtn);  // Use the correct ID of your ImageButton

        // Set the onClickListener to the ImageButton
        homeButton.setOnClickListener(v -> {
            // Create an intent to navigate to the HomePage activity
            Intent intent = new Intent(ConfirmPage.this, HomePage.class);  // Replace HomePage.class with your actual class name
            startActivity(intent);  // Start the activity
        });
    }
}
