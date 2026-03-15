package com.ray.consentra;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class SignupActivity extends AppCompatActivity {

    EditText fullName, email, password, confirmPassword;
    Button signupBtn;
    TextView loginText;

    FirebaseAuth auth;
    FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        fullName = findViewById(R.id.fullName);
        email = findViewById(R.id.email);
        password = findViewById(R.id.password);
        confirmPassword = findViewById(R.id.confirmPassword);
        signupBtn = findViewById(R.id.signupBtn);
        loginText = findViewById(R.id.loginText);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        signupBtn.setOnClickListener(v -> registerUser());

        loginText.setOnClickListener(v ->
                startActivity(new Intent(this, LoginActivity.class)));
    }

    private void registerUser(){

        String name = fullName.getText().toString().trim();
        String userEmail = email.getText().toString().trim();
        String userPass = password.getText().toString().trim();
        String confirmPass = confirmPassword.getText().toString().trim();

        if(TextUtils.isEmpty(name)){
            fullName.setError("Enter Full Name");
            return;
        }

        if(TextUtils.isEmpty(userEmail)){
            email.setError("Enter Email");
            return;
        }

        if(userPass.length() < 6){
            password.setError("Password must be 6+ characters");
            return;
        }

        if(!userPass.equals(confirmPass)){
            confirmPassword.setError("Passwords do not match");
            return;
        }

        auth.createUserWithEmailAndPassword(userEmail, userPass)
                .addOnCompleteListener(task -> {

                    if(task.isSuccessful()){

                        String uid = auth.getCurrentUser().getUid();

                        // Save user profile to Firestore
                        Map<String,Object> user = new HashMap<>();

                        user.put("name", name);
                        user.put("email", userEmail);
                        user.put("createdAt", System.currentTimeMillis());

                        db.collection("users")
                                .document(uid)
                                .set(user)
                                .addOnSuccessListener(unused -> {

                                    Toast.makeText(this,"Account Created",Toast.LENGTH_SHORT).show();

                                    startActivity(new Intent(this, DashboardActivity.class));
                                    finish();

                                })
                                .addOnFailureListener(e -> {

                                    Toast.makeText(this,"Failed to save profile",Toast.LENGTH_SHORT).show();

                                });

                    }
                    else{

                        Toast.makeText(this,"Signup Failed: " + task.getException().getMessage(),Toast.LENGTH_LONG).show();

                    }

                });
    }
}