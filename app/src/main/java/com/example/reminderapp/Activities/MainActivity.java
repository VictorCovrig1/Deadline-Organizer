package com.example.reminderapp.Activities;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.CalendarView;

import com.example.reminderapp.Model.Event;
import com.example.reminderapp.R;
import com.example.reminderapp.Data.RecyclerViewAdapter;
import com.example.reminderapp.Model.Task;

import org.simpleframework.xml.Serializer;
import org.simpleframework.xml.core.Persister;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity
{
    private String date;
    private AlertDialog dialog;

    public CalendarView calendarView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        calendarView = findViewById(R.id.calendarView);
        Button addButton = findViewById(R.id.addButton);

        var dateMilliseconds = calendarView.getDate();
        Date selectedDate = new Date(dateMilliseconds);
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
        date = dateFormat.format(selectedDate);

        calendarView.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            date = dayOfMonth + "." + (month + 1) + "." + year;
            if(XMLDeserialization() != null)
                createPopupDialog();
        });

        addButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEventActivity.class);
            intent.putExtra("date", date);
            startActivity(intent);
        });
    }

    public void createPopupDialog()
    {
        AlertDialog.Builder dialogBuilder = new AlertDialog.Builder(this);
        View view = getLayoutInflater().inflate(R.layout.popup_event_day, null);
        Button closeButton = view.findViewById(R.id.closePopupButton);
        Button addNewTask = view.findViewById(R.id.addNewButtonPopup);

        RecyclerView recyclerView;
        List<Task> taskList;

        recyclerView = view.findViewById(R.id.recyclerViewID);
        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false));

        taskList = XMLDeserialization().getTaskList();

        RecyclerView.Adapter<RecyclerViewAdapter.ViewHolder> adapter =
                new RecyclerViewAdapter(this, taskList, date);
        recyclerView.setAdapter(adapter);

        dialogBuilder.setView(view);
        dialog = dialogBuilder.create();
        dialog.show();
        addNewTask.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEventActivity.class);
            intent.putExtra("date", date);
            startActivity(intent);
        });

        closeButton.setOnClickListener(v -> dialog.dismiss());
    }

    public Event XMLDeserialization()
    {
        Log.d("Path: ", getFilesDir() + File.separator + date + ".xml");
        File xmlFile = new File(getFilesDir() + File.separator + date + ".xml");
        if(!xmlFile.exists()) {
            return null;
        }

        Event event = new Event();

        try {
            Serializer serializer = new Persister();
            event = serializer.read(Event.class, xmlFile);
        }
        catch (Exception e) {
            e.printStackTrace();
        }

        return event;
    }
}
