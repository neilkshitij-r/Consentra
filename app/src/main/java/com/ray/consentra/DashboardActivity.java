package com.ray.consentra;

import android.content.Intent;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.messaging.FirebaseMessaging;
import com.ray.consentra.wallet.WalletManager;

import java.util.ArrayList;
import java.util.List;

public class DashboardActivity extends AppCompatActivity {

    LinearLayout createAgreement, myAgreements, profile;

    TextView totalCount, pendingCount, acceptedCount, closedCount;
    TextView subscriptionCount;
    TextView planName, planUsage;

    RecyclerView activityRecycler;

    FirebaseFirestore db;
    FirebaseAuth auth;

    int total = 0;
    int pending = 0;
    int accepted = 0;
    int closed = 0;
    int subscriptions = 0;

    List<Agreement> agreementList;
    ActivityAdapter adapter;

    String uid;
    String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // Initialize wallet manager (placeholder)
        WalletManager.init(getApplicationContext());

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        if(auth.getCurrentUser()!=null){
            uid = auth.getCurrentUser().getUid();
            userEmail = auth.getCurrentUser().getEmail();

            // 🔔 Register FCM Token for Push Notifications
            FirebaseMessaging.getInstance().getToken()
                    .addOnCompleteListener(task -> {

                        if(!task.isSuccessful()) return;

                        String token = task.getResult();

                        FirebaseFirestore.getInstance()
                                .collection("users")
                                .document(uid)
                                .update("fcmToken", token);
                    });
        }

        createAgreement = findViewById(R.id.createAgreement);
        myAgreements = findViewById(R.id.myAgreements);
        profile = findViewById(R.id.profile);

        totalCount = findViewById(R.id.totalCount);
        pendingCount = findViewById(R.id.pendingCount);
        acceptedCount = findViewById(R.id.acceptedCount);
        closedCount = findViewById(R.id.closedCount);

        subscriptionCount = findViewById(R.id.subscriptionCount);

        planName = findViewById(R.id.planName);
        planUsage = findViewById(R.id.planUsage);

        activityRecycler = findViewById(R.id.activityRecycler);

        agreementList = new ArrayList<>();
        adapter = new ActivityAdapter(agreementList);

        activityRecycler.setLayoutManager(new LinearLayoutManager(this));
        activityRecycler.setAdapter(adapter);

        loadDashboardData();
        loadRecentActivity();
        loadUserPlan();
        loadSubscriptionCount();

        createAgreement.setOnClickListener(v ->
                startActivity(new Intent(this, CreateAgreementActivity.class)));

        myAgreements.setOnClickListener(v ->
                startActivity(new Intent(this, AgreementsActivity.class)));

        profile.setOnClickListener(v ->
                startActivity(new Intent(this, ProfileActivity.class)));
    }

    // ================================
    // AGREEMENT STATISTICS
    // ================================

    private void loadDashboardData(){

        db.collection("agreements")
                .addSnapshotListener((snapshots, error) -> {

                    if(snapshots == null) return;

                    total = 0;
                    pending = 0;
                    accepted = 0;
                    closed = 0;

                    for(QueryDocumentSnapshot doc : snapshots){

                        Agreement a = doc.toObject(Agreement.class);

                        if(a == null) continue;

                        if(userEmail.equals(a.getRecipientEmail()) ||
                                uid.equals(a.getOwnerId())){

                            total++;

                            if(a.closed){
                                closed++;
                            }else{

                                String status = a.getStatus();

                                if("Pending".equalsIgnoreCase(status))
                                    pending++;

                                else if("Accepted".equalsIgnoreCase(status))
                                    accepted++;
                            }
                        }
                    }

                    totalCount.setText(String.valueOf(total));
                    pendingCount.setText(String.valueOf(pending));
                    acceptedCount.setText(String.valueOf(accepted));
                    closedCount.setText(String.valueOf(closed));
                });
    }

    // ================================
    // RECENT ACTIVITY
    // ================================

    private void loadRecentActivity(){

        db.collection("agreements")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .limit(10)
                .addSnapshotListener((value, error) -> {

                    if(value == null) return;

                    agreementList.clear();

                    for(DocumentSnapshot doc : value.getDocuments()){

                        Agreement agreement = doc.toObject(Agreement.class);

                        if(agreement == null) continue;

                        if(userEmail.equals(agreement.getRecipientEmail()) ||
                                uid.equals(agreement.getOwnerId())){

                            agreement.id = doc.getId();
                            agreementList.add(agreement);
                        }
                    }

                    adapter.notifyDataSetChanged();
                });
    }

    // ================================
    // USER PLAN
    // ================================

    private void loadUserPlan(){

        if(uid == null) return;

        db.collection("users")
                .document(uid)
                .addSnapshotListener((snapshot, error) -> {

                    if(snapshot == null) return;

                    String plan = snapshot.getString("planName");
                    Long used = snapshot.getLong("contractsUsed");
                    Long limit = snapshot.getLong("contractsLimit");

                    if(plan == null) plan = "Free";
                    if(used == null) used = 0L;
                    if(limit == null) limit = 5L;

                    planName.setText(plan + " Plan");
                    planUsage.setText(used + " / " + limit + " Agreements Used");
                });
    }

    // ================================
    // USER SUBSCRIPTIONS
    // ================================

    private void loadSubscriptionCount(){

        db.collection("subscriptions")
                .addSnapshotListener((snapshots, error) -> {

                    if(snapshots == null) return;

                    subscriptions = 0;

                    for(DocumentSnapshot doc : snapshots){

                        String userId = doc.getString("userId");

                        if(userId != null && userId.equals(uid)){
                            subscriptions++;
                        }
                    }

                    subscriptionCount.setText(String.valueOf(subscriptions));
                });
    }
}