"""Worked OS and networking examples for the theory companion.

Every table in the book's OS/CN chapters is produced here, and the textbook values
(Silberschatz's examples) are asserted so a bug can't print a wrong number.
build.py calls render(id) for each {{calc:ID}} marker.
"""
import html
import ipaddress

PROCS = [("P1", 0, 8, 3), ("P2", 1, 4, 1), ("P3", 2, 9, 4), ("P4", 3, 5, 2)]  # name, arrival, burst, priority (1 = highest)


def _finish(timeline):
    """timeline: list of (name or None, start, end). Returns completion time per name."""
    done = {}
    for name, s, e in timeline:
        if name:
            done[name] = e
    return done


def fcfs(procs):
    t, tl = 0, []
    for name, arr, burst, _ in sorted(procs, key=lambda p: (p[1], p[0])):
        if t < arr:
            tl.append((None, t, arr)); t = arr
        tl.append((name, t, t + burst)); t += burst
    return tl


def sjf(procs):  # non-preemptive
    left, t, tl = list(procs), 0, []
    while left:
        ready = [p for p in left if p[1] <= t]
        if not ready:
            nxt = min(p[1] for p in left); tl.append((None, t, nxt)); t = nxt; continue
        p = min(ready, key=lambda p: (p[2], p[1], p[0]))
        tl.append((p[0], t, t + p[2])); t += p[2]; left.remove(p)
    return tl


def priority_np(procs):  # non-preemptive, lower number = higher priority
    left, t, tl = list(procs), 0, []
    while left:
        ready = [p for p in left if p[1] <= t]
        if not ready:
            nxt = min(p[1] for p in left); tl.append((None, t, nxt)); t = nxt; continue
        p = min(ready, key=lambda p: (p[3], p[1], p[0]))
        tl.append((p[0], t, t + p[2])); t += p[2]; left.remove(p)
    return tl


def srtf(procs):  # preemptive SJF, 1 time unit at a time
    rem = {p[0]: p[2] for p in procs}
    arr = {p[0]: p[1] for p in procs}
    t, tl = 0, []
    while any(rem.values()):
        ready = [n for n in rem if rem[n] > 0 and arr[n] <= t]
        if not ready:
            tl.append((None, t, t + 1)); t += 1; continue
        n = min(ready, key=lambda n: (rem[n], arr[n], n))
        if tl and tl[-1][0] == n:
            tl[-1] = (n, tl[-1][1], t + 1)
        else:
            tl.append((n, t, t + 1))
        rem[n] -= 1; t += 1
    return tl


def round_robin(procs, q):
    """Convention: processes that arrive during a slice join the queue before the
    process whose slice just ended."""
    order = sorted(procs, key=lambda p: (p[1], p[0]))
    rem = {p[0]: p[2] for p in procs}
    queue, t, i, tl = [], 0, 0, []
    while i < len(order) or queue:
        while i < len(order) and order[i][1] <= t:
            queue.append(order[i][0]); i += 1
        if not queue:
            tl.append((None, t, order[i][1])); t = order[i][1]; continue
        n = queue.pop(0)
        run = min(q, rem[n])
        if tl and tl[-1][0] == n:
            tl[-1] = (n, tl[-1][1], t + run)
        else:
            tl.append((n, t, t + run))
        t += run; rem[n] -= run
        while i < len(order) and order[i][1] <= t:
            queue.append(order[i][0]); i += 1
        if rem[n] > 0:
            queue.append(n)
    return tl


def stats(procs, tl):
    done = _finish(tl)
    rows = []
    for name, arr, burst, _ in procs:
        ct = done[name]
        tat = ct - arr
        wt = tat - burst
        rows.append((name, arr, burst, ct, tat, wt))
    avg_tat = sum(r[4] for r in rows) / len(rows)
    avg_wt = sum(r[5] for r in rows) / len(rows)
    return rows, avg_tat, avg_wt


