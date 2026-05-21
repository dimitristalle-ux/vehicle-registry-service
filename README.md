# Transporto priemonių registracijos paslauga

„Spring Boot" pagrindu sukurta REST API paslauga, skirta transporto priemonių registracijai, paieškai, savininkų perleidimui ir pašalinimui.

---

## Technologijos

- Java 21
- Spring Boot 4.0.6
- Spring Data JPA + Hibernate
- H2 atminties duomenų bazė
- Spring Security
- Spring Validation
- SpringDoc OpenAPI (Swagger UI)
- JUnit 5 + Mockito

---

## Paleidimas

### Reikalavimai

- JDK 21+
- Gradle (arba naudokite pridėtą `./gradlew`)

### Paleisti lokaliai

```bash
./gradlew bootRun
```

Programa bus pasiekiama adresu: `http://localhost:8080`

### Paleisti testus

```bash
./gradlew test
```

---

## API

Paleidus programą, Swagger UI pasiekiamas adresu:

**`http://localhost:8080/swagger-ui/index.html`**


---

## API versija

Visi endpointai yra versijuoti naudojant URL prefiksą `/api/v1/`.

Tai leidžia ateityje pridėti `/api/v2/` su naujomis funkcijomis nepažeidžiant esamų klientų.

---

## Endpointai

Bazinis URL: `/api/v1/vehicles`

| Metodas  | Kelias                          | Aprašymas                             |
|----------|---------------------------------|---------------------------------------|
| `POST`   | `/register`                     | Registruoti naują transporto priemonę |
| `GET`    | `/{vehicleId}`                  | Gauti transporto priemonės detales    |
| `GET`    | `/`                             | Gauti sąrašą su puslapiavimų          |
| `POST`   | `/{vehicleId}/transfer-owner`   | Perduoti savininkystę                 |
| `DELETE` | `/{vehicleId}`                  | Pašalinti transporto priemonę         |

---

## Užklausų pavyzdžiai

### Registruoti transporto priemonę

```
POST /api/v1/vehicles/register
```

```json
{
  "plateNo": "ABC123",
  "make": "Toyota",
  "model": "Corolla",
  "year": 2020,
  "ownerName": "Jonas",
  "ownerSurname": "Petrauskas",
  "ownerLegalName": null,
  "ownerCode": "39601010000"
}
```

Atsakymas `200`:
```json
{
  "message": "Transporto priemonė sėkmingai užregistruota",
  "vehicleId": 1
}
```

---

### Gauti transporto priemonę

```
GET /api/v1/vehicles/1
```

Atsakymas `200`:
```json
{
  "vehicleId": 1,
  "plateNo": "ABC123",
  "make": "Toyota",
  "model": "Corolla",
  "year": 2020,
  "ownerName": "Jonas",
  "ownerSurname": "Petrauskas",
  "ownerLegalName": null,
  "ownerCode": "39601010000"
}
```

---

### Gauti sąrašą su puslapiavimų

```
GET /api/v1/vehicles?page=0&size=10&sort=id,asc
```

---

### Perduoti savininkystę

```
POST /api/v1/vehicles/1/transfer-owner
```

```json
{
  "newOwnerName": "Petras",
  "newOwnerSurname": "Petraitis",
  "newOwnerLegalName": null,
  "newOwnerCode": "49901010000"
}
```

---

### Pašalinti transporto priemonę

```
DELETE /api/v1/vehicles/1
```

---

## Klaidų atsakymai

| HTTP kodas | Situacija                                        |
|------------|--------------------------------------------------|
| `400`      | Validacijos klaida arba numeriai jau egzistuoja  |
| `404`      | Transporto priemonė arba savininkas nerastas     |
| `500`      | Netikėta serverio klaida                         |

Validacijos klaidos atsakymo pavyzdys:

```json
{
  "timestamp": "2026-05-21T10:00:00",
  "status": 400,
  "errors": {
    "plateNo": "Plate number is required",
    "year": "Year is required"
  }
}
```

---

## Duomenų bazė

Naudojama H2 atminties duomenų bazė — duomenys išsitrynamas kiekvieną kartą paleidus programą iš naujo.

H2 konsolė pasiekiama adresu: `http://localhost:8080/h2-console`

| Parametras  | Reikšmė              |
|-------------|----------------------|
| JDBC URL    | `jdbc:h2:mem:vehicledb` |
| Vartotojas  | `sa`                 |
| Slaptažodis | (tuščias)            |

---

## Projekto struktūra

```
src/main/java/com/example/vehicleregistry/
├── config/          # Spring Security konfigūracija
├── controller/      # REST kontroleriai
├── dto/
│   ├── request/     # Užklausų DTO
│   └── response/    # Atsakymų DTO
├── entity/          # JPA esybės
├── exception/       # Klaidų apdorojimas
├── repository/      # Spring Data JPA repozitorijos
└── service/         # Verslo logika
    └── impl/
```

---

## Pastabos

- Endpointų keliai naudoja `/api/v1/` prefiksą versijų valdymui.
- Savininkystės istorija išsaugoma `ownership_records` lentelėje — seni įrašai pažymimi `active = false`, nauji sukuriami.
- Transporto priemonės pašalinimas yra „soft delete" — duomenys nėra fiziškai ištrinami.
