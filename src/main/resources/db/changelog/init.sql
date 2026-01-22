-- Таблица user_details (должна быть создана первой, так как на нее ссылаются)
CREATE TABLE IF NOT EXISTS user_details (
                              id UUID PRIMARY KEY,
                              username VARCHAR(255),
                              first_name VARCHAR(255),
                              last_name VARCHAR(255),
                              registered_at TIMESTAMP,
                              now_updating_timetable VARCHAR(255)
);

-- Таблица users (ссылается на user_details)
CREATE TABLE IF NOT EXISTS users (
                       id BIGINT PRIMARY KEY,
                       token VARCHAR(255) UNIQUE,
                       role VARCHAR(50),
                       action VARCHAR(50),
                       user_details_id UUID UNIQUE,
                       CONSTRAINT fk_user_details FOREIGN KEY (user_details_id)
                           REFERENCES user_details(id) ON DELETE SET NULL
);

-- Таблица timetable
CREATE TABLE IF NOT EXISTS timetable (
                           id UUID PRIMARY KEY,
                           title VARCHAR(255),
                           description TEXT,
                           week_day VARCHAR(50),
                           hour INTEGER,
                           minute INTEGER,
                           in_creation BOOLEAN
);

-- Таблица tasks
CREATE TABLE IF NOT EXISTS tasks (
                       id UUID PRIMARY KEY,
                       title VARCHAR(255),
                       text_content TEXT,
                       actual_message_id INTEGER
);

-- Таблица связей many-to-many для teachers/students
CREATE TABLE IF NOT EXISTS relationships (
                               teacher_id BIGINT NOT NULL,
                               student_id BIGINT NOT NULL,
                               PRIMARY KEY (teacher_id, student_id),
                               CONSTRAINT fk_relationships_teacher FOREIGN KEY (teacher_id)
                                   REFERENCES users(id) ON DELETE CASCADE,
                               CONSTRAINT fk_relationships_student FOREIGN KEY (student_id)
                                   REFERENCES users(id) ON DELETE CASCADE
);

-- Таблица связей many-to-many для users/timetable
CREATE TABLE IF NOT EXISTS users_timetable (
                                 timetable_id UUID NOT NULL,
                                 user_id BIGINT NOT NULL,
                                 PRIMARY KEY (timetable_id, user_id),
                                 CONSTRAINT fk_users_timetable_timetable FOREIGN KEY (timetable_id)
                                     REFERENCES timetable(id) ON DELETE CASCADE,
                                 CONSTRAINT fk_users_timetable_user FOREIGN KEY (user_id)
                                     REFERENCES users(id) ON DELETE CASCADE
);