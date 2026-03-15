package com.ray.consentra;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;
import com.ray.consentra.utils.PdfGenerator;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AgreementsAdapter extends RecyclerView.Adapter<AgreementsAdapter.ViewHolder>{

    List<Agreement> agreementList;
    FirebaseFirestore db = FirebaseFirestore.getInstance();

    public AgreementsAdapter(List<Agreement> agreementList){
        this.agreementList = agreementList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_agreement,parent,false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        Agreement a = agreementList.get(position);

        holder.email.setText(a.getRecipientEmail());
        holder.content.setText(a.getContent());
        holder.status.setText("Status: " + a.getStatus());

        // =============================
        // EXPORT PDF
        // =============================

        holder.exportPdfBtn.setOnClickListener(v -> {

            String path = PdfGenerator.generateAgreementPdf(
                    v.getContext(),
                    a.getRecipientEmail(),
                    a.getContent(),
                    a.getStatus(),
                    a.getHash()
            );

            if(path != null){
                Toast.makeText(v.getContext(),
                        "PDF saved:\n" + path,
                        Toast.LENGTH_LONG).show();
            }else{
                Toast.makeText(v.getContext(),
                        "PDF generation failed",
                        Toast.LENGTH_SHORT).show();
            }

        });

        // Hide buttons if agreement already closed
        if(a.closed){
            holder.acceptBtn.setVisibility(View.GONE);
            holder.rejectBtn.setVisibility(View.GONE);
            holder.closeBtn.setVisibility(View.GONE);
            holder.status.setText("Status: Closed");
            return;
        }

        // Allow decision change only twice
        if(a.decisionCount >= 2){
            holder.acceptBtn.setVisibility(View.GONE);
            holder.rejectBtn.setVisibility(View.GONE);
        } else {
            holder.acceptBtn.setVisibility(View.VISIBLE);
            holder.rejectBtn.setVisibility(View.VISIBLE);
        }

        // =============================
        // ACCEPT AGREEMENT
        // =============================

        holder.acceptBtn.setOnClickListener(v -> {

            if(a.decisionCount < 2){

                Map<String,Object> event = new HashMap<>();
                event.put("event","Accepted");
                event.put("time",System.currentTimeMillis());

                db.collection("agreements")
                        .document(a.id)
                        .update(
                                "status","Accepted",
                                "decisionCount", a.decisionCount + 1,
                                "timeline", FieldValue.arrayUnion(event)
                        );

            }

        });

        // =============================
        // REJECT AGREEMENT
        // =============================

        holder.rejectBtn.setOnClickListener(v -> {

            if(a.decisionCount < 2){

                Map<String,Object> event = new HashMap<>();
                event.put("event","Rejected");
                event.put("time",System.currentTimeMillis());

                db.collection("agreements")
                        .document(a.id)
                        .update(
                                "status","Rejected",
                                "decisionCount", a.decisionCount + 1,
                                "timeline", FieldValue.arrayUnion(event)
                        );

            }

        });

        // =============================
        // CLOSE CONSENT
        // =============================

        holder.closeBtn.setOnClickListener(v -> {

            Map<String,Object> event = new HashMap<>();
            event.put("event","Closed");
            event.put("time",System.currentTimeMillis());

            db.collection("agreements")
                    .document(a.id)
                    .update(
                            "closed", true,
                            "timeline", FieldValue.arrayUnion(event)
                    );

        });

    }

    @Override
    public int getItemCount() {
        return agreementList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder{

        TextView email, content, status;
        Button acceptBtn, rejectBtn, closeBtn, exportPdfBtn;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);

            email = itemView.findViewById(R.id.emailText);
            content = itemView.findViewById(R.id.contentText);
            status = itemView.findViewById(R.id.statusText);

            acceptBtn = itemView.findViewById(R.id.acceptBtn);
            rejectBtn = itemView.findViewById(R.id.rejectBtn);
            closeBtn = itemView.findViewById(R.id.closeBtn);

            exportPdfBtn = itemView.findViewById(R.id.exportPdfBtn);
        }
    }
}