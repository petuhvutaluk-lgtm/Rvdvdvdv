
package com.example.adcoinassistant;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.content.SharedPreferences;

import java.util.Locale;

public class MainActivity extends Activity {

    private TextView balanceText;
    private TextView viewsText;
    private TextView timerText;
    private Button countButton;

    private double balance;
    private int views;
    private int secondsLeft = 15;

    private boolean timerRunning = false;

    private final Handler handler = new Handler(Looper.getMainLooper());

    private final Runnable countdown = new Runnable() {
        @Override
        public void run() {
            if (!timerRunning) return;

            secondsLeft--;
            timerText.setText("Осталось: " + secondsLeft + " сек.");

            if (secondsLeft <= 0) {
                timerRunning = false;
                timerText.setText("Время вышло! Подтверди просмотр.");
                countButton.setEnabled(true);
            } else {
                handler.postDelayed(this, 1000);
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SharedPreferences prefs =
                getSharedPreferences("AdCoinData", MODE_PRIVATE);

        balance = Double.longBitsToDouble(
                prefs.getLong("balance", Double.doubleToLongBits(0.0)));

        views = prefs.getInt("views", 0);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(28, 35, 28, 35);
        layout.setBackgroundColor(Color.rgb(12, 17, 35));

        TextView title = new TextView(this);
        title.setText("ADCOIN ASSISTANT");
        title.setTextColor(Color.CYAN);
        title.setTextSize(27);
        title.setGravity(Gravity.CENTER);
        layout.addView(title);

        balanceText = createText("Баланс: 0.00 ₽", 25);
        layout.addView(balanceText);

        viewsText = createText("Просмотров: 0", 19);
        layout.addView(viewsText);

        timerText = createText("Готов к работе", 19);
        layout.addView(timerText);

        Button startButton = createButton("ЗАПУСТИТЬ ТАЙМЕР");
        layout.addView(startButton);

        countButton = createButton("ЗАСЧИТАТЬ ПРОСМОТР (+0,03 ₽)");
        countButton.setEnabled(false);
        layout.addView(countButton);

        Button stopButton = createButton("ОСТАНОВИТЬ ТАЙМЕР");
        layout.addView(stopButton);

        Button resetButton = createButton("СБРОСИТЬ СТАТИСТИКУ");
        layout.addView(resetButton);

        TextView note = createText(
                "Таймер помогает учитывать время просмотра. " +
                "Засчитывай только реальные подтверждённые просмотры. " +
                "Приложение не нажимает рекламу и не получает данные AdCoin.",
                14
        );
        layout.addView(note);

        setContentView(layout);

        updateStats();

        startButton.setOnClickListener(v -> {
            if (timerRunning) return;

            secondsLeft = 15;
            timerRunning = true;
            countButton.setEnabled(false);
            timerText.setText("Осталось: 15 сек.");

            handler.removeCallbacks(countdown);
            handler.postDelayed(countdown, 1000);
        });

        countButton.setOnClickListener(v -> {
            if (timerRunning || secondsLeft > 0) return;

            balance += 0.03;
            views++;

            saveStats();
            updateStats();

            secondsLeft = 15;
            timerText.setText("Просмотр учтён!");
            countButton.setEnabled(false);
        });

        stopButton.setOnClickListener(v -> {
            timerRunning = false;
            handler.removeCallbacks(countdown);
            secondsLeft = 15;
            timerText.setText("Таймер остановлен");
            countButton.setEnabled(false);
        });

        resetButton.setOnClickListener(v -> {
            timerRunning = false;
            handler.removeCallbacks(countdown);
            secondsLeft = 15;

            balance = 0.0;
            views = 0;

            saveStats();
            updateStats();

            timerText.setText("Статистика сброшена");
            countButton.setEnabled(false);
        });
    }

    private TextView createText(String text, int size) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextColor(Color.WHITE);
        view.setTextSize(size);
        view.setGravity(Gravity.CENTER);
        view.setPadding(8, 18, 8, 18);
        return view;
    }

    private Button createButton(String text) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextSize(14);
        button.setAllCaps(false);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(0, 10, 0, 10);
        button.setLayoutParams(params);

        return button;
    }

    private void updateStats() {
        balanceText.setText(String.format(
                Locale.US, "Баланс: %.2f ₽", balance));

        viewsText.setText("Просмотров: " + views);
    }

    private void saveStats() {
        SharedPreferences prefs =
                getSharedPreferences("AdCoinData", MODE_PRIVATE);

        prefs.edit()
                .putLong("balance", Double.doubleToLongBits(balance))
                .putInt("views", views)
                .apply();
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacks(countdown);
        super.onDestroy();
    }
}
