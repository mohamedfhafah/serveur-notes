DROP TABLE IF EXISTS Marks;
DROP TABLE IF EXISTS Course;
DROP TABLE IF EXISTS Student;
DROP TABLE IF EXISTS Teacher;

CREATE TABLE Teacher (
    id INTEGER PRIMARY KEY,
    name VARCHAR(255),
    surname VARCHAR(255)
);

CREATE TABLE Student (
     id INTEGER PRIMARY KEY,
     name VARCHAR(255),
     surname VARCHAR(255)
);


CREATE TABLE Course (
    id INTEGER PRIMARY KEY,
    name VARCHAR(255),
    description VARCHAR(2000),
    credits INTEGER,
    formula VARCHAR(255),
    teacher_id INTEGER,
    FOREIGN KEY (teacher_id) REFERENCES Teacher(id)
);


CREATE TABLE Marks (
   student_id INTEGER,
   course_id INTEGER,
   mark_value DOUBLE,
   evaluation_type VARCHAR(255),
   PRIMARY KEY (student_id, course_id, evaluation_type),
   FOREIGN KEY (student_id) REFERENCES Student(id),
   FOREIGN KEY (course_id) REFERENCES Course(id)
);