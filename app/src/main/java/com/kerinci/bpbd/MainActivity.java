package com.kerinci.bpbd;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private EditText inputDate, inputTime;
    private AppCompatButton btnSetCountdown, btnPause, btnReset;
    private TextView textCountdown;
    private Calendar targetCalendar;
    private CountDownTimer countDownTimer;

    private boolean isPaused = false;
    private long millisLeft = 0L;
    private long initialMillis = 0L;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputDate = findViewById(R.id.inputDate);
        inputTime = findViewById(R.id.inputTime);
        btnSetCountdown = findViewById(R.id.btnSetCountdown);
        btnPause = findViewById(R.id.btnPause);
        btnReset = findViewById(R.id.btnReset);
        textCountdown = findViewById(R.id.textCountdown);

        // Hide pause and reset at start
        btnPause.setVisibility(View.GONE);
        btnReset.setVisibility(View.GONE);

        targetCalendar = Calendar.getInstance();

        // Date picker
        inputDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int year = targetCalendar.get(Calendar.YEAR);
                int month = targetCalendar.get(Calendar.MONTH);
                int day = targetCalendar.get(Calendar.DAY_OF_MONTH);
                DatePickerDialog dialog = new DatePickerDialog(MainActivity.this, (view, y, m, d) -> {
                    targetCalendar.set(Calendar.YEAR, y);
                    targetCalendar.set(Calendar.MONTH, m);
                    targetCalendar.set(Calendar.DAY_OF_MONTH, d);
                    inputDate.setText(new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(targetCalendar.getTime()));
                }, year, month, day);
                dialog.getDatePicker().setMinDate(System.currentTimeMillis());
                dialog.show();
            }
        });

        // Time picker (12-hour AM/PM)
        inputTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int hour = targetCalendar.get(Calendar.HOUR_OF_DAY);
                int minute = targetCalendar.get(Calendar.MINUTE);

                TimePickerDialog dialog = new TimePickerDialog(MainActivity.this, (view, h, m) -> {
                    boolean isPM = view.is24HourView() ? h >= 12 : (view.getCurrentHour() >= 12);
                    int hourOfDay = h;
                    targetCalendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    targetCalendar.set(Calendar.MINUTE, m);
                    targetCalendar.set(Calendar.SECOND, 0);

                    String ampm = (hourOfDay >= 12) ? "PM" : "AM";
                    int hour12 = hourOfDay % 12;
                    if (hour12 == 0) hour12 = 12;
                    inputTime.setText(String.format(Locale.getDefault(), "%02d:%02d %s", hour12, m, ampm));
                }, hour, minute, false); // false = 12-hour view

                dialog.show();
            }
        });

        btnSetCountdown.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (inputDate.getText().toString().isEmpty() || inputTime.getText().toString().isEmpty()) {
                    Toast.makeText(MainActivity.this, "Please select both date and time.", Toast.LENGTH_SHORT).show();
                    return;
                }
                long millis = targetCalendar.getTimeInMillis() - System.currentTimeMillis();
                if (millis <= 0) {
                    Toast.makeText(MainActivity.this, "Target must be in the future!", Toast.LENGTH_SHORT).show();
                    return;
                }
                initialMillis = millis;
                millisLeft = millis;
                startCountdown(millis);
                isPaused = false;
                btnPause.setText("PAUSE");
                btnPause.setVisibility(View.VISIBLE);
                btnReset.setVisibility(View.VISIBLE);
            }
        });

        btnPause.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (countDownTimer == null) return;
                if (!isPaused) {
                    // Pause
                    isPaused = true;
                    countDownTimer.cancel();
                    btnPause.setText("RESUME");
                } else {
                    // Resume
                    isPaused = false;
                    startCountdown(millisLeft);
                    btnPause.setText("PAUSE");
                }
            }
        });

        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (countDownTimer != null) {
                    countDownTimer.cancel();
                }
                isPaused = false;
                initialMillis = 0L;
                millisLeft = 0L;

                textCountdown.setText("00d 00h 00m 00s");
                inputDate.setText(""); // clear the date field
                inputTime.setText(""); // clear the time field

                btnPause.setText("PAUSE");
                btnPause.setVisibility(View.GONE);
                btnReset.setVisibility(View.GONE);
            }
        });
    }

    private void startCountdown(long millis) {
        if (countDownTimer != null) countDownTimer.cancel();

        countDownTimer = new CountDownTimer(millis, 1000) {
            public void onTick(long millisUntilFinished) {
                millisLeft = millisUntilFinished;
                long totalSeconds = millisUntilFinished / 1000;
                long days = totalSeconds / (24 * 3600);
                long hours = (totalSeconds % (24 * 3600)) / 3600;
                long minutes = (totalSeconds % 3600) / 60;
                long seconds = totalSeconds % 60;
                String countdown = String.format(Locale.getDefault(),
                        "%02dd %02dh %02dm %02ds", days, hours, minutes, seconds);
                textCountdown.setText(countdown);
            }

            public void onFinish() {
                textCountdown.setText("00d 00h 00m 00s");
                Toast.makeText(MainActivity.this, "Countdown finished!", Toast.LENGTH_SHORT).show();
                isPaused = false;
                btnPause.setText("PAUSE");
                btnPause.setVisibility(View.GONE);
                btnReset.setVisibility(View.GONE);
            }
        }.start();
    }

    @Override
    protected void onDestroy() {
        if (countDownTimer != null) countDownTimer.cancel();
        super.onDestroy();
    }
}