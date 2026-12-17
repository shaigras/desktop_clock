package com.example.einkclock;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ActivityInfo;
import android.graphics.Color;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ClockActivity extends Activity {

    private static final String STATE_INVERTED = "state_inverted";
    private static final String STATE_LANDSCAPE = "state_landscape";

    private LinearLayout rootLayout;
    private TextView timeText;
    private TextView weekdayText;
    private TextView dateText;

    private boolean isInverted = false;
    private boolean isLandscape = false;

    private Locale ruLocale;
    private SimpleDateFormat timeFormat;
    private SimpleDateFormat weekdayFormat;
    private SimpleDateFormat dateFormat;

    private final BroadcastReceiver timeTickReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            updateClock();
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setContentView(R.layout.main);

        rootLayout = (LinearLayout) findViewById(R.id.rootLayout);
        timeText = (TextView) findViewById(R.id.timeText);
        weekdayText = (TextView) findViewById(R.id.weekdayText);
        dateText = (TextView) findViewById(R.id.dateText);

        ruLocale = new Locale("ru");
        timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
        weekdayFormat = new SimpleDateFormat("EEEE", ruLocale);
        dateFormat = new SimpleDateFormat("d MMMM", ruLocale);

        if (savedInstanceState != null) {
            isInverted = savedInstanceState.getBoolean(STATE_INVERTED, false);
            isLandscape = savedInstanceState.getBoolean(STATE_LANDSCAPE, false);
        }

        rootLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toggleInvertColors();
            }
        });

        applyThemeAndOrientation();
        updateClock();
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putBoolean(STATE_INVERTED, isInverted);
        outState.putBoolean(STATE_LANDSCAPE, isLandscape);
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateClock();
        registerReceiver(timeTickReceiver, new IntentFilter(Intent.ACTION_TIME_TICK));
    }

    @Override
    protected void onPause() {
        super.onPause();
        try {
            unregisterReceiver(timeTickReceiver);
        } catch (IllegalArgumentException e) {
            // Игнорируем, если не был зарегистрирован
        }
    }

    private void updateClock() {
        Date now = new Date();
        timeText.setText(timeFormat.format(now));
        weekdayText.setText(weekdayFormat.format(now).toUpperCase(ruLocale));
        dateText.setText(dateFormat.format(now));
    }

    private void toggleInvertColors() {
        isInverted = !isInverted;
        applyThemeAndOrientation();
    }

    private void toggleOrientation() {
        isLandscape = !isLandscape;
        setRequestedOrientation(
                isLandscape
                        ? ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                        : ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        );
        applyThemeAndOrientation();
    }

    private void applyThemeAndOrientation() {
        if (isInverted) {
            rootLayout.setBackgroundColor(Color.BLACK);
            timeText.setTextColor(Color.WHITE);
            weekdayText.setTextColor(Color.WHITE);
            dateText.setTextColor(Color.WHITE);
        } else {
            rootLayout.setBackgroundColor(Color.WHITE);
            timeText.setTextColor(Color.BLACK);
            weekdayText.setTextColor(Color.BLACK);
            dateText.setTextColor(Color.BLACK);
        }

        float spSize = isLandscape ? 165f : 135f;
        timeText.setTextSize(TypedValue.COMPLEX_UNIT_SP, spSize);
    }

    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        if (keyCode == KeyEvent.KEYCODE_MENU) {
            toggleOrientation();
            return true;
        }
        if (keyCode == KeyEvent.KEYCODE_DPAD_LEFT
                || keyCode == KeyEvent.KEYCODE_DPAD_RIGHT
                || keyCode == KeyEvent.KEYCODE_VOLUME_UP
                || keyCode == KeyEvent.KEYCODE_VOLUME_DOWN) {
            toggleInvertColors();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }
}
