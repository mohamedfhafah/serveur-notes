@import java.lang.String

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Serveur de Notes</title>
    <style>
        body {
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            margin: 0;
            padding: 0;
            display: flex;
            justify-content: center;
            align-items: center;
            height: 100vh;
            background-color: #f0f2f5;
        }
        .container {
            text-align: center;
            background: white;
            padding: 40px;
            border-radius: 12px;
            box-shadow: 0 4px 6px rgba(0,0,0,0.1);
            max-width: 500px;
            width: 90%;
        }
        h1 {
            color: #1a73e8;
            margin-bottom: 30px;
        }
        .menu {
            list-style: none;
            padding: 0;
        }
        .menu li {
            margin: 15px 0;
        }
        .btn {
            display: inline-block;
            text-decoration: none;
            background-color: #1a73e8;
            color: white;
            padding: 12px 24px;
            border-radius: 6px;
            font-weight: 500;
            transition: background-color 0.2s;
            width: 80%;
        }
        .btn:hover {
            background-color: #1557b0;
        }
    </style>
</head>
<body>
    <div class="container">
        <h1>🎓 Serveur de Notes</h1>
        <ul class="menu">
            <li>
                <form action="/student/find" method="post">
                    <button type="submit" class="btn">👥 Liste des Étudiants</button>
                    <input type="hidden" name="name" value="">
                    <input type="hidden" name="surname" value="">
                </form>
            </li>
            <li>
                 <form action="/course/find" method="post">
                    <button type="submit" class="btn">📚 Liste des Cours</button>
                    <input type="hidden" name="name" value="">
                </form>
            </li>
        </ul>
    </div>
</body>
</html>
