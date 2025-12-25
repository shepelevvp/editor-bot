package ru.shepelevvp.project.editorbot.entity.dto.timetable;

import lombok.Builder;
import ru.shepelevvp.project.editorbot.entity.timetable.WeekDay;

@Builder
public record TimetableShortDto(
        String description,
        WeekDay weekDay,
        Short hour,
        Short minute
) {}
