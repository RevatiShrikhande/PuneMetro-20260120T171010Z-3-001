package com.example.punemetro;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class PastTickets extends AppCompatActivity {

    RecyclerView recyclerView;
    PastTicketAdapter adapter;
    List<PastTicket> pastTicketList;
    ImageButton home;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_past_tickets);

        recyclerView = findViewById(R.id.recyclerViewPastTickets);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        pastTicketList = new ArrayList<>();
        adapter = new PastTicketAdapter(pastTicketList);
        recyclerView.setAdapter(adapter);
        home=findViewById(R.id.homebtn3);

        // Get the email from the intent
        Intent intent = getIntent();
        String userEmail = intent.getStringExtra("mail");

        // Reference to the "Userinfo" node
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Userinfo");

        // Get the user data and retrieve past tickets
        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for (DataSnapshot userSnapshot : snapshot.getChildren()) {
                    String mail = userSnapshot.child("Email").getValue().toString();

                    if (mail.equals(userEmail)) {
                        // Access the "Passive" node (Past tickets) for this user
                        DataSnapshot passiveSnapshot = userSnapshot.child("Passive");

                        // Loop through the past tickets
                        for (DataSnapshot ticketSnapshot : passiveSnapshot.getChildren()) {
                            String from = ticketSnapshot.child("From").getValue().toString();
                            String to = ticketSnapshot.child("To").getValue().toString();
                            String fare = ticketSnapshot.child("Fare").getValue().toString();
                            String ticketNo = ticketSnapshot.child("No").getValue().toString();
                            String date = ticketSnapshot.child("Date").getValue().toString();

                            // Create a new PastTicket object and add it to the list
                            PastTicket ticket = new PastTicket(from, to, fare, ticketNo, date);
                            pastTicketList.add(ticket);
                        }

                        // Notify the adapter that data has changed
                        adapter.notifyDataSetChanged();
                    }
                }

                // If no past tickets found, show a Toast message
                if (pastTicketList.isEmpty()) {
                    Toast.makeText(PastTickets.this, "No past tickets found.", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(PastTickets.this, "Failed to load data.", Toast.LENGTH_SHORT).show();
            }
        });

        home.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent1= new Intent(PastTickets.this, HomePage.class);  // Replace HomePage.class with your actual class name
                startActivity(intent1);  // Start the activity
                finish();
            }
        } );
    }
}