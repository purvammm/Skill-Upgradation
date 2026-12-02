#!/usr/bin/env python3
"""Builds ../infosys-top50-patterns.html from content.py and the tested code in java/.

1. Runs ./run_tests.sh and refuses to build if any check fails.
2. Cuts each template out of java/*.java (between //@tpl ID and //@end).
3. Renders one self-contained HTML file (no external requests).
"""
import html
import json
import re
import subprocess
import sys
from collections import Counter, defaultdict
from datetime import date
from pathlib import Path

from pygments import highlight
from pygments.formatters import HtmlFormatter
from pygments.lexers import JavaLexer

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import content as C  # noqa: E402
import qcheck  # noqa: E402
import questions as QS  # noqa: E402

OUT = HERE.parent / "infosys-top50-patterns.html"
E = html.escape


# ------------------------------------------------------------------ inputs
def run_tests():
    r = subprocess.run(["bash", str(HERE / "run_tests.sh")], capture_output=True, text=True)
    out = r.stdout + r.stderr
    m = re.search(r"All checks passed: (\d+) checks", out)
    if r.returncode != 0 or not m:
        print(out)
        sys.exit("tests failed: not building")
    perf = [ln for ln in out.splitlines() if ln.startswith("P") and " ms" in ln]
    return int(m.group(1)), perf


def load_templates():
    tpl = {}
    for f in sorted((HERE / "java").glob("Day*.java")):
        text = f.read_text()
        for m in re.finditer(r"//@tpl (\w+)\n(.*?)//@end", text, re.S):
            tpl[m.group(1)] = m.group(2).rstrip()
    return tpl


LCQ = json.loads((HERE / "leetcode.json").read_text())
CODEBOOK = json.loads((HERE / "codebook_days.json").read_text())
FORMATTER = HtmlFormatter(nowrap=True)


PLAIN = re.compile(r'<span class="(?:w|p|n|o|nv|na)">([^<]*)</span>')


def code_block(src):
    hl = PLAIN.sub(r"\1", highlight(src, JavaLexer(), FORMATTER))   # unstyled spans only add bytes
    return '<pre class="code"><code>' + hl + "</code></pre>"


def nice_date(d):
    months = "Jan Feb Mar Apr May Jun Jul Aug Sep Oct Nov Dec".split()
    parts = d.split("-")
    if len(parts) == 3:
        return f"{int(parts[2])} {months[int(parts[1]) - 1]} {parts[0]}"
    return f"{months[int(parts[1]) - 1]} {parts[0]}"


def src_links(keys):
    out = []
    for k in keys:
        label, url = C.SOURCES[k]
        short = "Reddit" if "reddit.com" in url else "LeetCode" if "leetcode.com" in url else label.split(":")[0]
        out.append(f'<a href="{E(url)}" title="{E(label)}" rel="noopener" target="_blank">{E(short)}</a>')
    return ", ".join(out)


def practice_links(items):
    out = []
    for it in items:
        if isinstance(it, tuple):
            out.append(f'<li><a href="{E(it[1])}" target="_blank" rel="noopener">{E(it[0])}</a></li>')
            continue
        q = LCQ[it]
        if not q or q.get("isPaidOnly"):
            sys.exit(f"practice problem not free or missing: {it}")
        num = q["questionFrontendId"]
        cb = CODEBOOK.get(num)
        mark = f' <span class="cb" title="Already in your LeetCode codebook">codebook Day {cb["day"]}</span>' if cb else ""
        out.append(f'<li><a href="https://leetcode.com/problems/{it}/" target="_blank" rel="noopener">LC {num} · {E(q["title"])}</a>'
                   f' <span class="diff d-{q["difficulty"].lower()}">{q["difficulty"]}</span>{mark}</li>')
    return "<ul class=\"practice\">" + "".join(out) + "</ul>"


# ------------------------------------------------------------------ sections
def bank_rows():
    rows = sorted(enumerate(C.BANK), key=lambda t: t[1][0], reverse=True)
    return rows


def pattern_index():
    return {p["id"]: p for p in C.PATTERNS}



KIND = {"infosys": ("Infosys 2026", "k-infosys"), "repeat": ("Infosys repeat", "k-repeat"), "practice": ("Practice", "k-practice")}


def cons_label(q):
    n = q["cons_note"]
    if n == "estimated":
        return "my estimate; the reports do not give limits" if q["kind"] != "practice" else "my choice"
    return n


def lc_link(slug):
    qd = LCQ[slug]
    return f'<a href="https://leetcode.com/problems/{slug}/" target="_blank" rel="noopener">LC {qd["questionFrontendId"]} · {E(qd["title"])}</a>'


def question_panel(q, k, p):
    label, cls = KIND[q["kind"]]
    srcs = f' <span class="src">{src_links(q["src"])}</span>' if q["src"] else ""
    story = "".join(f"<p>{E(x)}</p>" for x in q["story"])
    inp = "".join(f"<li>{E(x)}</li>" for x in q["inp"])
    cons = "".join(f"<li>{E(x)}</li>" for x in q["cons"])
    samples = ""
    for i, (si, so, why) in enumerate(q["samples"], 1):
        w = f'<p class="why">{E(why)}</p>' if why else ""
        tag = ' <span class="added" title="Not in the candidates\' reports: from LeetCode or a classic source, or written by me; the output is computed by the tested code">added</span>' if q["added"][i - 1] else ""
        samples += (f'<div class="sample"><div><h6>Sample {i}: input{tag}</h6><pre>{E(si)}</pre></div>'
                    f'<div><h6>Output</h6><pre>{E(so)}</pre></div>{w}</div>')
    note = f'<p class="qnote"><b>From the reports:</b> {E(q["note"])}</p>' if q["note"] else ""
    same = f" Same task: {lc_link(q['lc'])}." if q["lc"] else ""
    return f"""
<div class="qpanel" id="{p['id']}-q{k}" data-kind="{q['kind']}" hidden>
  <div class="qhead"><span class="qnum">Q{k}</span><b class="qtitle">{E(q['title'])}</b>
    <span class="k {cls}">{label}</span><span class="qwhen">{E(q['when'])}</span>{srcs}</div>
  <div class="qtext">{story}</div>
  <div class="qio"><div><h5>Input</h5><ul class="mono">{inp}</ul></div><div><h5>Output</h5><p>{E(q['out'])}</p></div></div>
  <h5>Constraints <span class="muted small">({E(cons_label(q))})</span></h5><ul class="mono">{cons}</ul>
  <div class="samples">{samples}</div>
  {note}
  <details class="qsol"><summary>Pattern and solution</summary>
    <p>Pattern <a href="#{p['id']}">{p['id']} · {E(p['title'])}</a>. Solved by <code>{E(q['fn'])}</code> in the code of this card; every sample above was run through it.{same}</p>
  </details>
</div>"""


