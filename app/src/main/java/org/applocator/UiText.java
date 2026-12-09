package org.applocator;
import java.util.*;

/** Localized UI messages; never translate launcher labels or protocol constants. */
public final class UiText {
    private static final String[] LANGS={"it","en","fr","de","es","pt"};
    private static final Map<String,String[]> TEXT=new HashMap<>();
    private static volatile String mode="auto", systemLanguage=Locale.getDefault().getLanguage();
    private UiText(){}
    private static void put(String... values){TEXT.put(values[0],values);}
    static {
        put("\nAggiornato: ","\nUpdated: ","\nActualisé : ","\nAktualisiert: ","\nActualizado: ","\nAtualizado: ");
        put("Aggiorna indice", "Refresh index", "Actualiser l’index", "Index aktualisieren", "Actualizar índice", "Atualizar índice");
        put("Cerca anche parte del nome", "Search any part of the name", "Rechercher une partie du nom", "Nach einem Namensteil suchen", "Buscar parte del nombre", "Pesquisar parte do nome");
        put("Tutte le applicazioni", "All applications", "Toutes les applications", "Alle Apps", "Todas las aplicaciones", "Todas as aplicações");
        put("Dentro le cartelle", "Inside folders", "Dans les dossiers", "In Ordnern", "Dentro de carpetas", "Dentro de pastas");
        put("Fuori dalle cartelle", "Outside folders", "Hors des dossiers", "Außerhalb von Ordnern", "Fuera de carpetas", "Fora das pastas");
        put("Pacchetti con più icone", "Packages with multiple icons", "Paquets avec plusieurs icônes", "Pakete mit mehreren Symbolen", "Paquetes con varios iconos", "Pacotes com vários ícones");
        put("Non localizzate / non identificate", "Unlocated / unidentified", "Non localisées / non identifiées", "Nicht lokalisiert / identifiziert", "Sin localizar / identificar", "Não localizadas / identificadas");
        put("Elimina indice locale?", "Delete local index?", "Supprimer l’index local ?", "Lokalen Index löschen?", "¿Eliminar el índice local?", "Eliminar o índice local?");
        put("Verranno eliminati nomi e coordinate salvati da AppLocator.", "Names and coordinates saved by AppLocator will be deleted.", "Les noms et coordonnées enregistrés par AppLocator seront supprimés.", "Die von AppLocator gespeicherten Namen und Koordinaten werden gelöscht.", "Se eliminarán los nombres y coordenadas guardados por AppLocator.", "Os nomes e as coordenadas guardados pelo AppLocator serão eliminados.");
        put("Elimina", "Delete", "Supprimer", "Löschen", "Eliminar", "Eliminar");
        put("Annulla", "Cancel", "Annuler", "Abbrechen", "Cancelar", "Cancelar");
        put("0 risultati", "0 results", "0 résultats", "0 Ergebnisse", "0 resultados", "0 resultados");
        put("Indice eliminato. Premi Aggiorna indice.", "Index deleted. Press Refresh index.", "Index supprimé. Actualisez l’index.", "Index gelöscht. Bitte aktualisieren.", "Índice eliminado. Pulsa Actualizar índice.", "Índice eliminado. Prima Atualizar índice.");
        put("Premi Aggiorna indice per la scansione iniziale.", "Press Refresh index to perform the initial scan.", "Actualisez l’index pour lancer la première analyse.", "Index aktualisieren, um den ersten Scan zu starten.", "Pulsa Actualizar índice para iniciar el primer análisis.", "Prima Atualizar índice para iniciar a primeira análise.");
        put("Indice precedente: ultima scansione non confermata.\n", "Previous index: latest scan was not confirmed.\n", "Index précédent : dernière analyse non confirmée.\n", "Vorheriger Index: letzter Scan nicht bestätigt.\n", "Índice anterior: último análisis sin confirmar.\n", "Índice anterior: última análise não confirmada.\n");
        put("Indice non leggibile. Avvia una nuova scansione.", "Unable to read the index. Start a new scan.", "Index illisible. Lancez une nouvelle analyse.", "Index nicht lesbar. Neuen Scan starten.", "No se puede leer el índice. Inicia otro análisis.", "Não foi possível ler o índice. Inicie uma nova análise.");
        put("Accessibilità: informativa e consenso", "Accessibility: disclosure and consent", "Accessibilité : information et consentement", "Bedienungshilfen: Information und Einwilligung", "Accesibilidad: información y consentimiento", "Acessibilidade: informação e consentimento");
        put("AppLocator legge nomi, coordinate e cartelle della Home Motorola. Durante la scansione richiesta torna alla Home, scorre le pagine e apre e chiude le cartelle. Non sposta icone e non apre le applicazioni. L’indice è salvato solo nell’area privata del telefono, senza Internet o condivisione. Puoi eliminarlo tenendo premuto Aggiorna indice e puoi disattivare il servizio nelle impostazioni. Senza consenso la scansione non è disponibile.", "AppLocator reads names, coordinates and folders on the Motorola home screen. During a requested scan it returns to Home, scrolls pages and opens and closes folders. It does not move icons or open applications. The index is stored only in private device storage, without Internet access or sharing. You can delete it by long-pressing Refresh index and disable the service in Settings. Scanning is unavailable without consent.", "AppLocator lit les noms, coordonnées et dossiers de l’accueil Motorola. Lors d’une analyse demandée, il revient à l’accueil, fait défiler les pages et ouvre et ferme les dossiers. Il ne déplace pas les icônes et ne lance pas les applications. L’index reste dans le stockage privé du téléphone, sans Internet ni partage. Vous pouvez le supprimer par un appui long sur Actualiser l’index et désactiver le service dans les paramètres. Sans consentement, l’analyse est indisponible.", "AppLocator liest Namen, Koordinaten und Ordner auf dem Motorola-Startbildschirm. Bei einem angeforderten Scan kehrt die App zum Startbildschirm zurück, blättert durch Seiten und öffnet und schließt Ordner. Sie verschiebt keine Symbole und startet keine Apps. Der Index bleibt im privaten Gerätespeicher, ohne Internetzugriff oder Weitergabe. Durch langes Drücken auf Index aktualisieren können Sie ihn löschen und den Dienst in den Einstellungen deaktivieren. Ohne Einwilligung ist kein Scan möglich.", "AppLocator lee nombres, coordenadas y carpetas de la pantalla de inicio Motorola. Durante un análisis solicitado vuelve al inicio, desplaza las páginas y abre y cierra carpetas. No mueve iconos ni abre aplicaciones. El índice se guarda solo en el almacenamiento privado del teléfono, sin Internet ni intercambio. Puedes eliminarlo manteniendo pulsado Actualizar índice y desactivar el servicio en Ajustes. Sin consentimiento no se puede analizar.", "O AppLocator lê nomes, coordenadas e pastas do ecrã inicial Motorola. Durante uma análise solicitada, regressa ao início, percorre páginas e abre e fecha pastas. Não move ícones nem abre aplicações. O índice fica apenas no armazenamento privado do dispositivo, sem Internet ou partilha. Pode eliminá-lo mantendo premido Atualizar índice e desativar o serviço nas definições. Sem consentimento, a análise não está disponível.");
        put("Non acconsento", "I do not consent", "Je refuse", "Ich lehne ab", "No acepto", "Não aceito");
        put("Acconsento", "I consent", "J’accepte", "Ich willige ein", "Acepto", "Aceito");
        put("Consenso acquisito. Premi Aggiorna indice.", "Consent recorded. Press Refresh index.", "Consentement enregistré. Actualisez l’index.", "Einwilligung gespeichert. Index aktualisieren.", "Consentimiento registrado. Pulsa Actualizar índice.", "Consentimento registado. Prima Atualizar índice.");
        put("Attiva accessibilità", "Enable accessibility", "Activer l’accessibilité", "Bedienungshilfen aktivieren", "Activar accesibilidad", "Ativar acessibilidade");
        put("Attiva AppLocator nelle impostazioni, poi torna e premi Aggiorna indice.", "Enable AppLocator in Settings, then return and press Refresh index.", "Activez AppLocator dans les paramètres, puis revenez et actualisez l’index.", "AppLocator in den Einstellungen aktivieren, zurückkehren und den Index aktualisieren.", "Activa AppLocator en Ajustes, vuelve y pulsa Actualizar índice.", "Ative o AppLocator nas definições, volte e prima Atualizar índice.");
        put("Impostazioni", "Settings", "Paramètres", "Einstellungen", "Ajustes", "Definições");
        put("La Home verrà esplorata automaticamente per un massimo di 4 minuti. Non toccare lo schermo durante la scansione. Per interrompere, torna in AppLocator oppure blocca lo schermo. L'indice precedente viene sostituito soltanto se la scansione termina correttamente.", "The home screen will be scanned automatically for up to 4 minutes. Do not touch the screen during scanning. To cancel, return to AppLocator or lock the screen. The previous index is replaced only after a successful scan.", "L’accueil sera analysé automatiquement pendant quatre minutes au maximum. Ne touchez pas l’écran pendant l’analyse. Pour arrêter, revenez à AppLocator ou verrouillez l’écran. L’index précédent n’est remplacé qu’après une analyse réussie.", "Der Startbildschirm wird bis zu vier Minuten automatisch gescannt. Berühren Sie den Bildschirm dabei nicht. Kehren Sie zum Abbrechen zu AppLocator zurück oder sperren Sie den Bildschirm. Der vorherige Index wird nur nach erfolgreichem Scan ersetzt.", "La pantalla de inicio se analizará automáticamente durante un máximo de cuatro minutos. No toques la pantalla durante el análisis. Para interrumpirlo, vuelve a AppLocator o bloquea la pantalla. El índice anterior solo se sustituye si el análisis termina correctamente.", "O ecrã inicial será analisado automaticamente durante até quatro minutos. Não toque no ecrã durante a análise. Para interromper, volte ao AppLocator ou bloqueie o ecrã. O índice anterior só é substituído após uma análise bem-sucedida.");
        put("Avvia", "Start", "Démarrer", "Starten", "Iniciar", "Iniciar");
        put("Scansione in corso…", "Scanning…", "Analyse en cours…", "Scan läuft…", "Analizando…", "A analisar…");
        put("Scansione non avviata. Controlla il servizio di accessibilità.", "Scan not started. Check the accessibility service.", "Analyse non démarrée. Vérifiez le service d’accessibilité.", "Scan nicht gestartet. Bedienungshilfedienst prüfen.", "Análisis no iniciado. Comprueba el servicio de accesibilidad.", "Análise não iniciada. Verifique o serviço de acessibilidade.");
        put(" icone app · ", " app icons · ", " icônes d’apps · ", " App-Symbole · ", " iconos de apps · ", " ícones de apps · ");
        put(" cartelle · ", " folders · ", " dossiers · ", " Ordner · ", " carpetas · ", " pastas · ");
        put(" pagine\nAggiornato: ", " pages\nUpdated: ", " pages\nActualisé : ", " Seiten\nAktualisiert: ", " páginas\nActualizado: ", " páginas\nAtualizado: ");
        put(" icone senza componente univoco", " icons without a unique component", " icônes sans composant unique", " Symbole ohne eindeutige Komponente", " iconos sin componente único", " ícones sem componente único");
        put("Nessuna posizione associata univocamente nella Home o nel dock", "No unique location associated with Home or dock", "Aucun emplacement unique associé à l’accueil ou au dock", "Kein eindeutiger Ort auf dem Startbildschirm oder im Dock", "Sin ubicación única asociada al inicio o al dock", "Sem localização única associada ao início ou ao dock");
        put(" risultati", " results", " résultats", " Ergebnisse", " resultados", " resultados");
        put("Attendi l’aggiornamento dell’indice o aggiornalo di nuovo.", "Wait for the index update or refresh it again.", "Attendez la mise à jour ou actualisez de nouveau l’index.", "Indexaktualisierung abwarten oder erneut aktualisieren.", "Espera la actualización o actualiza de nuevo el índice.", "Aguarde a atualização ou atualize novamente o índice.");
        put("Nessuna posizione evidenziabile sulla Home.", "No location can be highlighted on Home.", "Aucun emplacement ne peut être surligné sur l’accueil.", "Kein Ort auf dem Startbildschirm kann hervorgehoben werden.", "No hay una ubicación que se pueda resaltar en el inicio.", "Não há localização que possa ser realçada no início.");
        put("Dettagli", "Details", "Détails", "Details", "Detalles", "Detalhes");
        put("Chiudi", "Close", "Fermer", "Schließen", "Cerrar", "Fechar");
        put("Scegli collocazione", "Choose location", "Choisir un emplacement", "Ort auswählen", "Elegir ubicación", "Escolher localização");
        put("Evidenzia sulla Home", "Highlight on Home", "Surligner sur l’accueil", "Auf Startbildschirm hervorheben", "Resaltar en inicio", "Realçar no início");
        put("Esegui app", "Launch app", "Lancer l’application", "App starten", "Iniciar app", "Iniciar app");
        put("Mappa e dettagli", "Map and details", "Carte et détails", "Karte und Details", "Mapa y detalles", "Mapa e detalhes");
        put("Componente non identificato univocamente", "Component not uniquely identified", "Composant non identifié de façon unique", "Komponente nicht eindeutig identifiziert", "Componente no identificado de forma única", "Componente não identificado de forma única");
        put("\n\nNessuna collocazione nel modello.", "\n\nNo location in the model.", "\n\nAucun emplacement dans le modèle.", "\n\nKein Ort im Modell.", "\n\nSin ubicación en el modelo.", "\n\nSem localização no modelo.");
        put("Apri app", "Open app", "Ouvrir l’app", "App öffnen", "Abrir app", "Abrir app");
        put("Mostra mappa", "Show map", "Afficher la carte", "Karte anzeigen", "Mostrar mapa", "Mostrar mapa");
        put("\nIndice non aggiornato", "\nIndex not up to date", "\nIndex non actualisé", "\nIndex nicht aktuell", "\nÍndice desactualizado", "\nÍndice desatualizado");
        put("\nIn verde: ", "\nIn green: ", "\nEn vert : ", "\nIn Grün: ", "\nEn verde: ", "\nA verde: ");
        put("Home e dock", "Home and dock", "Accueil et dock", "Startbildschirm und Dock", "Inicio y dock", "Início e dock");
        put("\nSchema, non schermata reale", "\nSchematic map, not a screenshot", "\nSchéma, pas une capture d’écran", "\nSchema, kein Screenshot", "\nEsquema, no captura de pantalla", "\nEsquema, não uma captura de ecrã");
        put("Aggiorna prima l’indice.", "Refresh the index first.", "Actualisez d’abord l’index.", "Zuerst den Index aktualisieren.", "Actualiza primero el índice.", "Atualize primeiro o índice.");
        put("(senza nome)", "(unnamed)", "(sans nom)", "(unbenannt)", "(sin nombre)", "(sem nome)");
        put("Icona senza nome o profilo non supportato.", "Unnamed icon or unsupported profile.", "Icône sans nom ou profil non pris en charge.", "Unbenanntes Symbol oder nicht unterstütztes Profil.", "Icono sin nombre o perfil no compatible.", "Ícone sem nome ou perfil não suportado.");
        put("Nome ambiguo: utilizza la mappa.", "Ambiguous name: use the map.", "Nom ambigu : utilisez la carte.", "Mehrdeutiger Name: Karte verwenden.", "Nombre ambiguo: utiliza el mapa.", "Nome ambíguo: utilize o mapa.");
        put("Componente di avvio non identificato univocamente.", "Launch component not uniquely identified.", "Composant de lancement non identifié de façon unique.", "Startkomponente nicht eindeutig identifiziert.", "Componente de inicio no identificado de forma única.", "Componente de início não identificado de forma única.");
        put("Profilo utente diverso", "Different user profile", "Profil utilisateur différent", "Anderes Benutzerprofil", "Perfil de usuario distinto", "Perfil de utilizador diferente");
        put("Componente non valido", "Invalid component", "Composant invalide", "Ungültige Komponente", "Componente no válido", "Componente inválido");
        put("Aprire l’app associata?", "Open the associated app?", "Ouvrir l’application associée ?", "Zugeordnete App öffnen?", "¿Abrir la aplicación asociada?", "Abrir a aplicação associada?");
        put("Associazione per etichetta, non verificata dal launcher:\n", "Label-based association, not verified by the launcher:\n", "Association par libellé, non vérifiée par le lanceur :\n", "Zuordnung nach Bezeichnung, nicht vom Launcher bestätigt:\n", "Asociación por etiqueta, no verificada por el lanzador:\n", "Associação por etiqueta, não verificada pelo launcher:\n");
        put("Apri", "Open", "Ouvrir", "Öffnen", "Abrir", "Abrir");
        put("Impossibile aprire l’app.", "Unable to open the app.", "Impossible d’ouvrir l’application.", "App kann nicht geöffnet werden.", "No se puede abrir la aplicación.", "Não foi possível abrir a aplicação.");
        put("Impossibile aprire l’app: ", "Unable to open the app: ", "Impossible d’ouvrir l’application : ", "App kann nicht geöffnet werden: ", "No se puede abrir la aplicación: ", "Não foi possível abrir a aplicação: ");
        put("Schermata ID ", "Screen ID ", "Écran ID ", "Bildschirm-ID ", "Pantalla ID ", "Ecrã ID ");
        put("Pagina ", "Page ", "Page ", "Seite ", "Página ", "Página ");
        put(" di ", " of ", " sur ", " von ", " de ", " de ");
        put("Dock · posizione nella mappa", "Dock · location on map", "Dock · emplacement sur la carte", "Dock · Ort auf der Karte", "Dock · ubicación en el mapa", "Dock · localização no mapa");
        put("Dock, posizione ", "Dock, position ", "Dock, position ", "Dock, Position ", "Dock, posición ", "Dock, posição ");
        put("non disponibile", "unavailable", "indisponible", "nicht verfügbar", "no disponible", "não disponível");
        put(" · posizione nella mappa", " · location on map", " · emplacement sur la carte", " · Ort auf der Karte", " · ubicación en el mapa", " · localização no mapa");
        put(", riga ", ", row ", ", ligne ", ", Zeile ", ", fila ", ", linha ");
        put(", colonna ", ", column ", ", colonne ", ", Spalte ", ", columna ", ", coluna ");
        put(", coordinate non disponibili", ", coordinates unavailable", ", coordonnées indisponibles", ", Koordinaten nicht verfügbar", ", coordenadas no disponibles", ", coordenadas não disponíveis");
        put("Contenitore ", "Container ", "Conteneur ", "Container ", "Contenedor ", "Contentor ");
        put(" (posizione non verificata)", " (location not verified)", " (emplacement non vérifié)", " (Ort nicht bestätigt)", " (ubicación sin verificar)", " (localização não verificada)");
        put("Fuori dalle cartelle · ", "Outside folders · ", "Hors des dossiers · ", "Außerhalb von Ordnern · ", "Fuera de carpetas · ", "Fora das pastas · ");
        put("Cartella: ", "Folder: ", "Dossier : ", "Ordner: ", "Carpeta: ", "Pasta: ");
        put("\nOrdine di scansione: ", "\nScan order: ", "\nOrdre d’analyse : ", "\nScanreihenfolge: ", "\nOrden de análisis: ", "\nOrdem de análise: ");
        put("\nOrdine interno: ", "\nInternal order: ", "\nOrdre interne : ", "\nInterne Reihenfolge: ", "\nOrden interno: ", "\nOrdem interna: ");
        put("Mappa schematica. Evidenziato: ", "Schematic map. Highlighted: ", "Carte schématique. Surligné : ", "Schematische Karte. Hervorgehoben: ", "Mapa esquemático. Resaltado: ", "Mapa esquemático. Realçado: ");
        put("Coordinate non disponibili. Aggiorna l’indice.", "Coordinates unavailable. Refresh the index.", "Coordonnées indisponibles. Actualisez l’index.", "Koordinaten nicht verfügbar. Index aktualisieren.", "Coordenadas no disponibles. Actualiza el índice.", "Coordenadas não disponíveis. Atualize o índice.");
        put("Pagina non disponibile. Aggiorna l’indice.", "Page unavailable. Refresh the index.", "Page indisponible. Actualisez l’index.", "Seite nicht verfügbar. Index aktualisieren.", "Página no disponible. Actualiza el índice.", "Página não disponível. Atualize o índice.");
        put("Impossibile tornare alla Home.", "Unable to return to Home.", "Impossible de revenir à l’accueil.", "Startbildschirm nicht erreichbar.", "No se puede volver al inicio.", "Não foi possível regressar ao início.");
        put("Icona non individuata. Aggiorna l’indice.", "Icon not found. Refresh the index.", "Icône introuvable. Actualisez l’index.", "Symbol nicht gefunden. Index aktualisieren.", "Icono no encontrado. Actualiza el índice.", "Ícone não encontrado. Atualize o índice.");
        put("Gerarchia incompleta.", "Incomplete hierarchy.", "Hiérarchie incomplète.", "Unvollständige Hierarchie.", "Jerarquía incompleta.", "Hierarquia incompleta.");
        put("Cambio di pagina non confermato. Aggiorna l’indice.", "Page change not confirmed. Refresh the index.", "Changement de page non confirmé. Actualisez l’index.", "Seitenwechsel nicht bestätigt. Index aktualisieren.", "Cambio de página sin confirmar. Actualiza el índice.", "Mudança de página não confirmada. Atualize o índice.");
        put("Scorrimento non disponibile. Usa la mappa.", "Scrolling unavailable. Use the map.", "Défilement indisponible. Utilisez la carte.", "Blättern nicht verfügbar. Karte verwenden.", "Desplazamiento no disponible. Usa el mapa.", "Deslocamento não disponível. Utilize o mapa.");
        put("Posizione cambiata o ambigua. Aggiorna l’indice.", "Location changed or ambiguous. Refresh the index.", "Emplacement modifié ou ambigu. Actualisez l’index.", "Ort geändert oder mehrdeutig. Index aktualisieren.", "Ubicación modificada o ambigua. Actualiza el índice.", "Localização alterada ou ambígua. Atualize o índice.");
        put("Evidenziazione non disponibile.", "Highlighting unavailable.", "Surlignage indisponible.", "Hervorhebung nicht verfügbar.", "Resaltado no disponible.", "Realce não disponível.");
        put("Nessuna scansione automatica", "No automatic scan", "Aucune analyse automatique", "Kein automatischer Scan", "Sin análisis automático", "Sem análise automática");
        put("Scansione automatica in corso; non toccare la Home.", "Automatic scan running; do not touch Home.", "Analyse automatique en cours ; ne touchez pas l’accueil.", "Automatischer Scan läuft; Startbildschirm nicht berühren.", "Análisis automático en curso; no toques el inicio.", "Análise automática em curso; não toque no início.");
        put("INCOMPLETE: impossibile salvare il rapporto diagnostico", "INCOMPLETE: unable to save diagnostic report", "INCOMPLETE: rapport de diagnostic non enregistré", "INCOMPLETE: Diagnosebericht nicht gespeichert", "INCOMPLETE: no se pudo guardar el informe", "INCOMPLETE: não foi possível guardar o relatório");
        put("schermo non attivo", "screen inactive", "écran inactif", "Bildschirm inaktiv", "pantalla inactiva", "ecrã inativo");
        put("mantenimento schermo non disponibile", "screen wake lock unavailable", "maintien de l’écran indisponible", "Wachhaltesperre nicht verfügbar", "mantenimiento de pantalla no disponible", "manutenção do ecrã não disponível");
        put("HOME non disponibile", "HOME unavailable", "accueil indisponible", "Startbildschirm nicht verfügbar", "inicio no disponible", "início não disponível");
        put("cartelle non tutte lette", "not all folders were read", "dossiers non tous lus", "nicht alle Ordner gelesen", "no se leyeron todas las carpetas", "nem todas as pastas foram lidas");
        put("salvataggio indice fallito: ", "index save failed: ", "échec d’enregistrement de l’index : ", "Index konnte nicht gespeichert werden: ", "error al guardar el índice: ", "erro ao guardar o índice: ");
        put("; ERRORE salvataggio rapporto", "; ERROR saving report", "; ERREUR d’enregistrement du rapport", "; FEHLER beim Speichern des Berichts", "; ERROR al guardar el informe", "; ERRO ao guardar o relatório");
        put("errore salvataggio rapporto", "report save error", "erreur d’enregistrement du rapport", "Fehler beim Speichern des Berichts", "error al guardar el informe", "erro ao guardar o relatório");
        put("schermo spento", "screen off", "écran éteint", "Bildschirm aus", "pantalla apagada", "ecrã desligado");
        put("timeout globale", "global timeout", "délai global dépassé", "Gesamtzeitlimit erreicht", "tiempo global agotado", "tempo global excedido");
        put("launcher non attivo", "launcher inactive", "lanceur inactif", "Launcher inaktiv", "lanzador inactivo", "launcher inativo");
        put("gerarchia troncata", "truncated hierarchy", "hiérarchie tronquée", "Hierarchie abgeschnitten", "jerarquía truncada", "hierarquia truncada");
        put("timeout stato ", "state timeout ", "délai d’état dépassé ", "Zustandszeitlimit ", "tiempo de estado agotado ", "tempo de estado excedido ");
        put("limite pagine indietro", "backward page limit", "limite de pages arrière", "Limit beim Zurückblättern", "límite de páginas atrás", "limite de páginas anteriores");
        put("pagina di ritorno diversa", "unexpected return page", "page de retour inattendue", "unerwartete Rückkehrseite", "página de retorno inesperada", "página de retorno inesperada");
        put("stato non valido", "invalid state", "état invalide", "ungültiger Zustand", "estado no válido", "estado inválido");
        put("eccezione ", "exception ", "exception ", "Ausnahme ", "excepción ", "exceção ");
        put("limite o pagina indistinguibile", "page limit or indistinguishable page", "limite de pages ou page indiscernable", "Seitenlimit oder nicht unterscheidbare Seite", "límite o página indistinguible", "limite ou página indistinguível");
        put("limite cartelle", "folder limit", "limite de dossiers", "Ordnerlimit", "límite de carpetas", "limite de pastas");
        put("fine azioni scorrimento (verificare conteggi)", "end of scrolling actions (check counts)", "fin du défilement (vérifier les compteurs)", "Ende der Blätteraktionen (Anzahlen prüfen)", "fin del desplazamiento (comprobar recuentos)", "fim do deslocamento (verificar contagens)");
        put("cartella non identificata univocamente", "folder not uniquely identified", "dossier non identifié de façon unique", "Ordner nicht eindeutig identifiziert", "carpeta no identificada de forma única", "pasta não identificada de forma única");
        put("azione apertura rifiutata", "open action rejected", "ouverture refusée", "Öffnen abgelehnt", "apertura rechazada", "abertura recusada");
        put("nome cartella inatteso", "unexpected folder name", "nom de dossier inattendu", "unerwarteter Ordnername", "nombre de carpeta inesperado", "nome de pasta inesperado");
        put("limite o sottopagina indistinguibile", "subpage limit or indistinguishable subpage", "limite ou sous-page indiscernable", "Unterseitenlimit oder nicht unterscheidbare Unterseite", "límite o subpágina indistinguible", "limite ou subpágina indistinguível");
        put("cartella senza app rilevabili", "folder without detectable apps", "dossier sans application détectable", "Ordner ohne erkennbare Apps", "carpeta sin aplicaciones detectables", "pasta sem aplicações detetáveis");
        put("chiusura cartella rifiutata", "folder close action rejected", "fermeture du dossier refusée", "Schließen des Ordners abgelehnt", "cierre de carpeta rechazado", "fecho de pasta recusado");
        put("riconnessione", "reconnection", "reconnexion", "Wiederverbindung", "reconexión", "reconexão");
        put("utente", "user", "utilisateur", "Benutzer", "usuario", "utilizador");
        put("Indice non valido", "Invalid index", "Index invalide", "Ungültiger Index", "Índice no válido", "Índice inválido");
        put("Indice troppo grande", "Index too large", "Index trop volumineux", "Index zu groß", "Índice demasiado grande", "Índice demasiado grande");
        put("Tipo non riconosciuto", "Unrecognized type", "Type non reconnu", "Unbekannter Typ", "Tipo no reconocido", "Tipo não reconhecido");
        put("Contenuto cartella non previsto", "Unexpected folder content", "Contenu de dossier inattendu", "Unerwarteter Ordnerinhalt", "Contenido de carpeta inesperado", "Conteúdo de pasta inesperado");
        put("Coordinate fuori schermo", "Coordinates outside screen", "Coordonnées hors écran", "Koordinaten außerhalb des Bildschirms", "Coordenadas fuera de pantalla", "Coordenadas fora do ecrã");
        put("Cartella ambigua", "Ambiguous folder", "Dossier ambigu", "Mehrdeutiger Ordner", "Carpeta ambigua", "Pasta ambígua");
        put("Formato indice non riconosciuto", "Unrecognized index format", "Format d’index non reconnu", "Unbekanntes Indexformat", "Formato de índice no reconocido", "Formato de índice não reconhecido");
        put("Dimensioni non valide", "Invalid dimensions", "Dimensions invalides", "Ungültige Abmessungen", "Dimensiones no válidas", "Dimensões inválidas");
        put("Numero pagine non valido", "Invalid page count", "Nombre de pages invalide", "Ungültige Seitenanzahl", "Número de páginas no válido", "Número de páginas inválido");
        put("Associazione cartella non valida", "Invalid folder association", "Association de dossier invalide", "Ungültige Ordnerzuordnung", "Asociación de carpeta no válida", "Associação de pasta inválida");
        put("Cartelle incomplete", "Incomplete folders", "Dossiers incomplets", "Unvollständige Ordner", "Carpetas incompletas", "Pastas incompletas");
        put("Più modelli nel dump: aggiornamento non applicato.", "Multiple models in dump: update not applied.", "Plusieurs modèles dans le dump : mise à jour non appliquée.", "Mehrere Modelle im Dump: Aktualisierung nicht angewendet.", "Varios modelos en el volcado: actualización no aplicada.", "Vários modelos no dump: atualização não aplicada.");
        put("Record non riconosciuto nella mappa ID.", "Unrecognized record in ID map.", "Enregistrement non reconnu dans la carte ID.", "Unbekannter Eintrag in ID-Zuordnung.", "Registro no reconocido en el mapa ID.", "Registo não reconhecido no mapa ID.");
        put("ID duplicato: ", "Duplicate ID: ", "ID en double : ", "Doppelte ID: ", "ID duplicado: ", "ID duplicado: ");
        put("Modello assente o incompleto. Aprire la Home Motorola e riprovare.", "Missing or incomplete model. Open Motorola Home and retry.", "Modèle absent ou incomplet. Ouvrez l’accueil Motorola et réessayez.", "Modell fehlt oder ist unvollständig. Motorola-Startbildschirm öffnen und erneut versuchen.", "Modelo ausente o incompleto. Abre el inicio Motorola y vuelve a intentarlo.", "Modelo ausente ou incompleto. Abra o início Motorola e tente novamente.");
        put("Componente applicazione non riconosciuto.", "Unrecognized application component.", "Composant d’application non reconnu.", "Unbekannte App-Komponente.", "Componente de aplicación no reconocido.", "Componente de aplicação não reconhecido.");
        put("Nessuna app nella mappa ID.", "No apps in the ID map.", "Aucune application dans la carte ID.", "Keine Apps in der ID-Zuordnung.", "Sin aplicaciones en el mapa ID.", "Sem aplicações no mapa ID.");
        put("Lingua", "Language", "Langue", "Sprache", "Idioma", "Idioma");
        put("Lingue preferite", "Preferred languages", "Langues préférées", "Bevorzugte Sprachen", "Idiomas preferidos", "Idiomas preferidos");
        put("Scegli due lingue per la barra. Auto segue la lingua Android; se non supportata, usa l’inglese.", "Choose two languages for the bar. Auto follows Android language, using English if unsupported.", "Choisissez deux langues pour la barre. Auto suit Android et utilise l’anglais si nécessaire.", "Wählen Sie zwei Sprachen für die Leiste. Auto folgt Android, sonst Englisch.", "Elige dos idiomas para la barra. Auto sigue el idioma de Android o usa inglés si no se admite.", "Escolha dois idiomas para a barra. Auto segue o idioma do Android ou usa inglês se não for suportado.");
        put("Salva", "Save", "Enregistrer", "Speichern", "Guardar", "Guardar");
        put("Massimo due lingue.", "At most two languages.", "Deux langues au maximum.", "Höchstens zwei Sprachen.", "Máximo dos idiomas.", "Máximo de dois idiomas.");
        put("Altre opzioni", "More options", "Autres options", "Weitere Optionen", "Más opciones", "Mais opções");
        put("Guida all’utilizzo", "User guide", "Guide d’utilisation", "Benutzerhilfe", "Guía de uso", "Guia de utilização");
        put("Impostazioni accessibilità", "Accessibility settings", "Paramètres d’accessibilité", "Bedienungshilfeeinstellungen", "Ajustes de accesibilidad", "Definições de acessibilidade");
        put("Informativa sulla privacy", "Privacy policy", "Politique de confidentialité", "Datenschutzerklärung", "Política de privacidad", "Política de privacidade");
        put("Segnala un problema", "Report an issue", "Signaler un problème", "Problem melden", "Informar de un problema", "Comunicar um problema");
        put("Codice sorgente", "Source code", "Code source", "Quellcode", "Código fuente", "Código-fonte");
        put("Informazioni e licenza", "About and license", "À propos et licence", "Info und Lizenz", "Información y licencia", "Informações e licença");
        put("Elimina indice locale", "Delete local index", "Supprimer l’index local", "Lokalen Index löschen", "Eliminar índice local", "Eliminar índice local");
        put("Contatto", "Contact", "Contact", "Kontakt", "Contacto", "Contacto");
        put("Versione", "Version", "Version", "Version", "Versión", "Versão");
        put("Progetto personale indipendente.", "Independent personal project.", "Projet personnel indépendant.", "Unabhängiges persönliches Projekt.", "Proyecto personal independiente.", "Projeto pessoal independente.");
        put("Nessuna applicazione disponibile per aprire il collegamento.", "No application available to open the link.", "Aucune application disponible pour ouvrir le lien.", "Keine App zum Öffnen des Links verfügbar.", "No hay una aplicación para abrir el enlace.", "Nenhuma aplicação disponível para abrir a ligação.");
        put("Informativa non disponibile.", "Privacy policy unavailable.", "Politique de confidentialité indisponible.", "Datenschutzerklärung nicht verfügbar.", "Política de privacidad no disponible.", "Política de privacidade não disponível.");
        put("Aggiorna l’indice dopo avere modificato la Home. Cerca anche una parte del nome. Un tocco breve evidenzia l’app o la cartella; una pressione lunga apre le azioni per la mappa, i dettagli e l’avvio. Il pulsante X cancella la ricerca. Per interrompere una scansione, torna in AppLocator o blocca lo schermo. I nomi delle app e delle cartelle non vengono tradotti.", "Refresh the index after changing Home. Search even part of a name. Tap to highlight an app or its folder; long-press for the map, details and launch actions. X clears the search. To cancel scanning, return to AppLocator or lock the screen. App and folder names are not translated.", "Actualisez l’index après avoir modifié l’accueil. Recherchez même une partie du nom. Un appui surligne l’application ou son dossier ; un appui long ouvre la carte, les détails et les actions de lancement. X efface la recherche. Pour arrêter l’analyse, revenez à AppLocator ou verrouillez l’écran. Les noms des applications et dossiers ne sont pas traduits.", "Aktualisieren Sie den Index nach Änderungen am Startbildschirm. Suchen Sie auch nach Namensteilen. Tippen hebt App oder Ordner hervor; langes Drücken öffnet Karten-, Detail- und Startaktionen. X löscht die Suche. Zum Abbrechen des Scans zu AppLocator zurückkehren oder den Bildschirm sperren. App- und Ordnernamen werden nicht übersetzt.", "Actualiza el índice después de cambiar el inicio. Busca incluso parte del nombre. Un toque resalta la app o carpeta; una pulsación larga muestra las acciones de mapa, detalles e inicio. X borra la búsqueda. Para cancelar el análisis, vuelve a AppLocator o bloquea la pantalla. Los nombres de apps y carpetas no se traducen.", "Atualize o índice após alterar o início. Pesquise mesmo parte do nome. Um toque realça a app ou pasta; uma pressão longa abre as ações de mapa, detalhes e início. X limpa a pesquisa. Para cancelar a análise, volte ao AppLocator ou bloqueie o ecrã. Os nomes de apps e pastas não são traduzidos.");
        put("Cancella ricerca", "Clear search", "Effacer la recherche", "Suche löschen", "Borrar búsqueda", "Limpar pesquisa");
        put("Scansione locale su richiesta: legge la Home Motorola, apre e chiude cartelle, scorre pagine ed evidenzia icone. Non sposta icone e non usa Internet.", "Local scanning on request: reads Motorola Home, opens and closes folders, scrolls pages and highlights icons. Does not move icons or use the Internet.", "Analyse locale sur demande : lit l’accueil Motorola, ouvre et ferme les dossiers, fait défiler les pages et surligne les icônes. Ne déplace pas les icônes et n’utilise pas Internet.", "Lokaler Scan auf Anfrage: liest den Motorola-Startbildschirm, öffnet und schließt Ordner, blättert und hebt Symbole hervor. Verschiebt keine Symbole und nutzt kein Internet.", "Análisis local bajo demanda: lee el inicio Motorola, abre y cierra carpetas, desplaza páginas y resalta iconos. No mueve iconos ni usa Internet.", "Análise local a pedido: lê o início Motorola, abre e fecha pastas, percorre páginas e realça ícones. Não move ícones nem usa Internet.");
        put("scansione Home", "Home scan", "analyse de l’accueil", "Startbildschirm-Scan", "análisis del inicio", "análise do início");
        put("Auto", "Auto", "Auto", "Auto", "Auto", "Auto");
    }
    public static boolean supported(String code){return Arrays.asList(LANGS).contains(code);}
    public static String[] preferences(String first,String second){
        if(!supported(first)||!supported(second)||first.equals(second))return new String[]{"it","en"};
        return new String[]{first,second};
    }
    public static String validMode(String value,String[] favorites){
        return supported(value)&&Arrays.asList(favorites).contains(value)?value:"auto";
    }
    public static void configure(String requested,String system){
        mode=supported(requested)?requested:"auto";
        systemLanguage=supported(system)?system:"en";
    }
    public static String mode(){return mode;}
    public static String language(){return mode.equals("auto")?(supported(systemLanguage)?systemLanguage:"en"):mode;}
    public static String tr(String key){
        String[] row=TEXT.get(key);
        if(row==null)throw new IllegalArgumentException("Missing UI message: "+key);
        return row[Arrays.asList(LANGS).indexOf(language())];
    }
    /** Count labels for six supported languages; French zero takes singular. */
    private static final String[][] ONE={
        {"risultato","result","résultat","Ergebnis","resultado","resultado"},
        {"icona app","app icon","icône d’app","App-Symbol","icono de app","ícone de app"},
        {"cartella","folder","dossier","Ordner","carpeta","pasta"},
        {"pagina","page","page","Seite","página","página"},
        {"icona senza componente univoco","icon without a unique component","icône sans composant unique","Symbol ohne eindeutige Komponente","icono sin componente único","ícone sem componente único"}
    };
    private static final String[][] MANY={
        {"risultati","results","résultats","Ergebnisse","resultados","resultados"},
        {"icone app","app icons","icônes d’apps","App-Symbole","iconos de apps","ícones de apps"},
        {"cartelle","folders","dossiers","Ordner","carpetas","pastas"},
        {"pagine","pages","pages","Seiten","páginas","páginas"},
        {"icone senza componente univoco","icons without a unique component","icônes sans composant unique","Symbole ohne eindeutige Komponente","iconos sin componente único","ícones sem componente único"}
    };
    public static String quantity(int count,String kind){
        int row=Arrays.asList("result","app","folder","page","unresolved").indexOf(kind);
        if(row<0||count<0)throw new IllegalArgumentException("Invalid count label");
        String lang=language(); int col=Arrays.asList(LANGS).indexOf(lang);
        boolean singular=count==1||(count==0&&lang.equals("fr"));
        return count+" "+(singular?ONE:MANY)[row][col];
    }
    public static boolean allTranslated(String code){
        int i=Arrays.asList(LANGS).indexOf(code);
        if(i<0)return false;
        return TEXT.values().stream().allMatch(row->row.length==LANGS.length&&!row[i].isEmpty());
    }
}
