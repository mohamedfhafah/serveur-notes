package fr.univ_amu.fr.formation.m1info.gla.data;

import fr.univ_amu.fr.formation.m1info.gla.data.dto.CourseDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.StudentDTO;
import fr.univ_amu.fr.formation.m1info.gla.data.dto.TeacherDTO;
import fr.univ_amu.fr.formation.m1info.gla.storage.DAO;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;

public class DataPopulator {
    private final DAO<Integer, TeacherDTO> teacherDAO;
    private final DAO<Integer, CourseDTO> courseDAO;
    private final DAO<Integer, StudentDTO> studentDAO;

    public DataPopulator(DAO<Integer, TeacherDTO> teacherDAO,
                         DAO<Integer, CourseDTO> courseDAO,
                         DAO<Integer, StudentDTO> studentDAO) {
        this.teacherDAO = teacherDAO;
        this.courseDAO = courseDAO;
        this.studentDAO = studentDAO;
    }

    public void populate() throws SQLException {
        TeacherDTO t1 = new TeacherDTO(0, "Lacroix", "Albert", "albert.lacroix@univ-amu.fr", "Informatique");
        TeacherDTO t2 = new TeacherDTO(1, "Harry", "Berthe", "berthe.harry@univ-amu.fr", "Mathématiques");
        TeacherDTO t3 = new TeacherDTO(2, "Oye", "Hildegarde", "hildegarde.oye@univ-amu.fr", "Informatique");
        teacherDAO.create(t1);
        teacherDAO.create(t2);
        teacherDAO.create(t3);

        CourseDTO c1 = new CourseDTO(0, "Programmation 1", "Base de la programmation", 6,
                "max(ET; 0.5*ET + 0.5*CC)", 0);
        CourseDTO c2 = new CourseDTO(1, "Programmation Unix", "Introduction à POSIX", 3,
                "max(ET; 0.8*ET + 0.2*TP)", 1);
        CourseDTO c3 = new CourseDTO(2, "Anglais", "Anglais scientifique", 3,
                "max(ET; 0.1*ET + 0.9*CC)", 2);
        courseDAO.create(c1);
        courseDAO.create(c2);
        courseDAO.create(c3);

        StudentDTO s1 = new StudentDTO(0, "Bidauchon", "Raymond", List.of(0, 1),
                Map.of(0, Map.of("ET", 10.0, "CC", 15.0),
                        1, Map.of("ET", 8.0, "TP", 12.0)));
        StudentDTO s2 = new StudentDTO(0, "Unel", "Sylvie", List.of(0, 2),
                Map.of(0, Map.of("ET", 14.0, "CC", 18.0),
                        2, Map.of("ET", 2.0, "CC", 8.0)));
        studentDAO.create(s1);
        studentDAO.create(s2);
    }
}