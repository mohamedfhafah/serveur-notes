@import fr.univ_amu.fr.formation.m1info.gla.data.dto.CourseDTO
@import fr.univ_amu.fr.formation.m1info.gla.data.dto.StudentDTO
@import java.util.List

@param CourseDTO course
@param List<StudentDTO> listStudents

<html>

<head><title>Interface de saisie des notes : ${course.name()}</title></head>
<meta http-equiv="Content-Type"
      content="text/html; charset=utf-8">
<body>

    <h1>Saisie des notes pour : ${course.name()}</h1>
    <p><em>${course.description()}</em></p>

    <form method="post" action="/marks/submit">
        <input type="hidden" name="courseId" value="${course.id()}">

        <div>
            <label for="examName"><strong>Nom de l'épreuve :</strong></label>
            <input type="text" id="examName" name="examName" placeholder="ex: CC1, Projet, ET..." required>
        </div>

        <table>
            <thead>
                <tr>
                    <th>Nom</th>
                    <th>Prénom</th>
                    <th>Note / 20</th>
                </tr>
            </thead>
            <tbody>
                @for(StudentDTO student : listStudents)
                    <tr>
                        <td>${student.name()}</td>
                        <td>${student.surname()}</td>
                        <td>
                            <input type="number" name="student_${student.id()}"
                                   step="0.25" min="0" max="20" placeholder="Non noté">
                        </td>
                    </tr>
                @endfor
            </tbody>
        </table>

        <button type="submit" class="submit-btn">Enregistrer les notes</button>
    </form>

    <p><a href="/">Retour à l'accueil</a></p>
</body>

</html>