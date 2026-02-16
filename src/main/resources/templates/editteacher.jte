@import fr.univ_amu.fr.formation.m1info.gla.data.dto.TeacherDTO

@param TeacherDTO teacher

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Modifier ${teacher.name()} ${teacher.surname()} - AMU Notes</title>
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
                        <a href="/findstudent.html" class="nav-link">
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
                        <a href="/findteacher.html" class="nav-link active">
                            <svg width="18" height="18" viewBox="0 0 24 24" fill="currentColor">
                                <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm0 3c1.66 0 3 1.34 3 3s-1.34 3-3 3-3-1.34-3-3 1.34-3 3-3zm0 14.2c-2.5 0-4.71-1.28-6-3.22.03-1.99 4-3.08 6-3.08 1.99 0 5.97 1.09 6 3.08-1.29 1.94-3.5 3.22-6 3.22z"/>
                            </svg>
                            Enseignants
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
                            Modifier l'Enseignant
                        </h2>
                    </div>
                    <div class="card-body">
                        <!-- Teacher Info Badge -->
                        <div class="alert alert-info mb-4">
                            <svg width="20" height="20" viewBox="0 0 24 24" fill="currentColor">
                                <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm1 15h-2v-6h2v6zm0-8h-2V7h2v2z"/>
                            </svg>
                            <span>Modification de l'enseignant <strong>${teacher.name()} ${teacher.surname()}</strong> (ID: ${teacher.id()})</span>
                        </div>

                        <form method="post" action="/teacher/update">
                            <input type="hidden" name="id" value="${teacher.id()}" />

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
                                           value="${teacher.name()}"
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
                                           value="${teacher.surname()}"
                                           required />
                                </div>
                            </div>

                            <!-- Contact et département -->
                            <div class="form-row">
                                <div class="form-group">
                                    <label for="email" class="form-label">
                                        <svg width="16" height="16" viewBox="0 0 24 24" fill="currentColor" style="vertical-align: middle; margin-right: 4px;">
                                            <path d="M20 4H4c-1.1 0-1.99.9-1.99 2L2 18c0 1.1.9 2 2 2h16c1.1 0 2-.9 2-2V6c0-1.1-.9-2-2-2zm0 4l-8 5-8-5V6l8 5 8-5v2z"/>
                                        </svg>
                                        Email
                                    </label>
                                    <input type="email"
                                           id="email"
                                           name="email"
                                           class="form-input"
                                           value="${teacher.email() != null ? teacher.email() : ""}" />
                                </div>

                                <div class="form-group">
                                    <label for="department" class="form-label">
                                        <svg width="16" height="16" viewBox="0 0 24 24" fill="currentColor" style="vertical-align: middle; margin-right: 4px;">
                                            <path d="M12 7V3H2v18h20V7H12zM6 19H4v-2h2v2zm0-4H4v-2h2v2zm0-4H4V9h2v2zm0-4H4V5h2v2zm4 12H8v-2h2v2zm0-4H8v-2h2v2zm0-4H8V9h2v2zm0-4H8V5h2v2zm10 12h-8v-2h2v-2h-2v-2h2v-2h-2V9h8v10zm-2-8h-2v2h2v-2zm0 4h-2v2h2v-2z"/>
                                        </svg>
                                        Département
                                    </label>
                                    <input type="text"
                                           id="department"
                                           name="department"
                                           class="form-input"
                                           value="${teacher.department() != null ? teacher.department() : ""}" />
                                </div>
                            </div>

                            <!-- Actions -->
                            <div class="d-flex justify-between align-center mt-4">
                                <div class="d-flex gap-2">
                                    <a href="/findteacher.html" class="btn btn-secondary">
                                        <svg width="18" height="18" viewBox="0 0 24 24" fill="currentColor">
                                            <path d="M20 11H7.83l5.59-5.59L12 4l-8 8 8 8 1.41-1.41L7.83 13H20v-2z"/>
                                        </svg>
                                        Annuler
                                    </a>
                                    <button type="button"
                                            class="btn btn-danger"
                                            onclick="if(confirm('Êtes-vous sûr de vouloir supprimer cet enseignant ? Cette action est irréversible.')) { document.getElementById('deleteForm').submit(); }">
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
                        <form id="deleteForm" method="post" action="/teacher/delete" style="display: none;">
                            <input type="hidden" name="id" value="${teacher.id()}" />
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