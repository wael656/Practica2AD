# FiSioFiNo - Gestió d'Historials Mèdics (RA2 - Accés a Dades)

Aplicació en Java amb arquitectura **MVC (Model-Vista-Controlador)** per importar historials clínics en format XML (*Blue Button*) mitjançant **DOM** i gestionar-los en una base de dades **PostgreSQL** utilitzant **JDBC** i un pool de connexions **HikariCP**.

## 🎥 Vídeo explicatiu
👉 **[Fes clic aquí per veure el vídeo de la pràctica](https://drive.google.com/file/d/151X1u1a-aIVsPfQIHjQBVhA-_pKZKdim/view?usp=sharing)**

---

##  Arquitectura del Projecte (MVC)
* **Model (`com.fisiofino.model`):** Classes POJO `Pacient` i `MalaltiaPacient` que representen les entitats de la base de dades.
* **Vista (`com.fisiofino.vista`):** `MenuView` gestiona la interacció per consola mitjançant `BufferedReader`.
* **Controlador (`com.fisiofino.controlador`):** `Controller` orquestra el flux entre la vista, la lectura XML (`LectorXML`) i l'accés a dades (`GestioPacients`).
* **Persistència (`com.fisiofino.database`):** `Connexio` configura el pool HikariCP a partir d'un fitxer `.properties` extern, i `GestioPacients` executa les consultes i modificacions amb `PreparedStatement` per evitar injecció SQL.

---

##  Millora Opcional: Anàlisi i Proposta de Millora del Model Relacional

Actualment, l'esquema de la base de dades consta de tres taules (`Patient`, `Disease` i `Patient_disease`)[cite: 3]. Després d'analitzar la riquesa de les dades que conté el fitxer `pacientes_bluebutton.xml`, s'identifiquen diverses limitacions de normalització i pèrdua d'informació que es resoldrien amb les millores següents:

### 1. Normalització dels tractaments (`Treatment` / `Medication`)
* **Problema actual:** A la taula `Patient_disease`, el camp `treatment` emmagatzema tota la medicació concatenada en una única cadena de text (`TEXT`), barrejant el fàrmac, la dosi, la freqüència i la data d'inici[cite: 3]. Això impedeix fer cerques per medicament o controlar si un pacient pren diversos fàrmacs per a una mateixa patologia.
* **Proposta de millora:** Crear una nova taula **`Treatment`** (o `Patient_medication`) relacionada `1:N` amb `Patient_disease` (`id_diagnosis`), amb camps atòmics estructurats:
  * `id_treatment` (PK, `SERIAL`)
  * `id_diagnosis` (FK a `Patient_disease`)
  * `atc_code` (`VARCHAR`, codi estàndard del medicament extret de l'atribut `code` de `<medication>`)
  * `medication_name` (`VARCHAR`, p. ex. *Enalapril*, *Metformina*)
  * `dose_value` (`NUMERIC`) i `dose_unit` (`VARCHAR`, p. ex. `10` i `mg`)
  * `frequency` (`VARCHAR`, p. ex. *Cada 24 h*)
  * `start_date` (`DATE`) i `end_date` (`DATE`, opcional per a tractaments finalitzats)

### 2. Traçabilitat temporal i històric de diagnòstics (`Patient_disease`)
* **Problema actual:** L'XML inclou l'etiqueta `<onset value="20180310"/>` que indica quan va començar la malaltia, però aquesta dada es descarta en inserir a PostgreSQL. A més, si un pacient recau en una malaltia que ja havia superat anteriorment, el model actual obliga a sobreescriure el registre existent en lloc de conservar l'històric.
* **Proposta de millora:** Afegir els camps `onset_date` (`DATE`) i `resolution_date` (`DATE`) a `Patient_disease`, i incloure `onset_date` dins de la restricció `UNIQUE (id_patient, snomed_code, onset_date)` per poder mantenir un historial clínic cronològic complet sense perdre episodis passats.

### 3. Restriccions d'integritat referencial i catàlegs normalitzats
* **Catàleg de gènere i adreces:** Normalitzar el camp `gender` utilitzant un tipus enumerat (`ENUM`) o taula mestra basada en l'estàndard HL7 (`M`, `F`, `UN`) que fa servir l'XML, evitant inconsistències de text lliure.
* **Polítiques `ON DELETE` / `ON UPDATE`:** Definir explícitament `ON DELETE RESTRICT` a les claus foranes de `Patient_disease` per evitar esborrar accidentalment un pacient o una malaltia que tingui historials mèdics associats.
