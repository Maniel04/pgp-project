# PGP Dashboard

Aplicație care arată pas cu pas cum funcționează PGP. Serverul este în Java (Spring Boot), iar interfața în Angular.

## Pornire

Sunt necesare JDK 17 sau mai nou (`JAVA_HOME` trebuie să arate spre el) și Node.js 20.19+, 22.12+ sau 24+.

Serverul, în `backend` (pe Windows, `gradlew.bat` în loc de `./gradlew`):

```
./gradlew bootRun
```

Interfața, în `frontend`, într-un alt terminal:

```
npm install
npm start
```

Apoi deschide <http://localhost:4200> în browser. Interfața caută serverul pe portul 8080 (`frontend/proxy.conf.json`).

Testele se rulează cu `./gradlew test` și `npm test -- --watch=false`.

## Ce s-a făcut: partea 1

- Baza aplicației: serverul, interfața cu taburi și tratarea erorilor.
- Generarea cheilor RSA de 1024, 2048 sau 3072 biți, cu toți pașii afișați. Algoritmul lui Euclid extins, ridicarea la putere modulo n și testul Miller-Rabin sunt scrise în `backend/.../utils`.
- Amprenta (fingerprint) și ID-ul cheii, calculate ca în OpenPGP versiunea 4.
- Inelul de chei: listare și ștergere. Cheile se țin în memorie și dispar la oprirea serverului.
- Setările: temă, dimensiunea implicită a cheii, afișarea pașilor, copierea automată.

## Următorii pași

- **Partea 2:** criptarea și decriptarea mesajelor.
- **Partea 3:** semnătura digitală și verificarea ei.

Pentru integrare:

- `KeyService.getKey(keyId)` dă cheia cu `n`, `e` și `d`, iar `ModularArithmetic.modPow` face calculul RSA.
- Un tab nou se adaugă în lista `tabs` din `frontend/src/app/app.ts` și în `@switch`-ul din `app.html`, cu același `id`.
