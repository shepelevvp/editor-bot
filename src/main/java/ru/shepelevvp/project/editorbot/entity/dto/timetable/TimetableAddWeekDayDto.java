package ru.shepelevvp.project.editorbot.entity.dto.timetable;

import lombok.Builder;

@Builder
public record TimetableAddWeekDayDto(
        String weekDay
) {}
