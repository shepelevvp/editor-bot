package ru.shepelevvp.project.editorbot.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ru.shepelevvp.project.editorbot.entity.Customer;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {
}
