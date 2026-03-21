# Botanical Garden Management System - JavaFX + MVP

## Arhitectură
Proiectul respectă modelul **MVP** și folosește exact trei pachete Java:
- `model`
- `view`
- `presenter`

## Funcționalități implementate
- adăugare, actualizare, ștergere plante
- listare plante sortate după tip și specie
- filtrare plante după tip, specie și caracter carnivor
- încărcare și afișare căi imagini pentru plante
- adăugare, actualizare, ștergere exemplare
- listare exemplare cu zonă și imagine
- căutare exemplare după specie
- persistență într-o bază de date relațională SQLite

## Tehnologii
- Java 17
- JavaFX
- SQLite JDBC
- Maven

## Rulare
```bash
mvn javafx:run
```

## Observații
- La prima rulare se creează automat baza de date `botanical_garden.db`.
- Se inserează și date demo minime pentru plant types, zones, plants și instances.
- Câmpurile pentru imagini acceptă căi locale. Pentru mai multe imagini la plantă se folosesc valori separate prin virgulă.
