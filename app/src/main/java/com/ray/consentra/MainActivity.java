package com.ray.consentra;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.biometric.BiometricPrompt;
import androidx.core.content.ContextCompat;

import com.google.firebase.auth.FirebaseAuth;

import java.util.concurrent.Executor;

public class MainActivity extends AppCompatActivity {

    Button startBtn;
    FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        auth = FirebaseAuth.getInstance();

        // If user logged in → verify biometrics
        if(auth.getCurrentUser() != null){

            showBiometricPrompt();
            return;
        }

        setContentView(R.layout.activity_main);

        startBtn = findViewById(R.id.startBtn);

        startBtn.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, LoginActivity.class)));
    }

    private void showBiometricPrompt(){

        Executor executor = ContextCompat.getMainExecutor(this);

        BiometricPrompt biometricPrompt =
                new BiometricPrompt(this, executor,
                        new BiometricPrompt.AuthenticationCallback(){

                            @Override
                            public void onAuthenticationSucceeded(
                                    BiometricPrompt.AuthenticationResult result){

                                super.onAuthenticationSucceeded(result);

                                startActivity(new Intent(MainActivity.this,
                                        DashboardActivity.class));
                                finish();
                            }

                            @Override
                            public void onAuthenticationError(int errorCode,
                                                              CharSequence errString){

                                super.onAuthenticationError(errorCode, errString);

                                Toast.makeText(MainActivity.this,
                                        "Authentication Error",
                                        Toast.LENGTH_SHORT).show();

                                startActivity(new Intent(MainActivity.this,
                                        LoginActivity.class));
                                finish();
                            }

                            @Override
                            public void onAuthenticationFailed(){

                                super.onAuthenticationFailed();

                                Toast.makeText(MainActivity.this,
                                        "Biometric Failed",
                                        Toast.LENGTH_SHORT).show();
                            }
                        });

        BiometricPrompt.PromptInfo promptInfo =
                new BiometricPrompt.PromptInfo.Builder()
                        .setTitle("Consentra Secure Login")
                        .setSubtitle("Verify your identity to continue")
                        .setNegativeButtonText("Use Password")
                        .build();

        biometricPrompt.authenticate(promptInfo);
    }
}