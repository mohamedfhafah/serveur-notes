CREATE TABLE StudentCourse (
    student_id INTEGER NOT NULL,
    course_id INTEGER NOT NULL,
    PRIMARY KEY (student_id, course_id),
    FOREIGN KEY (student_id) REFERENCES Student(id) ON DELETE CASCADE,
    FOREIGN KEY (course_id) REFERENCES Course(id) ON DELETE CASCADE
);

INSERT INTO StudentCourse (student_id, course_id)
SELECT DISTINCT student_id, course_id
FROM Marks;
