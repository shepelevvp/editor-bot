package ru.shepelevvp.project.editorbot.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.shepelevvp.project.editorbot.entity.user.UserDetails;

import java.util.UUID;

@Repository
public interface DetailsRepository extends JpaRepository<UserDetails, UUID> {
}
