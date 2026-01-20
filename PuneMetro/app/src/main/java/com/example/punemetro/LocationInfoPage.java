package com.example.punemetro;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class LocationInfoPage extends AppCompatActivity {

    private static final Map<String, double[]> DESTINATIONS = new HashMap<String, double[]>() {{
        put("Vanaz", new double[]{18.5091, 73.8046});
        put("Anand Nagar", new double[]{18.5019, 73.8331});
        put("Ideal Colony", new double[]{18.5096, 73.8284});
        put("Nal Stop", new double[]{18.5168, 73.8320});
        put("Garware College", new double[]{18.5165, 73.8413});
        put("Deccan Gymkhana", new double[]{18.5181, 73.8416});
        put("Sambhaji Park", new double[]{18.5196, 73.8426});
        put("PMC", new double[]{18.5284, 73.8526});
        put("Civil Court", new double[]{18.5302, 73.8547});
        put("Mangalwar Peth", new double[]{18.5316, 73.8612});
        put("Pune Railway Station", new double[]{18.5285, 73.8740});
        put("Ruby Hall", new double[]{18.5336, 73.8784});
        put("Bund Garden", new double[]{18.5378, 73.8870});
        put("Yerawada", new double[]{18.5626, 73.9040});
        put("Kalyani Nagar", new double[]{18.5565, 73.8995});
        put("Ramwadi", new double[]{18.5511, 73.9094});
        put("PCMC", new double[]{18.6298, 73.8077});
        put("Sant Tukaram Nagar", new double[]{18.6235, 73.8100});
        put("Bhosari", new double[]{18.6283, 73.8435});
        put("Kasarwadi", new double[]{18.6026, 73.8357});
        put("Phugewadi", new double[]{18.5896, 73.8287});
        put("Dapodi", new double[]{18.5816, 73.8171});
        put("Bopodi", new double[]{18.5699, 73.8123});
        put("Shivaji Nagar", new double[]{18.5302, 73.8470});
        put("Budhwar Peth", new double[]{18.5163, 73.8565});
        put("Mandai", new double[]{18.5164, 73.8588});
        put("Swargate", new double[]{18.5019, 73.8604});

    }};

    private String selectedDestination;
    private CardView locationInfoCard;
    private TextView locationName;
    private TextView locationInfo;
    private Button navigateButton;

    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(),
                    new ActivityResultCallback<Boolean>() {
                        @Override
                        public void onActivityResult(Boolean isGranted) {
                            if (isGranted) {
                                fetchCurrentLocationAndNavigate(selectedDestination);
                            } else {
                                Toast.makeText(LocationInfoPage.this, "Location permission is required for navigation", Toast.LENGTH_SHORT).show();
                            }
                        }
                    });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_location_info_page);

        // Spinner setup
        Spinner locationSpinner = findViewById(R.id.locationSpinner);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, DESTINATIONS.keySet().toArray(new String[0]));
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        locationSpinner.setAdapter(adapter);

        // CardView setup for location information
        locationInfoCard = findViewById(R.id.locationInfoCard);
        locationName = findViewById(R.id.locationName);
        locationInfo = findViewById(R.id.locationInfo);
        navigateButton = findViewById(R.id.navigateButton);

        locationSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedDestination = parent.getItemAtPosition(position).toString();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Button to display location info and navigation option
        Button getInfoButton = findViewById(R.id.getInfoButton);
        getInfoButton.setOnClickListener(view -> displayLocationInfo());

        navigateButton.setOnClickListener(view -> checkLocationPermissionAndNavigate());
    }

    private void displayLocationInfo() {
        if (selectedDestination != null) {
            loadJson(selectedDestination);  // Fetch info from JSON based on the selected location
        }
    }

    private void loadJson(String location) {
        try {
            // Load the JSON file
            InputStream inputStream = getAssets().open("empty.json");
            int size = inputStream.available();
            byte[] buffer = new byte[size];
            inputStream.read(buffer);
            inputStream.close();

            // Parse JSON
            String json = new String(buffer, StandardCharsets.UTF_8);
            JSONArray jsonArray = new JSONArray(json);
            int max = jsonArray.length();
            String station;
            String info;

            // Loop through JSON to find the selected location's info
            for (int i = 0; i < max; i++) {
                JSONObject jsonObject = jsonArray.getJSONObject(i);
                station = jsonObject.getString("Name");

                if (station.equals(location)) {
                    info = jsonObject.getString("Info");
                    locationName.setText(station);
                    locationInfo.setText(info);
                    locationInfoCard.setVisibility(View.VISIBLE);
                    navigateButton.setVisibility(View.VISIBLE);
                    return;
                }
            }
            Toast.makeText(this, "Location info not found", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Log.e("TAG", "Error loading JSON: " + e);
        }
    }

    private void checkLocationPermissionAndNavigate() {
        if (ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            fetchCurrentLocationAndNavigate(selectedDestination);
        } else {
            // Request permission if not granted
            requestPermissionLauncher.launch(android.Manifest.permission.ACCESS_FINE_LOCATION);
        }
    }

    private void fetchCurrentLocationAndNavigate(String destinationName) {
        if (ActivityCompat.checkSelfPermission(this, android.Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        // Fetch the current location using FusedLocationProviderClient
        FusedLocationProviderClient fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        fusedLocationClient.getLastLocation().addOnSuccessListener(location -> {
            if (location != null) {
                double[] destinationCoordinates = DESTINATIONS.get(destinationName);
                if (destinationCoordinates != null) {
                    double destinationLat = destinationCoordinates[0];
                    double destinationLng = destinationCoordinates[1];

                    // Build Google Maps URI
                    String uri = "http://maps.google.com/maps?saddr=" + location.getLatitude() + "," + location.getLongitude() +
                            "&daddr=" + destinationLat + "," + destinationLng;
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
                    intent.setPackage("com.google.android.apps.maps");
                    startActivity(intent);
                } else {
                    Toast.makeText(LocationInfoPage.this, "Destination not found", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(LocationInfoPage.this, "Could not fetch location. Please try again.", Toast.LENGTH_SHORT).show();
            }
        }).addOnFailureListener(e -> Toast.makeText(LocationInfoPage.this, "Failed to get current location", Toast.LENGTH_SHORT).show());
    }
}
