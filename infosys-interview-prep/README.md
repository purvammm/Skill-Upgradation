# Infosys SP/DSE face-to-face interview: 2-day prep (11 Dec 2026)

Two printable files at the repo root:

| File | What it is |
|---|---|
| `../infosys-interview-prep.html` | The prep dossier (A4, about 70 pages). Interview format from 67 r/infosys threads, a 2-day hour-by-hour plan with tick boxes, the Wingspan routine, 27 greedy problems, 16 paper-DSA questions, Core Java, Spring Boot and microservices, 17 SQL queries with real output, DBMS, PL/SQL, OS, CN, LLD and scenarios, Git, resume defence, HR answers, the Friday checklist and a one-page recall sheet. |
| `../infosys-interview-resume.html` | One-page A4 resume draft. Click **Edit text**, fill the yellow [brackets] with true facts or delete them, **Save**, **Find [blanks]** until it says 0, then **Print**. |

Open either file in Chrome or Edge and print with A4, default margins, background graphics on, headers and footers off. Both are self-contained: no network requests. Ticks and resume edits are saved in that browser's localStorage.

## Sources of `infosys-interview-prep/`

| Path | Purpose |
|---|---|
| `content/*.html` | Section text. Markers: `{{code:ID}}`, `{{sql:ID}}`, `{{r:redditId}}`, `{{w:key}}`, `{{sources}}`, `{{stats}}` |
| `java/Greedy.java`, `Wingspan.java`, `Paper.java`, `Java8.java` | Every printed code block, between `//@tpl ID` and `//@end`. Java 8 compatible |
| `java/Tests.java` | Reported samples plus brute-force comparisons on random inputs |
| `sql_checks.py` | Sample tables, the 17 queries, and the hand-worked expected results; run on SQLite |
| `sources.json` | Title, date and URL of the cited r/infosys threads |
| `style.css`, `code.css`, `content/_shell.html`, `fonts/` | Print layout; JetBrains Mono (OFL) embedded for code |

## Rebuild

```
./run_tests.sh        # javac --release 8, then the Java checks
python3 sql_checks.py # the SQL answers against SQLite
python3 build.py      # needs pygments; runs both and refuses to build if anything fails
```

`build.py` also stops if a code template or SQL query is never printed, or a marker is unknown.

## Caveats

Interview reports are anonymous and written from memory; problem statements and samples can be wrong, and the cards say "as reported". Counts are counts of reports. CTC and joining dates are as reported by candidates and college notices. PL/SQL, the gateway YAML and short inline snippets are not executed.
