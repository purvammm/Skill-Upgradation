# Infosys SP/DSE: top 50 Java patterns (3-day sprint)

The guide is `../infosys-top50-patterns.html`: one self-contained file, no network requests. Open it in any browser. Ticks are saved in that browser's localStorage.

## What is in it

- A 3-day schedule (Thu 3 to Sat 5 Dec 2026) for the in-person test on Sun 6 Dec, plus a two-day version.
- What the test looks like in late 2026, from candidates' posts (4 problems, 3 hours, 12 hidden tests each, broken boilerplate on 22 and 29 Nov).
- A pattern finder: statement clue to pattern.
- P00: a Java input kit that reads both one-value-per-line and space-separated input.
- 50 pattern cards in learning order (25 Must, 20 Should, 5 Stretch). Each card starts with Q1, Q2, Q3… buttons that show exam-style questions for that pattern (113 in total: 53 from 2026 Infosys papers, 22 older Infosys repeats, 38 practice tasks in the same format), each with the story, input format, output, constraints and samples. Below: triggers, the idea, a tested Java 8 template that solves every question on the card, cost, trap, the 2026 questions that used it, and free practice problems (marked when they are already in the LeetCode codebook).
- A drill that shows a random question with its pattern hidden.
- 107 problems reported from 2026 Infosys assessments (Reddit and LeetCode Discuss), mapped to patterns, with sources.
- Older repeats (2019-2026) from milinkanu/infosys-qb, an exam-day timeline, and the full source list.

## Files

| File | Purpose |
|---|---|
| `content.py` | Card text, the 2026 question bank, sources, schedule facts |
| `questions.py` | The 113 exam-style questions: statement, input format, constraints, samples, and which template function solves each |
| `qcheck.py` | Parses every sample input in its stated format, runs it through the template, compares with the printed output (writes `java/QChecks.java`) |
| `java/Day1.java`, `Day2.java`, `Day3.java` | The templates; the guide prints the code between `//@tpl ID` and `//@end` |
| `java/Tests.java` | Samples from the posts and brute-force comparisons on random inputs, plus exam-size timing |
| `leetcode.json` | LeetCode API results for the 145 practice problems (all exist, none Premium) |
| `codebook_days.json` | LeetCode number to codebook day, from `leetcode-codebook/plan.json` |
| `build.py` | Runs the tests, then writes the HTML |

## Rebuild

```
./run_tests.sh       # javac --release 8, then 177,276 checks
python3 qcheck.py    # the 211 question samples against the templates
python3 build.py     # needs Python 3 with pygments; runs both and refuses to build if anything fails
```

## Notes on the reported problems

Statements come from candidates' memories, so details can be wrong. Some reported samples contradict their own text, and the questions say which reading the code follows. In Infosys questions, samples marked *added* are not from the reports (LeetCode, a classic source, or written by me). Examples:

- Seeds and pots (22 Nov): one post says pot < 2·seed; the sample needs pot <= 2·seed, and a later comment confirms it.
- Strings over a-d with an odd number of a (21 Aug): the rules give 30 for N = 4; the post lists 29 (samples for N = 1..3 match).
- Reactor stabilisers (29 Nov): the max-heap rule gives 2 on the reported sample, which says 1; a candidate still passed 12/12 with the heap.
- Good stack (29 Nov, second slot): one of the two reported samples fits neither reading of the run limit.
