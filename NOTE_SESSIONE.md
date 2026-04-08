Riprendo un progetto in corso. Contesto:

APP:
- Nome: JewelProV3 — app Android nativa per gioielleria
- Package: com.luigi.jewelprov3
- Stack: Kotlin 1.9+, Jetpack Compose, MVVM, Room, DataStore
- Min SDK: API 26 | Target: Samsung Tab A6
- Lingua UI: italiano | Codice e commenti: inglese
- Modalità: 100% offline, nessun permesso di rete

AMBIENTE:
- Android Studio Panda (ultima versione)
- VS Code con Gemini Code Assist + Claude estensione
- Cartella di lavoro: C:\03_AI_SENDBOX\APK Negozio\JOP_V3
- Git inizializzato, repository GitHub privato: Lamos78/JOP_V3

RIFERIMENTO:
- Il file JEWELRY_OS_PRO_V3_SYSTEM_PROMPT.md nella cartella JOP_V3 
  è l'unica fonte di verità per architettura, logiche e UI.
  Allegalo sempre come contesto prima di rispondere.

STATO ATTUALE:
- Progetto Android creato, Gradle sync verde ✅
- Gemini ha generato i file .kt skeleton ma li ha posizionati 
  nella root di JOP_V3 invece che in 
  app/src/main/java/com/luigi/jewelprov3/

PROBLEMA DA RISOLVERE:
Spostare o ricreare i file .kt nella struttura corretta secondo 
la Sezione 1 del system prompt, mantenendo la gerarchia:
data/ → domain/ → ui/ → util/
Nessuna logica ancora, solo package declaration + TODO comments.

REGOLE SEMPRE ATTIVE:
- Il cliente non vede mai costi interni, cipher, o margini
- Nessuna chiamata di rete in nessun caso
- Ottimizzare per hardware datato (Tab A6)
- Prima di scrivere codice: conferma la struttura e segnala ambiguità