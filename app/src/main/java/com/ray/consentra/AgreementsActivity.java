package com.ray.consentra;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class AgreementsActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    AgreementsAdapter adapter;

    List<Agreement> agreementList;

    FirebaseFirestore db;

    TextView agreementsCount;

    String userEmail;
    String uid;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_agreements);

        recyclerView = findViewById(R.id.agreementsRecycler);
        agreementsCount = findViewById(R.id.agreementsCount);

        db = FirebaseFirestore.getInstance();

        if(FirebaseAuth.getInstance().getCurrentUser()!=null){
            uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
            userEmail = FirebaseAuth.getInstance().getCurrentUser().getEmail();
        }

        agreementList = new ArrayList<>();
        adapter = new AgreementsAdapter(agreementList);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        loadAgreements();
    }

    private void loadAgreements(){

        db.collection("agreements")
                .addSnapshotListener((value,error)->{

                    if(error != null) return;

                    agreementList.clear();

                    if(value != null){

                        for(DocumentSnapshot doc : value.getDocuments()){

                            Agreement agreement = doc.toObject(Agreement.class);

                            if(agreement == null) continue;

                            // Skip demolished / closed agreements
                            if(agreement.closed){
                                continue;
                            }

                            // Only agreements related to this user
                            if(userEmail.equals(agreement.getRecipientEmail()) ||
                                    uid.equals(agreement.getOwnerId())){

                                agreement.id = doc.getId();

                                agreementList.add(agreement);
                            }
                        }

                        // Update count text
                        agreementsCount.setText(
                                agreementList.size() + " Agreements"
                        );

                        adapter.notifyDataSetChanged();
                    }

                });

    }
}