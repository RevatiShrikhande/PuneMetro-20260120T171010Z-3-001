package com.example.punemetro;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.Firebase;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.MutableData;
import com.google.firebase.database.Transaction;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.database.annotations.Nullable;

import java.util.HashMap;
import java.util.Objects;


public class UserInfo extends AppCompatActivity {
    Button btn;
    EditText name;
    EditText gender;
    EditText age;
    TextView t;
    FirebaseDatabase fire;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_user_info);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        btn=findViewById(R.id.button);
        gender=findViewById(R.id.gender);
        name=findViewById(R.id.name);
        age=findViewById(R.id.age);

        fire=FirebaseDatabase.getInstance();

        btn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = getIntent();
                String message = intent.getStringExtra("mail");
                String g=gender.getText().toString();
                String n=name.getText().toString();
                String a=age.getText().toString();





                HashMap<String, Object> map=new HashMap<>();
                map.put("Name",n);
                map.put("Gender",g);
                map.put("Age",Integer.parseInt(a));
                map.put("Email",message);
                map.put("Active","null");
                map.put("Passive","null");




//           fire.getReference().child("Userinfo").child("Email").updateChildren(map);
                fire.getReference().child("Userinfo").push().setValue(map);
                Toast.makeText(UserInfo.this,"Successful Registration...",Toast.LENGTH_SHORT).show();


                Intent send;
                send=new Intent(UserInfo.this,HomePage.class);
                send.putExtra("mail",message);
                startActivity(send);

                finish();

            }
        });
    }
}