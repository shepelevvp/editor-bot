package ru.shepelevvp.project.editorbot.entity.timetable;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.FieldDefaults;
import ru.shepelevvp.project.editorbot.entity.user.User;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "timetable")
@FieldDefaults(level = AccessLevel.PRIVATE)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Timetable {

    @Id
    @Column(name = "id", columnDefinition="uuid")
    @GeneratedValue(strategy = GenerationType.UUID)
    UUID id;

    @Column(name = "title")
    String title;

    @Column(name = "description")
    String description;

    @Enumerated(EnumType.STRING)
    WeekDay weekDay;

    @Column(name = "hour")
    Integer hour;

    @Column(name = "minute")
    Integer minute;

    @Column(name = "in_creation")
    Boolean inCreation;

    @ManyToMany
    @JoinTable(
            joinColumns = @JoinColumn(name = "timetable_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id"),
            name = "users_timetable"
    )
    List<User> users;

    // todo удалить этот метод, заменен на метод репозитория TimetableRepository
//    public void addUser(User user) {
//        if (users == null) {
//            users = new ArrayList<>();
//        }
//        users.add(user);
//    }

}