def question_block(p, qs):
    if not qs:
        return ""
    btns = "".join(
        f'<button type="button" class="qbtn{" qb-infosys" if q["kind"] == "infosys" else ""}" data-q="{p["id"]}-q{k}" '
        f'title="{E(q["title"])} ({KIND[q["kind"]][0]})">Q{k}</button>'
        for k, q in enumerate(qs, 1))
    panels = "".join(question_panel(q, k, p) for k, q in enumerate(qs, 1))
    n_inf = sum(q["kind"] != "practice" for q in qs)
    return f"""
  <div class="qbar"><span class="qlabel">Questions</span>{btns}
    <button type="button" class="qall">Show all</button><button type="button" class="qnone">Hide</button>
    <span class="muted small">{len(qs)} questions, {n_inf} from Infosys papers</span></div>
  {panels}"""


def card(p, tpl, reports, repeats, qs):
    pid = p["id"]
    rep = reports.get(pid, [])
    old = repeats.get(pid, [])
    badges = [f'<span class="b slot">{E(p["slot"])}</span>', f'<span class="b prio p-{p["prio"].lower()}">{p["prio"]}</span>']
    if rep:
        badges.append(f'<span class="b seen" title="Questions in the 2026 bank below that use this pattern">2026: {len(rep)}</span>')
    if old:
        badges.append(f'<span class="b old" title="Reports 2019-2026 in the community question bank">older: {sum(r[1] for r in old)}</span>')
    codes = "".join(code_block(tpl[t]) for t in p["tpl"])
    ev = ""
    if rep:
        items = "".join(
            f'<li><a href="#q{i}">{E(nice_date(r[0]))} · {E(r[1]) + " " if r[1] != "Unclear" else ""}{E(r[2])}</a>: {E(r[3])}</li>'
            for i, r in rep)
        ev += f"<h4>Seen in 2026</h4><ul class=\"ev\">{items}</ul>"
    if old:
        items = "".join(f"<li>{E(r[0])} <span class=\"muted\">({r[1]} reports)</span></li>" for r in old)
        ev += f"<h4>Older Infosys repeats</h4><ul class=\"ev\">{items}</ul>"
    cb = f'<p class="muted small">Related day in your codebook and 29-day plan: {E(p["codebook"])}.</p>' if p.get("codebook") else ""
    checks = "".join(
        f'<label><input type="checkbox" data-k="{pid}-{k}"> {lab}</label>'
        for k, lab in (("r", "Read"), ("w", "Wrote from memory"), ("p", "Practised")))
    return f"""
<article class="card" id="{pid}" data-prio="{p['prio']}" data-day="{p['day']}">
  <header><span class="pid">{pid[1:]}</span><h3>{E(p['title'])}</h3><div class="badges">{''.join(badges)}</div></header>
  {question_block(p, qs)}
  <div class="two">
    <div><h4>Spot it</h4><p>{E(p['spot'])}</p></div>
    <div><h4>Idea</h4><p>{E(p['idea'])}</p></div>
  </div>
  <div class="codewrap"><button class="reveal" type="button">Show code</button>{codes}</div>
  <dl class="facts"><dt>Cost</dt><dd>{E(p['cost'])}</dd><dt>Trap</dt><dd>{E(p['trap'])}</dd></dl>
  {ev}
  <h4>Practice</h4>{practice_links(p['practice'])}
  {cb}
  <div class="ticks">{checks}</div>
</article>"""


DAYS = {
    1: ("Day 1 · Thu 3 Dec", "Lock in Q1 and Q2",
        "In the 22 and 29 Nov reports, most 12/12 scores are on Q1 and Q2, and those problems were greedy, counting, prefix sums, two pointers, heaps and binary search. A 12/12 there is the usual route to an interview."),
    2: ("Day 2 · Fri 4 Dec", "Dynamic programming: where SP is decided",
        "In the Nov papers, Q3 was a DP with one extra state almost every time: last colour, direction, cans used, a waiting tile. Q4 was counting DP, interval DP, game theory or a tree problem."),
    3: ("Day 3 · Sat 5 Dec", "Graphs, trees and the Q4 toolbox, then a rehearsal",
        "Graph and tree problems appear less often in the November reports, but they show up as Q3 and Q4 (Dijkstra with a pass, rerooting, LCA with a moving root). Finish early and sleep."),
}

SCHEDULE = [
    ("Thu 3 Dec", "Day 1: Q1 and Q2 patterns", [
        ("09:00-09:30", 'Java kit (<a href="#kit">P00</a>): type the reader and the main from memory; run them on one-value-per-line input and on space-separated input.'),
        ("09:30-12:30", '<a href="#P01">P01</a>-<a href="#P10">P10</a>, about 15 minutes each.'),
        ("13:30-16:00", '<a href="#P11">P11</a>-<a href="#P19">P19</a>.'),
        ("16:30-18:00", 'Timed drill, 45 minutes each, with your own main: day pass (<a href="#P02">P02</a>) and clear stretches (<a href="#P15">P15</a>) from the 29 Nov paper.'),
        ("evening", "Anki reviews (about 20 minutes). Re-write any Must card you could not write from memory."),
    ]),
    ("Fri 4 Dec", "Day 2: DP", [
        ("09:00-12:30", '<a href="#P20">P20</a>-<a href="#P29">P29</a>.'),
        ("13:30-16:30", '<a href="#P30">P30</a>-<a href="#P37">P37</a>; <a href="#P38">P38</a>-<a href="#P39">P39</a> only if you are ahead.'),
        ("17:00-18:30", 'Timed drill: trophy stack (<a href="#P26">P26</a>) and hallway tiling (<a href="#P21">P21</a>). Then re-write the three Day 1 templates you were slowest on.'),
        ("evening", "Anki reviews."),
    ]),
    ("Sat 5 Dec", "Day 3: graphs, trees, rehearsal", [
        ("09:00-12:00", '<a href="#P40">P40</a>-<a href="#P47">P47</a>. <a href="#P48">P48</a>-<a href="#P50">P50</a> are Stretch: read the Spot it line and move on if short of time.'),
        ("13:00-16:00", 'Rehearsal, 3 hours, exam rules: pastries (<a href="#P05">P05</a>), signals (<a href="#P13">P13</a>), snowplow (<a href="#P29">P29</a>), fort towers (<a href="#P37">P37</a>). Write your own samples and a brute force to compare.'),
        ("16:30-17:30", 'Go through your mistakes, then read <a href="#examday">exam day</a>. Pack the admit card and ID.'),
        ("night", "7+ hours of sleep. No new topics after 6 pm."),
    ]),
    ("Sun 6 Dec", "Exam", [
        ("morning", 'Read the <a href="#finder">pattern finder</a> once, then the Java traps. Nothing new.'),
    ]),
]


