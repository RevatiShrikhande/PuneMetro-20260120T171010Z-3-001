package com.example.punemetro;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;

public class Signup extends AppCompatActivity {
    EditText email;
    EditText password;
    Button enter;
    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_signup);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });



        email=findViewById(R.id.email);
        password=findViewById(R.id.password);
        enter=findViewById(R.id.enter);
        auth = FirebaseAuth.getInstance();
        enter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String mail=email.getText().toString();
                String pass=password.getText().toString();

                if(TextUtils.isEmpty(mail) || TextUtils.isEmpty(pass)){
                    Toast.makeText(Signup.this,"Empty Credentials",Toast.LENGTH_SHORT).show();

                }
                else if(pass.length()<6){
                    Toast.makeText(Signup.this,"Password is too short",Toast.LENGTH_SHORT).show();
                }
                else{
                    registeruser(mail,pass);
                }
            }
        });
    }

    private void registeruser(String m, String p) {

        auth.createUserWithEmailAndPassword(m,p).addOnCompleteListener(Signup.this, new OnCompleteListener<AuthResult>() {
            @Override
            public void onComplete(@NonNull Task<AuthResult> task) {
                if(task.isSuccessful()){
                    Toast.makeText(Signup.this,"Successful Registration...",Toast.LENGTH_SHORT).show();
                    Intent send;
                    send=new Intent(Signup.this, UserInfo.class);
                    send.putExtra("mail",m);
                    startActivity(send);

                    finish();
                }
                else{
                    Toast.makeText(Signup.this,"Registration failed",Toast.LENGTH_SHORT).show();
                }
            }
        });

    }
}