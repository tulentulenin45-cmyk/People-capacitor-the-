package ru.school.schedulewidget;

import android.graphics.Color;
import android.text.SpannableStringBuilder;
import android.text.style.ForegroundColorSpan;
import java.util.Calendar;
import java.util.Locale;

final class ScheduleData {
    static final String[] DAYS = {
        "Понедельник", "Вторник", "Среда", "Четверг", "Пятница"
    };

    static final String[][] SUBJECTS = {
        {
            "Разговоры о важном", "Русский язык", "РНЗ",
            "Математика", "Русский язык", "География"
        },
        {
            "Физкультура", "Математика", "Русский язык", "Литература",
            "Технология (КГ, Р)", "Технология (КГ, Р)"
        },
        {
            "Биология", "Математика", "Русский язык", "История",
            "Литература", "Англ. яз.", "Россия — мои горизонты"
        },
        {
            "Англ. яз.", "Русский язык", "Физкультура", "История",
            "Русский язык", "Математика"
        },
        {
            "Англ. яз.", "Физкультура", "История", "ИЗО",
            "Математика", "Литература"
        }
    };

    static final String[][] TIMES = {
        {
            "14:05–14:45", "15:00–15:40", "15:55–16:35",
            "16:45–17:25", "17:35–18:15", "18:20–19:00"
        },
        {
            "13:15–13:55", "14:05–14:45", "15:00–15:40",
            "15:55–16:35", "16:45–17:25", "17:35–18:15"
        },
        {
            "13:15–13:55", "14:05–14:45", "15:00–15:40",
            "15:55–16:35", "16:45–17:25", "17:35–18:15",
            "18:20–19:00"
        },
        {
            "13:15–13:55", "14:05–14:45", "15:00–15:40",
            "15:55–16:35", "16:45–17:25", "17:35–18:15"
        },
        {
            "13:15–13:55", "14:05–14:45", "15:00–15:40",
            "15:55–16:35", "16:45–17:25", "17:35–18:15"
        }
    };

    private ScheduleData() {}

    static int currentDayIndex() {
        int day = Calendar.getInstance().get(Calendar.DAY_OF_WEEK);
        if (day >= Calendar.MONDAY && day <= Calendar.FRIDAY) {
            return day - Calendar.MONDAY;
        }
        return 0;
    }

    static String lessonsPlain(int dayIndex) {
        StringBuilder text = new StringBuilder();
        for (int i = 0; i < SUBJECTS[dayIndex].length; i++) {
            if (i > 0) text.append('\n');
            text.append(String.format(Locale.ROOT, "%d  %-24s  %s",
                    i + 1, SUBJECTS[dayIndex][i], TIMES[dayIndex][i]));
        }
        return text.toString();
    }

    static CharSequence lessonsStyled(int dayIndex) {
        SpannableStringBuilder out = new SpannableStringBuilder();
        for (int i = 0; i < SUBJECTS[dayIndex].length; i++) {
            if (i > 0) out.append('\n');
            String line = String.format(Locale.ROOT, "%d  %-24s  %s",
                    i + 1, SUBJECTS[dayIndex][i], TIMES[dayIndex][i]);
            int start = out.length();
            out.append(line);
            int timeStart = start + line.lastIndexOf(TIMES[dayIndex][i]);
            out.setSpan(new ForegroundColorSpan(Color.rgb(160, 166, 177)),
                    timeStart, start + line.length(), 0);
        }
        return out;
    }
}