def build():
    checks, perf = run_tests()
    n_qsamples = qcheck.check(QS.QUESTIONS)
    tpl = load_templates()
    by_pid = defaultdict(list)
    for q in QS.QUESTIONS:
        for k in q["src"]:
            if k not in C.SOURCES:
                sys.exit(f"unknown source {k} in question {q['title']}")
        if q["lc"] and q["lc"] not in LCQ:
            sys.exit(f"LeetCode slug not verified: {q['lc']}")
        by_pid[q["pid"]].append(q)
    missing = [p["id"] for p in C.PATTERNS if len(by_pid[p["id"]]) < 2]
    if missing:
        sys.exit(f"patterns with fewer than 2 questions: {missing}")
    pats = pattern_index()
    for p in C.PATTERNS:
        for t in p["tpl"]:
            if t not in tpl:
                sys.exit(f"missing template {t}")
    reports = defaultdict(list)
    for i, r in enumerate(C.BANK):
        for pid in dict.fromkeys(r[4]):
            reports[pid].append((i, r))
    for pid in reports:
        reports[pid].sort(key=lambda t: t[1][0], reverse=True)
    repeats = defaultdict(list)
    for r in C.REPEATS:
        for pid in r[3]:
            repeats[pid].append(r)

    prio_count = {d: Counter(p["prio"] for p in C.PATTERNS if p["day"] == d) for d in DAYS}
    nov = [r for r in C.BANK if r[0].startswith("2026-11")]
    slot_topics = Counter()

    # ---------- page parts
    facts = "".join(
        f"<tr><th>{E(t)}</th><td>{E(d)} <span class=\"src\">{src_links(s)}</span></td></tr>" for t, d, s in C.FACTS)
    sched = ""
    for day, title, blocks in SCHEDULE:
        rows = "".join(f"<tr><td class=\"t\">{E(t)}</td><td>{h}</td></tr>" for t, h in blocks)
        sched += f"<div class=\"sday\"><h3>{E(day)} · {E(title)}</h3><table class=\"sched\">{rows}</table></div>"
    finder = "".join(
        "<tr><td>{}</td><td>{}</td></tr>".format(
            E(clue), " ".join(f'<a class="pl" href="#{pid}">{pid} {E(pats[pid]["title"])}</a>' for pid in ids))
        for clue, ids in C.FINDER)

    day_html = ""
    for d, (head, goal, why) in DAYS.items():
        pc = prio_count[d]
        cards = "".join(card(p, tpl, reports, repeats, by_pid[p["id"]]) for p in C.PATTERNS if p["day"] == d)
        ids = [p["id"] for p in C.PATTERNS if p["day"] == d]
        toc = " ".join(f'<a href="#{i}" class="toc-{pats[i]["prio"].lower()}">{i[1:]}</a>' for i in ids)
        day_html += f"""
<section id="day{d}" class="day">
  <div class="dayhead">
    <p class="kicker">{E(head)}</p><h2>{E(goal)}</h2>
    <p>{E(why)}</p>
    <p class="muted">{pc['Must']} Must · {pc['Should']} Should · {pc['Stretch']} Stretch. <span class="dprog" data-day="{d}"></span></p>
    <p class="toc">{toc}</p>
    <p class="dq"><button type="button" class="dq-show" data-day="{d}">Show all questions of this day</button>
       <button type="button" class="dq-hide" data-day="{d}">Hide them</button></p>
  </div>
  {cards}
</section>"""

    bank = ""
    for i, r in bank_rows():
        d, rnd, slot, q, ids, appr, srcs = r
        links = " ".join(f'<a class="pl" href="#{pid}">{pid}</a>' for pid in ids)
        bank += (f'<tr id="q{i}"><td class="nowrap">{E(nice_date(d))}</td><td>{E(rnd)}</td><td>{E(slot)}</td>'
                 f"<td>{E(q)}</td><td class=\"nowrap\">{links}</td><td>{E(appr)}</td><td class=\"src\">{src_links(srcs)}</td></tr>")
    rep_rows = "".join(
        "<tr><td>{}</td><td>{}</td><td>{}</td><td>{}</td></tr>".format(
            E(name), n, E(role), " ".join(f'<a class="pl" href="#{pid}">{pid}</a>' for pid in ids))
        for name, n, role, ids in C.REPEATS)
    src_groups = {"Reddit": [], "LeetCode Discuss": [], "Other": []}
    for k, (label, url) in C.SOURCES.items():
        g = "Reddit" if "reddit.com" in url else "LeetCode Discuss" if "leetcode.com" in url else "Other"
        src_groups[g].append(f'<li><a href="{E(url)}" target="_blank" rel="noopener">{E(label)}</a></li>')
    sources = "".join(f"<h3>{g}</h3><ul class=\"srcs\">{''.join(v)}</ul>" for g, v in src_groups.items())
    perf_html = "".join(f"<li>{E(x)}</li>" for x in perf)

    kit = code_block(tpl["P00"]) + code_block(tpl["P00main"])
    pyg_css = FORMATTER.get_style_defs(".code")
    n_nov = len(nov)
    page = PAGE.format(
        css=CSS + pyg_css, built=E(C.BUILT), exam=C.EXAM_DATE, n_bank=len(C.BANK), n_nov=n_nov,
        n_src=len(C.SOURCES), checks=f"{checks:,}", facts=facts, sched=sched, finder=finder, kit=kit,
        days=day_html, bank=bank, repeats=rep_rows, sources=sources, perf=perf_html, js=JS,
        n_reddit=len(src_groups["Reddit"]), n_lc=len(src_groups["LeetCode Discuss"]),
        n_q=len(QS.QUESTIONS), n_qinf=sum(q["kind"] == "infosys" for q in QS.QUESTIONS),
        n_qrep=sum(q["kind"] == "repeat" for q in QS.QUESTIONS), n_qs=n_qsamples)
    OUT.write_text(page)
    print(f"wrote {OUT} ({len(page) // 1024} KB), {checks} checks, {len(C.BANK)} bank rows, "
          f"{len(QS.QUESTIONS)} questions, {n_qsamples} samples checked")


