package com.example.punemetro;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;

public class Login extends AppCompatActivity {
    Button login;
    EditText email;
    EditText password;
    Button b;
    FirebaseAuth auth;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        login=(Button) findViewById(R.id.btn_login);
        email=findViewById(R.id.text_email);
        password=findViewById(R.id.text_pass);
        b=findViewById(R.id.ToSignup);
        auth=FirebaseAuth.getInstance();

        login.setOnClickListener(new View.OnClickListener(){

            @Override
            public void onClick(View v) {
                String mail=email.getText().toString();
                String pass=password.getText().toString();

                if(TextUtils.isEmpty(mail) || TextUtils.isEmpty(pass)){
                    Toast.makeText(Login.this, "Enter credentials",Toast.LENGTH_SHORT).show();
                }else{
                    loginuser(mail,pass);
                }
            }
        });

        b.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent s;
                s=new Intent(Login.this , Signup.class);
                startActivity(s);

                finish();
            }
        });
    }

    private void loginuser(String m, String p) {
        auth.signInWithEmailAndPassword(m,p).addOnSuccessListener(new OnSuccessListener<AuthResult>() {
            @Override
            public void onSuccess(AuthResult authResult) {
                Toast.makeText(Login.this, "Successful Login",Toast.LENGTH_SHORT).show();
                Intent a;
                a=new Intent(Login.this , HomePage.class);
                a.putExtra("mail",m);
                startActivity(a);

                finish();
            }
        });
    }
}