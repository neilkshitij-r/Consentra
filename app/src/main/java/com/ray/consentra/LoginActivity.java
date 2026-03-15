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

public class LoginActivity extends AppCompatActivity {

    EditText email, password;
    Button loginBtn;
    TextView signupText;

    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        email = findViewById(R.id.email);
        password = findViewById(R.id.password);
        loginBtn = findViewById(R.id.loginBtn);
        signupText = findViewById(R.id.signupText);

        auth = FirebaseAuth.getInstance();

        // If already logged in, go directly to dashboard
        if(auth.getCurrentUser() != null){
            startActivity(new Intent(this, DashboardActivity.class));
            finish();
        }

        loginBtn.setOnClickListener(v -> loginUser());

        // Open Signup Screen
        signupText.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, SignupActivity.class))
        );
    }

    private void loginUser(){

        String userEmail = email.getText().toString().trim();
        String userPass = password.getText().toString().trim();

        if(TextUtils.isEmpty(userEmail)){
            email.setError("Enter Email");
            return;
        }

        if(TextUtils.isEmpty(userPass)){
            password.setError("Enter Password");
            return;
        }

        auth.signInWithEmailAndPassword(userEmail, userPass)
                .addOnCompleteListener(task -> {

                    if(task.isSuccessful()){

                        Toast.makeText(this,"Login Successful",Toast.LENGTH_SHORT).show();

                        startActivity(new Intent(this, DashboardActivity.class));
                        finish();

                    }
                    else{

                        Toast.makeText(this,"Login Failed: " + task.getException().getMessage(),
                                Toast.LENGTH_LONG).show();

                    }

                });
    }
}