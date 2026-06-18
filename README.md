Gestionnaire de Notes — Android
Application Android de gestion de notes personnelles développée en Java.
Fonctionnalités

Créer une note avec titre, contenu et couleur
Modifier une note existante
Supprimer une note
Mettre une note en favori / retirer des favoris (double clic)
Filtrer les notes favorites
Rechercher une note par titre
Trier les notes par date ou par titre
Partager une note
Persistance locale des données (conservées après fermeture)

Technologies

Java
Android SDK (minSdk 24, targetSdk 36)
androidx.recyclerview, ConstraintLayout, Material Components
Gson (persistance locale JSON)

Structure du projet
app/src/main/java/com/example/projet_devmobile/
├── MainActivity.java               # Liste des notes
├── NoteEditActivity.java           # Création / modification
├── adapter/NoteAdapter.java        # Adaptateur RecyclerView
├── model/Note.java                 # Modèle de données
├── repository/NoteRepository.java  # Lecture/écriture locale
└── util/NoteUtils.java             # Utilitaires (couleurs, dates)
Lancer le projet

Cloner le dépôt
Ouvrir dans Android Studio
Synchroniser Gradle (File → Sync Project with Gradle Files)
Lancer sur un émulateur ou appareil Android (API 24+)

Groupe 8
CISSE Daouda 
KA Sokhna Aicha
NDIAYE Mansour
DIOP Ken Beuguoul
LEYE Vieux Dame
DIAW Mouhamdou Makhtar

Examen TP Intro Android 2026 — A.NDIAYE / A.KANOUTE / F.NGOM
