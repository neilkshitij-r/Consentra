package com.ray.consentra;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.security.MessageDigest;

public class VerifyAgreementActivity extends AppCompatActivity {

    EditText agreementInput, hashInput;
    Button verifyBtn;
    TextView resultText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_verify_agreement);

        agreementInput = findViewById(R.id.agreementInput);
        hashInput = findViewById(R.id.hashInput);
        verifyBtn = findViewById(R.id.verifyBtn);
        resultText = findViewById(R.id.resultText);

        verifyBtn.setOnClickListener(v -> verifyAgreement());
    }

    private void verifyAgreement(){

        String agreement = agreementInput.getText().toString().trim();
        String originalHash = hashInput.getText().toString().trim();

        if(TextUtils.isEmpty(agreement)){
            agreementInput.setError("Enter agreement text");
            return;
        }

        if(TextUtils.isEmpty(originalHash)){
            hashInput.setError("Enter stored hash");
            return;
        }

        try {

            String newHash = generateHash(agreement);

            if(newHash.equals(originalHash)){

                resultText.setText("✔ Agreement Verified");

            } else {

                resultText.setText("❌ Agreement Tampered");

            }

        } catch (Exception e){

            resultText.setText("Verification Failed");

        }

    }

    private String generateHash(String text) throws Exception {

        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hashBytes = digest.digest(text.getBytes("UTF-8"));

        StringBuilder hexString = new StringBuilder();

        for(byte b : hashBytes){

            String hex = Integer.toHexString(0xff & b);

            if(hex.length()==1) hexString.append('0');

            hexString.append(hex);
        }

        return hexString.toString();
    }

}