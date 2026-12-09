# Privacy and permissions / Riservatezza e permessi

## English

AppLocator V013 does not request DUMP, PACKAGE_USAGE_STATS or INTERNET. It requests the ordinary WAKE_LOCK permission to keep the screen on temporarily during an explicitly requested scan. The accessibility service requires manual Android authorization and explicit in-app consent for the acquisition mechanism. Without consent and an enabled service, the scan and live highlighting are unavailable.

The service is configured for Motorola Launcher3. During user-initiated scanning or highlighting it reads visible launcher labels, widget and folder information, and screen coordinates. It can return to Home, scroll, open and close folders through accessibility actions, and display a temporary non-interactive highlight. It is not designed to move icons, open apps during a scan, or monitor other apps. Scanning is bounded to four minutes; the screen wake lock is bounded and released on completion or cancellation. The system timeout is not changed. The user can interrupt by returning to AppLocator or locking the screen.

The private index stores observed labels, folder structure, positions, screen dimensions and update time. The app queries launchable activities locally to associate unique labels with components. A private diagnostic report stores timestamps, states, aggregate counts and error categories. The index is reused between openings; long press Refresh index to delete the index. Clearing application storage deletes all local files, report and preferences, and resets consent. Old versions may have private legacy data; clearing storage removes it. Users may disable the service in Android settings at any time.

The reviewed manifest does not declare Internet permission. The reviewed implementation contains no network transfer, analytics, advertising, payments or donations. External links and email contact open another app only at the user’s request; AppLocator does not send its index or diagnostic report to it. No real device dump or private index is included in the repository. This statement concerns the app source, not Android or third-party launcher behavior. Do not share private indexes or real device dumps when reporting issues.

## Italiano

AppLocator V013 non richiede DUMP, PACKAGE_USAGE_STATS o INTERNET. Richiede WAKE_LOCK, un permesso ordinario, per mantenere temporaneamente acceso lo schermo durante una scansione esplicitamente richiesta. Il servizio di accessibilità richiede autorizzazione manuale Android e consenso esplicito nell'app per la acquisizione. Senza consenso e servizio attivo, scansione ed evidenziazione non sono disponibili.

Il servizio è configurato per Motorola Launcher3. Durante scansione o evidenziazione richieste dall'utente legge etichette visibili, cartelle, widget e coordinate. Può tornare alla Home, scorrere, aprire e chiudere cartelle tramite azioni di accessibilità e mostrare un contorno temporaneo non interattivo. Non è progettato per spostare icone, avviare app durante la scansione o monitorare altre app. Scansione limitata a quattro minuti; il blocco schermo temporaneo viene rilasciato al termine o all'annullamento. Il timeout di sistema non viene modificato. Per interrompere, tornare in AppLocator o bloccare lo schermo.

L'indice privato conserva etichette osservate, struttura delle cartelle, coordinate, dimensioni dello schermo e data di aggiornamento. Il catalogo delle attività avviabili viene interrogato localmente per associazioni per etichetta univoca. Un rapporto privato registra timestamp, stati, conteggi aggregati e categorie di errore. L'indice è riutilizzato tra le aperture; tenere premuto Aggiorna indice per eliminarlo. La cancellazione dei dati dell'app elimina anche rapporto, preferenze, eventuali residui di vecchie versioni e consenso. Il servizio può essere disattivato nelle impostazioni Android in qualsiasi momento.

Il manifest esaminato non dichiara il permesso Internet. Il codice esaminato non implementa trasferimenti in rete, analisi, pubblicità, pagamenti o donazioni. I collegamenti esterni e il contatto email aprono un’altra app solo su richiesta dell’utente; AppLocator non le invia l’indice o il rapporto diagnostico. Nessun dump reale o indice privato è distribuito. Questa dichiarazione riguarda il codice dell'app, non Android o launcher di terze parti. Non condividere indici privati o dump reali nelle segnalazioni.

Contact / Contatto: Marco Righi, marco.righi@gmail.com.
