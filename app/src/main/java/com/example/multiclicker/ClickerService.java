package com.example.multiclicker;

import android.accessibilityservice.AccessibilityService;
import android.accessibilityservice.GestureDescription;
import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.text.InputType;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.view.accessibility.AccessibilityEvent;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;

public class ClickerService extends AccessibilityService {

    private WindowManager windowManager;
    private LinearLayout panelView;
    private final List<ClickPoint> points = new ArrayList<>();
    private boolean isRunning = false;

    private final int[] colors = {
            Color.parseColor("#FF3B30"), // Красный
            Color.parseColor("#007AFF"), // Синий
            Color.parseColor("#34C759"), // Зеленый
            Color.parseColor("#FF9500"), // Оранжевый
            Color.parseColor("#AF52DE"), // Фиолетовый
            Color.parseColor("#FF2D55"), // Розовый
            Color.parseColor("#00C7BE"), // Бирюзовый
            Color.parseColor("#FFD60A")  // Желтый
    };

    private static class ClickPoint {
        TextView view;
        WindowManager.LayoutParams params;
        long intervalMs = 1000;
        Handler handler = new Handler(Looper.getMainLooper());
        Runnable runnable;
    }

    @Override
    protected void onServiceConnected() {
        super.onServiceConnected();
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);
        createControlPanel();
    }

    private void createControlPanel() {
        panelView = new LinearLayout(this);
        panelView.setOrientation(LinearLayout.VERTICAL);

        GradientDrawable panelBg = new GradientDrawable();
        panelBg.setColor(Color.parseColor("#DD1C1C1E"));
        panelBg.setCornerRadius(24);
        panelView.setBackground(panelBg);
        panelView.setPadding(16, 12, 16, 16);

        TextView dragHandle = new TextView(this);
        dragHandle.setText("≡ Панель");
        dragHandle.setTextColor(Color.LTGRAY);
        dragHandle.setGravity(Gravity.CENTER);
        dragHandle.setPadding(0, 4, 0, 12);

        Button btnPlay = new Button(this);
        btnPlay.setText("▶ Старт");
        btnPlay.setOnClickListener(v -> {
            isRunning = !isRunning;
            btnPlay.setText(isRunning ? "⏸ Стоп" : "▶ Старт");
            for (ClickPoint p : points) {
                p.handler.removeCallbacks(p.runnable);
                if (isRunning) {
                    p.handler.post(p.runnable);
                }
            }
        });

        Button btnAdd = new Button(this);
        btnAdd.setText("+ Точка");
        btnAdd.setOnClickListener(v -> addPoint());

        Button btnRemove = new Button(this);
        btnRemove.setText("- Точка");
        btnRemove.setOnClickListener(v -> removeLastPoint());

        panelView.addView(dragHandle);
        panelView.addView(btnPlay);
        panelView.addView(btnAdd);
        panelView.addView(btnRemove);

        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
        );
        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 20;
        params.y = 250;

        dragHandle.setOnTouchListener(new View.OnTouchListener() {
            private int initialX, initialY;
            private float initialTouchX, initialTouchY;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        initialX = params.x;
                        initialY = params.y;
                        initialTouchX = event.getRawX();
                        initialTouchY = event.getRawY();
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        params.x = initialX + (int) (event.getRawX() - initialTouchX);
                        params.y = initialY + (int) (event.getRawY() - initialTouchY);
                        windowManager.updateViewLayout(panelView, params);
                        return true;
                }
                return false;
            }
        });

        windowManager.addView(panelView, params);
    }

    private void addPoint() {
        int index = points.size();
        int color = colors[index % colors.length];

        ClickPoint point = new ClickPoint();
        TextView tv = new TextView(this);
        tv.setText(String.valueOf(index + 1));
        tv.setTextColor(Color.WHITE);
        tv.setGravity(Gravity.CENTER);
        tv.setTextSize(16);

        GradientDrawable circle = new GradientDrawable();
        circle.setShape(GradientDrawable.OVAL);
        circle.setColor(color);
        circle.setStroke(5, Color.WHITE);
        tv.setBackground(circle);

        int size = 110;
        WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                size, size,
                WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
        );
        params.gravity = Gravity.TOP | Gravity.START;
        params.x = 320 + (index * 45);
        params.y = 500 + (index * 45);

        tv.setOnTouchListener(new View.OnTouchListener() {
            private int initialX, initialY;
            private float initialTouchX, initialTouchY;
            private long downTime;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        initialX = params.x;
                        initialY = params.y;
                        initialTouchX = event.getRawX();
                        initialTouchY = event.getRawY();
                        downTime = System.currentTimeMillis();
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        params.x = initialX + (int) (event.getRawX() - initialTouchX);
                        params.y = initialY + (int) (event.getRawY() - initialTouchY);
                        windowManager.updateViewLayout(tv, params);
                        return true;
                    case MotionEvent.ACTION_UP:
                        if (System.currentTimeMillis() - downTime < 250 &&
                            Math.abs(event.getRawX() - initialTouchX) < 15 &&
                            Math.abs(event.getRawY() - initialTouchY) < 15) {
                            showIntervalDialog(point, index + 1);
                        }
                        return true;
                }
                return false;
            }
        });

        point.view = tv;
        point.params = params;
        point.runnable = new Runnable() {
            @Override
            public void run() {
                if (!isRunning) return;
                int[] loc = new int[2];
                point.view.getLocationOnScreen(loc);
                float clickX = loc[0] + point.view.getWidth() / 2f;
                float clickY = loc[1] + point.view.getHeight() / 2f;

                performTap(clickX, clickY);
                point.handler.postDelayed(this, point.intervalMs);
            }
        };

        points.add(point);
        windowManager.addView(tv, params);
    }

    private void removeLastPoint() {
        if (points.isEmpty()) return;
        ClickPoint last = points.remove(points.size() - 1);
        last.handler.removeCallbacks(last.runnable);
        windowManager.removeView(last.view);
    }

    private void showIntervalDialog(ClickPoint point, int pointNumber) {
        EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setText(String.valueOf(point.intervalMs));

        AlertDialog dialog = new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert)
                .setTitle("Интервал для точки №" + pointNumber)
                .setMessage("Укажите время в миллисекундах (мс):\n• 1000 мс = 1 секунда\n• 60000 мс = 1 минута\n• 420000 мс = 7 минут")
                .setView(input)
                .setPositiveButton("Сохранить", (d, w) -> {
                    String val = input.getText().toString();
                    if (!val.isEmpty()) {
                        long ms = Long.parseLong(val);
                        point.intervalMs = Math.max(50, ms);
                    }
                })
                .setNegativeButton("Отмена", null)
                .create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setType(WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY);
        }
        dialog.show();
    }

    private void performTap(float x, float y) {
        Path path = new Path();
        path.moveTo(x, y);
        GestureDescription.StrokeDescription stroke =
                new GestureDescription.StrokeDescription(path, 0, 30);
        GestureDescription.Builder builder = new GestureDescription.Builder();
        builder.addStroke(stroke);
        dispatchGesture(builder.build(), null, null);
    }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent event) {}

    @Override
