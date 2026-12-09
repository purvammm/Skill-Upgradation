#!/usr/bin/env python3
"""Build the two printable books from content/, java/, js/ and the SQL/OS scripts.

  ../infosys-interview-prep.html    the 2-day prep dossier   (content/*.html)
  ../infosys-interview-theory.html  the theory companion     (content/theory/*.html)

Markers in the content files:
  {{code:ID}}    Java between //@tpl ID and //@end, highlighted
  {{run:ID}}     Java between //@run ID and //@end plus the output captured when the build
                 ran it (TheoryRun.java, TheoryModern.java)
  {{js:ID}}      JavaScript between //@js ID and //@end plus its output from node
  {{sql:ID}}     a query with the result table from the real run (sql_checks.py, theory_sql.py)
  {{calc:ID}}    a worked OS/CN table from os_calc.py
  {{r:id,..}}    Reddit citations (sources.json); {{w:key}} web citations (WEB below)
  {{page:ID}}    printed page number of the chapter with that id (content/theory/pages.json,
                 written by paginate.py); "–" if unknown
  {{sources}} {{stats}}

The build stops if a Java, SQL or OS check fails, a marker is unknown, or any template,
snippet, query or calculation is never printed in either book.
"""
import base64, html, json, os, pathlib, re, subprocess, sys, tempfile

from pygments import highlight
from pygments.formatters import HtmlFormatter
from pygments.lexers import JavaLexer, JavascriptLexer, SqlLexer

import os_calc
import sql_checks
import theory_sql

HERE = pathlib.Path(__file__).resolve().parent

