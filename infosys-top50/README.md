# Infosys SP/DSE: top 50 Java patterns (3-day sprint)

The guide is `../infosys-top50-patterns.html`: one self-contained file, no network requests. Open it in any browser. Ticks are saved in that browser's localStorage.

## What is in it

- A 3-day schedule (Thu 3 to Sat 5 Dec 2026) for the in-person test on Sun 6 Dec, plus a two-day version.
- What the test looks like in late 2026, from candidates' posts (4 problems, 3 hours, 12 hidden tests each, broken boilerplate on 22 and 29 Nov).
- A pattern finder: statement clue to pattern.
- P00: a Java input kit that reads both one-value-per-line and space-separated input.
- 50 pattern cards in learning order (25 Must, 20 Should, 5 Stretch), each with triggers, the idea, a tested Java 8 template, cost, trap, the 2026 questions that used it, and free practice problems (marked when they are already in the LeetCode codebook).
- 107 problems reported from 2026 Infosys assessments (Reddit and LeetCode Discuss), mapped to patterns, with sources.
- Older repeats (2019-2026) from milinkanu/infosys-qb, an exam-day timeline, and the full source list.

## Files

| File | Purpose |
|---|---|
| `content.py` | Card text, the 2026 question bank, sources, schedule facts |
| `java/Day1.java`, `Day2.java`, `Day3.java` | The templates; the guide prints the code between `//@tpl ID` and `//@end` |
| `java/Tests.java` | Samples from the posts and brute-force comparisons on random inputs, plus exam-size timing |
| `leetcode.json` | LeetCode API results for the 145 practice problems (all exist, none Premium) |
| `codebook_days.json` | LeetCode number to codebook day, from `leetcode-codebook/plan.json` |
| `build.py` | Runs the tests, then writes the HTML |

## Rebuild

```
./run_tests.sh       # javac --release 8, then 133,631 checks
python3 build.py     # needs Python 3 with pygments; refuses to build if a check fails
```

## Notes on the reported problems

Statements come from candidates' memories, so details can be wrong. Three reported samples contradict their own text, and the cards say which reading the code follows:

- Seeds and pots (22 Nov): the text says pot < 2·seed; the sample needs pot <= 2·seed.
- Strings over a-d with an odd number of a (21 Aug): the rules give 30 for N = 4; the post lists 29 (samples for N = 1..3 match).
- Reactor stabilisers (29 Nov): the max-heap rule gives 2 on the reported sample, which says 1; a candidate still passed 12/12 with the heap.
