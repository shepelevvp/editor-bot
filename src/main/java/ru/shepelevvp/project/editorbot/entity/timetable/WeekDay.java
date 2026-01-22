package ru.shepelevvp.project.editorbot.entity.timetable;

import lombok.Getter;

@Getter
public enum WeekDay {
    MONDAY(1),
    TUESDAY(2),
    WEDNESDAY(3),
    THURSDAY(4),
    FRIDAY(5),
    SATURDAY(6),
    SUNDAY(7);

    private final int number;

    WeekDay(int number) {
        this.number = number;
    }

    public static WeekDay fromNumber(String numberStr) {
        if (numberStr == null || numberStr.trim().isEmpty()) {
            throw new IllegalArgumentException("Invalid day number: " + numberStr);
        }

        try {
            int number = Integer.parseInt(numberStr);
            return fromNumber(number);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid day number: " + e);
        }
    }

    public static WeekDay fromNumber(int number) {
        for (WeekDay day : values()) {
            if (day.number == number) {
                return day;
            }
        }
        throw new IllegalArgumentException("Invalid day number: " + number);
    }
}
