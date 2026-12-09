# Infosys SP/DSE face-to-face interview: 2-day prep (11 Dec 2026)

Three printable files at the repo root:

| File | What it is |
|---|---|
| `../infosys-interview-prep.html` | The prep dossier (A4, about 70 pages). Interview format from 67 r/infosys threads, a 2-day hour-by-hour plan with tick boxes, the Wingspan routine, 27 greedy problems, 16 paper-DSA questions, Q&A cards for Java, Spring, SQL, DBMS, OS, CN, design and Git, resume defence, HR answers, the Friday checklist and a one-page recall sheet. |
| `../infosys-interview-theory.html` | The theory companion (A4, 160 pages, contents with page numbers). Full explanations of every topic in the dossier: DSA (complexity, techniques, sorting, linear structures, trees, graphs, greedy, DP), Core Java and the JVM, OOP, exceptions, generics, collections, concurrency, Java 8–25, JDBC, Servlets, Spring core and Boot, REST and HTTP, JPA, security, microservices, DBMS, SQL, PL/SQL, OS, CN, LLD and patterns, system design, HTML/CSS/JS/TypeScript/Angular, Git/Agile/testing/Maven/Linux, ML for the research projects, Infosys and HR. |
| `../infosys-interview-resume.html` | One-page A4 resume draft. Click **Edit text**, fill the yellow [brackets] with true facts or delete them, **Save**, **Find [blanks]** until it says 0, then **Print**. |

Open them in Chrome or Edge and print with A4, default margins, background graphics on, headers and footers off. All are self-contained: no network requests. The theory book embeds its fonts (Noto Sans, JetBrains Mono, both OFL) so its page numbers match on any computer. Ticks and resume edits are saved in that browser's localStorage.

## What is verified

- **Java:** every code template (`//@tpl ID`) is checked by `java/Tests.java` and `java/TheoryTests.java` against reported samples, textbook examples and brute force on random inputs. Every "what does it print?" box (`//@run ID` in `TheoryRun.java`, `TheoryModern.java`) is produced by running the code during the build.
- **JavaScript:** each `//@js ID` block in `js/snippets.js` is run with Node.js; its real output is printed.
- **SQL:** `sql_checks.py` (dossier) and `theory_sql.py` (theory) run every query on SQLite and compare with a hand-worked answer.
- **OS / CN tables:** `os_calc.py` computes scheduling, page replacement, Banker's, disk scheduling and subnets, and asserts the textbook values.
- **Not executed:** Spring, JPA, Security, Angular, JDBC, Servlet and PL/SQL code, Dockerfiles, YAML and shell commands (they need those frameworks or servers).

## Sources

| Path | Purpose |
|---|---|
| `content/*.html` | Dossier sections |
| `content/theory/NN-*.html` | Theory chapters, built in file-name order; `pages.json` holds the printed page of each chapter |
| `content/_shell.html`, `style.css`, `theory.css`, `code.css`, `fonts/` | Page shell and print layout |
| `java/Greedy.java`, `Wingspan.java`, `Paper.java`, `Java8.java`, `TheoryDsa.java` | Code templates |
| `java/TheoryRun.java` (Java 8), `java/TheoryModern.java` (Java 21) | Output snippets and design-pattern demos |
| `java/Tests.java`, `java/TheoryTests.java` | Checks |
| `js/snippets.js` | JavaScript output snippets |
| `sql_checks.py`, `theory_sql.py` | Sample tables, queries, expected results |
| `os_calc.py` | OS and subnet worked examples |
| `sources.json` | Title, date and URL of the cited r/infosys threads |

Markers in the content files: `{{code:ID}}`, `{{run:ID}}`, `{{js:ID}}`, `{{sql:ID}}`, `{{calc:ID}}`, `{{r:redditId}}`, `{{w:key}}`, `{{page:chapterId}}`, `{{sources}}`, `{{stats}}`.

## Rebuild

```
./run_tests.sh        # javac (--release 8 and 21), then all Java checks and snippets
python3 sql_checks.py # dossier SQL
python3 theory_sql.py # theory SQL
python3 os_calc.py    # OS/CN tables
python3 build.py      # needs pygments and Node.js; runs everything and builds both books
```

`build.py` stops if any check fails, a marker is unknown, or any template, snippet, query or calculation is never printed.

Page numbers in the theory contents come from `paginate.py`, which prints the book with headless Chromium, finds each chapter's first page, writes `content/theory/pages.json` and rebuilds until the numbers are stable. It needs Playwright for Node.js (`PLAYWRIGHT_NODE_DIR`) and PyMuPDF. Rerun it after editing theory chapters.

## Caveats

Interview reports are anonymous and written from memory; problem statements and samples can be wrong, and the cards say "as reported". Counts are counts of reports. CTC and joining dates are as reported by candidates and college notices. Facts about your own projects that couldn't be verified in any repository are left as prompts or [brackets].