WEB = {
    "infy-q2": ("Infosys Q2 FY27 press release, 23 Oct 2026 (via Finviz/PR Newswire): revenue $5,145 million",
                "https://finviz.com/news/407240/infosys-differentiated-ai-strategy-and-a-sharp-focus-on-value-unlock-propels-29-sequential-growth-in-ai-revenues"),
    "infy-q2-call": ("Infosys Q2 FY27 earnings call transcript (StockAnalysis): AI revenue 10.5% of revenue, +29% QoQ; large deals $5.2B",
                     "https://stockanalysis.com/quote/nse/INFY/transcripts/775533-q2-26-27-media/"),
    "infy-q2-aim": ("Analytics India Magazine, Oct 2026: FY27 growth guidance cut to 1-2%, 62% of large deals net new",
                    "https://analyticsindiamag.com/ai-news/infosys-ai-revenue-rises-29-in-q2-fy27-growth-guidance-cut"),
    "infy-fy26": ("Indian Express, Apr 2026: FY26 growth 3.1%, large deal wins $14.9B; OpenAI deal and Topaz (Salil Parekh, CEO)",
                  "https://indianexpress.com/article/business/companies/infosys-logs-21-rise-in-q4-profit-ceo-cites-ai-led-transformation-10652739/"),
    "infy-sp-jd": ("Infosys careers: Specialist Programmer job description",
                   "https://digitalcareers.infosys.com/global-careers/company-job/description/reqid/154270BR"),
    "infy-pp": ("Infosys careers: Power Programmers / Strategic Technology Group", "https://www.infosys.com/careers/power-programmers.html"),
    "ctc-notice": ("College notice of the Infosys 2024/2025 batch drive: DSE Rs 6.25 LPA + Rs 75,000 joining bonus",
                   "https://hub.rgukt.ac.in/hub/academic/download/notice.upload_attach.8af5b11b1984086f.496e666f73797320526563727569746d656e74204e6f74696669636174696f6e2d4261746368203230323420262032303235202d2030312e30342e323032362e706466.pdf"),
    "tcs-sessions": ("Your repo purvammm/TCS_Sessions (all branches, read 8 Dec 2026)", "https://github.com/purvammm/TCS_Sessions"),
    "sb-qa": ("Your 50 Spring Boot & Microservices interview Q&A (TCS_Sessions, branch add-springboot-microservices-interview-qa)",
              "https://github.com/purvammm/TCS_Sessions/blob/add-springboot-microservices-interview-qa/springboot-microservices-interview-qa.md"),
    "top50": ("Your Infosys top-50 patterns guide for the 6 Dec test (Skill-Upgradation PR #14/#15)",
              "https://github.com/purvammm/Skill-Upgradation/pull/15"),
    "plan90": ("Your 90-day plan v2: resume rules, notice-period scripts (Skill-Upgradation, branch 90-day-version-2)",
               "https://github.com/purvammm/Skill-Upgradation/blob/90-day-version-2/90-day-salary-upgrade-plan.html"),
    "lc-1157c": ("Codeforces 1157 C1/C2, Increasing Subsequence (take from either end)", "https://codeforces.com/problemset/problem/1157/C2"),
    "jep421": ("JEP 421: Deprecate Finalization for Removal (Java 18)", "https://openjdk.org/jeps/421"),
    "jep444": ("JEP 444: Virtual Threads (final in Java 21)", "https://openjdk.org/jeps/444"),
    "rfc9457": ("RFC 9457: Problem Details for HTTP APIs", "https://www.rfc-editor.org/rfc/rfc9457"),
    "hashmap-src": ("OpenJDK HashMap source: DEFAULT_LOAD_FACTOR 0.75, TREEIFY_THRESHOLD 8, MIN_TREEIFY_CAPACITY 64",
                    "https://github.com/openjdk/jdk/blob/master/src/java.base/share/classes/java/util/HashMap.java"),
    # theory companion
    "infy-story": ("Infosys: Our story (founded 1981 by seven engineers with US$250)", "https://www.infosys.com/about/overview.html"),
    "infy-history": ("Companies History: Infosys founded in Pune in 1981, moved to Bangalore in 1983", "https://www.companieshistory.com/infosys/"),
    "infy-founders": ("Bajaj Finserv: Infosys milestones and the seven founders", "https://www.bajajfinserv.in/history-of-infosys"),
    "infy-clife": ("Infosys: Integrated compliance, the C-LIFE values", "https://www.infosys.com/about/esg/governance/integrated-compliance.html"),
    "infy-gec": ("Infosys: Training at the Global Education Center, Mysuru (inaugurated 2005)", "https://www.infosys.com/careers/graduates/global-education-center.html"),
    "infy-headcount": ("Economic Times HRWorld, Oct 2026: headcount 3,32,542 at 30 Sep 2026; attrition 12.7%",
                       "https://hr.economictimes.indiatimes.com/news/industry/infosys-adds-4480-employees-in-q2-fy27-attrition-falls-to-12-7/135144319"),
    "infy-ceo": ("Financial Express, Jul 2026: Ashiss Kumar Dash named CEO from 1 Apr 2027, succeeding Salil Parekh; Nandan Nilekani, Chairman",
                 "https://www.financialexpress.com/business/industry-who-is-ashiss-kumar-dash-infosys-picks-company-veteran-as-next-ceo-to-drive-bold-transformation-4300419/"),
    "silberschatz": ("Silberschatz, Galvin, Gagne, Operating System Concepts: the scheduling, page-replacement and Banker's examples used in ch. 22",
                     "https://www.os-book.com/"),
    "jls": ("The Java Language Specification (evaluation order, overload resolution, initialization)", "https://docs.oracle.com/javase/specs/"),
    "jep-list": ("OpenJDK JEP index (Java 9-25 features)", "https://openjdk.org/jeps/0"),
    "spring-ref": ("Spring Framework and Spring Boot reference documentation", "https://docs.spring.io/spring-boot/index.html"),
    "pg-window": ("PostgreSQL docs: window functions", "https://www.postgresql.org/docs/current/tutorial-window.html"),
    "sqlite-cte": ("SQLite docs: WITH clause and recursive CTEs", "https://www.sqlite.org/lang_with.html"),
    "angular-docs": ("Angular documentation (components, signals, control flow, DI)", "https://angular.dev/"),
    "mdn-js": ("MDN: JavaScript event loop, closures, hoisting", "https://developer.mozilla.org/en-US/docs/Web/JavaScript"),
    "owasp": ("OWASP Top 10", "https://owasp.org/www-project-top-ten/"),
    "jwt-rfc": ("RFC 7519: JSON Web Token", "https://www.rfc-editor.org/rfc/rfc7519"),
    "oauth-rfc": ("RFC 6749 (OAuth 2.0) and RFC 7636 (PKCE)", "https://www.rfc-editor.org/rfc/rfc6749"),
    "resnet": ("He et al., 2015: Deep Residual Learning for Image Recognition (ResNet)", "https://arxiv.org/abs/1512.03385"),
    "roberta": ("Liu et al., 2019: RoBERTa, a robustly optimized BERT pretraining approach", "https://arxiv.org/abs/1907.11692"),
    "rag": ("Lewis et al., 2020: Retrieval-Augmented Generation for knowledge-intensive NLP", "https://arxiv.org/abs/2005.11401"),
    "scrum": ("The Scrum Guide (2020)", "https://scrumguides.org/scrum-guide.html"),
}

