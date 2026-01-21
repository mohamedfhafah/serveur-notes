DROP TABLE Marks;

CREATE TABLE Marks (
       student_id INTEGER,
       course_id INTEGER,
       evaluation_type VARCHAR(255),
       mark_value DOUBLE,
       PRIMARY KEY (student_id, course_id, evaluation_type),
       FOREIGN KEY (student_id) REFERENCES Student(id) ON DELETE CASCADE,
       FOREIGN KEY (course_id) REFERENCES Course(id) ON DELETE CASCADE
);