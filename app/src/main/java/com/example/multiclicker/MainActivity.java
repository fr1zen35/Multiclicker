package com.example.multiclicker;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(60, 80, 60, 60);

        TextView title = new TextView(this);
        title.setText("Настройка МультиКликера");
        title.setTextSize(22);
        title.setPadding(0, 0, 0, 40);

        Button btnOverlay = new Button(this);
        btnOverlay.setText("1. Разрешить поверх других окон");
        btnOverlay.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName()));
                startActivity(intent);
            } else {
                Toast.makeText(this, "Разрешение уже выдано", Toast.LENGTH_SHORT).show();
            }
        });

        Button btnAcc = new Button(this);
        btnAcc.setText("2. Включить в Спец. возможностях");
        btnAcc.setOnClickListener(v -> {
            Intent intent = new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS);
            startActivity(intent);
        });

        TextView hint = new TextView(this);
        hint.setText("\nИнструкция для Samsung:\n" +
                "• Нажмите на цветной кружок на экране, чтобы задать интервал в миллисекундах.\n" +
                "• Зажмите и тяните кружок или панель, чтобы переместить их.\n" +
                "• Если Samsung блокирует пункт 2 («Ограниченная настройка»), зайдите в Настройки телефона -> Приложения -> МультиКликер -> три точки сверху справа -> Разрешить ограниченные настройки.");
        hint.setTextSize(14);
        hint.setPadding(0, 40, 0, 0);

        layout.addView(title);
        layout.addView(btnOverlay);
        layout.addView(btnAcc);
        layout.addView(hint);
        setContentView(layout);
    }
}