PREP_TOOLBAR = """<strong>Infosys SP/DSE interview prep</strong>
  <a href="#plan">2-day plan</a> · <a href="#wingspan">Wingspan</a> · <a href="#greedy">Greedy</a> · <a href="#paper">Paper DSA</a> ·
  <a href="#java">Java</a> · <a href="#spring">Spring</a> · <a href="#sql">SQL</a> · <a href="#cs">DBMS/OS/CN</a> · <a href="#design">Design/Git</a> ·
  <a href="#hr">Resume &amp; HR</a> · <a href="#dayof">Day of</a>"""

THEORY_TOOLBAR = """<strong>Theory companion</strong>
  <a href="#contents">Contents</a> · <a href="#dsa">DSA</a> · <a href="#jvm">Java</a> · <a href="#coll">Collections</a> ·
  <a href="#conc">Threads</a> · <a href="#spring">Spring</a> · <a href="#dbms">DBMS</a> · <a href="#sql">SQL</a> · <a href="#os">OS</a> ·
  <a href="#cn">CN</a> · <a href="#lld">LLD</a> · <a href="#hld">HLD</a> · <a href="#frontend">Front end</a> · <a href="#company">Infosys &amp; HR</a>"""

BOOKS = {
    "prep": dict(
        out="infosys-interview-prep.html", dir="content", key="infy-f2f-ticks-v1",
        title="Infosys SP/DSE interview prep · 11 Dec 2026 · Purvam Prajapati", toolbar=PREP_TOOLBAR,
        footer="Infosys SP/DSE interview prep · Purvam Prajapati · 11 Dec 2026", embed_sans=False,
        order=["01-cover", "02-format", "03-plan", "04-wingspan", "05-greedy", "06-paper-dsa", "07-java",
               "08-spring", "09-sql", "10-cs", "11-design", "12-resume-hr", "13-day-of", "14-sources"]),
    "theory": dict(
        out="infosys-interview-theory.html", dir="content/theory", key="infy-theory-ticks-v1",
        title="Theory companion · Infosys SP/DSE interview · Purvam Prajapati", toolbar=THEORY_TOOLBAR,
        footer="Theory companion · Infosys SP/DSE interview · Purvam Prajapati", embed_sans=True,
        order=None),  # every content/theory/NN-*.html in name order
}

FMT = HtmlFormatter(nowrap=True)


def run_checks():
    with tempfile.TemporaryDirectory() as tmp:
        env = dict(os.environ, RUN_OUT=f"{tmp}/run.txt", MODERN_OUT=f"{tmp}/modern.txt")
        r = subprocess.run([str(HERE / "run_tests.sh")], capture_output=True, text=True, env=env)
        sys.stdout.write(r.stdout[-600:])
        if r.returncode != 0 or "SNIPPETS OK" not in r.stdout:
            sys.stderr.write(r.stdout[-3000:] + r.stderr[-3000:])
            sys.exit("Java checks failed: not building.")
        counts = [int(x) for x in re.findall(r"OK (\d+) checks", r.stdout)]
        outputs = {}
        for f in ("run.txt", "modern.txt"):
            text = pathlib.Path(tmp, f).read_text(encoding="utf-8")
            for block in re.split(r"^@@", text, flags=re.M)[1:]:
                name, _, body = block.partition("\n")
                if name.strip() != "END":
                    outputs[name.strip()] = body.rstrip("\n")
    return counts, outputs


def load_blocks(pattern, files, tag):
    out = {}
    for f in files:
        lines = f.read_text().splitlines()
        cur, buf = None, []
        for line in lines:
            m = re.match(r"\s*//@" + tag + r" (\w+)", line)
            if m:
                cur, buf = m.group(1), []
                continue
            if cur and re.match(r"\s*//@end", line):
                indent = min(len(l) - len(l.lstrip()) for l in buf if l.strip())
                out[cur] = "\n".join(l[indent:] for l in buf).rstrip()
                cur = None
                continue
            if cur:
                buf.append(line)
    return out


def run_js(snippets):
    outs = {}
    for sid, code in snippets.items():
        with tempfile.NamedTemporaryFile("w", suffix=".js", delete=False) as fh:
            fh.write(code)
            path = fh.name
        r = subprocess.run(["node", path], capture_output=True, text=True, timeout=30)
        os.unlink(path)
        if r.returncode != 0:
            sys.exit(f"JS snippet {sid} failed:\n{r.stderr}")
        outs[sid] = r.stdout.rstrip("\n")
    return outs


