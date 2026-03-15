package com.ray.consentra;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class ProfileActivity extends AppCompatActivity {

    TextView profileName, profileEmail, backDashboard;
    TextView walletAddress;

    EditText editName, editPhone;

    Button saveProfileBtn;
    Button connectWalletBtn;
    Button logoutBtn;

    FirebaseAuth auth;
    FirebaseFirestore db;

    String uid;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        profileName = findViewById(R.id.profileName);
        profileEmail = findViewById(R.id.profileEmail);
        walletAddress = findViewById(R.id.walletAddress);

        editName = findViewById(R.id.editName);
        editPhone = findViewById(R.id.editPhone);

        saveProfileBtn = findViewById(R.id.saveProfileBtn);
        connectWalletBtn = findViewById(R.id.connectWalletBtn);
        logoutBtn = findViewById(R.id.logoutBtn);

        backDashboard = findViewById(R.id.backDashboard);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        FirebaseUser user = auth.getCurrentUser();

        if(user != null){
            uid = user.getUid();
        }else{
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        loadProfile();

        saveProfileBtn.setOnClickListener(v -> updateProfile());

        connectWalletBtn.setOnClickListener(v -> connectWallet());

        logoutBtn.setOnClickListener(v -> logoutUser());

        backDashboard.setOnClickListener(v -> finish());
    }

    // ============================
    // LOAD PROFILE
    // ============================

    private void loadProfile(){

        db.collection("users")
                .document(uid)
                .addSnapshotListener((snapshot, error) -> {

                    if(snapshot == null || !snapshot.exists()) return;

                    String name = snapshot.getString("name");
                    String email = snapshot.getString("email");
                    String phone = snapshot.getString("phone");
                    String wallet = snapshot.getString("walletAddress");

                    if(name != null){
                        profileName.setText(name);
                        editName.setText(name);
                    }

                    if(email != null){
                        profileEmail.setText(email);
                    }

                    if(phone != null){
                        editPhone.setText(phone);
                    }

                    if(wallet != null && !wallet.isEmpty()){
                        walletAddress.setText(wallet);
                    }else{
                        walletAddress.setText("Wallet Not Connected");
                    }

                });

    }

    // ============================
    // UPDATE PROFILE
    // ============================

    private void updateProfile(){

        String name = editName.getText().toString().trim();
        String phone = editPhone.getText().toString().trim();

        if(TextUtils.isEmpty(name)){
            editName.setError("Enter name");
            return;
        }

        Map<String,Object> updates = new HashMap<>();

        updates.put("name", name);
        updates.put("phone", phone);
        updates.put("updatedAt", System.currentTimeMillis());

        db.collection("users")
                .document(uid)
                .update(updates)
                .addOnSuccessListener(unused ->
                        Toast.makeText(this,"Profile Updated",Toast.LENGTH_SHORT).show())
                .addOnFailureListener(e ->
                        Toast.makeText(this,"Update Failed",Toast.LENGTH_SHORT).show());
    }

    // ============================
    // CONNECT WALLET (METAMASK)
    // ============================

    private void connectWallet(){

        try {

            // Open MetaMask
            String url = "https://metamask.app.link/";

            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse(url));
            startActivity(intent);

            Toast.makeText(this,"Opening MetaMask",Toast.LENGTH_SHORT).show();

            // TEMP wallet address (for demo)
            String wallet = "0xTEST123456789ABC";

            FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

            if(user != null){

                FirebaseFirestore.getInstance()
                        .collection("users")
                        .document(user.getUid())
                        .update("walletAddress", wallet)
                        .addOnSuccessListener(unused -> {

                            walletAddress.setText(wallet);

                            Toast.makeText(this,
                                    "Wallet Connected",
                                    Toast.LENGTH_SHORT).show();
                        })
                        .addOnFailureListener(e ->
                                Toast.makeText(this,
                                        "Wallet Save Failed",
                                        Toast.LENGTH_SHORT).show());

            }

        } catch (Exception e){

            Toast.makeText(this,
                    "MetaMask not installed",
                    Toast.LENGTH_SHORT).show();

        }

    }

    // ============================
    // LOGOUT USER
    // ============================

    private void logoutUser(){

        auth.signOut();

        Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        startActivity(intent);

    }

}