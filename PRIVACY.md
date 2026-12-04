# Privacy and permissions / Riservatezza e permessi

AppLocator V011 requests DUMP and PACKAGE_USAGE_STATS and provides an optional accessibility service. These are sensitive permissions, not ordinary search permissions. DUMP enables reading diagnostic information; usage access is required by the tested setup. ADB grants are performed by the device owner. The app runs `/system/bin/dumpsys -t 15 activity com.motorola.launcher3 --all`, redirects output into a temporary file in its private cache, parses it, and attempts to delete the file in a finally block. A crash, forced termination or deletion failure could leave temporary data. The current index is held in memory, with an older in-memory index retained on scan failure. Legacy V001a installations may retain a previous dump in private files. Clearing application storage removes local app data but also resets its settings.

The optional accessibility service is configured for Motorola Launcher3 and accesses window content during a user-requested search. It can return to Home, use explicit launcher scroll actions and show a non-touchable overlay. Its permission grants access to window content; users should enable it only when needed. The service does not simulate taps or modify icon placement. The reviewed manifest does not declare INTERNET; the reviewed source has no network transfer, analytics or advertising implementation. This is a source-level observation, not a certification of the Android platform or third-party launchers. No personal device dump is included in the repository.

Italiano: l'indice contiene nomi, pacchetti, cartelle, posizioni e identificativi di profilo delle app. Il dump viene letto in cache privata e ne viene tentata la cancellazione a fine scansione; un arresto anomalo può lasciare residui. L'indice è in memoria; vecchie installazioni V001a possono conservare un dump privato. DUMP, accesso utilizzo e accessibilità sono permessi sensibili. L'accessibilità è facoltativa, limitata nella configurazione al launcher Motorola e usata per richieste esplicite. Non è implementato alcun trasferimento in rete nel codice esaminato. Disabilitare i permessi quando non servono. Non condividere dump reali per segnalare problemi.

Contact / Contatto: Marco Righi, marco.righi@cnr.it.


## Accessibility consent / Consenso all'accessibilità

V011 introduces an explicit in-app disclosure and consent
before the first use of the optional accessibility feature.
The consent decision is stored locally in application
preferences. No accessibility content is saved by this
mechanism. The service can be disabled in Android settings.

V011 introduce un'informativa e un consenso esplicito
prima del primo utilizzo della funzione di accessibilità.
Il consenso viene memorizzato nelle preferenze locali.
Questo meccanismo non salva il contenuto delle schermate.
Il servizio può essere disattivato nelle impostazioni Android.