CSS = r"""
.qbar{display:flex;flex-wrap:wrap;gap:6px;align-items:center;margin:12px 0 6px;padding:8px 10px;background:#fafbfc;border:1px solid var(--line);border-radius:10px}
.qlabel{font-size:12px;font-weight:700;text-transform:uppercase;letter-spacing:.07em;color:var(--muted);margin-right:4px}
.qbtn{font:700 13.5px var(--mono);border:1px solid #b5cdf2;background:#eef3fb;color:#174a99;border-radius:8px;padding:5px 11px;cursor:pointer;min-width:44px}
.qbtn.qb-infosys{border-color:#f2c79c;background:#fff4e8;color:#8a3c10}
.qbtn.on{background:#174a99;color:#fff;border-color:#174a99}
.qbtn.qb-infosys.on{background:#8a3c10;border-color:#8a3c10}
.qall,.qnone,.dq button,#qshow,#qhide{font:inherit;font-size:13px;border:1px solid var(--line);background:#fff;border-radius:8px;padding:4px 10px;cursor:pointer;color:var(--ink)}
.qpanel{border:1px solid var(--line);border-left:4px solid #e0a46a;border-radius:10px;padding:12px 16px;margin:10px 0;background:#fffdfa}
.qpanel[data-kind="practice"]{border-left-color:#8fb3e8;background:#fcfdff}
.qpanel[data-kind="repeat"]{border-left-color:#c9a3e0}
.qhead{display:flex;flex-wrap:wrap;gap:4px 10px;align-items:baseline;margin-bottom:4px}
.qnum{font:700 13px var(--mono);background:var(--ink);color:#fff;border-radius:6px;padding:1px 7px}
.qtitle{font-size:16.5px}
.k{font-size:11.5px;border-radius:999px;padding:1px 8px;border:1px solid var(--line);white-space:nowrap}
.k-infosys{background:#fff4e8;border-color:#f2c79c;color:#8a3c10}
.k-repeat{background:#f2ecf8;border-color:#d4c4e6;color:#5c3f80}
.k-practice{background:#eef3fb;border-color:#b5cdf2;color:#174a99}
.qwhen{font-size:13px;color:var(--muted)}
.qtext p{margin:6px 0}
.qio{display:grid;grid-template-columns:1fr 1fr;gap:0 22px}
h5{font-size:12px;text-transform:uppercase;letter-spacing:.06em;color:var(--muted);margin:10px 0 3px}
h6{font-size:12px;margin:0 0 3px;color:var(--muted);font-weight:600}
ul.mono{font:14.5px/1.55 var(--sans);font-variant-numeric:tabular-nums;margin:2px 0 4px 18px;padding:0}
.qpanel h5 .muted{text-transform:none;letter-spacing:0;font-weight:400}
.sample{display:grid;grid-template-columns:1fr 1fr;gap:4px 14px;margin:10px 0}
.sample pre{margin:0;padding:8px 10px;background:#f4f6f8;border:1px solid var(--line);border-radius:8px;font:13px/1.45 var(--mono);overflow:auto;max-height:280px}
.sample .why{grid-column:1/-1;font-size:14px;margin:0;color:#334155}
.added{font-size:10.5px;font-weight:600;color:#5d6b7c;border:1px solid var(--line);border-radius:4px;padding:0 4px;margin-left:4px;text-transform:none}
.qnote{font-size:14px;background:#fff7ee;border-radius:8px;padding:7px 10px;margin:8px 0}
details.qsol{margin-top:6px}
details.qsol summary{cursor:pointer;font-weight:600;color:var(--acc);font-size:14px}
details.qsol p{font-size:14.5px;margin:6px 0 0}
.dq{margin:10px 0 0}
#drill .box{border-left-color:#e0a46a}
#drill-q .qpanel{margin:12px 0 0}
#drill-reveal{display:none;background:#e3f4ee;border:1px solid #9fd3c3;border-radius:10px;padding:10px 14px;margin:10px 0}
#drill-reveal.show{display:block}
.drillctl{display:flex;flex-wrap:wrap;gap:8px;align-items:center}
.drillctl select,.drillctl button{font:inherit;font-size:14px;padding:6px 10px;border:1px solid var(--line);border-radius:8px;background:#fff;cursor:pointer}
.drillctl button.main{background:var(--ink);color:#fff;border-color:var(--ink)}
@media (max-width:720px){.qio,.sample{grid-template-columns:1fr}.qpanel{padding:10px 12px}}
@media print{.qpanel[hidden]{display:block!important}.qbar,.dq,#drill{display:none!important}.qpanel{break-inside:avoid-page}}
:root{--ink:#1c2430;--muted:#5d6b7c;--line:#dfe4ea;--bg:#f7f8fa;--card:#fff;--acc:#1f5fbf;--acc2:#0d7a5f;--warn:#a5481b;
--must:#0d7a5f;--should:#1f5fbf;--stretch:#7a5a9e;--mono:ui-monospace,SFMono-Regular,Menlo,Consolas,"Liberation Mono","DejaVu Sans Mono",monospace;
--sans:system-ui,-apple-system,"Segoe UI",Roboto,"Helvetica Neue",Arial,"Noto Sans",sans-serif}
*{box-sizing:border-box}html{scroll-behavior:smooth;scroll-padding-top:64px}
body{margin:0;background:var(--bg);color:var(--ink);font:16px/1.6 var(--sans);-webkit-font-smoothing:antialiased}
a{color:var(--acc)}
nav.top{position:sticky;top:0;z-index:10;background:#fff;border-bottom:1px solid var(--line)}
nav.top .in{max-width:1040px;margin:0 auto;padding:8px 16px;display:flex;gap:4px;overflow-x:auto;white-space:nowrap;align-items:center}
nav.top a{font-size:13px;text-decoration:none;color:var(--muted);padding:5px 9px;border-radius:6px}
nav.top a:hover{background:#eef3fb;color:var(--acc)}
nav.top .brand{font-weight:700;color:var(--ink);margin-right:6px}
main{max-width:1040px;margin:0 auto;padding:0 16px 80px}
.hero{padding:36px 0 18px}
.hero h1{font-size:clamp(26px,4.5vw,40px);line-height:1.15;margin:0 0 10px;letter-spacing:-.01em}
.hero p{max-width:72ch;margin:0 0 10px;color:#334155}
.stats{display:flex;flex-wrap:wrap;gap:10px;margin:16px 0 4px}
.stat{background:#fff;border:1px solid var(--line);border-radius:10px;padding:10px 14px;min-width:120px}
.stat b{display:block;font-size:22px;line-height:1.2}.stat span{font-size:13px;color:var(--muted)}
.count b{color:var(--warn)}
section{padding:28px 0 8px}
h2{font-size:26px;line-height:1.25;margin:0 0 12px}
h3{font-size:19px;margin:22px 0 8px}
h4{font-size:12.5px;text-transform:uppercase;letter-spacing:.06em;color:var(--muted);margin:14px 0 4px}
p{margin:0 0 10px}
.muted{color:var(--muted)}.small{font-size:13.5px}.nowrap{white-space:nowrap}
table{border-collapse:collapse;width:100%;background:#fff;font-size:14.5px}
th,td{border:1px solid var(--line);padding:7px 9px;vertical-align:top;text-align:left}
th{background:#f1f4f8;font-weight:600}
.facts-t th{width:190px}
.src,.src a{font-size:12.5px;color:var(--muted)}
.sday{background:#fff;border:1px solid var(--line);border-radius:12px;padding:6px 14px 12px;margin:12px 0}
.sday h3{margin:10px 0 8px;font-size:17px}
table.sched td{border:none;border-top:1px solid var(--line);padding:6px 8px}
table.sched td.t{white-space:nowrap;color:var(--muted);font-variant-numeric:tabular-nums;width:110px}
.box{background:#fff;border:1px solid var(--line);border-left:4px solid var(--acc2);border-radius:10px;padding:12px 16px;margin:14px 0}
.box.warn{border-left-color:var(--warn)}
.box ol,.box ul{margin:6px 0 4px 20px;padding:0}
.controls{display:flex;flex-wrap:wrap;gap:8px;align-items:center;margin:14px 0 0}
.controls button,.reveal{font:inherit;font-size:13.5px;border:1px solid var(--line);background:#fff;border-radius:8px;padding:6px 11px;cursor:pointer;color:var(--ink)}
.controls button.on{background:var(--ink);color:#fff;border-color:var(--ink)}
.day .dayhead{background:#fff;border:1px solid var(--line);border-radius:14px;padding:16px 18px;margin-bottom:14px}
.kicker{font-size:12.5px;text-transform:uppercase;letter-spacing:.08em;color:var(--acc);font-weight:700;margin:0 0 4px}
.toc a{display:inline-block;min-width:34px;text-align:center;margin:2px;padding:2px 6px;border-radius:6px;text-decoration:none;font:600 13px var(--mono);border:1px solid var(--line);background:#fafbfc}
.toc a.toc-must{border-color:#9fd3c3}.toc a.toc-stretch{opacity:.7}
.toc a.done{background:#e3f4ee}
.card{background:var(--card);border:1px solid var(--line);border-radius:14px;padding:16px 18px;margin:0 0 16px}
.card header{display:flex;flex-wrap:wrap;align-items:center;gap:8px 12px;border-bottom:1px solid var(--line);padding-bottom:10px}
.card h3{margin:0;font-size:19px;flex:1 1 300px}
.pid{font:700 15px var(--mono);background:var(--ink);color:#fff;border-radius:8px;padding:3px 8px}
.badges{display:flex;flex-wrap:wrap;gap:6px}
.b{font-size:12px;border-radius:999px;padding:2px 9px;border:1px solid var(--line);background:#fafbfc;white-space:nowrap}
.b.slot{font-family:var(--mono)}
.p-must{background:#e3f4ee;border-color:#9fd3c3;color:#075a45}
.p-should{background:#e8f0fc;border-color:#b5cdf2;color:#174a99}
.p-stretch{background:#f2ecf8;border-color:#d4c4e6;color:#5c3f80}
.b.seen{background:#fff4e8;border-color:#f2c79c;color:#8a3c10}
.two{display:grid;grid-template-columns:1fr 1fr;gap:4px 22px}
.codewrap{position:relative;margin:10px 0 4px}
.reveal{display:none;margin:6px 0}
body.hide-code .codewrap pre{display:none}
body.hide-code .codewrap .reveal{display:inline-block}
body.hide-code .codewrap.shown pre{display:block}
pre.code{margin:8px 0;padding:12px 14px;background:#fbfcfd;border:1px solid var(--line);border-radius:10px;overflow-x:auto;
font:13.2px/1.5 var(--mono);tab-size:4}
pre.code code{font:inherit}
dl.facts{display:grid;grid-template-columns:max-content 1fr;gap:4px 14px;margin:10px 0 0;font-size:14.5px}
dl.facts dt{font-weight:600;color:var(--muted)}dl.facts dd{margin:0}
ul.ev,ul.practice,ul.srcs{margin:4px 0 6px 18px;padding:0;font-size:14.5px}
ul.ev li,ul.practice li{margin:2px 0}
.diff{font-size:11.5px;border-radius:5px;padding:0 5px}
.d-easy{background:#e3f4ee;color:#075a45}.d-medium{background:#fff4e0;color:#8a5a00}.d-hard{background:#fde8e8;color:#9b1c1c}
.cb{font-size:11.5px;background:#eef3fb;color:#174a99;border-radius:5px;padding:0 5px}
.ticks{display:flex;flex-wrap:wrap;gap:6px 18px;border-top:1px solid var(--line);margin-top:12px;padding-top:10px;font-size:14px}
.ticks input{transform:scale(1.15);margin-right:4px}
.pl{font:600 12.5px var(--mono);text-decoration:none;background:#eef3fb;border-radius:5px;padding:1px 5px;margin:1px;display:inline-block}
.bankwrap{overflow-x:auto;border:1px solid var(--line);border-radius:10px}
.bankwrap table{min-width:900px;font-size:13.5px}
.bankwrap td{border-left:none;border-right:none}
#bank-q{font:inherit;font-size:14px;padding:7px 10px;border:1px solid var(--line);border-radius:8px;min-width:260px}
tr.hit{background:#fffbea}
.dprog{font-weight:600;color:var(--acc2)}
footer{color:var(--muted);font-size:13.5px;border-top:1px solid var(--line);margin-top:30px;padding-top:14px}
@media (max-width:720px){
 body{font-size:15.5px}.two{grid-template-columns:1fr}.card{padding:14px}pre.code{font-size:12.2px;padding:10px}
 .facts-t th{width:auto}table.sched td.t{width:84px}
}
@media print{
 nav.top,.controls,.reveal,.ticks,#bank-q{display:none!important}
 body{background:#fff;font-size:11pt}main{max-width:none}
 .card,.dayhead,.sday{break-inside:avoid-page;border-color:#ccc}
 pre.code{font-size:8.6pt;white-space:pre-wrap;break-inside:auto}
 body.hide-code .codewrap pre{display:block}
 a{color:inherit;text-decoration:none}
}
"""

