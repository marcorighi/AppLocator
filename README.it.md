# AppLocator — documentazione italiana

[![DOI](https://zenodo.org/badge/DOI/10.5281/zenodo.24689799.svg)](https://doi.org/10.5281/zenodo.24689799)

App Android per individuare le applicazioni e le cartelle che le contengono nella Home del launcher Motorola. Autore: Marco Righi (marco.righi@cnr.it).

## Funzionamento

L'indice viene aggiornato all'avvio, al ritorno in primo piano e su richiesta. Cerca per nome, pacchetto e collocazione, senza distinzione tra maiuscole e accenti; da quattro caratteri tollera un singolo errore nel nome. Il pulsante X cancella la ricerca. Tocco breve: evidenzia direttamente l'icona o la cartella nella Home. Pressione lunga: menu per evidenziare, avviare l'app o mostrare mappa e dettagli. L'evidenziazione usa un servizio di accessibilità facoltativo; non sposta le icone.

## Compatibilità

V010, versione Android 0.0.10 (versionCode 10), provata sul Moto G57. Gli altri dispositivi non sono validati. Il parser dipende dal formato del dump Motorola Launcher3; un modello assente, incompleto o multiplo produce un errore. Le coordinate della cartella non sono quelle dei singoli figli. I widget non sono indicizzati come app; possono comparire nello schema. Non tutti i profili utente sono supportati. Se il launcher non espone lo scorrimento, cambiare pagina manualmente.

## Compilazione e installazione

Servono JDK 17, Gradle 8.9, Android SDK API 35, Build Tools 34.0.0 e ADB. Non è incluso un Gradle Wrapper. Configurare JAVA_HOME, ANDROID_HOME e PATH. Le istruzioni e i comandi completi di compilazione, installazione e abilitazione dei permessi sono nel [README inglese](README.md#build-from-source). Non è necessario il root sul dispositivo testato. Attivare manualmente il servizio di accessibilità solo per l'evidenziazione. La firma debug locale non è una firma di distribuzione.

## Test

Eseguire `bash tests/run.sh` con JDK 17 o compatibile. Il dataset pubblico è sintetico. I test non sostituiscono le prove sul dispositivo. Vedere [VALIDATION.md](VALIDATION.md).

Nessuna pubblicità e nessun permesso Internet. Consultare [PRIVACY.md](PRIVACY.md) per i dettagli sui dati locali e sui permessi. Licenza GPL-3.0-only, citazione in `CITATION.cff`. DOI della versione 0.0.10: https://doi.org/10.5281/zenodo.24689800. DOI di tutte le versioni: https://doi.org/10.5281/zenodo.24689799. Non si dichiara alcuna approvazione istituzionale.

Copyright (C) 2026 Marco Righi.

## Documentazione scientifica

Righi, M. (2026). *AppLocator: Design, Implementation and Experimental Validation of an Android Application for Locating Apps within Launcher Folders* (Version 1.0).
Technical Report. Zenodo.

DOI: [10.5281/zenodo.24696096](https://doi.org/10.5281/zenodo.24696096)

Il rapporto descrive l'architettura, gli algoritmi,
la validazione sperimentale e i limiti di AppLocator v0.0.10.
