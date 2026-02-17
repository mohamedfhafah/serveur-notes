package fr.univ_amu.fr.formation.m1info.gla.service;

import fr.univ_amu.fr.formation.m1info.gla.data.dto.TeacherDTO;
import fr.univ_amu.fr.formation.m1info.gla.storage.DAO;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 * Service for teacher-related business logic.
 */
public class TeacherService {
  private final DAO<Integer, TeacherDTO> teacherDAO;

  /**
   * Creates the service.
   *
   * @param teacherDAO teacher DAO
   */
  public TeacherService(DAO<Integer, TeacherDTO> teacherDAO) {
    this.teacherDAO = teacherDAO;
  }

  /**
   * Returns all teachers.
   *
   * @return list of all teachers
   */
  public List<TeacherDTO> getAllTeachers() {
    return teacherDAO.getAll();
  }

  /**
   * Finds teachers by name and/or surname.
   *
   * @param name teacher name (empty string matches all)
   * @param surname teacher surname (empty string matches all)
   * @return matching teachers
   */
  public List<TeacherDTO> findTeachers(String name, String surname) {
    String safeName = name != null ? name : "";
    String safeSurname = surname != null ? surname : "";

    return teacherDAO.getAll().stream()
        .filter(t -> t.name().contains(safeName) && t.surname().contains(safeSurname))
        .toList();
  }

  /**
   * Gets a teacher by ID.
   *
   * @param id teacher ID
   * @return teacher if found
   */
  public Optional<TeacherDTO> getTeacherById(int id) {
    return teacherDAO.get(id);
  }

  /**
   * Adds a new teacher.
   *
   * @param teacher teacher to add
   * @return persisted teacher with ID
   */
  public TeacherDTO addTeacher(TeacherDTO teacher) {
    try {
      Integer newId = teacherDAO.create(teacher);
      return teacherDAO.get(newId).orElseThrow();
    } catch (SQLException e) {
      throw new IllegalStateException("Error when creating teacher", e);
    }
  }

  /**
   * Updates an existing teacher.
   *
   * @param teacher teacher to update
   */
  public TeacherDTO updateTeacher(TeacherDTO teacher) {
    teacherDAO.update(teacher);
    return teacherDAO.get(teacher.id()).orElseThrow();
  }

  /**
   * Deletes a teacher by ID.
   *
   * @param id teacher ID
   */
  public void deleteTeacher(int id) {
    teacherDAO.get(id).ifPresent(teacherDAO::delete);
  }

  /**
   * Deletes a teacher by id using an expected version.
   *
   * @param id teacher id
   * @param expectedVersion expected optimistic-lock version
   */
  public void deleteTeacher(int id, long expectedVersion) {
    TeacherDTO teacher = teacherDAO.get(id)
        .orElseThrow(() -> new IllegalArgumentException("Teacher not found: " + id));
    teacherDAO.delete(teacher.withVersion(expectedVersion));
  }
}
