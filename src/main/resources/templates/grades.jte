@import fr.univ_amu.fr.formation.m1info.gla.data.dto.GradeDTO
@import fr.univ_amu.fr.formation.m1info.gla.data.dto.StudentDTO

@param StudentDTO student
@param GradeDTO grades

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Notes de ${student.surname()} ${student.name()} - AMU Notes</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Playfair+Display:wght@400;600;700&family=Source+Sans+3:wght@400;500;600;700&family=JetBrains+Mono:wght@400;600&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="/css/style.css">
</head>
<body>
    <div class="page-wrapper">
        <!-- Header -->
        <header class="header">
            <div class="container">
                <div class="header-content">
                    <div class="logo">
                        <div class="logo-icon">
                            <svg viewBox="0 0 24 24" fill="currentColor">
                                <path d="M12 3L1 9l4 2.18v6L12 21l7-3.82v-6l2-1.09V17h2V9L12 3zm6.82 6L12 12.72 5.18 9 12 5.28 18.82 9zM17 15.99l-5 2.73-5-2.73v-3.72L12 15l5-2.73v3.72z"/>
                            </svg>
                        </div>
                        <div class="logo-text">
                            <h1>AMU Notes</h1>
                            <span>Système de Gestion Académique</span>
                        </div>
                    </div>
                    <nav class="nav">
                        <a href="/" class="nav-link">
                            <svg width="18" height="18" viewBox="0 0 24 24" fill="currentColor">
                                <path d="M10 20v-6h4v6h5v-8h3L12 3 2 12h3v8z"/>
                            </svg>
                            Accueil
                        </a>
                        <a href="/findstudent.html" class="nav-link active">
                            <svg width="18" height="18" viewBox="0 0 24 24" fill="currentColor">
                                <path d="M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z"/>
                            </svg>
                            Étudiants
                        </a>
                        <a href="/findcourse.html" class="nav-link">
                            <svg width="18" height="18" viewBox="0 0 24 24" fill="currentColor">
                                <path d="M18 2H6c-1.1 0-2 .9-2 2v16c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V4c0-1.1-.9-2-2-2zM6 4h5v8l-2.5-1.5L6 12V4z"/>
                            </svg>
                            Cours
                        </a>
                    </nav>
                </div>
            </div>
        </header>

        <!-- Main Content -->
        <main class="main">
            <div class="container">
                <!-- Student Info Card -->
                <div class="card animate-fade-in-up mb-4">
                    <div class="card-header">
                        <h2>
                            <svg width="22" height="22" viewBox="0 0 24 24" fill="currentColor">
                                <path d="M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z"/>
                            </svg>
                            Bulletin de Notes
                        </h2>
                    </div>
                    <div class="card-body">
                        <div class="d-flex align-center gap-3 mb-3">
                            <div class="feature-icon" style="width: 70px; height: 70px; margin-bottom: 0;">
                                <svg viewBox="0 0 24 24" fill="currentColor" style="width: 35px; height: 35px;">
                                    <path d="M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z"/>
                                </svg>
                            </div>
                            <div>
                                <h3 style="margin-bottom: 0.25rem;">${student.surname()} ${student.name()}</h3>
                                <p class="text-muted mb-0">Étudiant ID: ${student.id()}</p>
                                <span class="badge badge-primary">${student.courses().size()} cours inscrits</span>
                            </div>
                        </div>
                    </div>
                </div>

                <!-- Grades Table -->
                @if(grades.grades().isEmpty())
                    <div class="card">
                        <div class="card-body">
                            <div class="empty-state">
                                <div class="empty-state-icon">
                                    <svg viewBox="0 0 24 24" fill="currentColor">
                                        <path d="M19 3H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2V5c0-1.1-.9-2-2-2zm-5 14H7v-2h7v2zm3-4H7v-2h10v2zm0-4H7V7h10v2z"/>
                                    </svg>
                                </div>
                                <h3>Aucune note disponible</h3>
                                <p>Les notes de cet étudiant n'ont pas encore été saisies.</p>
                            </div>
                        </div>
                    </div>
                @else
                    @for(var course_marks : grades.grades().entrySet())
                        <div class="card mb-3 animate-fade-in-up">
                            <div class="card-header">
                                <h2 style="font-size: 1.1rem;">
                                    <svg width="20" height="20" viewBox="0 0 24 24" fill="currentColor">
                                        <path d="M18 2H6c-1.1 0-2 .9-2 2v16c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V4c0-1.1-.9-2-2-2zM6 4h5v8l-2.5-1.5L6 12V4z"/>
                                    </svg>
                                    ${course_marks.getKey().name()}
                                </h2>
                            </div>
                            <div class="card-body">
                                <div class="table-wrapper">
                                    <table class="table">
                                        <thead>
                                            <tr>
                                                @for(var markName : student.marks().get(course_marks.getKey().id()).keySet())
                                                    <th>${markName}</th>
                                                @endfor
                                                <th style="background: #27ae60;">Note Finale</th>
                                            </tr>
                                        </thead>
                                        <tbody>
                                            <tr>
                                                @for(var mark : student.marks().get(course_marks.getKey().id()).values())
                                                    <td>
                                                        <span class="grade-display ${mark >= 14 ? "grade-excellent" : mark >= 10 ? "grade-good" : mark >= 8 ? "grade-average" : "grade-poor"}">
                                                            ${String.format("%.2f", mark)}
                                                        </span>
                                                    </td>
                                                @endfor
                                                <td>
                                                    <span class="grade-display ${course_marks.getValue() >= 14 ? "grade-excellent" : course_marks.getValue() >= 10 ? "grade-good" : course_marks.getValue() >= 8 ? "grade-average" : "grade-poor"}" style="font-size: 1.3rem;">
                                                        ${String.format("%.2f", course_marks.getValue())}
                                                    </span>
                                                    @if(course_marks.getValue() >= 10)
                                                        <span class="badge badge-success ml-1">Validé</span>
                                                    @else
                                                        <span class="badge badge-danger ml-1">Non validé</span>
                                                    @endif
                                                </td>
                                            </tr>
                                        </tbody>
                                    </table>
                                </div>
                                <p class="text-muted mt-2" style="font-size: 0.8rem;">
                                    <strong>Formule de calcul:</strong> <code style="background: #f1f5f9; padding: 2px 6px; border-radius: 4px;">${course_marks.getKey().formula()}</code>
                                </p>
                            </div>
                        </div>
                    @endfor
                @endif

                <!-- Actions -->
                <div class="d-flex justify-between align-center mt-4">
                    <a href="/findstudent.html" class="btn btn-secondary">
                        <svg width="18" height="18" viewBox="0 0 24 24" fill="currentColor">
                            <path d="M20 11H7.83l5.59-5.59L12 4l-8 8 8 8 1.41-1.41L7.83 13H20v-2z"/>
                        </svg>
                        Rechercher un autre étudiant
                    </a>
                    <a href="/" class="btn btn-primary">
                        <svg width="18" height="18" viewBox="0 0 24 24" fill="currentColor">
                            <path d="M10 20v-6h4v6h5v-8h3L12 3 2 12h3v8z"/>
                        </svg>
                        Retour à l'accueil
                    </a>
                </div>
            </div>
        </main>

        <!-- Footer -->
        <footer class="footer">
            <div class="container">
                <div class="footer-content">
                    <span>&copy; 2025 Aix-Marseille Université - Master Informatique</span>
                    <span>Génie Logiciel Avancé - TP</span>
                </div>
            </div>
        </footer>
    </div>
</body>
</html>