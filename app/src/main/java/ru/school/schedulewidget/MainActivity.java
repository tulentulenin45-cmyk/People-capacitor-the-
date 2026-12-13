package ru.school.schedulewidget;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.Locale;

public class MainActivity extends Activity {
    private int selectedDay = ScheduleData.currentDayIndex();
    private LinearLayout dayButtons;
    private TextView lessonsView;
    private final int background = Color.rgb(17, 18, 22);
    private final int panel = Color.rgb(28, 29, 34);
    private final int primary = Color.rgb(240, 241, 244);
    private final int muted = Color.rgb(158, 163, 173);
    private final int blue = Color.rgb(54, 152, 255);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(background);
        getWindow().setNavigationBarColor(background);
        buildScreen();
        renderDay();
    }

    private void buildScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(18), dp(18), dp(14));
        root.setBackgroundColor(background);

        TextView title = new TextView(this);
        title.setText("Расписание");
        title.setTextSize(27);
        title.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        title.setTextColor(primary);
        root.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("Понедельник — пятница  •  без домашних заданий");
        subtitle.setTextSize(13);
        subtitle.setTextColor(muted);
        LinearLayout.LayoutParams subtitleParams = new LinearLayout.LayoutParams(-1, -2);
        subtitleParams.topMargin = dp(4);
        subtitleParams.bottomMargin = dp(14);
        root.addView(subtitle, subtitleParams);

        HorizontalScrollView strip = new HorizontalScrollView(this);
        strip.setHorizontalScrollBarEnabled(false);
        dayButtons = new LinearLayout(this);
        dayButtons.setOrientation(LinearLayout.HORIZONTAL);
        strip.addView(dayButtons);
        root.addView(strip, new LinearLayout.LayoutParams(-1, -2));

        ScrollView scroll = new ScrollView(this);
        LinearLayout.LayoutParams scrollParams = new LinearLayout.LayoutParams(-1, 0, 1f);
        scrollParams.topMargin = dp(14);
        scrollParams.bottomMargin = dp(12);
        root.addView(scroll, scrollParams);

        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(14), dp(16), dp(14), dp(16));
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setColor(panel);
        cardBg.setCornerRadius(dp(18));
        cardBg.setStroke(dp(1), Color.rgb(46, 48, 56));
        card.setBackground(cardBg);

        TextView dayTitle = new TextView(this);
        dayTitle.setId(View.generateViewId());
        dayTitle.setVisibility(View.GONE);
        card.addView(dayTitle);

        lessonsView = new TextView(this);
        lessonsView.setTextColor(primary);
        lessonsView.setTextSize(12);
        lessonsView.setTypeface(Typeface.MONOSPACE);
        lessonsView.setLineSpacing(dp(9), 1.0f);
        lessonsView.setIncludeFontPadding(false);
        card.addView(lessonsView, new LinearLayout.LayoutParams(-1, -2));
        scroll.addView(card);

        TextView help = new TextView(this);
        help.setText("Добавить виджет: зажми пустое место на главном экране → «Виджеты» → «Расписание».");
        help.setTextColor(muted);
        help.setTextSize(12);
        help.setLineSpacing(dp(3), 1f);
        root.addView(help, new LinearLayout.LayoutParams(-1, -2));

        setContentView(root);
    }

    private void renderDay() {
        if (dayButtons == null) return;
        dayButtons.removeAllViews();
        for (int i = 0; i < ScheduleData.DAYS.length; i++) {
            final int index = i;
            Button button = new Button(this);
            button.setAllCaps(false);
            button.setText(shortDay(i));
            button.setTextSize(12);
            button.setMinHeight(dp(40));
            button.setMinWidth(dp(58));
            button.setPadding(dp(8), 0, dp(8), 0);
            button.setTextColor(i == selectedDay ? Color.WHITE : muted);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(i == selectedDay ? blue : panel);
            bg.setCornerRadius(dp(12));
            button.setBackground(bg);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-2, dp(42));
            params.rightMargin = dp(6);
            dayButtons.addView(button, params);
            button.setOnClickListener(v -> {
                selectedDay = index;
                renderDay();
            });
        }
        lessonsView.setText(ScheduleData.lessonsPlain(selectedDay));
    }

    private String shortDay(int day) {
        switch (day) {
            case 0: return "Пн";
            case 1: return "Вт";
            case 2: return "Ср";
            case 3: return "Чт";
            default: return "Пт";
        }
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }
}
