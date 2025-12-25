package ru.shepelevvp.project.editorbot.entity.dto.timetable;

import lombok.Builder;

@Builder
public record TimetableAddHourDto(
        String weekDay,
        Short hour
) {}
