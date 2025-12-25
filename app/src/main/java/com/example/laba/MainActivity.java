package com.example.laba;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.content.Intent;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    Button btnGen;
    EditText testText;

    EditText firsttxt;

    EditText secondtxt;

    EditText thirdtxt;

    EditText fourthtxt;



    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


        btnGen = findViewById(R.id.buttonGenerate);
        testText = findViewById(R.id.testEditText);
        firsttxt = findViewById(R.id.firsttxt);
        secondtxt = findViewById(R.id.secondtxt);
        thirdtxt = findViewById(R.id.thirdtxt);
        fourthtxt = findViewById(R.id.fourthtxt);


        btnGen.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, SecondActivity.class);
            intent.putExtra("amplitude", testText.getText().toString());
            intent.putExtra("frequency", firsttxt.getText().toString());
            intent.putExtra("phase", secondtxt.getText().toString());
            intent.putExtra("sample rating", thirdtxt.getText().toString());
            intent.putExtra("number of points", fourthtxt.getText().toString());


            startActivity(intent);
        });

    }
 }
