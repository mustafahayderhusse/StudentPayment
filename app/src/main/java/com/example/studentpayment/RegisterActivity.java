
package com.example.studentpayment;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends AppCompatActivity {

    EditText etName, etStudentId, etEmail, etRegisterPassword;
    Button btnCreateAccount;

    FirebaseAuth auth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        etName = findViewById(R.id.etName);
        etStudentId = findViewById(R.id.etStudentId);
        etEmail = findViewById(R.id.etEmail);
        etRegisterPassword = findViewById(R.id.etRegisterPassword);
        btnCreateAccount = findViewById(R.id.btnCreateAccount);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        btnCreateAccount.setOnClickListener(v -> registerStudent());
    }

    private void registerStudent() {

        String name = etName.getText().toString().trim();
        String studentId = etStudentId.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etRegisterPassword.getText().toString();

        if (name.isEmpty() || studentId.isEmpty()
                || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Fill all fields",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 6) {
            Toast.makeText(this, "Password must be at least 6 characters",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        btnCreateAccount.setEnabled(false);

        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {

                    if (!task.isSuccessful()) {
                        btnCreateAccount.setEnabled(true);
                        Toast.makeText(this,
                                "Registration failed: " +
                                        task.getException().getMessage(),
                                Toast.LENGTH_LONG).show();
                        return;
                    }

                    String uid = auth.getCurrentUser().getUid();

                    Map<String, Object> student = new HashMap<>();
                    student.put("name", name);
                    student.put("studentId", studentId);
                    student.put("email", email);
                    student.put("totalFee", 0);

                    db.collection("students")
                            .document(uid)
                            .set(student)
                            .addOnSuccessListener(unused -> {

                                Toast.makeText(this,
                                        "Registration successful!",
                                        Toast.LENGTH_SHORT).show();

                                startActivity(new Intent(
                                        this, DashboardActivity.class));

                                finish();
                            })
                            .addOnFailureListener(e -> {
                                btnCreateAccount.setEnabled(true);
                                Toast.makeText(this,
                                        "Database error: " + e.getMessage(),
                                        Toast.LENGTH_LONG).show();
                            });
                });
    }
}