def gantt_html(tl):
    cells = "".join(
        f"<td style='width:{max(1, e - s) * 4}mm'>{html.escape(n or 'idle')}</td>" for n, s, e in tl)
    ticks = "".join(f"<td style='width:{max(1, e - s) * 4}mm'>{s}</td>" for n, s, e in tl)
    return (f"<table class='gantt'><tr>{cells}</tr><tr class='ticks'>{ticks}"
            f"<td class='last'>{tl[-1][2]}</td></tr></table>")


ALGOS = {
    "FCFS": fcfs,
    "SJF (non-preemptive)": sjf,
    "SRTF (preemptive SJF)": srtf,
    "Priority (non-preemptive)": priority_np,
    "Round Robin, q = 2": lambda p: round_robin(p, 2),
}


def sched_html():
    head = ("<table class='compact keep'><thead><tr><th>Process</th><th class='n'>Arrival</th>"
            "<th class='n'>Burst</th><th class='n'>Priority</th></tr></thead><tbody>" +
            "".join(f"<tr><td>{n}</td><td class='n'>{a}</td><td class='n'>{b}</td><td class='n'>{pr}</td></tr>"
                    for n, a, b, pr in PROCS) + "</tbody></table>")
    parts, summary = [head], []
    for label, fn in ALGOS.items():
        tl = fn(PROCS)
        rows, atat, awt = stats(PROCS, tl)
        summary.append((label, atat, awt))
        body = "".join(f"<tr><td>{r[0]}</td><td class='n'>{r[3]}</td><td class='n'>{r[4]}</td><td class='n'>{r[5]}</td></tr>"
                       for r in rows)
        parts.append(
            f"<div class='card keep'><h4>{html.escape(label)}</h4>{gantt_html(tl)}"
            "<table class='compact' style='width:auto'><thead><tr><th>Process</th><th class='n'>Completion</th>"
            "<th class='n'>Turnaround = CT − AT</th><th class='n'>Waiting = TAT − BT</th></tr></thead>"
            f"<tbody>{body}<tr><th>Average</th><td></td><th class='n'>{atat:.2f}</th><th class='n'>{awt:.2f}</th></tr></tbody></table></div>")
    parts.append("<table class='compact keep'><thead><tr><th>Algorithm</th><th class='n'>Avg turnaround</th>"
                 "<th class='n'>Avg waiting</th></tr></thead><tbody>" +
                 "".join(f"<tr><td>{html.escape(l)}</td><td class='n'>{a:.2f}</td><td class='n'>{w:.2f}</td></tr>"
                         for l, a, w in summary) + "</tbody></table>")
    return "\n".join(parts), summary


# ---------------------------------------------------------------- page replacement
REF = [7, 0, 1, 2, 0, 3, 0, 4, 2, 3, 0, 3, 2, 1, 2, 0, 1, 7, 0, 1]


def replace_sim(ref, frames, policy):
    mem, faults, trace, last_use, loaded = [], 0, [], {}, {}
    for i, page in enumerate(ref):
        hit = page in mem
        if not hit:
            faults += 1
            if len(mem) < frames:
                mem.append(page)
            else:
                if policy == "FIFO":
                    victim = min(mem, key=lambda p: loaded[p])
                elif policy == "LRU":
                    victim = min(mem, key=lambda p: last_use[p])
                else:  # OPT: the page used farthest in the future (or never)
                    def next_use(p):
                        for j in range(i + 1, len(ref)):
                            if ref[j] == p:
                                return j
                        return 10 ** 9
                    victim = max(mem, key=next_use)
                mem[mem.index(victim)] = page
            loaded[page] = i
        last_use[page] = i
        trace.append((page, list(mem), hit))
    return faults, trace


