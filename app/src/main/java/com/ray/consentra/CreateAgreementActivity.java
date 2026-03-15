package com.ray.consentra;

import android.app.Activity;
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
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CreateAgreementActivity extends AppCompatActivity {

    EditText recipientEmail, agreementContent;
    Button sendAgreementBtn, uploadDocBtn;
    TextView backDashboard;

    FirebaseFirestore db;
    FirebaseAuth auth;

    FirebaseStorage storage;
    StorageReference storageRef;

    Uri fileUri;

    static final int FILE_REQUEST = 1001;

    String uid;
    String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_agreement);

        recipientEmail = findViewById(R.id.recipientEmail);
        agreementContent = findViewById(R.id.agreementContent);
        sendAgreementBtn = findViewById(R.id.sendAgreementBtn);
        uploadDocBtn = findViewById(R.id.uploadDocBtn);
        backDashboard = findViewById(R.id.backDashboard);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        storage = FirebaseStorage.getInstance();
        storageRef = storage.getReference();

        if(auth.getCurrentUser() != null){
            uid = auth.getCurrentUser().getUid();
            userEmail = auth.getCurrentUser().getEmail();
        }

        backDashboard.setOnClickListener(v -> finish());

        sendAgreementBtn.setOnClickListener(v -> sendAgreement());

        uploadDocBtn.setOnClickListener(v -> openFilePicker());
    }

    // =============================
    // FILE PICKER
    // =============================

    private void openFilePicker(){

        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("*/*");
        startActivityForResult(intent, FILE_REQUEST);
    }

    @Override
    protected void onActivityResult(int requestCode,int resultCode,Intent data){

        super.onActivityResult(requestCode,resultCode,data);

        if(requestCode == FILE_REQUEST && resultCode == Activity.RESULT_OK){

            fileUri = data.getData();
            Toast.makeText(this,"Document Selected",Toast.LENGTH_SHORT).show();
        }
    }

    // =============================
    // SEND AGREEMENT
    // =============================

    private void sendAgreement(){

        String email = recipientEmail.getText().toString().trim().toLowerCase();
        String content = agreementContent.getText().toString().trim();

        if(TextUtils.isEmpty(email)){
            recipientEmail.setError("Enter recipient email");
            return;
        }

        if(TextUtils.isEmpty(content)){
            agreementContent.setError("Enter agreement details");
            return;
        }

        sendAgreementBtn.setEnabled(false);

        try {

            String hash = generateHash(content);

            Map<String,Object> agreement = new HashMap<>();

            agreement.put("ownerId", uid);
            agreement.put("createdBy", userEmail);
            agreement.put("recipientEmail", email);
            agreement.put("content", content);
            agreement.put("hash", hash);
            agreement.put("status", "Pending");
            agreement.put("timestamp", System.currentTimeMillis());

            // Timeline
            List<Map<String,Object>> timeline = new ArrayList<>();

            Map<String,Object> createdEvent = new HashMap<>();
            createdEvent.put("event","Created");
            createdEvent.put("time",System.currentTimeMillis());
            createdEvent.put("by",userEmail);

            timeline.add(createdEvent);
            agreement.put("timeline", timeline);

            // =============================
            // DOCUMENT UPLOAD
            // =============================

            if(fileUri != null){

                StorageReference fileRef =
                        storageRef.child("agreements/" + System.currentTimeMillis());

                fileRef.putFile(fileUri)
                        .addOnSuccessListener(task -> {

                            fileRef.getDownloadUrl().addOnSuccessListener(uri -> {

                                agreement.put("documentUrl", uri.toString());

                                saveAgreement(agreement,email);

                            });

                        })
                        .addOnFailureListener(e -> {

                            sendAgreementBtn.setEnabled(true);
                            Toast.makeText(this,"Document upload failed",Toast.LENGTH_SHORT).show();
                        });

            }else{

                saveAgreement(agreement,email);
            }

        } catch (Exception e) {

            sendAgreementBtn.setEnabled(true);
            e.printStackTrace();
            Toast.makeText(this,"Hash generation failed",Toast.LENGTH_SHORT).show();
        }
    }

    // =============================
    // SAVE AGREEMENT
    // =============================

    private void saveAgreement(Map<String,Object> agreement,String email){

        db.collection("agreements")
                .add(agreement)
                .addOnSuccessListener(documentReference -> {

                    Toast.makeText(this,"Agreement Sent!",Toast.LENGTH_SHORT).show();

                    sendNotificationToRecipient(email);

                    recipientEmail.setText("");
                    agreementContent.setText("");

                    Intent intent = new Intent(CreateAgreementActivity.this, AgreementSentActivity.class);
                    startActivity(intent);
                    finish();

                })
                .addOnFailureListener(e -> {

                    sendAgreementBtn.setEnabled(true);
                    Toast.makeText(this,"Error sending agreement",Toast.LENGTH_SHORT).show();
                });
    }

    // =============================
    // SEND NOTIFICATION
    // =============================

    private void sendNotificationToRecipient(String email){

        FirebaseFirestore.getInstance()
                .collection("users")
                .whereEqualTo("email", email)
                .get()
                .addOnSuccessListener(query -> {

                    if(query.isEmpty()) return;

                    String token = query.getDocuments()
                            .get(0)
                            .getString("fcmToken");

                    if(token == null) return;

                    System.out.println("Send notification to token: " + token);
                });
    }

    // =============================
    // SHA256 HASH
    // =============================

    private String generateHash(String text) throws Exception {

        MessageDigest digest = MessageDigest.getInstance("SHA-256");

        byte[] hashBytes = digest.digest(text.getBytes("UTF-8"));

        StringBuilder hexString = new StringBuilder();

        for(byte b : hashBytes){

            String hex = Integer.toHexString(0xff & b);

            if(hex.length()==1){
                hexString.append('0');
            }

            hexString.append(hex);
        }

        return hexString.toString();
    }
}