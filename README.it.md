# AppLocator — documentazione italiana

[![DOI](https://zenodo.org/badge/DOI/10.5281/zenodo.24689799.svg)](https://doi.org/10.5281/zenodo.24689799)

Applicazione Android per individuare le app e le cartelle che le contengono nella Home del launcher Motorola. Autore: Marco Righi (marco.righi@gmail.com).

## Download e installazione

**F-Droid:** [Aggiungi il repository AppLocator](https://marcorighi.github.io/AppLocator/fdroid/repo?fingerprint=6C449B44663437C81C362E208F423E56AA5E9195AC4615A79A4149562DCBB69E).

Si tratta del repository indipendente dello sviluppatore, non del catalogo ufficiale F-Droid.

Scaricare l'APK firmato dalle [release GitHub](https://github.com/marcorighi/AppLocator/releases). Dalla versione 0.0.12 basta l'installatore ordinario Android. Per installazioni esterne allo store Android può richiedere l'autorizzazione della fonte e una conferma aggiuntiva per le impostazioni di accessibilità con restrizioni. Non servono computer, ADB, debug o root per configurare l'app.

1. Aprire AppLocator e premere **Aggiorna indice**.
2. Leggere l'informativa, acconsentire se si desidera procedere e abilitare manualmente il servizio di accessibilità AppLocator nelle impostazioni Android.
3. Tornare in AppLocator, premere **Aggiorna indice**, confermare e non toccare lo schermo fino al termine (massimo quattro minuti).
4. Cercare nell'indice. Aggiornarlo dopo modifiche alla Home o alle cartelle. L'indice precedente viene conservato se la scansione fallisce prima della sostituzione.

Gli aggiornamenti richiedono un certificato di firma compatibile. La disinstallazione elimina i dati locali. Le istruzioni storiche della V011 sono conservate nel [tag v0.0.11](https://github.com/marcorighi/AppLocator/tree/v0.0.11).

## Funzioni e limiti

La V013 supporta italiano, inglese, francese, tedesco, spagnolo e portoghese. Auto segue la lingua Android quando supportata; le due scorciatoie si configurano dal menu Lingua. Il riconoscimento del launcher nelle nuove lingue richiede ancora prove su dispositivi reali.

Ricerca per sottostringa, senza distinzione di accenti e fuzzy, filtri e pulsante X. Tocco breve per evidenziare l'icona o la cartella; pressione lunga per evidenziazione, avvio dell'app o mappa e dettagli. La scansione su richiesta apre e chiude le cartelle e scorre il launcher tramite accessibilità, senza spostare icone o avviare applicazioni. Indice privato persistente e mappa basata sulle coordinate osservate. Durante la scansione lo schermo viene mantenuto temporaneamente acceso senza modificare il timeout di sistema.

Le associazioni con il catalogo Android sono per etichetta univoca, non per identificativo autorevole del launcher. L'avvio richiede conferma esplicita. Le etichette ambigue possono non avere un componente di avvio o un'icona identificata. Alcune app del catalogo possono non avere collocazione. I conteggi dei duplicati per pacchetto riguardano i componenti identificati. Lingua, profili, layout e azioni di accessibilità esposte dal launcher possono influire sul risultato. Aggiornare l'indice se la Home cambia. I widget possono comparire nella mappa; collegamenti e coppie di app potrebbero non essere riconosciuti distintamente.

Beta2 validata su Motorola Moto G57: tre pagine, 25 cartelle, 308 occorrenze nelle cartelle. Altri telefoni e launcher non sono validati. API minima 26, target e compile 36: non costituiscono garanzia di compatibilità con tutti i sistemi intermedi. Vedere [VALIDATION-V012.md](VALIDATION-V012.md).

Nessun permesso Internet, pubblicità, pagamento, donazione o analisi. Consultare [PRIVACY.md](PRIVACY.md).

## Validazione sperimentale V013

La V013 introduce sei lingue, scorciatoie linguistiche
configurabili, normalizzazione Unicode estesa, gestione
del singolare e del plurale e migliore contrasto testuale.

La normalizzazione per la ricerca non altera le etichette
originali. Rimangono disponibili la ricerca per sottostringa
e quella approssimata mediante distanza di Levenshtein.

Beta 5 collaudata su Motorola Moto G57: 319 icone indicizzate,
25 cartelle, tre pagine e 13 icone senza componente univoco.

Vedere [VALIDATION-V013.md](VALIDATION-V013.md).

## Compilazione e test

JDK 17, Gradle 8.14.8, SDK Android 36, Build Tools 35.0.0, AGP 8.10.0. Non è incluso un Gradle wrapper. Vedere [README inglese](README.md#build-from-source). Eseguire `bash tests/run.sh`. I test sintetici non sostituiscono le prove sul dispositivo. ADB è solo uno strumento di sviluppo facoltativo, non necessario agli utenti finali. La firma debug non è quella di distribuzione.

## Citazione e licenza

[DOI della versione 0.0.13](https://doi.org/10.5281/zenodo.25012586).

`CITATION.cff` e [DOI di tutte le versioni](https://doi.org/10.5281/zenodo.24689799). [DOI della versione 0.0.12](https://doi.org/10.5281/zenodo.24969727). GPL-3.0-only. Progetto personale indipendente; nessuna affiliazione con Motorola o Google e nessuna approvazione istituzionale dichiarata.

Copyright (C) 2026 Marco Righi.

## Documentazione scientifica

Righi, M. (2026). *AppLocator: Design, Implementation and Experimental Validation of an Android Application for Locating Apps within Launcher Folders* (Version 1.0). Technical Report, Zenodo. [DOI 10.5281/zenodo.24696096](https://doi.org/10.5281/zenodo.24696096). Il rapporto documenta V010. Vedere [VALIDATION-V011.md](VALIDATION-V011.md) e [VALIDATION-V012.md](VALIDATION-V012.md) per le versioni successive.
