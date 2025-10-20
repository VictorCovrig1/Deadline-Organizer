package com.example.reminderapp.Activities;

import androidx.annotation.RequiresPermission;
import androidx.appcompat.app.AppCompatActivity;

import android.Manifest;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import com.example.reminderapp.Alarm.AlertReceiver;
import com.example.reminderapp.Model.Event;
import com.example.reminderapp.R;
import com.example.reminderapp.Model.Task;

import org.simpleframework.xml.Serializer;
import org.simpleframework.xml.core.Persister;

import java.io.File;
import java.util.Calendar;
import java.util.Random;
import java.util.regex.Pattern;

public class AddEventActivity extends AppCompatActivity
{
    private String date;
    private TimePicker timePicker;
    private String time;
    private EditText taskEditText;
    private EditText infoEditText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_event);

        date = getIntent().getStringExtra("date");

        TextView dateTextView = findViewById(R.id.dateTextAdd);
        timePicker = findViewById(R.id.timePickerAdd);
        taskEditText = findViewById(R.id.editTaskAdd);
        infoEditText = findViewById(R.id.addTextInfo);
        Button saveButton = findViewById(R.id.saveButtonAdd);
        Button cancelButton = findViewById(R.id.cancelButton);

        dateTextView.setText(date);

        saveButton.setOnClickListener(view -> {
            try {
                time = timePicker.getHour() + ":" + timePicker.getMinute();

                String[] date_split_table = date.split(Pattern.quote("."));

                int day = Integer.parseInt(date_split_table[0]);
                int month = Integer.parseInt(date_split_table[1]);
                int year = Integer.parseInt(date_split_table[2]);

                Calendar calendar = Calendar.getInstance();
                calendar.set(year, month, day, timePicker.getHour(), timePicker.getMinute(), 0);

                Random r = new Random();
                int requestCode = r.nextInt();
                startAlarm(calendar, requestCode, time, taskEditText.getText().toString());

                File xmlFile = new File(getFilesDir() + File.separator + date + ".xml");
                if(xmlFile.exists()) {

                    Event event = XMLDeserialization(xmlFile);

                    Task task = new Task(time, taskEditText.getText().toString(),
                            infoEditText.getText().toString(), requestCode);
                    event.setTaskList(task);

                    XMLSerialization(event);
                }
                else {
                    Task task = new Task(time, taskEditText.getText().toString(),
                            infoEditText.getText().toString(), requestCode);
                    Event event = new Event(date, task);

                    XMLSerialization(event);
                }


                Toast.makeText(AddEventActivity.this, "Reminder Saved", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(AddEventActivity.this, MainActivity.class);
                startActivity(intent);
            }
            catch (Exception ex) {
                Toast.makeText(AddEventActivity.this, "Some error occured" + ex.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });

        cancelButton.setOnClickListener(view -> {
            Intent intent = new Intent(getApplicationContext(), MainActivity.class);
            startActivity(intent);
        });
    }

    public void XMLSerialization(Event event)
    {
        try
        {
            File xmlFile = new File(getFilesDir() + File.separator + date + ".xml");
            xmlFile.createNewFile();
            try
            {
                Serializer serializer = new Persister();
                serializer.write(event, xmlFile);
            }
            catch (Exception e)
            {
                e.printStackTrace();
            }
        } catch (Exception e)
        {
            e.printStackTrace();
        }
    }

    public Event XMLDeserialization(File xmlFile) {
        Event event = new Event();

        try{
            Serializer serializer = new Persister();
            event = serializer.read(Event.class, xmlFile);
        }
        catch (Exception e) {
            e.printStackTrace();
        }

        return event;
    }

    @RequiresPermission(Manifest.permission.SCHEDULE_EXACT_ALARM)
    private void startAlarm(Calendar c, int requestCode, String time, String task) {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        alarmManager.canScheduleExactAlarms();
        Intent intent = new Intent(this, AlertReceiver.class);
        intent.putExtra("time", time);
        intent.putExtra("task", task);
        PendingIntent pendingIntent = PendingIntent.getBroadcast
            (this, requestCode, intent, PendingIntent.FLAG_IMMUTABLE);

        if (c.before(Calendar.getInstance())) {
            c.add(Calendar.DATE, 1);
        }

        alarmManager.setExact(AlarmManager.RTC_WAKEUP, c.getTimeInMillis(), pendingIntent);
    }
}
