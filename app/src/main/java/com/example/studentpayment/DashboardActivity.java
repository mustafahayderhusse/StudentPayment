
package com.example.studentpayment;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.EditText;
import android.widget.Toast;
import android.app.AlertDialog;
import android.text.InputType;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.HashMap;
import java.util.Map;

public class DashboardActivity extends AppCompatActivity {

    TextView tvWelcome, tvStudentId;
    TextView tvTotalFee, tvPaid, tvOutstanding;

    Button btnAddPayment, btnBreakdown, btnLogout;

    FirebaseFirestore db;
    FirebaseAuth auth;

    String uid;
    double totalFee = 0;
    double totalPaid = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        tvWelcome = findViewById(R.id.tvWelcome);
        tvStudentId = findViewById(R.id.tvStudentId);
        tvTotalFee = findViewById(R.id.tvTotalFee);
        tvPaid = findViewById(R.id.tvPaid);
        tvOutstanding = findViewById(R.id.tvOutstanding);

        btnAddPayment = findViewById(R.id.btnAddPayment);
        btnBreakdown = findViewById(R.id.btnBreakdown);
        btnLogout = findViewById(R.id.btnLogout);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        if (auth.getCurrentUser() == null) {
            finish();
            return;
        }

        uid = auth.getCurrentUser().getUid();

        btnAddPayment.setOnClickListener(v -> showPaymentDialog());

        btnBreakdown.setOnClickListener(v -> showBreakdown());

        btnLogout.setOnClickListener(v -> {
            auth.signOut();
            startActivity(new android.content.Intent(
                    this, MainActivity.class));
            finish();
        });

        loadStudent();
    }

    private void loadStudent() {

        db.collection("students")
                .document(uid)
                .get()
                .addOnSuccessListener(document -> {

                    if (document.exists()) {

                        String name = document.getString("name");
                        String studentId =
                                document.getString("studentId");

                        if (name != null) {
                            tvWelcome.setText("Welcome, " + name);
                        }

                        if (studentId != null) {
                            tvStudentId.setText(
                                    "Student ID: " + studentId);
                        }

                        Number fee = document.getDouble("totalFee");

                        if (fee != null) {
                            totalFee = fee.doubleValue();
                        }

                        loadPayments();

                    } else {
                        Toast.makeText(this,
                                "Student record not found",
                                Toast.LENGTH_LONG).show();
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Error: " + e.getMessage(),
                                Toast.LENGTH_LONG).show());
    }

    private void showPaymentDialog() {

        EditText input = new EditText(this);
        input.setHint("Enter amount in IDR");
        input.setInputType(InputType.TYPE_CLASS_NUMBER);

        new AlertDialog.Builder(this)
                .setTitle("Add Payment")
                .setMessage("Enter payment amount")
                .setView(input)
                .setPositiveButton("SUBMIT", (dialog, which) -> {

                    String value =
                            input.getText().toString().trim();

                    if (value.isEmpty()) {
                        Toast.makeText(this, "Enter amount",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    try {
                        double amount = Double.parseDouble(value);

                        if (amount <= 0) {
                            Toast.makeText(this, "Invalid amount",
                                    Toast.LENGTH_SHORT).show();
                            return;
                        }

                        savePayment(amount);

                    } catch (Exception e) {
                        Toast.makeText(this, "Invalid amount",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("CANCEL", null)
                .show();
    }

    private void savePayment(double amount) {

        Map<String, Object> payment = new HashMap<>();
        payment.put("amount", amount);
        payment.put("timestamp", System.currentTimeMillis());

        btnAddPayment.setEnabled(false);

        db.collection("students")
                .document(uid)
                .collection("payments")
                .add(payment)
                .addOnSuccessListener(document -> {

                    btnAddPayment.setEnabled(true);

                    Toast.makeText(this,
                            "Payment saved successfully!",
                            Toast.LENGTH_LONG).show();

                    loadPayments();
                })
                .addOnFailureListener(e -> {

                    btnAddPayment.setEnabled(true);

                    Toast.makeText(this,
                            "Payment failed: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    private void loadPayments() {

        db.collection("students")
                .document(uid)
                .collection("payments")
                .get()
                .addOnSuccessListener(snapshot -> {

                    totalPaid = 0;

                    for (QueryDocumentSnapshot payment : snapshot) {

                        Number amount = payment.getDouble("amount");

                        if (amount != null) {
                            totalPaid += amount.doubleValue();
                        }
                    }

                    tvTotalFee.setText(
                            "Total Fee: Rp " + totalFee);

                    tvPaid.setText(
                            "Total Paid: Rp " + totalPaid);

                    tvOutstanding.setText(
                            "Outstanding: Rp " +
                                    Math.max(0, totalFee - totalPaid));
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Could not load payments: " +
                                        e.getMessage(),
                                Toast.LENGTH_LONG).show());
    }

    private void showBreakdown() {

        db.collection("students")
                .document(uid)
                .collection("payments")
                .get()
                .addOnSuccessListener(snapshot -> {

                    StringBuilder result = new StringBuilder();

                    int number = 1;

                    for (QueryDocumentSnapshot payment : snapshot) {

                        Number amount = payment.getDouble("amount");

                        if (amount != null) {
                            result.append(number++)
                                    .append(". Rp ")
                                    .append(amount.doubleValue())
                                    .append("\n");
                        }
                    }

                    if (number == 1) {
                        result.append("No payments yet.");
                    }

                    new AlertDialog.Builder(this)
                            .setTitle("Payment Breakdown")
                            .setMessage(result.toString())
                            .setPositiveButton("CLOSE", null)
                            .show();
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this,
                                "Could not load breakdown",
                                Toast.LENGTH_SHORT).show());
    }
}
