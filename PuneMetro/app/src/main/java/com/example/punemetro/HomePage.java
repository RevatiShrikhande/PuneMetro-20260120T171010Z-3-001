package com.example.punemetro;


import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageButton;
import android.widget.Toast;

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

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;


public class HomePage extends AppCompatActivity {


    private ImageButton BookTktBtn, ViewTktBtn, StnListBtn, MetroMapBtn ,ProfileIconBtn;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home_page); // Check that the layout file name is correct


        BookTktBtn = findViewById(R.id.bookTicketBtn);
        ViewTktBtn = findViewById(R.id.ViewTicketBtn);
        StnListBtn = findViewById(R.id.StationListBtn);
        MetroMapBtn = findViewById(R.id.MetroMapBtn);
        ProfileIconBtn = findViewById(R.id.profileIcon);

        //email passed using intent
        Intent intent3 = getIntent();
        String message = intent3.getStringExtra("mail");

        // Test if the image buttons are being properly initialized
        if (BookTktBtn == null || ViewTktBtn == null || StnListBtn == null || MetroMapBtn == null) {
            Toast.makeText(HomePage.this, "Buttons not found!", Toast.LENGTH_SHORT).show();
        } else {
            // Setting up onClick listeners for each button
            BookTktBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Toast.makeText(HomePage.this, "Book Ticket Button Clicked", Toast.LENGTH_SHORT).show();
                    //  Intent to Book Ticket activity
//                    Intent intent = new Intent(HomePage.this,
//                            BookTicketPage.class);
//                    startActivity(intent);

                    Intent s;
                    s=new Intent(HomePage.this , BookTicketPage.class);
                    s.putExtra("mail",message);
                    startActivity(s);

                    finish();
                }
            });


            ViewTktBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Toast.makeText(HomePage.this, "View Ticket Button Clicked", Toast.LENGTH_SHORT).show();
                    // Intent to View Ticket activity
//                    Intent intent = new Intent(HomePage.this, TicketsActivity.class);
//                    startActivity(intent);
                    DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Userinfo");

                    ref.addValueEventListener(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {
                            for (DataSnapshot user : snapshot.getChildren()) {
                                String m = user.child("Email").getValue().toString();
                                String from, to, fare, ticketNo, date;
                                if (m.equals(message)) {
                                    DataSnapshot activeSnapshot = user.child("Active");

                                    // Loop through the active tickets
                                    for (DataSnapshot activitySnapshot : activeSnapshot.getChildren()) {
                                        // Get details of the activity
                                        from = activitySnapshot.child("From").getValue().toString();
                                        to = activitySnapshot.child("To").getValue().toString();
                                        fare = activitySnapshot.child("Fare").getValue().toString();
                                        ticketNo = activitySnapshot.child("No").getValue().toString();
                                        date = activitySnapshot.child("Date").getValue().toString();

                                        // Current date (for comparison)
                                        String date1 = "18-11-2024";
                                        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy");

                                        Date currentDate = null;
                                        Date ticketDate = null;
                                        try {
                                            currentDate = sdf.parse(date1); // Parse the current date
                                            ticketDate = sdf.parse(date); // Parse the ticket's date
                                        } catch (ParseException e) {
                                            e.printStackTrace(); // Handle the parse exception
                                        }

                                        if (currentDate != null && ticketDate != null && currentDate.after(ticketDate)) {
                                            HashMap<String, Object> maps = new HashMap<>();
                                            maps.put("From", from);
                                            maps.put("To", to);
                                            maps.put("Fare", fare);
                                            maps.put("No", ticketNo);
                                            maps.put("Date", date); // Store the date as a string or as a timestamp

                                            DatabaseReference fire1 = user.getRef();
                                            fire1.child("Passive").runTransaction(new Transaction.Handler() {
                                                @NonNull
                                                @Override
                                                public Transaction.Result doTransaction(@NonNull MutableData currentData) {
                                                    // Check if "Active" is empty, or if there's data under "Active"
                                                    if (currentData.getValue() == null) {
                                                        // If there's no existing activity, create one
                                                        String activityKey = fire1.child("Passive").push().getKey();  // Generate a unique key
                                                        currentData.child(activityKey).setValue(maps);  // Push the new activity
                                                    } else {
                                                        // If "Passive" already has data, check if the activity already exists
                                                        boolean activityExists = false;

                                                        // Loop through existing activities under "Passive"
                                                        for (MutableData activitySnapshot : currentData.getChildren()) {
                                                            if (activitySnapshot.child("From").getValue().equals(maps.get("From")) &&
                                                                    activitySnapshot.child("To").getValue().equals(maps.get("To"))) {
                                                                activityExists = true;
                                                                break;  // Activity already exists, so we don't add it again
                                                            }
                                                        }

                                                        // If the activity doesn't exist, add it to "Passive"
                                                        if (!activityExists) {
                                                            String activityKey = fire1.child("Passive").push().getKey();
                                                            currentData.child(activityKey).setValue(maps);
                                                        }
                                                    }

                                                    return Transaction.success(currentData);  // Commit the transaction
                                                }

                                                @Override
                                                public void onComplete(@Nullable DatabaseError error, boolean committed, @Nullable DataSnapshot currentData) {
                                                    if (committed) {
                                                        Log.d("Firebase", "Activity moved to Passive successfully.");
                                                        activeSnapshot.getRef().child(activitySnapshot.getKey()).removeValue();
                                                    } else {
                                                        Log.e("Firebase", "Failed to move activity to Passive.");
                                                    }
                                                }
                                            });
                                        }
                                    }
                                }
                            }
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {
                            Log.e("Firebase", "Database error: " + error.getMessage());
                        }
                    });

                    Intent s;
                    s=new Intent(HomePage.this , ActiveTickets.class);
                    s.putExtra("mail",message);
                    startActivity(s);

                    finish();
                }
            });


            StnListBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Toast.makeText(HomePage.this, "Station List Button Clicked", Toast.LENGTH_SHORT).show();
                    // Intent to Station List activity
                     Intent intent = new Intent(HomePage.this, LocationInfoPage.class);
                     startActivity(intent);
                }
            });


            MetroMapBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Toast.makeText(HomePage.this, "Metro Map Button Clicked", Toast.LENGTH_SHORT).show();
                    // Intent to Metro Map activity
                    Intent intent = new Intent(HomePage.this, MetroMapPage.class);
                    startActivity(intent);
                }
            });
            ProfileIconBtn.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Toast.makeText(HomePage.this, "Profile Icon Clicked", Toast.LENGTH_SHORT).show();
                    //Intent to Profile activity
                    Intent s;
                    s=new Intent(HomePage.this , ProfileActivity.class);
                    s.putExtra("mail",message);
                    startActivity(s);

                    finish();

                }
            });

        }
    }
}