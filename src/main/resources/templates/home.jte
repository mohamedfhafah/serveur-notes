<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Accueil - AMU Notes</title>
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
                        <a href="/" class="nav-link active">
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
                        <a href="/findteacher.html" class="nav-link">
                            <svg width="18" height="18" viewBox="0 0 24 24" fill="currentColor">
                                <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm0 3c1.66 0 3 1.34 3 3s-1.34 3-3 3-3-1.34-3-3 1.34-3 3-3zm0 14.2c-2.5 0-4.71-1.28-6-3.22.03-1.99 4-3.08 6-3.08 1.99 0 5.97 1.09 6 3.08-1.29 1.94-3.5 3.22-6 3.22z"/>
                            </svg>
                            Enseignants
                        </a>
                    </nav>
                </div>
            </div>
        </header>

        <!-- Hero Section -->
        <section class="hero">
            <div class="container">
                <div class="hero-content">
                    <h1>Bienvenue sur AMU Notes</h1>
                    <p>Système de gestion des notes et évaluations pour Aix-Marseille Université</p>
                </div>
            </div>
        </section>

        <!-- Main Content -->
        <main class="main">
            <div class="container">
                <!-- Quick Actions -->
                <div class="grid grid-3 stagger">
                    <!-- Étudiants -->
                    <div class="feature-card">
                        <div class="feature-icon">
                            <svg viewBox="0 0 24 24" fill="currentColor">
                                <path d="M12 12c2.21 0 4-1.79 4-4s-1.79-4-4-4-4 1.79-4 4 1.79 4 4 4zm0 2c-2.67 0-8 1.34-8 4v2h16v-2c0-2.66-5.33-4-8-4z"/>
                            </svg>
                        </div>
                        <h3>Gestion des Étudiants</h3>
                        <p>Rechercher, ajouter et gérer les étudiants. Consulter leurs notes et résultats.</p>
                        <div class="d-flex gap-2" style="margin-top: auto;">
                            <form action="/student/find" method="post" style="flex: 1;">
                                <input type="hidden" name="name" value="">
                                <input type="hidden" name="surname" value="">
                                <button type="submit" class="btn btn-primary btn-block">
                                    <svg width="16" height="16" viewBox="0 0 24 24" fill="currentColor">
                                        <path d="M15.5 14h-.79l-.28-.27C15.41 12.59 16 11.11 16 9.5 16 5.91 13.09 3 9.5 3S3 5.91 3 9.5 5.91 16 9.5 16c1.61 0 3.09-.59 4.23-1.57l.27.28v.79l5 4.99L20.49 19l-4.99-5zm-6 0C7.01 14 5 11.99 5 9.5S7.01 5 9.5 5 14 7.01 14 9.5 11.99 14 9.5 14z"/>
                                    </svg>
                                    Voir tous
                                </button>
                            </form>
                            <a href="/student/add" class="btn btn-secondary" style="padding: var(--space-md);">
                                <svg width="16" height="16" viewBox="0 0 24 24" fill="currentColor">
                                    <path d="M19 13h-6v6h-2v-6H5v-2h6V5h2v6h6v2z"/>
                                </svg>
                            </a>
                        </div>
                    </div>

                    <!-- Cours -->
                    <div class="feature-card">
                        <div class="feature-icon" style="background: linear-gradient(135deg, var(--color-accent) 0%, var(--color-accent-light) 100%);">
                            <svg viewBox="0 0 24 24" fill="currentColor">
                                <path d="M18 2H6c-1.1 0-2 .9-2 2v16c0 1.1.9 2 2 2h12c1.1 0 2-.9 2-2V4c0-1.1-.9-2-2-2zM6 4h5v8l-2.5-1.5L6 12V4z"/>
                            </svg>
                        </div>
                        <h3>Gestion des Cours</h3>
                        <p>Gérer les cours, définir les formules de calcul et saisir les notes des évaluations.</p>
                        <div class="d-flex gap-2" style="margin-top: auto;">
                            <form action="/course/find" method="post" style="flex: 1;">
                                <input type="hidden" name="name" value="">
                                <button type="submit" class="btn btn-accent btn-block">
                                    <svg width="16" height="16" viewBox="0 0 24 24" fill="currentColor">
                                        <path d="M15.5 14h-.79l-.28-.27C15.41 12.59 16 11.11 16 9.5 16 5.91 13.09 3 9.5 3S3 5.91 3 9.5 5.91 16 9.5 16c1.61 0 3.09-.59 4.23-1.57l.27.28v.79l5 4.99L20.49 19l-4.99-5zm-6 0C7.01 14 5 11.99 5 9.5S7.01 5 9.5 5 14 7.01 14 9.5 11.99 14 9.5 14z"/>
                                    </svg>
                                    Voir tous
                                </button>
                            </form>
                            <a href="/course/add" class="btn btn-secondary" style="padding: var(--space-md);">
                                <svg width="16" height="16" viewBox="0 0 24 24" fill="currentColor">
                                    <path d="M19 13h-6v6h-2v-6H5v-2h6V5h2v6h6v2z"/>
                                </svg>
                            </a>
                        </div>
                    </div>

                    <!-- Enseignants -->
                    <div class="feature-card">
                        <div class="feature-icon" style="background: linear-gradient(135deg, var(--color-success) 0%, #2ecc71 100%);">
                            <svg viewBox="0 0 24 24" fill="currentColor">
                                <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm0 3c1.66 0 3 1.34 3 3s-1.34 3-3 3-3-1.34-3-3 1.34-3 3-3zm0 14.2c-2.5 0-4.71-1.28-6-3.22.03-1.99 4-3.08 6-3.08 1.99 0 5.97 1.09 6 3.08-1.29 1.94-3.5 3.22-6 3.22z"/>
                            </svg>
                        </div>
                        <h3>Gestion des Enseignants</h3>
                        <p>Administrer le corps enseignant et assigner les responsabilités de cours.</p>
                        <div class="d-flex gap-2" style="margin-top: auto;">
                            <form action="/teacher/find" method="post" style="flex: 1;">
                                <input type="hidden" name="name" value="">
                                <input type="hidden" name="surname" value="">
                                <button type="submit" class="btn btn-success btn-block">
                                    <svg width="16" height="16" viewBox="0 0 24 24" fill="currentColor">
                                        <path d="M15.5 14h-.79l-.28-.27C15.41 12.59 16 11.11 16 9.5 16 5.91 13.09 3 9.5 3S3 5.91 3 9.5 5.91 16 9.5 16c1.61 0 3.09-.59 4.23-1.57l.27.28v.79l5 4.99L20.49 19l-4.99-5zm-6 0C7.01 14 5 11.99 5 9.5S7.01 5 9.5 5 14 7.01 14 9.5 11.99 14 9.5 14z"/>
                                    </svg>
                                    Voir tous
                                </button>
                            </form>
                            <a href="/teacher/add" class="btn btn-secondary" style="padding: var(--space-md);">
                                <svg width="16" height="16" viewBox="0 0 24 24" fill="currentColor">
                                    <path d="M19 13h-6v6h-2v-6H5v-2h6V5h2v6h6v2z"/>
                                </svg>
                            </a>
                        </div>
                    </div>
                </div>

                <!-- Info Section -->
                <div class="card animate-fade-in-up" style="margin-top: var(--space-2xl);">
                    <div class="card-body text-center">
                        <h2 style="margin-bottom: var(--space-md);">À propos du système</h2>
                        <p style="max-width: 700px; margin: 0 auto;">
                            AMU Notes est un système de gestion académique développé pour faciliter 
                            le suivi des notes et des évaluations. Il permet aux enseignants de définir 
                            des formules de calcul personnalisées et de gérer efficacement les résultats 
                            des étudiants.
                        </p>
                        <div class="stats-grid" style="margin-top: var(--space-xl);">
                            <div class="stat-card">
                                <div class="stat-value">✓</div>
                                <div class="stat-label">Formules Personnalisées</div>
                            </div>
                            <div class="stat-card accent">
                                <div class="stat-value">✓</div>
                                <div class="stat-label">Calcul Automatique</div>
                            </div>
                            <div class="stat-card success">
                                <div class="stat-value">✓</div>
                                <div class="stat-label">Interface Moderne</div>
                            </div>
                        </div>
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