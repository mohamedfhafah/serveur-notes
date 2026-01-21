@import fr.univ_amu.fr.formation.m1info.gla.data.dto.CourseDTO
@import java.util.List

@param List<CourseDTO> listCourses

<!DOCTYPE html>
<html lang="fr">
<head><title>Résultats de la recherche</title>
    <meta charset="UTF-8">
</head>
<body>

<ul>
    @for(var course : listCourses)
        <li><a href="/course/show?id=${course.id()}">${course.name()} </a></li>
    @endfor
</ul>

</body>
</html>