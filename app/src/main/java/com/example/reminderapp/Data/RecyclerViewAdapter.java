package com.example.reminderapp.Data;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.reminderapp.Activities.UpdateEventActivity;
import com.example.reminderapp.Model.Event;
import com.example.reminderapp.Model.Task;
import com.example.reminderapp.R;

import org.simpleframework.xml.Serializer;
import org.simpleframework.xml.core.Persister;

import java.io.File;
import java.util.List;

public class RecyclerViewAdapter extends RecyclerView.Adapter<RecyclerViewAdapter.ViewHolder>
{
    private final Context context;
    private final List<Task> taskList;
    private final String date;

    public RecyclerViewAdapter(Context context, List<Task> taskList, String date) {
        this.context = context;
        this.taskList = taskList;
        this.date = date;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.list_row, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull final ViewHolder holder, @SuppressLint("RecyclerView") final int position)
    {
        final Task task = taskList.get(position);
        holder.timeView.setText("Time: " + task.getTime());
        holder.taskView.setText("Task: " + task.getTask());
        holder.info.setText("Info: " + task.getInfo());

        holder.editButton.setOnClickListener(view -> {
            Intent intent = new Intent(context, UpdateEventActivity.class);
            intent.putExtra("date", date);
            intent.putExtra("task", task.getTask());
            intent.putExtra("info", task.getInfo());
            Log.d("requestPositionRec: ", String.valueOf(position));
            intent.putExtra("position", position);
            context.startActivity(intent);
        });

        holder.deleteButton.setOnClickListener(view -> {
            taskList.remove(position);
            boolean isDeleted = true;
            if(taskList.isEmpty()) {
                File xmlFile = new File(context.getFilesDir() + File.separator + date + ".xml");
                if(xmlFile.exists())
                    isDeleted = xmlFile.delete();
            } else {
                Event newEvent = new Event(date, taskList);
                XMLSerialization(newEvent);
            }

            if(isDeleted)
            {
                Toast.makeText(context, "Event Deleted", Toast.LENGTH_SHORT).show();
                this.notifyItemRemoved(position);
            }
            else
                Toast.makeText(context, "Could not delete event", Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public int getItemCount() {
        return taskList.size();
    }

    public class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {

        public TextView timeView;
        public TextView taskView;
        public TextView info;
        public Button editButton;
        public Button deleteButton;

        public ViewHolder(@NonNull View itemView)
        {
            super(itemView);
            itemView.setOnClickListener(this);

            timeView = itemView.findViewById(R.id.timeTextViewList);
            taskView = itemView.findViewById(R.id.taskTextViewList);
            info = itemView.findViewById(R.id.descriptionTextViewList);
            editButton = itemView.findViewById(R.id.editButtonList);
            deleteButton = itemView.findViewById(R.id.deleteButtonList);
        }

        @Override
        public void onClick(View v)
        {

        }
    }

    public void XMLSerialization(Event event) {
        try {
            File xmlFile = new File(context.getFilesDir() + File.separator + date + ".xml");
            xmlFile.createNewFile();

            try {
                Serializer serializer = new Persister();
                serializer.write(event, xmlFile);
            }
            catch (Exception e) {
                e.printStackTrace();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