def replacement_html():
    out, counts = [], {}
    for policy in ("FIFO", "LRU", "OPT"):
        faults, trace = replace_sim(REF, 3, policy)
        counts[policy] = faults
        head = "".join(f"<th>{p}</th>" for p, _, _ in trace)
        rows = ""
        for f in range(3):
            cells = ""
            for _, mem, hit in trace:
                v = mem[f] if f < len(mem) else ""
                cells += f"<td>{v}</td>"
            rows += f"<tr>{cells}</tr>"
        marks = "".join(f"<td>{'' if hit else 'F'}</td>" for _, _, hit in trace)
        name = {"FIFO": "FIFO", "LRU": "LRU (least recently used)", "OPT": "Optimal (farthest next use)"}[policy]
        out.append(f"<div class='keep'><h4>{name}: {faults} page faults</h4>"
                   f"<table class='pr'><thead><tr>{head}</tr></thead><tbody>{rows}<tr class='faults'>{marks}</tr></tbody></table></div>")
    b3, _ = replace_sim([1, 2, 3, 4, 1, 2, 5, 1, 2, 3, 4, 5], 3, "FIFO")
    b4, _ = replace_sim([1, 2, 3, 4, 1, 2, 5, 1, 2, 3, 4, 5], 4, "FIFO")
    counts["belady3"], counts["belady4"] = b3, b4
    return "\n".join(out), counts


# ---------------------------------------------------------------- Banker's algorithm
ALLOC = {"P0": (0, 1, 0), "P1": (2, 0, 0), "P2": (3, 0, 2), "P3": (2, 1, 1), "P4": (0, 0, 2)}
MAX = {"P0": (7, 5, 3), "P1": (3, 2, 2), "P2": (9, 0, 2), "P3": (2, 2, 2), "P4": (4, 3, 3)}
AVAIL = (3, 3, 2)


def bankers(alloc, mx, avail):
    need = {p: tuple(m - a for m, a in zip(mx[p], alloc[p])) for p in alloc}
    work, finished, seq, steps = list(avail), set(), [], []
    progress = True
    while progress:
        progress = False
        for p in alloc:
            if p not in finished and all(n <= w for n, w in zip(need[p], work)):
                before = tuple(work)
                work = [w + a for w, a in zip(work, alloc[p])]
                finished.add(p); seq.append(p); steps.append((p, need[p], before, tuple(work)))
                progress = True
    return need, seq, steps, len(seq) == len(alloc)


def bankers_html():
    need, seq, steps, safe = bankers(ALLOC, MAX, AVAIL)
    t = ("<table class='compact keep'><thead><tr><th>Process</th><th>Allocation (A B C)</th><th>Max</th>"
         "<th>Need = Max − Allocation</th></tr></thead><tbody>" +
         "".join(f"<tr><td>{p}</td><td>{' '.join(map(str, ALLOC[p]))}</td><td>{' '.join(map(str, MAX[p]))}</td>"
                 f"<td>{' '.join(map(str, need[p]))}</td></tr>" for p in ALLOC) + "</tbody></table>")
    s = ("<table class='compact keep'><thead><tr><th>Step</th><th>Process can finish</th><th>Its need</th>"
         "<th>Work before</th><th>Work after (+ its allocation)</th></tr></thead><tbody>" +
         "".join(f"<tr><td class='n'>{i + 1}</td><td>{p}</td><td>{' '.join(map(str, n))}</td><td>{' '.join(map(str, b))}</td>"
                 f"<td>{' '.join(map(str, a))}</td></tr>" for i, (p, n, b, a) in enumerate(steps)) + "</tbody></table>")
    return t + s + f"<p><strong>Safe sequence found: &lt;{', '.join(seq)}&gt;.</strong></p>", seq, safe


# ---------------------------------------------------------------- disk scheduling
DISK = [98, 183, 37, 122, 14, 124, 65, 67]
HEAD = 53


def disk_orders(reqs, head, max_cyl=199):
    fc = [head] + reqs
    left, cur, sstf = list(reqs), head, [head]
    while left:
        n = min(left, key=lambda r: (abs(r - cur), r)); sstf.append(n); left.remove(n); cur = n
    lower = sorted([r for r in reqs if r < head], reverse=True)
    upper = sorted([r for r in reqs if r >= head])
    scan = [head] + lower + [0] + upper                      # move toward 0 first, to the end
    look = [head] + lower + upper                             # turn at the last request
    cscan = [head] + upper + [max_cyl, 0] + sorted(lower)     # toward the end, jump to 0
    clook = [head] + upper + sorted(lower)
    return {"FCFS": fc, "SSTF": sstf, "SCAN (toward 0)": scan, "LOOK (toward 0)": look,
            "C-SCAN (toward 199, jump counted)": cscan, "C-LOOK (toward 199, jump counted)": clook}


