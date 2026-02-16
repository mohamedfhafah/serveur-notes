package fr.univ_amu.fr.formation.m1info.gla.model;

/**
 * A classical teacher
 */
public class Teacher {

    /**
     * The identifier of the teacher
     */
    private int id;

    /**
     * The name of the teacher
     */
    private final String name;

    /**
     * The surname of the teacher
     */
    private final String surname;

    /**
     * The email of the teacher
     */
    private final String email;

    /**
     * The department of the teacher
     */
    private final String department;

    /**
     * Constructor
     * @param id the identifier of the teacher
     * @param name the name of the teacher
     * @param surname the surname of the teacher
     * @param email the email of the teacher
     * @param department the department of the teacher
     */
    public Teacher(int id, String name, String surname, String email, String department) {
        this.id = id;
        this.name = name;
        this.surname = surname;
        this.email = email;
        this.department = department;
    }

    /**
     * Constructor without email and department (for backward compatibility)
     * @param id the identifier of the teacher
     * @param name the name of the teacher
     * @param surname the surname of the teacher
     */
    public Teacher(int id, String name, String surname) {
        this(id, name, surname, "", "");
    }

    /**
     * Get the identifier of the teacher
     * @return the id of the teacher
     */
    public int getId() {
        return id;
    }

    /**
     * Set the teacher identifier (if as -1)
     * @param id the identifier of the teacher
     */
    public void setId(int id) {
        if (this.id == -1) {
            this.id = id;
        }
        else {
            throw new IllegalIdSettingException("Teacher id already set");
        }
    }

    /**
     * Get the name of the teacher
     * @return the name
     */
    public String getName() {
        return name;
    }

    /**
     * Get the surname of the teacher
     * @return the surname
     */
    public String getSurname() {
        return surname;
    }

    /**
     * Get the email of the teacher
     * @return the email
     */
    public String getEmail() {
        return email;
    }

    /**
     * Get the department of the teacher
     * @return the department
     */
    public String getDepartment() {
        return department;
    }
}