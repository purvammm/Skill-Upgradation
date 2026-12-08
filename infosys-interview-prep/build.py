#!/usr/bin/env python3
"""Build ../infosys-interview-prep.html from content/*.html, java/*.java and sql_checks.py.

Markers in the content files:
  {{code:ID}}       Java between //@tpl ID and //@end, syntax highlighted
  {{sql:ID}}        a query from sql_checks.QUERIES with the result table from the real run
  {{r:id1,id2}}     Reddit thread citations (metadata in sources.json), numbered in order of use
  {{w:key}}         web citations (WEB below)
  {{sources}}       the numbered source list
  {{stats}}         check counts from this build

The build stops if any Java check or SQL check fails, if a marker is unknown, or if a
template is never printed.
"""
import base64, html, json, pathlib, re, subprocess, sys

from pygments import highlight
from pygments.formatters import HtmlFormatter
from pygments.lexers import JavaLexer, SqlLexer

import sql_checks

HERE = pathlib.Path(__file__).resolve().parent
OUT = HERE.parent / "infosys-interview-prep.html"

WEB = {
    "infy-q2": ("Infosys Q2 FY27 press release, 23 Oct 2026 (via Finviz/PR Newswire): revenue $5,145 million, AI-first positioning",
                "https://finviz.com/news/407240/infosys-differentiated-ai-strategy-and-a-sharp-focus-on-value-unlock-propels-29-sequential-growth-in-ai-revenues"),
    "infy-q2-call": ("Infosys Q2 FY27 earnings call transcript (StockAnalysis): AI revenue 10.5% of revenue, +29% QoQ; large deals $5.2B",
                     "https://stockanalysis.com/quote/nse/INFY/transcripts/775533-q2-26-27-media/"),
    "infy-q2-aim": ("Analytics India Magazine, Oct 2026: FY27 growth guidance cut to 1-2%, 62% of large deals net new",
                    "https://analyticsindiamag.com/ai-news/infosys-ai-revenue-rises-29-in-q2-fy27-growth-guidance-cut"),
    "infy-fy26": ("Indian Express, Apr 2026: FY26 growth 3.1%, large deal wins $14.9B (Salil Parekh, CEO)",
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
}

ORDER = ["01-cover", "02-format", "03-plan", "04-wingspan", "05-greedy", "06-paper-dsa", "07-java",
         "08-spring", "09-sql", "10-cs", "11-design", "12-resume-hr", "13-day-of", "14-sources"]


def run_java():
    r = subprocess.run([str(HERE / "run_tests.sh")], capture_output=True, text=True)
    sys.stdout.write(r.stdout[-400:])
    if r.returncode != 0 or "OK " not in r.stdout:
        sys.stderr.write(r.stderr[-2000:])
        sys.exit("Java checks failed: not building.")
    return int(re.search(r"OK (\d+) checks", r.stdout).group(1))


def load_templates():
    tpl = {}
    for f in sorted((HERE / "java").glob("*.java")):
        if f.name == "Tests.java":
            continue
        lines = f.read_text().splitlines()
        cur, buf = None, []
        for line in lines:
            m = re.match(r"\s*//@tpl (\w+)", line)
            if m:
                cur, buf = m.group(1), []
                continue
            if re.match(r"\s*//@end", line):
                indent = min(len(l) - len(l.lstrip()) for l in buf if l.strip())
                tpl[cur] = "\n".join(l[indent:] for l in buf).rstrip()
                cur = None
                continue
            if cur:
                buf.append(line)
    return tpl


FMT = HtmlFormatter(nowrap=True)


def code_block(code, label, lang="java"):
    lexer = JavaLexer() if lang == "java" else SqlLexer()
    body = highlight(code, lexer, FMT)
    return (f'<figure class="code"><figcaption>{html.escape(label)}</figcaption>'
            f'<pre class="hl">{body}</pre></figure>')


def font_faces():
    out = []
    for weight, name in ((400, "Regular"), (700, "Bold")):
        data = base64.b64encode((HERE / "fonts" / f"JetBrainsMono-{name}.woff2").read_bytes()).decode()
        out.append('@font-face{font-family:"JB Mono";font-weight:%d;font-style:normal;'
                   'src:url(data:font/woff2;base64,%s) format("woff2");}' % (weight, data))
    return "\n".join(out)


def main():
    java_checks = run_java()
    sql_results = sql_checks.run_all()
    queries = {q[0]: q for q in sql_checks.QUERIES}
    templates = load_templates()
    reddit = json.loads((HERE / "sources.json").read_text())
    used_tpl, used_sql = set(), set()
    cite_num, cite_list = {}, []

    def cite(key, kind):
        if key not in cite_num:
            if kind == "r":
                if key not in reddit:
                    sys.exit(f"unknown reddit id {key}")
                m = reddit[key]
                label = f'r/infosys, {m["date"]}: {m["title"]}'
                url = m["url"]
            else:
                if key not in WEB:
                    sys.exit(f"unknown web source {key}")
                label, url = WEB[key]
            cite_num[key] = len(cite_list) + 1
            cite_list.append((cite_num[key], label, url))
        n = cite_num[key]
        return f'<a class="ref" href="#src-{n}">{n}</a>'

    def repl(m):
        kind, arg = m.group(1), m.group(2)
        if kind == "code":
            if arg not in templates:
                sys.exit(f"unknown template {arg}")
            used_tpl.add(arg)
            return code_block(templates[arg], f"Java · {arg} · tested")
        if kind == "sql":
            if arg not in queries:
                sys.exit(f"unknown query {arg}")
            used_sql.add(arg)
            qid, title, sql, expected, note = queries[arg]
            cols, rows = sql_results[arg]
            table = "<table class='res'><thead><tr>" + "".join(f"<th>{html.escape(c)}</th>" for c in cols) + "</tr></thead><tbody>"
            for r in rows:
                table += "<tr>" + "".join(f"<td>{html.escape('NULL' if v is None else str(v))}</td>" for v in r) + "</tr>"
            table += "</tbody></table>"
            caption = "Result (ran on the sample tables)" if expected is not None else "Table after the DELETE"
            note_html = f"<p class='note'>{html.escape(note)}</p>" if note else ""
            return (f"<div class='sqlcard keep'><h4><span class='qid'>{qid}</span> {html.escape(title)}</h4>"
                    f"{code_block(sql, 'SQL · ' + qid + ' · checked')}"
                    f"<div class='rescap'>{caption}</div>{table}{note_html}</div>")
        if kind in ("r", "w"):
            refs = [cite(k.strip(), kind) for k in arg.split(",") if k.strip()]
            return "<sup class='refs'>" + ",".join(refs) + "</sup>"
        if kind == "stats":
            return arg  # replaced later
        sys.exit(f"unknown marker {kind}")

    parts = []
    for name in ORDER:
        text = (HERE / "content" / f"{name}.html").read_text()
        text = re.sub(r"\{\{(code|sql|r|w):([^}]+)\}\}", repl, text)
        parts.append(text)
    body = "\n".join(parts)

    missing_tpl = set(templates) - used_tpl
    missing_sql = set(queries) - used_sql
    if missing_tpl or missing_sql:
        sys.exit(f"not printed: templates {sorted(missing_tpl)} queries {sorted(missing_sql)}")

    src_html = "<ol class='sources'>" + "".join(
        f"<li id='src-{n}'><span class='sn'>{n}</span> {html.escape(label)}<br><a href='{html.escape(url)}'>{html.escape(url)}</a></li>"
        for n, label, url in cite_list) + "</ol>"
    stats = (f"{java_checks:,} Java checks passed (javac --release 8), {len(sql_results)} SQL answers run on SQLite, "
             f"{len(templates)} code templates, {len(cite_list)} sources cited")
    body = body.replace("{{sources}}", src_html).replace("{{stats}}", stats)
    if "{{" in body:
        sys.exit("unreplaced marker: " + body[body.index("{{"):body.index("{{") + 60])

    css = (HERE / "style.css").read_text()
    pyg = HtmlFormatter(style="default").get_style_defs(".hl")
    page = (HERE / "content" / "_shell.html").read_text()
    page = (page.replace("/*FONTS*/", font_faces()).replace("/*CSS*/", css + "\n" + pyg + "\n" + (HERE / "code.css").read_text())
                .replace("<!--BODY-->", body))
    OUT.write_text(page)
    print(f"wrote {OUT.name}: {len(page)//1024} KB; {stats}")


if __name__ == "__main__":
    main()
