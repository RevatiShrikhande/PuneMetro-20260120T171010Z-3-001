package com.example.punemetro;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.text.method.CharacterPickerDialog;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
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

public class ActiveTickets extends AppCompatActivity {

    RecyclerView recyclerView;
    ActiveTicketAdapter adapter;
    List<ActiveTicket> activeTicketList;

    Button button;
    ImageButton home;
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_active_tickets);


        recyclerView = findViewById(R.id.recyclerViewActiveTickets);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        activeTicketList = new ArrayList<>();
        adapter = new ActiveTicketAdapter(activeTicketList);
        recyclerView.setAdapter(adapter);
        // Get intent data (current user's email)
        Intent intent = getIntent();
        String m = intent.getStringExtra("mail");
        button=findViewById(R.id.viewpast);
        home=findViewById(R.id.homebtn2);
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent c;
                c=new Intent(ActiveTickets.this , PastTickets.class);
                c.putExtra("mail",m);
                startActivity(c);

                finish();
            }
        });



        // Reference to the "Userinfo" node
        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Userinfo");

        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                // Loop through the users
                for (DataSnapshot user : snapshot.getChildren()) {
                    String mail = user.child("Email").getValue(String.class);

                    if (mail.equals(m)) {
                        // Access the "Active" node for this user
                        DataSnapshot activeSnapshot = user.child("Active");

                        // Loop through the active tickets
                        for (DataSnapshot activitySnapshot : activeSnapshot.getChildren()) {
                            // Get details of the activity
                            String from = activitySnapshot.child("From").getValue().toString();
                            String to = activitySnapshot.child("To").getValue().toString();
                            String fare = activitySnapshot.child("Fare").getValue().toString();
                            String ticketNo = activitySnapshot.child("No").getValue().toString();
                            String date = activitySnapshot.child("Date").getValue().toString();

                            // Create a new ActiveTicket object and add it to the list
                            ActiveTicket ticket = new ActiveTicket(from, to, fare, ticketNo, date);
                            activeTicketList.add(ticket);
                        }

                        // Notify the adapter that data has changed
                        adapter.notifyDataSetChanged();
                    }
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Handle error
            }
        });

        home.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent1= new Intent(ActiveTickets.this, HomePage.class);  // Replace HomePage.class with your actual class name
                startActivity(intent1);  // Start the activity
                finish();
            }
        } );


    }
}