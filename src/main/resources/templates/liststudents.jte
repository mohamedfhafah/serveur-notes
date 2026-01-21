@import fr.univ_amu.fr.formation.m1info.gla.data.dto.StudentDTO
@import java.util.List

@param List<StudentDTO> listStudents

<!DOCTYPE html>
<html lang="fr">
<head><title>Résultats de la recherche</title>
    <meta charset="UTF-8">
</head>
<body>

<ul>
    @for(var student : listStudents)
        <li><a href="/student/show?id=${student.id()}">${student.name()} ${student.surname()}</a></li>
    @endfor
</ul>

</body>
</html>