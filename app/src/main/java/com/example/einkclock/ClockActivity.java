package com.example.einkclock;

import android.app.Activity;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ActivityInfo;
import android.graphics.Color;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ClockActivity extends Activity {

    private LinearLayout rootLayout;
    private TextView timeText;
    private TextView dateText;

    private boolean isInverted = false;
    private boolean isLandscape = false;

    private SimpleDateFormat timeFormat;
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

        // Не даем экрану PRS-T2 уйти в спящий режим
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);

        setContentView(R.layout.main);

        rootLayout = (LinearLayout) findViewById(R.id.rootLayout);
        timeText = (TextView) findViewById(R.id.timeText);
        dateText = (TextView) findViewById(R.id.dateText);

        timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
        dateFormat = new SimpleDateFormat("EEEE, d MMMM", new Locale("ru"));

        // Тап по экрану — инверсия цветов (белый/черный)
        rootLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toggleInvertColors();
            }
        });

        updateClock();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateClock();
        // Подписываемся на системное событие смены минуты
        registerReceiver(timeTickReceiver, new IntentFilter(Intent.ACTION_TIME_TICK));
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Отписываемся, чтобы не тратить ресурсы в фоне
        try {
            unregisterReceiver(timeTickReceiver);
        } catch (IllegalArgumentException e) {
            // Игнорируем, если не был зарегистрирован
        }
    }

    private void updateClock() {
        Date now = new Date();
        timeText.setText(timeFormat.format(now));
        dateText.setText(dateFormat.format(now));
    }

    private void toggleInvertColors() {
        isInverted = !isInverted;
        if (isInverted) {
            rootLayout.setBackgroundColor(Color.BLACK);
            timeText.setTextColor(Color.WHITE);
            dateText.setTextColor(Color.WHITE);
        } else {
            rootLayout.setBackgroundColor(Color.WHITE);
            timeText.setTextColor(Color.BLACK);
            dateText.setTextColor(Color.BLACK);
        }
    }

    private void toggleOrientation() {
        isLandscape = !isLandscape;
        if (isLandscape) {
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
            timeText.setTextSize(170);
        } else {
            setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
            timeText.setTextSize(140);
        }
    }

    // Обработка аппаратных кнопок Sony PRS-T2
    @Override
    public boolean onKeyDown(int keyCode, KeyEvent event) {
        // Кнопка "Вперед" / "Назад" для листания страниц — поворачиваем экран
        if (keyCode == KeyEvent.KEYCODE_DPAD_LEFT || keyCode == KeyEvent.KEYCODE_DPAD_RIGHT
                || keyCode == KeyEvent.KEYCODE_VOLUME_UP || keyCode == KeyEvent.KEYCODE_VOLUME_DOWN) {
            toggleOrientation();
            return true;
        }
        // Кнопка "Меню" — инверсия цветов
        if (keyCode == KeyEvent.KEYCODE_MENU) {
            toggleInvertColors();
            return true;
        }
        return super.onKeyDown(keyCode, event);
    }
}
