package ru.shepelevvp.project.editorbot.entity.dto.cache_dto;

import lombok.Builder;
import ru.shepelevvp.project.editorbot.entity.timetable.WeekDay;

import java.util.UUID;

@Builder
public record TimetableAdd_CacheDto(
        UUID timetableId,
        WeekDay weekDay,
        Integer hour,
        Integer minute,
        String title
) {
}