JS = r"""
(function(){
  var KEY='infy50-v1', st={};
  try{st=JSON.parse(localStorage.getItem(KEY)||'{}')}catch(e){st={}}
  function save(){try{localStorage.setItem(KEY,JSON.stringify(st))}catch(e){}}
  var boxes=document.querySelectorAll('.ticks input');
  function refresh(){
    var perDay={},doneDay={};
    document.querySelectorAll('.card').forEach(function(c){
      var d=c.dataset.day, w=c.querySelector('input[data-k$="-w"]');
      perDay[d]=(perDay[d]||0)+1; if(w&&w.checked){doneDay[d]=(doneDay[d]||0)+1}
      var t=document.querySelector('.toc a[href="#'+c.id+'"]'); if(t){t.classList.toggle('done',!!(w&&w.checked))}
    });
    document.querySelectorAll('.dprog').forEach(function(s){var d=s.dataset.day;s.textContent='Written from memory: '+(doneDay[d]||0)+' / '+perDay[d]});
  }
  boxes.forEach(function(b){b.checked=!!st[b.dataset.k];b.addEventListener('change',function(){st[b.dataset.k]=b.checked;save();refresh()})});
  refresh();
  // countdown
  var ex=new Date(document.body.dataset.exam+'T09:00:00'), now=new Date();
  var days=Math.ceil((new Date(ex.getFullYear(),ex.getMonth(),ex.getDate())-new Date(now.getFullYear(),now.getMonth(),now.getDate()))/864e5);
  var cd=document.getElementById('countdown');
  if(cd){cd.textContent=days>1?days+' days':days===1?'1 day':days===0?'today':'done'}
  // filters
  var fb=document.querySelectorAll('[data-filter]');
  fb.forEach(function(b){b.addEventListener('click',function(){
    fb.forEach(function(x){x.classList.toggle('on',x===b)});
    var f=b.dataset.filter;
    document.querySelectorAll('.card').forEach(function(c){
      var p=c.dataset.prio, show=f==='all'||(f==='must'&&p==='Must')||(f==='nostretch'&&p!=='Stretch');
      c.style.display=show?'':'none';
    });
  })});
  var hc=document.getElementById('hidecode');
  if(hc){hc.addEventListener('click',function(){var on=document.body.classList.toggle('hide-code');hc.classList.toggle('on',on);
    hc.textContent=on?'Show all code':'Hide code (practise from memory)';
    document.querySelectorAll('.codewrap').forEach(function(w){w.classList.remove('shown')})})}
  document.querySelectorAll('.reveal').forEach(function(b){b.addEventListener('click',function(){b.parentNode.classList.add('shown')})});
  var q=document.getElementById('bank-q');
  if(q){q.addEventListener('input',function(){var v=q.value.toLowerCase();
    document.querySelectorAll('#bank tbody tr').forEach(function(r){r.style.display=!v||r.textContent.toLowerCase().indexOf(v)>=0?'':'none'})})}
  // question buttons
  function setPanel(btn, show){var p=document.getElementById(btn.dataset.q); if(!p) return; p.hidden=!show; btn.classList.toggle('on',show); btn.setAttribute('aria-pressed',show?'true':'false');}
  function cardQs(card, show){card.querySelectorAll('.qbtn').forEach(function(b){setPanel(b,show)})}
  document.querySelectorAll('.qbtn').forEach(function(b){b.addEventListener('click',function(){var p=document.getElementById(b.dataset.q); setPanel(b,p.hidden)})});
  document.querySelectorAll('.qall').forEach(function(b){b.addEventListener('click',function(){cardQs(b.closest('.card'),true)})});
  document.querySelectorAll('.qnone').forEach(function(b){b.addEventListener('click',function(){cardQs(b.closest('.card'),false)})});
  document.querySelectorAll('.dq-show,.dq-hide').forEach(function(b){b.addEventListener('click',function(){
    var show=b.classList.contains('dq-show');
    document.querySelectorAll('.card[data-day="'+b.dataset.day+'"]').forEach(function(c){cardQs(c,show)})})});
  var qs=document.getElementById('qshow'), qh=document.getElementById('qhide');
  if(qs){qs.addEventListener('click',function(){document.querySelectorAll('.card').forEach(function(c){cardQs(c,true)})})}
  if(qh){qh.addEventListener('click',function(){document.querySelectorAll('.card').forEach(function(c){cardQs(c,false)})})}
  // recognition drill
  var dq=document.getElementById('drill-q'), dr=document.getElementById('drill-reveal'), cur=null, last=null, tally={k:0,m:0};
  function pool(){
    var sc=document.getElementById('drill-scope').value;
    return Array.prototype.filter.call(document.querySelectorAll('.card .qpanel'),function(p){
      var c=p.closest('.card');
      if(sc==='infosys') return p.dataset.kind!=='practice';
      if(sc==='must') return c.dataset.prio==='Must';
      if(sc.charAt(0)==='d') return c.dataset.day===sc.slice(1);
      return true;});
  }
  function next(){
    var list=pool(); if(!list.length) return;
    var p; do { p=list[Math.floor(Math.random()*list.length)]; } while(list.length>1 && p===last);
    last=p; cur=p.closest('.card');
    var cl=p.cloneNode(true); cl.hidden=false; cl.removeAttribute('id');
    cl.querySelectorAll('.qsol,.qnote').forEach(function(x){x.remove()});
    dq.innerHTML=''; dq.appendChild(cl);
    dr.classList.remove('show'); dr.innerHTML='';
    document.getElementById('drill-show').disabled=false;
  }
  function reveal(){
    if(!cur) return;
    var spot=cur.querySelector('.two p'), title=cur.querySelector('h3').textContent;
    dr.innerHTML='<b>Pattern '+cur.id+' · '+title+'</b> <a href="#'+cur.id+'">open the card</a><p class="small" style="margin:6px 0 8px">Spot it: '+(spot?spot.textContent:'')+'</p>'+
      '<button type="button" id="drill-knew">I knew it</button> <button type="button" id="drill-missed">I missed it</button>';
    dr.classList.add('show');
    document.getElementById('drill-knew').onclick=function(){tally.k++;score();next()};
    document.getElementById('drill-missed').onclick=function(){tally.m++;score();next()};
  }
  function score(){var t=document.getElementById('drill-score'); if(t) t.textContent='This session: '+tally.k+' knew, '+tally.m+' missed';}
  var dn=document.getElementById('drill-next'), ds=document.getElementById('drill-show');
  if(dn){dn.addEventListener('click',next); ds.addEventListener('click',reveal)}
  if(location.hash&&location.hash.indexOf('#q')===0){var r=document.querySelector(location.hash);if(r)r.classList.add('hit')}
  document.querySelectorAll('a[href^="#q"]').forEach(function(a){a.addEventListener('click',function(){
    document.querySelectorAll('tr.hit').forEach(function(x){x.classList.remove('hit')});
    var r=document.querySelector(a.getAttribute('href')); if(r){r.classList.add('hit');r.style.display=''}})});
})();
"""

