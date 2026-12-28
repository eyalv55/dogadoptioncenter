package com.example.dogadoptioncenter;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MainActivity extends AppCompatActivity {

    FirebaseFirestore db;
    String uid;
    ArrayList<Dog> dogs = new ArrayList<>();
    DogAdapter adapter;
    EditText etName, etSize, etAge, etBreed;
    TextView tvStatus, tvAverageAge;
    ListView lvDogs;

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

        db = FirebaseFirestore.getInstance();
        uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        etName = findViewById(R.id.etName);
        etSize = findViewById(R.id.etSize);
        etAge = findViewById(R.id.etAge);
        etBreed = findViewById(R.id.etBreed);
        tvStatus = findViewById(R.id.tvStatus);
        tvAverageAge = findViewById(R.id.tvAverageAge);
        lvDogs = findViewById(R.id.lvDogs);

        adapter = new DogAdapter(this, dogs);
        lvDogs.setAdapter(adapter);

        Button btnAdd = findViewById(R.id.btnAdd);

        btnAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addDog();
            }
        });

        lvDogs.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {

                Dog dog = dogs.get(position);

                Intent intent = new Intent(MainActivity.this, EditDogActivity.class);
                intent.putExtra("id", dog.getId());
                intent.putExtra("name", dog.getName());
                intent.putExtra("size", dog.getSize());
                intent.putExtra("age", dog.getAge());
                intent.putExtra("breed", dog.getBreed());

                startActivity(intent);
            }
        });

        lvDogs.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {

                Dog dog = dogs.get(position);

                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("מחיקת כלב")
                        .setMessage("למחוק את \"" + dog.getName() + "\"?")
                        .setPositiveButton("מחיקה", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                deleteDog(dog);
                            }
                        })
                        .setNegativeButton("ביטול", null)
                        .show();

                return true;
            }
        });

        Button btnLogout = findViewById(R.id.btnLogout);

        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {

                FirebaseAuth.getInstance().signOut();

                Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                startActivity(intent);
                finish();
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDogs();
    }

    void addDog() {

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

        Map<String, Object> data = new HashMap<>();

        data.put("name", name);
        data.put("size", size);
        data.put("age", age);
        data.put("breed", breed);

        tvStatus.setText("מוסיף...");

        db.collection("users").document(uid).collection("dogs").add(data)
                .addOnSuccessListener(new OnSuccessListener<DocumentReference>() {
                    @Override
                    public void onSuccess(DocumentReference ref) {

                        etName.setText("");
                        etSize.setText("");
                        etAge.setText("");
                        etBreed.setText("");

                        loadDogs();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        tvStatus.setText("ההוספה נכשלה: " + e.getMessage());
                    }
                });
    }

    void loadDogs() {

        tvStatus.setText("טוען...");

        db.collection("users").document(uid).collection("dogs").get()
                .addOnSuccessListener(new OnSuccessListener<QuerySnapshot>() {
                    @Override
                    public void onSuccess(QuerySnapshot result) {

                        dogs.clear();

                        List<DocumentSnapshot> docs = result.getDocuments();

                        for (int i = 0; i < docs.size(); i++) {

                            DocumentSnapshot doc = docs.get(i);

                            String name = doc.getString("name");
                            String size = doc.getString("size");
                            Long ageLong = doc.getLong("age");
                            String breed = doc.getString("breed");

                            int age = 0;

                            if (ageLong != null) {
                                age = ageLong.intValue();
                            }

                            Dog dog = new Dog(name, size, age, breed);

                            dog.setId(doc.getId());

                            dogs.add(dog);
                        }

                        adapter.notifyDataSetChanged();

                        showAverageAge();

                        tvStatus.setText("כלבים ברשימה: " + dogs.size());
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        tvStatus.setText("הטעינה נכשלה: " + e.getMessage());
                    }
                });
    }

    void showAverageAge() {

        if (dogs.isEmpty()) {
            tvAverageAge.setText("אין כלבים לחישוב ממוצע");
            return;
        }

        double totalAge = 0;

        for (int i = 0; i < dogs.size(); i++) {
            totalAge += dogs.get(i).getAge();
        }

        double averageAge = totalAge / dogs.size();

        tvAverageAge.setText(String.format(Locale.US, "גיל ממוצע: %.1f שנים", averageAge));
    }

    void deleteDog(Dog dog) {

        db.collection("users").document(uid).collection("dogs").document(dog.getId()).delete()
                .addOnSuccessListener(new OnSuccessListener<Void>() {
                    @Override
                    public void onSuccess(Void unused) {

                        Toast.makeText(MainActivity.this, "נמחק", Toast.LENGTH_SHORT).show();

                        loadDogs();
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        tvStatus.setText("המחיקה נכשלה: " + e.getMessage());
                    }
                });
    }
}