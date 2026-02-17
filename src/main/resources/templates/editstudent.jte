@import fr.univ_amu.fr.formation.m1info.gla.data.dto.StudentDTO
@import fr.univ_amu.fr.formation.m1info.gla.data.dto.CourseDTO
@import java.util.List

@param StudentDTO student
@param List<CourseDTO> allCourses

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Modifier ${student.name()} ${student.surname()} - AMU Notes</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Playfair+Display:wght@400;600;700&family=Source+Sans+3:wght@400;500;600;700&display=swap" rel="stylesheet">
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
                <div class="card animate-fade-in-up">
                    <div class="card-header">
                        <h2>
                            <svg width="22" height="22" viewBox="0 0 24 24" fill="currentColor">
                                <path d="M3 17.25V21h3.75L17.81 9.94l-3.75-3.75L3 17.25zM20.71 7.04c.39-.39.39-1.02 0-1.41l-2.34-2.34c-.39-.39-1.02-.39-1.41 0l-1.83 1.83 3.75 3.75 1.83-1.83z"/>
                            </svg>
                            Modifier l'Étudiant
                        </h2>
                    </div>
                    <div class="card-body">
                        <!-- Student Info Badge -->
                        <div class="alert alert-info mb-4">
                            <svg width="20" height="20" viewBox="0 0 24 24" fill="currentColor">
                                <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm1 15h-2v-6h2v6zm0-8h-2V7h2v2z"/>
                            </svg>
                            <span>Modification de l'étudiant <strong>${student.name()} ${student.surname()}</strong> (ID: ${student.id()})</span>
                        </div>

                        <form method="post" action="/student/update">
                            <input type="hidden" name="id" value="${student.id()}" />
                            <input type="hidden" name="version" value="${student.version()}" />

                            <!-- Informations personnelles -->
                            <div class="form-row mb-3">
                                <div class="form-group">
                                    <label for="name" class="form-label">
                                        <svg width="16" height="16" viewBox="0 0 24 24" fill="currentColor" style="vertical-align: middle; margin-right: 4px;">
                                            <path d="M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4z"/>
                                        </svg>
                                        Nom <span style="color: var(--color-danger);">*</span>
                                    </label>
                                    <input type="text"
                                           id="name"
                                           name="name"
                                           class="form-input"
                                           value="${student.name()}"
                                           required
                                           autofocus />
                                </div>

                                <div class="form-group">
                                    <label for="surname" class="form-label">
                                        <svg width="16" height="16" viewBox="0 0 24 24" fill="currentColor" style="vertical-align: middle; margin-right: 4px;">
                                            <path d="M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4z"/>
                                        </svg>
                                        Prénom <span style="color: var(--color-danger);">*</span>
                                    </label>
                                    <input type="text"
                                           id="surname"
                                           name="surname"
                                           class="form-input"
                                           value="${student.surname()}"
                                           required />
                                </div>
                            </div>

                            <!-- Cours -->
                            <div class="form-group">
                                <label class="form-label">
                                    <svg width="16" height="16" viewBox="0 0 24 24" fill="currentColor" style="vertical-align: middle; margin-right: 4px;">
                                        <path d="M18 2H6c-1.1 0-2 .9-2 2v16c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V4c0-1.1-.9-2-2-2zM6 4h5v8l-2.5-1.5L6 12V4z"/>
                                    </svg>
                                    Cours inscrits
                                </label>
                                <div style="background: var(--bg-primary); border: 2px solid var(--border-color); border-radius: var(--border-radius); padding: var(--space-lg); max-height: 250px; overflow-y: auto;">
                                    @if(allCourses.isEmpty())
                                        <p class="text-muted" style="margin: 0;">Aucun cours disponible</p>
                                    @else
                                        @for(var course : allCourses)
                                            !{var isEnrolled = student.courses().contains(course.id());}
                                            <label style="display: flex; align-items: center; padding: var(--space-sm); margin-bottom: var(--space-sm); background: white; border-radius: var(--border-radius); cursor: pointer; transition: var(--transition-fast);"
                                                   onmouseover="this.style.backgroundColor='var(--bg-primary)'"
                                                   onmouseout="this.style.backgroundColor='white'">
                                                <input type="checkbox"
                                                       name="courseIds"
                                                       value="${course.id()}"
                                                       checked="${isEnrolled}"
                                                       style="margin-right: var(--space-md); width: 18px; height: 18px; cursor: pointer;" />
                                                <div style="flex: 1;">
                                                    <strong>${course.name()}</strong>
                                                    <span class="badge badge-primary" style="margin-left: 8px;">${course.credits()} ECTS</span>
                                                    <p class="text-muted" style="font-size: 0.85rem; margin: 0.25rem 0 0 0;">${course.description()}</p>
                                                </div>
                                            </label>
                                        @endfor
                                    @endif
                                </div>
                            </div>

                            <!-- Actions -->
                            <div class="d-flex justify-between align-center mt-4">
                                <div class="d-flex gap-2">
                                    <a href="/findstudent.html" class="btn btn-secondary">
                                        <svg width="18" height="18" viewBox="0 0 24 24" fill="currentColor">
                                            <path d="M20 11H7.83l5.59-5.59L12 4l-8 8 8 8 1.41-1.41L7.83 13H20v-2z"/>
                                        </svg>
                                        Annuler
                                    </a>
                                    <button type="button"
                                            class="btn btn-danger"
                                            onclick="if(confirm('Êtes-vous sûr de vouloir supprimer cet étudiant ? Cette action est irréversible.')) { document.getElementById('deleteForm').submit(); }">
                                        <svg width="18" height="18" viewBox="0 0 24 24" fill="currentColor">
                                            <path d="M6 19c0 1.1.9 2 2 2h8c1.1 0 2-.9 2-2V7H6v12zM19 4h-3.5l-1-1h-5l-1 1H5v2h14V4z"/>
                                        </svg>
                                        Supprimer
                                    </button>
                                </div>
                                <button type="submit" class="btn btn-success btn-lg">
                                    <svg width="20" height="20" viewBox="0 0 24 24" fill="currentColor">
                                        <path d="M17 3H5c-1.11 0-2 .9-2 2v14c0 1.1.89 2 2 2h14c1.1 0 2-.9 2-2V7l-4-4zm-5 16c-1.66 0-3-1.34-3-3s1.34-3 3-3 3 1.34 3 3-1.34 3-3 3zm3-10H5V5h10v4z"/>
                                    </svg>
                                    Enregistrer les modifications
                                </button>
                            </div>
                        </form>

                        <!-- Hidden delete form -->
                        <form id="deleteForm" method="post" action="/student/delete" style="display: none;">
                            <input type="hidden" name="id" value="${student.id()}" />
                        </form>
                    </div>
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