def moves(path):
    return sum(abs(b - a) for a, b in zip(path, path[1:]))


def disk_html():
    orders = disk_orders(DISK, HEAD)
    rows = "".join(f"<tr><td>{html.escape(k)}</td><td>{' → '.join(map(str, v))}</td><td class='n'>{moves(v)}</td></tr>"
                   for k, v in orders.items())
    return ("<table class='compact keep'><thead><tr><th>Algorithm</th><th>Head path</th><th class='n'>Total movement</th>"
            f"</tr></thead><tbody>{rows}</tbody></table>"), {k: moves(v) for k, v in orders.items()}


# ---------------------------------------------------------------- subnetting
def subnet_html():
    net = ipaddress.ip_network("192.168.10.0/24")
    subs = list(net.subnets(new_prefix=26))
    rows = "".join(
        f"<tr><td>{s}</td><td>{s.network_address}</td><td>{s.broadcast_address}</td>"
        f"<td>{s.network_address + 1} – {s.broadcast_address - 1}</td><td class='n'>{s.num_addresses - 2}</td></tr>"
        for s in subs)
    host = ipaddress.ip_interface("192.168.10.77/27")
    n = host.network
    mask_bits = ".".join(f"{int(o):08b}" for o in str(n.netmask).split("."))
    ex = (f"<p><strong>Which subnet is 192.168.10.77/27 in?</strong> /27 means 27 network bits; mask {n.netmask} "
          f"(<code>{mask_bits}</code>); each block is 2<sup>5</sup> = 32 addresses. 77 lies in the block starting at 64, so "
          f"network <strong>{n.network_address}</strong>, broadcast <strong>{n.broadcast_address}</strong>, usable hosts "
          f"<strong>{n.network_address + 1} – {n.broadcast_address - 1}</strong> ({n.num_addresses - 2} hosts).</p>")
    table = ("<table class='compact keep'><thead><tr><th>Subnet</th><th>Network</th><th>Broadcast</th>"
             "<th>Usable hosts</th><th class='n'>Hosts</th></tr></thead>"
             f"<tbody>{rows}</tbody></table>")
    return table + ex, (subs, n)


# ---------------------------------------------------------------- checks + render
def check():
    _, summary = sched_html()
    s = {l: (a, w) for l, a, w in summary}
    assert s["FCFS"][1] == 8.75, s                       # Silberschatz: FCFS average waiting 8.75
    assert s["SRTF (preemptive SJF)"][1] == 6.5, s        # Silberschatz: SRTF average waiting 6.5
    _, c = replacement_html()
    assert (c["FIFO"], c["LRU"], c["OPT"]) == (15, 12, 9), c   # Silberschatz reference string
    assert (c["belady3"], c["belady4"]) == (9, 10), c          # Belady's anomaly
    _, seq, safe = bankers_html()
    assert safe and seq[0] == "P1", seq
    _, d = disk_html()
    assert d["FCFS"] == 640 and d["SSTF"] == 236 and d["SCAN (toward 0)"] == 236, d
    _, (subs, n) = subnet_html()
    assert str(subs[1]) == "192.168.10.64/26" and str(n.network_address) == "192.168.10.64" and str(n.broadcast_address) == "192.168.10.95"
    return True


RENDER = {
    "sched": lambda: sched_html()[0],
    "pagerep": lambda: replacement_html()[0],
    "bankers": lambda: bankers_html()[0],
    "disk": lambda: disk_html()[0],
    "subnet": lambda: subnet_html()[0],
}


def render(cid):
    return RENDER[cid]()


if __name__ == "__main__":
    check()
    print(sched_html()[1])
    print(replacement_html()[1])
    print(bankers_html()[1])
    print(disk_html()[1])
    print("OS/CN calc OK")