def code_block(code, label, lang="java"):
    lexer = {"java": JavaLexer, "sql": SqlLexer, "js": JavascriptLexer}[lang]()
    body = highlight(code, lexer, FMT)
    return (f'<figure class="code"><figcaption>{html.escape(label)}</figcaption>'
            f'<pre class="hl">{body}</pre></figure>')


def font_faces(embed_sans):
    out = []
    for weight, name in ((400, "Regular"), (700, "Bold")):
        data = base64.b64encode((HERE / "fonts" / f"JetBrainsMono-{name}.woff2").read_bytes()).decode()
        out.append('@font-face{font-family:"JB Mono";font-weight:%d;font-style:normal;'
                   'src:url(data:font/woff2;base64,%s) format("woff2");}' % (weight, data))
    if embed_sans:
        for style, name in (("normal", "NotoSans"), ("italic", "NotoSans-Italic")):
            data = base64.b64encode((HERE / "fonts" / f"{name}.woff2").read_bytes()).decode()
            out.append('@font-face{font-family:"Book Sans";font-weight:100 900;font-style:%s;'
                       'src:url(data:font/woff2;base64,%s) format("woff2");}' % (style, data))
    return "\n".join(out)


def main():
    counts, run_out = run_checks()
    sql_res = {**sql_checks.run_all(), **theory_sql.run_all()}
    queries = {q[0]: q for q in sql_checks.QUERIES + theory_sql.QUERIES}
    assert os_calc.check()
    java_files = [f for f in sorted((HERE / "java").glob("*.java")) if f.name not in ("Tests.java", "TheoryTests.java")]
    templates = load_blocks(None, java_files, "tpl")
    runs = load_blocks(None, java_files, "run")
    js_snips = load_blocks(None, sorted((HERE / "js").glob("*.js")), "js")
    js_out = run_js(js_snips)
    missing_out = set(runs) - set(run_out)
    if missing_out:
        sys.exit(f"snippets without captured output: {sorted(missing_out)}")
    reddit = json.loads((HERE / "sources.json").read_text())
    pages_file = HERE / "content" / "theory" / "pages.json"
    pages = json.loads(pages_file.read_text()) if pages_file.exists() else {}
    used = {"code": set(), "run": set(), "sql": set(), "calc": set(), "js": set()}

    total_checks = sum(counts)
    for name, book in BOOKS.items():
        cite_num, cite_list = {}, []

        def cite(key, kind):
            if key not in cite_num:
                if kind == "r":
                    if key not in reddit:
                        sys.exit(f"unknown reddit id {key}")
                    m = reddit[key]
                    label, url = f'r/infosys, {m["date"]}: {m["title"]}', m["url"]
                else:
                    if key not in WEB:
                        sys.exit(f"unknown web source {key}")
                    label, url = WEB[key]
                cite_num[key] = len(cite_list) + 1
                cite_list.append((cite_num[key], label, url))
            n = cite_num[key]
            return f'<a class="ref" href="#src-{n}">{n}</a>'

        def repl(m):
            kind, arg = m.group(1), m.group(2).strip()
            if kind == "code":
                if arg not in templates:
                    sys.exit(f"unknown template {arg}")
                used["code"].add(arg)
                return code_block(templates[arg], f"Java · {arg} · tested")
            if kind == "run":
                if arg not in runs:
                    sys.exit(f"unknown snippet {arg}")
                used["run"].add(arg)
                ver = "Java 21" if arg.startswith("M") else "Java 8+"
                return (f"<div class='runcard'>{code_block(runs[arg], f'{ver} · {arg} · what does it print?')}"
                        f"<figure class='out'><figcaption>Output, captured when this book was built</figcaption>"
                        f"<pre>{html.escape(run_out[arg])}</pre></figure></div>")
            if kind == "js":
                if arg not in js_snips:
                    sys.exit(f"unknown js snippet {arg}")
                used["js"].add(arg)
                return (f"<div class='runcard'>{code_block(js_snips[arg], f'JavaScript · {arg} · what does it print?', 'js')}"
                        f"<figure class='out'><figcaption>Output from Node.js, captured at build time</figcaption>"
                        f"<pre>{html.escape(js_out[arg])}</pre></figure></div>")
            if kind == "sql":
                if arg not in queries:
                    sys.exit(f"unknown query {arg}")
                used["sql"].add(arg)
                qid, title, sql, expected, note = queries[arg]
                cols, rows = sql_res[arg]
                table = "<table class='res'><thead><tr>" + "".join(f"<th>{html.escape(c)}</th>" for c in cols) + "</tr></thead><tbody>"
                for r in rows:
                    table += "<tr>" + "".join(f"<td>{html.escape('NULL' if v is None else str(v))}</td>" for v in r) + "</tr>"
                table += "</tbody></table>"
                caption = "Result (ran on the sample tables)" if expected is not None else "Table after the DELETE"
                note_html = f"<p class='note'>{html.escape(note)}</p>" if note else ""
                return (f"<div class='sqlcard keep'><h4><span class='qid'>{qid}</span> {html.escape(title)}</h4>"
                        f"{code_block(sql, 'SQL · ' + qid + ' · checked', 'sql')}"
                        f"<div class='rescap'>{caption}</div>{table}{note_html}</div>")
            if kind == "calc":
                used["calc"].add(arg)
                return os_calc.render(arg)
            if kind == "page":
                return str(pages.get(arg, "–"))
            if kind in ("r", "w"):
                refs = [cite(k.strip(), kind) for k in arg.split(",") if k.strip()]
                return "<sup class='refs'>" + ",".join(refs) + "</sup>"
            sys.exit(f"unknown marker {kind}")

        cdir = HERE / book["dir"]
        files = [cdir / f"{n}.html" for n in book["order"]] if book["order"] else sorted(cdir.glob("[0-9][0-9]-*.html"))
        parts = []
        for f in files:
            text = f.read_text()
            if name == "theory":   # invisible marker so paginate.py can find each chapter's first page
                text = re.sub(r'(<section class="chapter[^"]*" id="([\w-]+)">)',
                              r'\1<span class="pgmark">@@PG:\2@@</span>', text)
            parts.append(re.sub(r"\{\{(code|run|js|sql|calc|page|r|w):([^}]+)\}\}", repl, text))
        body = "\n".join(parts)
        src_html = "<ol class='sources'>" + "".join(
            f"<li id='src-{n}'><span class='sn'>{n}</span> {html.escape(label)}<br><a href='{html.escape(url)}'>{html.escape(url)}</a></li>"
            for n, label, url in cite_list) + "</ol>"
        if name == "prep":
            stats = (f"{counts[0]:,} Java checks passed (javac --release 8), {len(sql_checks.QUERIES)} SQL answers run on SQLite, "
                     f"{len([t for t in templates if t[0] in 'GWDJ'])} code templates, {len(cite_list)} sources cited")
        else:
            stats = (f"{total_checks:,} Java checks passed; {len(runs)} Java and {len(js_snips)} JavaScript snippets run with "
                     f"their real output printed; {len(theory_sql.QUERIES) + len(sql_checks.QUERIES)} SQL queries run on SQLite; "
                     f"OS and subnet tables computed and checked against textbook values; {len(cite_list)} sources cited")
        body = body.replace("{{sources}}", src_html).replace("{{stats}}", stats)
        left = re.search(r"\{\{(code|run|js|sql|calc|page|r|w|sources|stats)\b", body)
        if left:
            sys.exit(f"{name}: unreplaced marker: " + body[left.start():left.start() + 60])
        css = (HERE / "style.css").read_text().replace("__FOOTER__", book["footer"])
        if book["embed_sans"]:
            css += '\n:root { --sans: "Book Sans", "Noto Sans", "Segoe UI", Roboto, Arial, "JB Mono", sans-serif; }\n'
        css += (HERE / "theory.css").read_text() if name == "theory" else ""
        pyg = HtmlFormatter(style="default").get_style_defs(".hl")
        page = (HERE / "content" / "_shell.html").read_text()
        page = (page.replace("__TITLE__", html.escape(book["title"])).replace("<!--TOOLBAR-->", book["toolbar"])
                    .replace("__STORE_KEY__", book["key"])
                    .replace("/*FONTS*/", font_faces(book["embed_sans"]))
                    .replace("/*CSS*/", css + "\n" + pyg + "\n" + (HERE / "code.css").read_text())
                    .replace("<!--BODY-->", body))
        (HERE.parent / book["out"]).write_text(page)
        print(f"wrote {book['out']}: {len(page)//1024} KB; {stats}")

    for kind, have in (("code", templates), ("run", runs), ("sql", queries), ("js", js_snips),
                       ("calc", os_calc.RENDER)):
        missing = set(have) - used[kind]
        if missing:
            sys.exit(f"never printed ({kind}): {sorted(missing)}")


if __name__ == "__main__":
    main()
