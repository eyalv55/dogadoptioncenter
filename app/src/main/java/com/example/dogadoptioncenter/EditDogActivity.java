package com.example.dogadoptioncenter;

import android.content.Intent;
import android.os.Bundle;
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

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class EditDogActivity extends AppCompatActivity {

    FirebaseFirestore db;
    String dogId;
    EditText etName, etSize, etAge, etBreed;
    Button btnSave, btnCancel;
    TextView tvStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_edit_dog);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });

        db = FirebaseFirestore.getInstance();
        etName = findViewById(R.id.etName);
        etSize = findViewById(R.id.etSize);
        etAge = findViewById(R.id.etAge);
        etBreed = findViewById(R.id.etBreed);
        tvStatus = findViewById(R.id.tvStatus);
        btnSave = findViewById(R.id.btnSave);
        btnCancel = findViewById(R.id.btnCancel);

        Intent intent = getIntent();
        dogId = intent.getStringExtra("id");
        if (dogId == null || dogId.isEmpty()) {
            Toast.makeText(this, "חסר מזהה כלב", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        etName.setText(intent.getStringExtra("name"));
        etSize.setText(intent.getStringExtra("size"));
        etAge.setText(String.valueOf(intent.getIntExtra("age", 0)));
        etBreed.setText(intent.getStringExtra("breed"));

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveDog();
            }
        });

        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
    }

    void saveDog() {
        String name = etName.getText().toString().trim();
        String size = etSize.getText().toString().trim();
        String ageText = etAge.getText().toString();
        String breed = etBreed.getText().toString().trim();

        if (name.isEmpty()) {
            etName.setError("חובה למלא שם כלב");
            return;
        }
        if (size.isEmpty()) {
            etSize.setError("חובה למלא גודל");
            return;
        }
        if (ageText.isEmpty()) {
            etAge.setError("חובה למלא גיל");
            return;
        }
        if (breed.isEmpty()) {
            etBreed.setError("חובה למלא גזע");
            return;
        }
        int age;
        try {
            age = Integer.parseInt(ageText);
        } catch (NumberFormatException e) {
            etAge.setError("יש להזין גיל במספר שלם");
            return;
        }
        if (age < 0 || age > 30) {
            etAge.setError("גיל הכלב חייב להיות בין 0 ל-30");
            return;
        }

        FirebaseAuth auth = FirebaseAuth.getInstance();
        if (auth.getCurrentUser() == null) {
            tvStatus.setText("צריך להתחבר מחדש כדי לשמור");
            return;
        }
        String uid = auth.getCurrentUser().getUid();
        Map<String, Object> data = new HashMap<>();
        data.put("name", name);
        data.put("size", size);
        data.put("age", age);
        data.put("breed", breed);

        tvStatus.setText("שומר...");
        btnSave.setEnabled(false);
        btnCancel.setEnabled(false);
        db.collection("users").document(uid).collection("dogs").document(dogId).update(data)
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused) {
                        Toast.makeText(EditDogActivity.this, "השינויים נשמרו", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        tvStatus.setText("השמירה נכשלה: " + e.getMessage());
                        btnSave.setEnabled(true);
                        btnCancel.setEnabled(true);
                    }
                });
    }
}
