package com.example.punemetro;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.MutableData;
import com.google.firebase.database.Transaction;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.database.annotations.Nullable;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;

public class ConfirmActivity extends AppCompatActivity {
    TextView toTextView, fromTextView, ticketTextView, fareTextView;
    Button c,cancel;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_confirm);

        // Retrieve the data passed from MainActivity
        String toLocation = getIntent().getStringExtra("toLocation");
        String fromLocation = getIntent().getStringExtra("fromLocation");
        String ticketCount = getIntent().getStringExtra("ticketCount");
        int fare = getIntent().getIntExtra("fare", 0); // Retrieve fare from Intent
        String id=getIntent().getStringExtra("mail");

        // Initialize TextViews
        toTextView = findViewById(R.id.toTextView);
        fromTextView = findViewById(R.id.fromTextView);
        ticketTextView = findViewById(R.id.ticketTextView);
        cancel=findViewById(R.id.cancelButton);
        fareTextView = findViewById(R.id.fareTextView); // New TextView for Fare
        c=findViewById(R.id.Proceed);

        // Display the received data
        toTextView.setText("To: " + toLocation);
        fromTextView.setText("From: " + fromLocation);
        ticketTextView.setText("Tickets: " + ticketCount);
        fareTextView.setText("Fare: $" + fare); // Display the fare

        cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(ConfirmActivity.this, BookTicketPage.class);  // Replace with your next activity class
                startActivity(intent);
            }
        });

        c.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Date date = Calendar.getInstance().getTime();
                SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");
                String sdf1 = sdf.format(new Date());
                DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Userinfo");

                // Add from and to into database
                HashMap<String, Object> maps = new HashMap<>();
                maps.put("From", fromLocation);
                maps.put("To", toLocation);
                maps.put("Fare", fare);
                maps.put("No", ticketCount);
                maps.put("Date", sdf1);

                ref.addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        for (DataSnapshot user : snapshot.getChildren()) {
                            String mail = user.child("Email").getValue().toString();

                            if (mail.equals(id)) {
                                DatabaseReference fire1 = user.getRef();

                                // Use Firebase transaction to safely add an activity
                                fire1.child("Active").runTransaction(new Transaction.Handler() {
                                    @NonNull
                                    @Override
                                    public Transaction.Result doTransaction(@NonNull MutableData currentData) {
                                        // Check if the data under "Active" is null (empty) or has activities
                                        if (currentData.getValue() == null) {
                                            // If there's no existing activity, create one
                                            String activityKey = fire1.child("Active").push().getKey();  // Generate a unique key
                                            currentData.child(activityKey).setValue(maps);  // Push the new activity under this key
                                        } else {
                                            // If data exists, check if the specific activity already exists to avoid duplicates
                                            boolean activityExists = false;

                                            // Loop through existing activities under "Active"
                                            for (MutableData activitySnapshot : currentData.getChildren()) {
                                                // Compare the current activity data (for example, by title, id, or other identifiers)
                                                // Adjust this check as needed to match the activity structure
                                                if (activitySnapshot.child("From").getValue().equals(maps.get("From")) &&
                                                        activitySnapshot.child("To").getValue().equals(maps.get("To"))) {
                                                    activityExists = true;
                                                    break;  // Exit the loop if we find a matching activity
                                                }
                                            }

                                            // If the activity doesn't exist, push the new activity
                                            if (!activityExists) {
                                                String activityKey = fire1.child("Active").push().getKey();  // Generate a unique key
                                                currentData.child(activityKey).setValue(maps);  // Push the new activity under this key
                                            }
                                        }

                                        return Transaction.success(currentData);  // Commit the transaction
                                    }

                                    @Override
                                    public void onComplete(@Nullable DatabaseError error, boolean committed, @Nullable DataSnapshot currentData) {
                                        if (committed) {
                                            Log.d("Firebase", "Activity added successfully.");
                                        } else {
                                            Log.e("Firebase", "Activity addition failed.");
                                        }
                                    }
                                });
                            }
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                        // Handle database error
                    }
                });

                // After database operation, start the next activity
                Intent intent = new Intent(ConfirmActivity.this, PaymentQR.class);  // Replace with your next activity class
                startActivity(intent);
            }
        });

    }
}