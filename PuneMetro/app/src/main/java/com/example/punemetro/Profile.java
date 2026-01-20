package com.example.punemetro;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.Objects;

public class Profile extends AppCompatActivity {

    TextView name;
    TextView gender;
    TextView age;
    TextView from;

    ImageButton home;

//    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profile2);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        name=findViewById(R.id.Profile_name);
        gender=findViewById(R.id.Profile_gender);
        age=findViewById(R.id.Profile_age);

        home = findViewById(R.id.homebtn1);
        Intent intent1 = getIntent();
        String message = intent1.getStringExtra("mail");






        DatabaseReference ref = FirebaseDatabase.getInstance().getReference("Userinfo");

        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                for(DataSnapshot user:snapshot.getChildren()){
                    String mail=user.child("Email").getValue().toString();

                    if(mail.equals(message)){
                        name.setText(user.child("Name").getValue().toString());
                        gender.setText(user.child("Gender").getValue().toString());
                        age.setText(user.child("Age").getValue().toString());
                        from.setText(Objects.requireNonNull(user.child("Active").child("From").getValue()).toString());
                    }

                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

            }
        });




    }
}