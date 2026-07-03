package com.pniel.voicemate.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.pniel.voicemate.R;
import com.pniel.voicemate.entity.Schedule;

import java.util.ArrayList;
import java.util.List;

public class ScheduleAdapter extends RecyclerView.Adapter<ScheduleAdapter.ScheduleViewHolder> {

    private List<Schedule> scheduleList = new ArrayList<>();

    public interface OnItemClickListener{
        void onClick(Schedule schedule);
    }

    private OnItemClickListener listener;

    public void setOnItemClickListener(OnItemClickListener listener){
        this.listener = listener;
    }

    public void setSchedules(List<Schedule> schedules){
        this.scheduleList = schedules;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ScheduleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_schedule,parent,false);

        return new ScheduleViewHolder(view);

    }

    @Override
    public void onBindViewHolder(@NonNull ScheduleViewHolder holder, int position) {

        Schedule schedule = scheduleList.get(position);

        holder.txtTitle.setText(schedule.getTitle());
        holder.txtDate.setText(schedule.getDate());
        holder.txtTime.setText(schedule.getTime());

        holder.checkDone.setOnCheckedChangeListener(null);
        holder.checkDone.setChecked(schedule.isCompleted());

        holder.checkDone.setOnCheckedChangeListener((buttonView,isChecked)->{
            schedule.setCompleted(isChecked);
        });

        holder.itemView.setOnClickListener(v->{
            if(listener!=null){
                listener.onClick(schedule);
            }
        });

    }

    @Override
    public int getItemCount() {
        return scheduleList.size();
    }

    static class ScheduleViewHolder extends RecyclerView.ViewHolder{

        TextView txtTitle;
        TextView txtDate;
        TextView txtTime;
        CheckBox checkDone;

        public ScheduleViewHolder(@NonNull View itemView) {
            super(itemView);

            txtTitle=itemView.findViewById(R.id.txtTitle);
            txtDate=itemView.findViewById(R.id.txtDate);
            txtTime=itemView.findViewById(R.id.txtTime);
            checkDone=itemView.findViewById(R.id.checkDone);

        }
    }

}