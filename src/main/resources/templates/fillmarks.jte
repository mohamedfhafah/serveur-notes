@import fr.univ_amu.fr.formation.m1info.gla.data.dto.CourseDTO
@import fr.univ_amu.fr.formation.m1info.gla.data.dto.StudentDTO
@import java.util.List
@import java.util.Set

@param CourseDTO course
@param List<StudentDTO> students
@param Set<String> gradeNames

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Saisie des Notes - ${course.name()} - AMU Notes</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Playfair+Display:wght@400;600;700&family=Source+Sans+3:wght@400;500;600;700&family=JetBrains+Mono:wght@400;600&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="/css/style.css">
    <style>
        .grade-cell {
            min-width: 100px;
        }
        .grade-input {
            width: 80px;
            text-align: center;
            font-family: var(--font-mono);
            font-weight: 600;
        }
        .grade-input:focus {
            border-color: var(--color-accent);
            box-shadow: 0 0 0 3px rgba(230, 126, 34, 0.2);
        }
        .student-name {
            font-weight: 600;
            white-space: nowrap;
        }
        .formula-badge {
            display: inline-block;
            background: linear-gradient(135deg, #f1f5f9 0%, #e2e8f0 100%);
            padding: 8px 16px;
            border-radius: 8px;
            font-family: var(--font-mono);
            font-size: 0.9rem;
            color: var(--color-primary);
            border: 1px solid var(--border-color);
        }
        .save-indicator {
            display: none;
            align-items: center;
            gap: 8px;
            color: var(--color-success);
            font-size: 0.9rem;
        }
        .save-indicator.show {
            display: flex;
        }
    </style>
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
                        <a href="/findstudent.html" class="nav-link">
                            <svg width="18" height="18" viewBox="0 0 24 24" fill="currentColor">
                                <path d="M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z"/>
                            </svg>
                            Étudiants
                        </a>
                        <a href="/findcourse.html" class="nav-link active">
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
                <!-- Course Info Card -->
                <div class="card animate-fade-in-up mb-4">
                    <div class="card-header">
                        <h2>
                            <svg width="22" height="22" viewBox="0 0 24 24" fill="currentColor">
                                <path d="M3 17.25V21h3.75L17.81 9.94l-3.75-3.75L3 17.25zM20.71 7.04c.39-.39.39-1.02 0-1.41l-2.34-2.34c-.39-.39-1.02-.39-1.41 0l-1.83 1.83 3.75 3.75 1.83-1.83z"/>
                            </svg>
                            Saisie des Notes
                        </h2>
                    </div>
                    <div class="card-body">
                        <div class="d-flex align-center gap-3 mb-3">
                            <div class="feature-icon" style="width: 70px; height: 70px; margin-bottom: 0; background: linear-gradient(135deg, var(--color-accent) 0%, var(--color-accent-light) 100%);">
                                <svg viewBox="0 0 24 24" fill="currentColor" style="width: 35px; height: 35px;">
                                    <path d="M18 2H6c-1.1 0-2 .9-2 2v16c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V4c0-1.1-.9-2-2-2zM6 4h5v8l-2.5-1.5L6 12V4z"/>
                                </svg>
                            </div>
                            <div>
                                <h3 style="margin-bottom: 0.25rem;">${course.name()}</h3>
                                <p class="text-muted mb-1">${course.description()}</p>
                                <div class="d-flex gap-2 align-center">
                                    <span class="badge badge-primary">${course.credits()} ECTS</span>
                                    <span class="badge badge-success">${students.size()} étudiants</span>
                                </div>
                            </div>
                        </div>
                        <div class="mt-3">
                            <p class="text-muted mb-1" style="font-size: 0.85rem;"><strong>Formule de calcul:</strong></p>
                            <span class="formula-badge">${course.formula()}</span>
                        </div>
                    </div>
                </div>

                <!-- Grades Form -->
                @if(students.isEmpty())
                    <div class="card">
                        <div class="card-body">
                            <div class="empty-state">
                                <div class="empty-state-icon">
                                    <svg viewBox="0 0 24 24" fill="currentColor">
                                        <path d="M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z"/>
                                    </svg>
                                </div>
                                <h3>Aucun étudiant inscrit</h3>
                                <p>Il n'y a pas encore d'étudiants inscrits à ce cours.</p>
                            </div>
                        </div>
                    </div>
                @else
                    <div class="card animate-fade-in-up">
                        <div class="card-body">
                            <form method="post" action="/course/savemarks" id="gradesForm">
                                <input type="hidden" name="courseId" value="${course.id()}" />

                                <div class="alert alert-info mb-3">
                                    <svg width="20" height="20" viewBox="0 0 24 24" fill="currentColor">
                                        <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm1 15h-2v-6h2v6zm0-8h-2V7h2v2z"/>
                                    </svg>
                                    <span>Saisissez les notes pour chaque évaluation. Les notes doivent être comprises entre 0 et 20.</span>
                                </div>

                                <div class="table-wrapper">
                                    <table class="table">
                                        <thead>
                                            <tr>
                                                <th>Étudiant</th>
                                                @for(var gradeName : gradeNames)
                                                    <th class="text-center">${gradeName}</th>
                                                @endfor
                                            </tr>
                                        </thead>
                                        <tbody>
                                            @for(var student : students)
                                                <tr>
                                                    <td class="student-name">
                                                        <div class="d-flex align-center gap-2">
                                                            <div style="width: 32px; height: 32px; background: var(--color-primary); border-radius: 50%; display: flex; align-items: center; justify-content: center; color: white; font-size: 0.8rem; font-weight: 600;">
                                                                ${student.name().substring(0, 1)}${student.surname().substring(0, 1)}
                                                            </div>
                                                            ${student.name()} ${student.surname()}
                                                        </div>
                                                    </td>
                                                    @for(var gradeName : gradeNames)
                                                        <td class="grade-cell text-center">
                                                            !{var existingMark = student.marks().containsKey(course.id()) && student.marks().get(course.id()).containsKey(gradeName) ? student.marks().get(course.id()).get(gradeName) : null;}
                                                            <input type="number"
                                                                   name="grade_${student.id()}_${gradeName}"
                                                                   class="form-input grade-input"
                                                                   min="0"
                                                                   max="20"
                                                                   step="0.25"
                                                                   value="${existingMark != null ? String.format("%.2f", existingMark) : ""}"
                                                                   placeholder="--" />
                                                        </td>
                                                    @endfor
                                                </tr>
                                            @endfor
                                        </tbody>
                                    </table>
                                </div>

                                <div class="d-flex justify-between align-center mt-4">
                                    <div class="save-indicator" id="saveIndicator">
                                        <svg width="20" height="20" viewBox="0 0 24 24" fill="currentColor">
                                            <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"/>
                                        </svg>
                                        Notes enregistrées avec succès!
                                    </div>
                                    <button type="submit" class="btn btn-success btn-lg">
                                        <svg width="20" height="20" viewBox="0 0 24 24" fill="currentColor">
                                            <path d="M17 3H5c-1.11 0-2 .9-2 2v14c0 1.1.89 2 2 2h14c1.1 0 2-.9 2-2V7l-4-4zm-5 16c-1.66 0-3-1.34-3-3s1.34-3 3-3 3 1.34 3 3-1.34 3-3 3zm3-10H5V5h10v4z"/>
                                        </svg>
                                        Enregistrer les notes
                                    </button>
                                </div>
                            </form>
                        </div>
                    </div>
                @endif

                <!-- Actions -->
                <div class="d-flex justify-between align-center mt-4">
                    <a href="/findcourse.html" class="btn btn-secondary">
                        <svg width="18" height="18" viewBox="0 0 24 24" fill="currentColor">
                            <path d="M20 11H7.83l5.59-5.59L12 4l-8 8 8 8 1.41-1.41L7.83 13H20v-2z"/>
                        </svg>
                        Rechercher un autre cours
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

    <script>
        // Simple validation and UX improvements
        document.querySelectorAll('.grade-input').forEach(input => {
            input.addEventListener('change', function() {
                const value = parseFloat(this.value);
                if (value < 0) this.value = 0;
                if (value > 20) this.value = 20;

                // Visual feedback
                this.style.borderColor = value >= 10 ? '#27ae60' : value >= 8 ? '#e67e22' : '#e74c3c';
            });
        });
    </script>
</body>
</html>