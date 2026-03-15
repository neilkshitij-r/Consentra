package com.ray.consentra;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ActivityAdapter extends RecyclerView.Adapter<ActivityAdapter.ViewHolder>{

    List<Agreement> list;

    public ActivityAdapter(List<Agreement> list){
        this.list = list;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder{

        TextView email,content,status;

        public ViewHolder(View v){
            super(v);

            email = v.findViewById(R.id.activityEmail);
            content = v.findViewById(R.id.activityContent);
            status = v.findViewById(R.id.activityStatus);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_activity,parent,false);

        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        Agreement a = list.get(position);

        holder.email.setText(a.getRecipientEmail());
        holder.content.setText(a.getContent());
        holder.status.setText(a.getStatus());
    }

    @Override
    public int getItemCount() {
        return list.size();
    }
}