PAGE = """<!DOCTYPE html>
<html lang="en">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>Infosys SP/DSE · Top 50 Java patterns · 3-day sprint (Dec 2026)</title>
<style>{css}</style>
</head>
<body data-exam="{exam}">
<nav class="top"><div class="in">
  <span class="brand">Infosys Top 50</span>
  <a href="#plan">Plan</a><a href="#test">The test</a><a href="#finder">Finder</a><a href="#kit">Java kit</a>
  <a href="#day1">Day 1</a><a href="#day2">Day 2</a><a href="#day3">Day 3</a><a href="#drill">Drill</a>
  <a href="#bank">2026 questions</a><a href="#repeats">Repeats</a><a href="#examday">Exam day</a><a href="#sources">Sources</a>
</div></nav>
<main>
<header class="hero">
  <h1>Top 50 patterns for the Infosys SP/DSE in-person test, in the order to learn them</h1>
  <p>A three-day plan for the coding assessment on Sunday 6 December 2026, in Java. The 50 patterns are ranked and ordered from {n_bank} problems reported from 2026 Infosys assessments ({n_nov} from November 2026, mostly the in-person tests of 1, 12, 22 and 29 November), plus the long-running repeats from earlier years.</p>
  <p>Every card starts with exam-style questions for that pattern ({n_q} in total, {n_qinf} of them reconstructed from 2026 Infosys papers and {n_qrep} from older Infosys repeats): the story, input format, constraints and samples, behind Q1, Q2, Q3 buttons. Below them: the trigger words, the idea, a Java template that solves every question on the card, the trap that cost people test cases, and free practice problems. Problems you already have in your LeetCode codebook are marked.</p>
  <div class="stats">
    <div class="stat count"><b id="countdown">4 days</b><span>to Sun 6 Dec</span></div>
    <div class="stat"><b>50</b><span>patterns, 3 days</span></div>
    <div class="stat"><b>{n_q}</b><span>full questions with samples</span></div>
    <div class="stat"><b>{n_bank}</b><span>2026 questions mapped</span></div>
    <div class="stat"><b>{n_src}</b><span>sources ({n_reddit} Reddit, {n_lc} LeetCode)</span></div>
    <div class="stat"><b>{checks}</b><span>test checks, all passing</span></div>
  </div>
  <p class="muted small">Built {built}. The statements are paraphrased from candidates' memories, so details can be off; where a reported sample contradicts the reported text, the card says so.</p>
</header>

<section id="plan">
  <h2>The plan</h2>
  <div class="box"><b>How to study one card (about 20 minutes).</b>
    <ol><li>Press <b>Q1</b> at the top of the card and read the question like an exam problem. Before scrolling, say which idea you would use and what the sample output comes from (3 minutes).</li>
    <li>Read <i>Spot it</i> and <i>Idea</i>, then the code. Open <i>Pattern and solution</i> under the question to see which function in the code solves it.</li>
    <li>Press <i>Hide code</i> below and write the template from memory in your editor, with your own main that reads the question's sample input (10 minutes). Check your output against the sample.</li>
    <li>Read Q2 and Q3 and say how the code changes for each. Tick <i>Wrote from memory</i> only if it worked without peeking. Ticks are saved in this browser.</li></ol>
    <p class="small muted" style="margin:6px 0 0">Orange question buttons are from Infosys papers; blue ones are practice tasks in the same format. At the end of each day, spend 15 minutes in the <a href="#drill">drill</a>: it shows a random question without its pattern.</p>
  </div>
  {sched}
  <div class="box warn"><b>If you only have two days.</b> Day 1: the Must cards of Day 1 and Day 2 (P01-P34). Day 2: the Must cards of Day 3 (P40, P41, P44), then a 2-hour rehearsal with two problems from the November bank. Skip every Should and Stretch card. Use the <i>Must only</i> filter.</div>
</section>

<section id="test">
  <h2>What the test looks like now</h2>
  <p>From candidates who sat the 2026 rounds. Links go to their posts.</p>
  <table class="facts-t">{facts}</table>
  <div class="box"><b>What the November papers asked, slot by slot.</b>
  <ul>
    <li><b>Q1 (Easy):</b> a story that reduces to greedy after sorting, grouping by key, or a simulation: day passes, clothes on a rope, sandwiches, panels with a topic cap, flags from strips, tables for couples, the lift with jitter.</li>
    <li><b>Q2 (Medium):</b> greedy with a heap, two pointers, prefix sums, binary search, or a short DP: reactor stabilisers, signals with capacity, seeds and pots, cards from both ends, dustbins, hallway tiling, TV shows with a cooldown.</li>
    <li><b>Q3 (Hard):</b> DP with one extra state: trophies with at most K same-colour neighbours, the snowplow with turn costs, painting planks, gear shifting, songbirds, chorus partitions, knapsack over days.</li>
    <li><b>Q4 (Complex):</b> counting with matrix power (nurse schedules), interval DP (paper folding), Sprague-Grundy, tree problems, the convex hull trick.</li>
  </ul></div>
</section>

<section id="finder">
  <h2>Pattern finder</h2>
  <p>Read the problem, find the closest line, go to the card. On exam morning, read this table once.</p>
  <table><thead><tr><th>The statement says</th><th>Pattern</th></tr></thead><tbody>{finder}</tbody></table>
</section>

<section id="kit">
  <h2>P00 · Java kit for the Wingspan platform</h2>
  <p>The platform gives you a function to fill in and a main that reads the input. In November that main was wrong several times. Before writing any logic, run the given code on sample 1 and print what it read to stderr. If an array has length 1 or the numbers are wrong, fix the reading first: the column count of a 2D array, or one value per line against values on one line. This reader works for both layouts.</p>
  {kit}
  <div class="box warn"><b>Java traps that cost test cases</b>
  <ul>
    <li>Sums and products of values up to 1e9 overflow int. Use long, and cast before multiplying: <code>(long) a * b</code>.</li>
    <li><code>%</code> can return a negative number in Java. Use <code>((x % m) + m) % m</code>.</li>
    <li>Compare boxed numbers with <code>.equals</code>, not <code>==</code>: <code>Integer</code> values above 127 are different objects.</li>
    <li>Recursion deeper than about 10,000 calls can throw StackOverflowError. Use a BFS order (P44) or the big-stack thread above.</li>
    <li>Scanner is slow for 10^5+ numbers; use the reader above. Build output with StringBuilder and print once.</li>
    <li>Print debug output to System.err only. Anything extra on System.out fails the test case.</li>
    <li>Comparators: <code>Integer.compare(x, y)</code>, never <code>x - y</code>.</li>
    <li>Keep the function name and parameters the platform gave you; one candidate lost time after accidentally deleting a parameter.</li>
  </ul></div>
</section>

<div class="controls" id="controls">
  <b>Show:</b>
  <button type="button" data-filter="all" class="on">All 50</button>
  <button type="button" data-filter="nostretch">Must + Should</button>
  <button type="button" data-filter="must">Must only</button>
  <button type="button" id="hidecode">Hide code (practise from memory)</button>
  <b style="margin-left:8px">Questions:</b>
  <button type="button" id="qshow">Show all</button><button type="button" id="qhide">Hide all</button>
</div>
{days}

<section id="drill">
  <h2>Drill: which pattern is this?</h2>
  <p>A random question from the cards, with its pattern hidden. Read it, decide the pattern and the main idea, then reveal. This is the skill the exam tests first: several candidates in November lost most of their time working out what a question was asking.</p>
  <div class="box"><div class="drillctl">
    <label>From <select id="drill-scope">
      <option value="all">all {n_q} questions</option><option value="infosys">Infosys questions only</option>
      <option value="must">Must patterns only</option><option value="d1">Day 1</option><option value="d2">Day 2</option><option value="d3">Day 3</option></select></label>
    <button type="button" class="main" id="drill-next">New question</button>
    <button type="button" id="drill-show" disabled>Reveal the pattern</button>
    <span class="muted small" id="drill-score"></span></div>
    <div id="drill-reveal"></div>
    <div id="drill-q"></div>
  </div>
</section>

<section id="bank">
  <h2>2026 questions, mapped to patterns</h2>
  <p>{n_bank} problems from 2026 Infosys assessments, newest first. <i>In-person</i> means a proctored test centre; <i>Unclear</i> means the post did not say. Dates are the test date when the post gives it, otherwise the month it was posted. The approaches are mine unless the row says otherwise.</p>
  <p><input id="bank-q" type="search" placeholder="Filter: e.g. 29 Nov, DP, heap, P26"></p>
  <div class="bankwrap"><table><thead><tr><th>Date</th><th>Round</th><th>Slot</th><th>Problem (paraphrased)</th><th>Pattern</th><th>Approach</th><th>Source</th></tr></thead><tbody>{bank}</tbody></table></div>
</section>

<section id="repeats">
  <h2>Older Infosys repeats (2019-2026)</h2>
  <p>The most-reported SP/DSE coding questions in the community question bank (milinkanu/infosys-qb, 649 questions, snapshot of July 2026). The full statements and approaches for the Infosys-specific ones are in your 29-day plan, section "Problems Infosys keeps reusing".</p>
  <table><thead><tr><th>Question</th><th>Reports</th><th>Role</th><th>Pattern</th></tr></thead><tbody>{repeats}</tbody></table>
</section>

<section id="examday">
  <h2>Exam day: 180 minutes</h2>
  <table class="sched">
    <tr><td class="t">0-15</td><td>Read all four problems. For each, write one line: what is returned, and the pattern from the finder. Hand-run sample 1 of the first two.</td></tr>
    <tr><td class="t">15-55</td><td>Q1 to 12/12. Run the given main on the sample before writing logic. Stuck at 10/12? Check long overflow, the -1 case, N = 1, equal values, and the reference point (P01).</td></tr>
    <tr><td class="t">55-110</td><td>Whichever of Q2 and Q3 matches a card. Submit a brute force first, then the faster version.</td></tr>
    <tr><td class="t">110-160</td><td>The other one. Brute force for partial marks if the idea is not there after 15 minutes. Q4: submit a brute force for the small tests.</td></tr>
    <tr><td class="t">160-180</td><td>No new ideas. Check every problem has a submitted version, remove debug prints from System.out, resubmit the best version of each.</td></tr>
  </table>
  <div class="box"><b>Rules for the day</b>
  <ul>
    <li>Never leave a problem with no submission: 2/12 is better than 0/12.</li>
    <li>If a statement is unclear after two readings, decode it from the samples. Several November explanations contradicted the text; the samples were right.</li>
    <li>Switch problems after 15 minutes without progress, and come back later.</li>
    <li>Bring the admit card and ID. No phones, calculators or smartwatches inside.</li>
  </ul></div>
</section>

<section id="sources">
  <h2>Sources and checks</h2>
  <p>Reddit posts were read on 2 Dec 2026 through the Arctic Shift archive of public Reddit data, because reddit.com blocks automated reading; the links go to the original posts. LeetCode Discuss posts and replies were read through LeetCode's API. Problem statements and quotes were paraphrased for compliance with licensing restrictions; content was rephrased, not copied.</p>
  <p>The November compendium PDF linked from r/infosys was assembled with AI from other Reddit posts; I used it only where an original post or its samples agreed.</p>
  {sources}
  <h3>How the code was checked</h3>
  <ul>
    <li>Every template on this page is cut from <code>infosys-top50/java/*.java</code>, which compiles with <code>javac --release 8</code>.</li>
    <li><code>infosys-top50/run_tests.sh</code> runs {checks} checks: the samples quoted on the cards, and comparisons with brute force on random small inputs for every pattern. The page is only built when all of them pass.</li>
    <li>Timing on exam-size inputs (this machine, OpenJDK 25):<ul>{perf}</ul></li>
    <li>All {n_qs} samples in the {n_q} questions are checked by <code>infosys-top50/java/QChecks.java</code> (generated from <code>questions.py</code>): each sample input is parsed in the stated format and run through the card's template, and the build stops if any output differs. In Infosys questions, a sample marked <i>added</i> is not from the candidates' reports: it comes from LeetCode or a classic source, or I wrote it. Every output was computed by the tested code, and the ones I wrote were also checked with an independent brute force.</li>
    <li>All LeetCode links were looked up through LeetCode's API: every one exists and none is Premium-only.</li>
  </ul>
</section>
<footer>Infosys SP/DSE top-50 patterns · built for Purvam Prajapati · {built}. Companion files in this repo: the LeetCode codebook (PR #12), the Anki deck (PR #13) and the 29-day plan (PR #6).</footer>
</main>
<script>{js}</script>
</body>
</html>
"""

if __name__ == "__main__":
    build()
