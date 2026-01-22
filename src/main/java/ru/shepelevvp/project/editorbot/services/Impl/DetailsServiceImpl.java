package ru.shepelevvp.project.editorbot.services.Impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.shepelevvp.project.editorbot.repository.DetailsRepository;
import ru.shepelevvp.project.editorbot.services.DetailsService;

@Service
@RequiredArgsConstructor
public class DetailsServiceImpl implements DetailsService {

    private final DetailsRepository detailsRepository;

    @Override
    @Transactional
    public void addTimetableIdByChatId(String timetableId, Long chatId) {
        detailsRepository.addTimetableIdByChatId(timetableId, chatId);
    }
}
