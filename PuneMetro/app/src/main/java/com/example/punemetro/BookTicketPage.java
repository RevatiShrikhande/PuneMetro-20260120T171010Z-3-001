package com.example.punemetro;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.Arrays;


public class BookTicketPage extends AppCompatActivity {
    Spinner To, From, tickets;
    Button Confirm,Cancel;
    ArrayAdapter<String> toAdapter;
    ArrayList<String> locationsList;
    private static final int BASE_FARE = 5; // Base fare per distance unit
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_book_ticket_page);

        To = findViewById(R.id.To); // To spinner
        From = findViewById(R.id.From); // From spinner
        tickets = findViewById(R.id.tickets); // Tickets spinner
        Confirm = findViewById(R.id.Confirm); // Confirm button
        Cancel=findViewById(R.id.Cancel);
        String message = getIntent().getStringExtra("mail");  //passed the mail of the logged in user


        // Load locations list from strings.xml
        locationsList = new ArrayList<>(Arrays.asList(getResources().getStringArray(R.array.locations)));


        // Set up "From" spinner
        ArrayAdapter<String> fromAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, locationsList);
        fromAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        From.setAdapter(fromAdapter);

        // Set up "To" spinner with the same list initially
        toAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, new ArrayList<>(locationsList));
        toAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        To.setAdapter(toAdapter);

        // Set up "Tickets" spinner from strings.xml
        ArrayAdapter<String> ticketsAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item,
                getResources().getStringArray(R.array.tickets));
        ticketsAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        tickets.setAdapter(ticketsAdapter);

        // Add listener to "From" spinner to update "To" spinner
        From.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedFrom = From.getSelectedItem().toString();
                updateToSpinner(selectedFrom);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Optional: handle no selection
            }
        });

        // Handle "Confirm" button click
        Confirm.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String toLocation = To.getSelectedItem().toString();
                String fromLocation = From.getSelectedItem().toString();
                String ticketCount = tickets.getSelectedItem().toString();

                // Calculate fare
                int fare = calculateFare();

                // Pass the selected data and fare to ConfirmActivity
                Intent intent = new Intent(BookTicketPage.this, ConfirmActivity.class);
                intent.putExtra("toLocation", toLocation);
                intent.putExtra("fromLocation", fromLocation);
                intent.putExtra("ticketCount", ticketCount);
                intent.putExtra("fare", fare); // Passing the fare
                intent.putExtra("mail",message);

                // Start ConfirmActivity
                startActivity(intent);
            }
        });

        // Apply window insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        Cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent s=new Intent(BookTicketPage.this, HomePage.class);
                startActivity(s);
                finish();
            }
        });
    }

    private void updateToSpinner(String selectedFrom) {
        // Create a new list for the "To" spinner without the selected "From" item
        ArrayList<String> toList = new ArrayList<>(locationsList);
        toList.remove(selectedFrom);

        // Update the "To" spinner
        toAdapter.clear();
        toAdapter.addAll(toList);
        toAdapter.notifyDataSetChanged();
    }

    // Method to calculate fare (number of tickets * 5)
    private int calculateFare() {
        int fromPosition = From.getSelectedItemPosition();
        int toPosition = To.getSelectedItemPosition();



        // Calculate distance
        int distance = Math.abs((fromPosition) - toPosition)+1;

        // Get number of tickets selected
        int ticketCount = Integer.parseInt(tickets.getSelectedItem().toString());

        // Calculate fare
        int totalFare = distance * BASE_FARE * ticketCount;

        // Display the calculated fare
//        fareTextView.setText("Fare: " + totalFare);

        return totalFare;
    }
}