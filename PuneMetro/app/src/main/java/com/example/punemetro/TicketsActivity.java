package com.example.punemetro;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class TicketsActivity extends AppCompatActivity {
    Button act;
    Button past;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_tickets2);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        act=findViewById(R.id.Active);
        past=findViewById(R.id.Past);

        //get intent from homepage containing the mail of the current user
        Intent intent = getIntent();
        String m = intent.getStringExtra("mail");


        act.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent s;
                s=new Intent(TicketsActivity.this , ActiveTickets.class);
                s.putExtra("mail",m);
                startActivity(s);

                finish();
            }
        });


        past.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                Intent s;
                s=new Intent(TicketsActivity.this , PastTickets.class);
                s.putExtra("mail",m);
                startActivity(s);

                finish();
            }
        });

    }
}