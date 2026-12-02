"""Exam-style questions for every pattern card.

Each question is written the way the Infosys papers present them: a story, the input format
(one value per line unless a row holds several), the output, the constraints, and samples.

kind:
  infosys  = reported from a 2026 Infosys assessment (statement reconstructed from posts)
  repeat   = an Infosys question reported in earlier years (milinkanu/infosys-qb)
  practice = a LeetCode / AtCoder task rewritten in the exam format

Every sample is checked by build.py: the input is parsed with `read`, passed to the Java
template named in `java`, and the result must equal the printed output (java/QChecks.java).

read syntax: "n:int; a:long[n]; g:int[n][2]; rows(n) x:int y:long; s:str"
java: an expression, or a body that returns a String; $name is replaced by the parsed value.
"""

QUESTIONS = []


def Q(pid, title, kind, when, story, inp, out, cons, samples, read, java, fn,
      src=(), cons_note="estimated", note=None, lc=None):
    QUESTIONS.append(dict(pid=pid, title=title, kind=kind, when=when, story=story, inp=inp,
                          out=out, cons=cons, samples=samples, read=read, java=java, fn=fn,
                          src=list(src), cons_note=cons_note, note=note, lc=lc))


def S(inp, out, why=""):
    return (inp.strip("\n"), str(out), why)


# =========================================================================== Day 1
# ---------------------------------------------------------------- P01 simulation
Q("P01", "Lift with jitter", "infosys", "In-person test, 12 Nov 2026, Q1",
  ["A sensor records the position of a lift N times. Between real moves the reading shakes a little; this jitter must be ignored.",
   "The first reading is the first stable position. A later reading is a real move only if it differs from the last stable position by more than F, and it then becomes the new stable position. Count how many times the lift changes direction (up to down or down to up) across the real moves."],
  ["N", "N lines: pos[i]", "F"], "One integer: the number of direction changes.",
  ["1 ≤ N ≤ 10^6", "0 ≤ pos[i], F ≤ 10^9"],
  [S("4\n1\n5\n2\n7\n1", 2, "1→5 is up, 5→2 is down (change 1), 2→7 is up (change 2)."),
   S("5\n1\n2\n4\n3\n1\n1", 1, "2 is jitter (within 1 of 1) and 3 is jitter (within 1 of 4). The real moves are 1→4 up and 4→1 down: one change.")],
  "n:int; pos:long[n]; F:long", "Day1.directionChanges($pos, $F)", "directionChanges",
  src=["rd-12-lift"], cons_note="N ≤ 10^6 reported; the value bounds are my estimate",
  note="The candidate who posted it lost 2 of 12 tests. His own guess: he compared each reading with the previous reading instead of the last stable one, and used int.")

Q("P01", "Lift calls with closed floors", "infosys", "In-person test, 1 Nov 2026, Q1",
  ["A lift starts on floor S and receives N calls, which it serves strictly in order. Call i asks for floor f[i] and has a flag open[i].",
   "If open[i] is 0 the floor is closed for maintenance: the call is cancelled and the lift stays where it is. Otherwise the lift travels straight to f[i], one unit per floor. Return the total distance travelled."],
  ["N", "N lines: f[i] open[i]", "S"], "One integer: the total distance.",
  ["1 ≤ N ≤ 10^5", "0 ≤ f[i], S ≤ 10^9", "open[i] is 0 or 1"],
  [S("3\n3 1\n7 1\n2 1\n1", 11, "1→3 (2) + 3→7 (4) + 7→2 (5) = 11."),
   S("3\n3 1\n7 0\n2 1\n1", 3, "1→3 (2), floor 7 is closed so the lift stays at 3, 3→2 (1): 3."),
   S("3\n3 0\n7 0\n2 0\n1", 0, "Every call is cancelled.")],
  "n:int; calls:int[n][2]; S:long", "Day1.liftTravel($calls, $S)", "liftTravel",
  src=["lc-hiking"],
  note="The candidate failed this one by changing the given boilerplate to new int[N][1]: each row has 2 columns.")

Q("P01", "Two coaches loading at once", "infosys", "In-person test, 12 Nov 2026",
  ["N school groups wait in a queue; group i has q[i] children and each coach holds C children. Groups board in queue order and a group is never split.",
   "Up to two coaches can load at the same time; a group boards the older coach that still has room for it. If neither loading coach has room and two are loading, the fuller one leaves (on a tie, the older one leaves) and a fresh coach pulls in for the group. If fewer than two are loading, a fresh coach simply pulls in. Return the number of coaches used."],
  ["N", "N lines: q[i]", "C"], "One integer: the number of coaches used.",
  ["1 ≤ N ≤ 10^6", "1 ≤ q[i] ≤ C ≤ 10^5"],
  [S("3\n4\n5\n2\n6", 2, "4 boards coach A. 5 does not fit in A, so coach B pulls in. 2 fits in A (4+2 = 6)."),
   S("3\n4\n4\n4\n6", 3, "A gets 4, B gets 4. The third 4 fits nowhere; A and B are equally full, so the older one (A) leaves and coach C pulls in."),
   S("4\n4\n4\n4\n4\n6", 4, "Same as above, and the fourth group needs a fourth coach.")],
  "n:int; q:int[n]; C:long", "Day1.coachesUsed($q, $C)", "coachesUsed",
  src=["rd-12-coach"], cons_note="reported")

# ---------------------------------------------------------------- P02 grouping
Q("P02", "Single tickets or a day pass", "infosys", "In-person test, 29 Nov 2026, Q1 (several centres)",
  ["A commuter's trips are listed by day number, and the same day can appear several times. A single trip costs F. A day pass costs P and covers every trip on that day.",
   "Find the cheapest way to pay for all the trips."],
  ["N", "N lines: day[i]", "F", "P"], "One integer: the minimum total cost.",
  ["1 ≤ N ≤ 10^5", "1 ≤ day[i] ≤ 10^9", "1 ≤ F, P ≤ 10^9"],
  [S("7\n1\n1\n2\n3\n2\n1\n5\n10\n20", 60, "Day 1 has 3 trips: 30 or a pass for 20. Day 2 has 2 trips: 20 either way. Days 3 and 5 have 1 trip each: 10 + 10. Total 20 + 20 + 10 + 10 = 60.")],
  "n:int; d:int[n]; F:long; P:long", "Day1.minTravelCost($d, $F, $P)", "minTravelCost",
  src=["rd-29-travel", "rd-29-pune", "rd-29-s1c"],
  note="Several candidates using Python found that the given driver read only the first array element; they had to rewrite the input reading.")

Q("P02", "Rounds of 2 or 3 tasks", "infosys", "In-person test, Nov 2026, Q1 (same task as LC 2244)",
  ["Each task has a difficulty level. In one round you finish either 2 or 3 tasks that have the same difficulty.",
   "Return the fewest rounds needed to finish every task, or -1 if it is impossible."],
  ["N", "N lines: d[i]"], "One integer: the fewest rounds, or -1.",
  ["1 ≤ N ≤ 10^5", "1 ≤ d[i] ≤ 10^9"],
  [S("10\n2\n2\n3\n3\n2\n4\n4\n4\n4\n4", 4, "Three 2s: 1 round. Two 3s: 1 round. Five 4s: 3 + 2, 2 rounds. Total 4."),
   S("3\n2\n3\n3", -1, "There is only one task of difficulty 2.")],
  "n:int; t:int[n]", "Day1.minRounds($t)", "minRounds",
  src=["lc-dse-nov"], cons_note="LeetCode's limits", lc="minimum-rounds-to-complete-all-tasks")

Q("P02", "Anagram repair", "infosys", "On-campus test, Aug 2026, Q2",
  ["Strings s and t have the same length. Change letters of s until s is an anagram of t (the same letter counts; positions do not matter).",
   "Changing a vowel into a consonant, or a consonant into a vowel, costs 1. Changing a vowel into a different vowel, or a consonant into a different consonant, costs 2. Find the minimum total cost."],
  ["s", "t"], "One integer: the minimum cost.",
  ["1 ≤ |s| = |t| ≤ 10^5", "lowercase letters"],
  [S("aba\nbab", 1, "s has one a too many and one b too few: change a vowel into a consonant, cost 1."),
   S("aaa\neee", 6, "Three vowels must become other vowels: 3 × 2 = 6."),
   S("hello\nworld", 5, "One l and the o are shared. s has spare h, e, l; t needs w, r, d. Changing e into a consonant costs 1; changing h and l into consonants costs 2 each. (The post gives no output for this sample; 5 follows from the rules.)")],
  "s:str; t:str", "Day1.anagramRepair($s, $t)", "anagramRepair",
  src=["lc-aug11", "rd-aug-recon"])

# ---------------------------------------------------------------- P03 sort + greedy
Q("P03", "Hiking club", "infosys", "In-person test, 22 Nov 2026, Q1",
  ["A hiking club signs up in N groups. A group is either two friends who insist on hiking together, with paces p1 and p2, or a solo hiker (p2 = 0).",
   "The guide takes whole groups only and needs at least M hikers. The hike moves at the pace of its slowest hiker. Return the fastest possible pace, or -1 if fewer than M hikers signed up."],
  ["N", "N lines: p1 p2", "M"], "One integer: the fastest pace, or -1.",
  ["1 ≤ N ≤ 10^5", "1 ≤ p1 ≤ 10^9, 0 ≤ p2 ≤ 10^9", "1 ≤ M ≤ 2·10^5"],
  [S("1\n5 0\n1", 5, "One solo hiker with pace 5."),
   S("2\n6 4\n5 0\n2", 4, "The pair alone gives 2 hikers at pace 4 (its slower member). The solo hiker plus the pair would give pace 4 too."),
   S("3\n9 2\n7 0\n6 0\n2", 6, "Take the two solo hikers (7 and 6): pace 6. Taking the pair would bring its slow member (2) along.")],
  "n:int; g:int[n][2]; M:long", "Day1.fastestHike($g, $M)", "fastestHike",
  src=["lc-hiking"],
  note="A reply on the same thread: sort groups by their slower pace, descending, add hikers until you reach M; it passed 10/12, so check -1 and the 'at least M hikers, not groups' wording.")

Q("P03", "Panel of speakers", "infosys", "In-person test, 22 Nov 2026, Q1 (Pune)",
  ["N speakers apply for a panel; speaker i has a rating and a topic. Choose exactly L speakers with the largest total rating, so that no topic has more than K speakers on the panel.",
   "Print -1 if no valid panel exists."],
  ["N", "N lines: rating topic", "K L"], "One integer: the best total rating, or -1.",
  ["1 ≤ N ≤ 10^5", "1 ≤ rating ≤ 10^9", "1 ≤ K, L ≤ N"],
  [S("4\n10 2\n20 2\n30 1\n43 3\n1 3", 93, "At most 1 speaker per topic, 3 speakers: 43 (topic 3) + 30 (topic 1) + 20 (topic 2) = 93.")],
  "n:int; rows(n) r:int t:int; K:int; L:int", "Day1.bestPanel($r, $t, $K, $L)", "bestPanel",
  src=["rd-22-pune", "rd-compendium"],
  note="The Pune post says a speaker can have a set of topics; its sample has one topic each, and this version keeps one.")

Q("P03", "Clothes on a rope", "infosys", "In-person test, 29 Nov 2026, Q1",
  ["You have a rope of length L and K clips. Clothes hang side by side and neighbours share a clip, so n clothes need n + 1 clips.",
   "Given the widths of N clothes, hang as many as possible."],
  ["N", "N lines: w[i]", "L", "K"], "One integer: the most clothes you can hang.",
  ["1 ≤ N ≤ 10^5", "1 ≤ w[i] ≤ 10^9", "1 ≤ L ≤ 10^18", "1 ≤ K ≤ 10^9"],
  [S("4\n2\n3\n1\n1\n6\n4", 3, "4 clips allow 3 clothes. The three narrowest (1, 1, 2) use 4 of the 6 units."),
   S("5\n2\n3\n1\n4\n2\n7\n3", 2, "3 clips allow only 2 clothes.")],
  "n:int; w:long[n]; L:long; K:long", "Day1.maxClothes($w, $L, $K)", "maxClothes",
  src=["rd-29-stretch", "rd-29-s1b", "rd-29-driver"],
  note="Reports disagree on whether the clothes must stay in the given order. If they must, it becomes a sliding window (P09). Both samples give the same answer either way.")

Q("P03", "RPG: most monsters defeated", "repeat", "Infosys SP repeat, 11 reports 2022-2026",
  ["You start with E experience. You can defeat monster i only if your experience is at least power[i], and defeating it adds bonus[i] (never negative).",
   "You may fight the monsters in any order, and the first fight you lose ends the game. Find the most monsters you can defeat."],
  ["N", "E", "N lines: power[i]", "N lines: bonus[i]"], "One integer: the most monsters defeated.",
  ["1 ≤ N ≤ 10^5", "0 ≤ E, power[i], bonus[i] ≤ 10^9"],
  [S("4\n123\n78\n130\n10\n42\n10\n0\n4\n2", 4, "Fight by power: 10 (E becomes 127), 42 (129), 78 (139), 130 (139 ≥ 130)."),
   S("3\n2\n1\n5\n9\n1\n2\n3", 1, "Beat the power-1 monster (E becomes 3); 3 < 5, so the run ends.")],
  "n:int; e:long; p:long[n]; b:long[n]", "Day1.maxMonsters($e, $p, $b)", "maxMonsters",
  src=["qb", "plan29"], note="My own samples; the reports give the statement and the input order.")

# ---------------------------------------------------------------- P04 exchange order
Q("P04", "Cards and suits", "infosys", "In-person test, 29 Nov 2026 (Q1 or Q3 by shift)",
  ["You must play all N cards, one at a time, in an order you choose. Card i has a suit and some points.",
   "When you play a card, it scores its points multiplied by the number of distinct suits played so far, its own suit included. Find the largest possible total score."],
  ["N", "N lines: suit points"], "One integer: the maximum total score.",
  ["1 ≤ N ≤ 10^5", "1 ≤ suit, points ≤ 10^9"],
  [S("5\n2 3\n2 5\n9 6\n4 1\n4 8", 64, "Play 1 (suit 4) ×1, 3 (suit 2) ×2, 6 (suit 9) ×3, then 5 and 8 ×3: 1 + 6 + 18 + 15 + 24 = 64.")],
  "n:int; rows(n) s:int p:long", "Day1.maxCardScore($s, $p)", "maxCardScore",
  src=["rd-29-s2b", "rd-29-s2c", "rd-compendium"],
  note="One candidate passed 9/12 in Java with 3 time-outs; he used nested loops to check whether a suit had been seen. A HashMap avoids that.")

Q("P04", "Largest number from the array", "repeat", "Infosys SP repeat (same task as LC 179)",
  ["Arrange N non-negative integers in a row so that, read as one number, the result is as large as possible. Print it as a string."],
  ["N", "N lines: a[i]"], "The largest number, as a string without leading zeros.",
  ["1 ≤ N ≤ 100", "0 ≤ a[i] ≤ 10^9"],
  [S("4\n54\n546\n548\n60", "6054854654", "60 first; 548 before 546 before 54 because 548546 > 546548 and 54654 > 54546."),
   S("5\n3\n30\n34\n5\n9", "9534330", "3 goes before 30 because 330 > 303.")],
  "n:int; a:int[n]", "Day1.largestNumber($a)", "largestNumber",
  src=["qb"], cons_note="LeetCode's limits", lc="largest-number")

# ---------------------------------------------------------------- P05 fix one choice
Q("P05", "Buy K pastries", "infosys", "In-person test, 22 and 29 Nov 2026, Q1",
  ["A shop has N pastries with even prices. Mira wants exactly K of them at the lowest total cost.",
   "First she buys any number x of pastries at full price. Then R customers come in one by one, and each buys the cheapest pastry left. Finally Mira buys the remaining K − x pastries at half price. Find her minimum total spend."],
  ["N", "K", "R", "N lines: price[i]"], "One integer: the minimum total cost.",
  ["1 ≤ N ≤ 10^5", "K + R ≤ N", "2 ≤ price[i] ≤ 10^9, even"],
  [S("5\n2\n2\n10\n20\n30\n40\n50", 30, "Buy 10 now. The customers take 20 and 30. Buy 40 at half price (20). Total 10 + 20 = 30.")],
  "n:int; K:int; R:int; p:long[n]", "Day1.minPastryCost($p, $K, $R)", "minPastryCost",
  src=["rd-29-s2a", "rd-compendium"], cons_note="R ≤ N − K and even prices reported; the rest is my estimate")

Q("P05", "Cards from both ends", "infosys", "In-person test, 22 Nov 2026, Q2",
  ["N cards lie in a row. Pick exactly T cards, each time from the left end or the right end, taking at most R cards from the right.",
   "Find the largest possible sum of the cards you pick."],
  ["N", "N lines: a[i]", "R T"], "One integer: the maximum sum.",
  ["1 ≤ T ≤ N ≤ 10^5", "0 ≤ R ≤ N", "-10^9 ≤ a[i] ≤ 10^9"],
  [S("5\n1\n2\n3\n4\n5\n1 3", 8, "One card from the right (5) and two from the left (1 + 2): 8.")],
  "n:int; a:long[n]; R:int; T:int", "Day1.maxEndsSum($a, $T, $R)", "maxEndsSum",
  src=["rd-22-days", "rd-22-pune"],
  note="Two candidates passed 9/12; the other 3 timed out with nested loops.")

Q("P05", "Plain and club sandwiches", "infosys", "In-person test, 29 Nov 2026, Q1",
  ["A plain sandwich uses 2 slices of bread and 1 filling and sells for X. A club sandwich uses 3 slices of bread and 2 fillings and sells for Y.",
   "With B slices of bread and F fillings, find the largest total sale."],
  ["B F X Y"], "One integer: the maximum sale.",
  ["0 ≤ B, F ≤ 10^6", "0 ≤ X, Y ≤ 10^9"],
  [S("6 4 3 5", 10, "Two club sandwiches use 6 bread and 4 fillings: 10. Three plain ones make only 9."),
   S("2 1 3 6", 3, "Only one plain sandwich can be made.")],
  "B:long; F:long; X:long; Y:long", "Day1.maxSandwichProfit($B, $F, $X, $Y)", "maxSandwichProfit",
  src=["rd-29-sandwich", "rd-29-s1b"],
  note="If B and F could reach 10^9, the loop over club sandwiches is too slow; then only counts near the point where one ingredient runs out need checking.")

Q("P05", "Tables for couples and singles", "infosys", "In-person test, 22 Nov 2026, Q1",
  ["C couples and S single guests come to a function. Each table has D seats, and a couple must sit at the same table.",
   "Find the fewest tables needed, or -1 if it is impossible."],
  ["C S D"], "One integer: the fewest tables, or -1.",
  ["0 ≤ C, S ≤ 10^9", "1 ≤ D ≤ 10^9"],
  [S("3 2 4", 2, "Table 1: two couples. Table 2: one couple and two singles."),
   S("1 0 1", -1, "A couple needs 2 seats but a table has 1."),
   S("0 0 5", 0, "Nobody is coming.")],
  "C:long; S:long; D:long", "Day1.minTables($C, $S, $D)", "minTables",
  src=["rd-22-klu", "rd-compendium"])

# ---------------------------------------------------------------- P06 prefix sums
Q("P06", "Wine between houses", "repeat", "Infosys SP repeat, 6 reports 2022-2026",
  ["N houses stand in a line. House i wants to buy a[i] bottles (a[i] > 0) or sell −a[i] bottles (a[i] < 0), and the total is 0.",
   "Carrying one bottle to the next house costs 1 unit of work. Find the minimum total work so every house gets what it wants."],
  ["N", "N lines: a[i]"], "One integer: the minimum work.",
  ["1 ≤ N ≤ 10^5", "-1000 ≤ a[i] ≤ 1000", "the a[i] add up to 0"],
  [S("5\n5\n-4\n1\n-3\n1", 9, "The gaps carry 5, 1, 2 and 1 bottles (the running sums): 5 + 1 + 2 + 1 = 9.")],
  "n:int; a:long[n]", "Day1.wineWork($a)", "wineWork",
  src=["qb", "plan29"], cons_note="limits of the classic version (SPOJ WINE)")

Q("P06", "Stretches that total exactly K", "practice", "Same task as LC 560",
  ["A shop records its profit or loss for N days. Count the stretches of consecutive days whose total is exactly K."],
  ["N", "N lines: a[i]", "K"], "One integer: the number of stretches.",
  ["1 ≤ N ≤ 2·10^4", "-1000 ≤ a[i] ≤ 1000", "-10^7 ≤ K ≤ 10^7"],
  [S("3\n1\n1\n1\n2", 2, "Days 1-2 and days 2-3."),
   S("3\n1\n2\n3\n3", 2, "Days 1-2 (1 + 2) and day 3 alone.")],
  "n:int; a:int[n]; K:long", "Day1.countSubarraysSumK($a, $K)", "countSubarraysSumK",
  cons_note="LeetCode's limits", lc="subarray-sum-equals-k")

Q("P06", "Balanced stretch of 0s and 1s", "practice", "Same task as LC 525",
  ["A binary array of length N is given. Find the longest stretch of consecutive elements with as many 0s as 1s."],
  ["N", "N lines: b[i]"], "One integer: the length of the longest balanced stretch (0 if none).",
  ["1 ≤ N ≤ 10^5", "b[i] is 0 or 1"],
  [S("2\n0\n1", 2, "The whole array."),
   S("9\n0\n1\n1\n1\n1\n1\n0\n0\n0", 6, "Positions 4-9: 1 1 1 0 0 0.")],
  "n:int; b:int[n]", "Day1.longestEqual01($b)", "longestEqual01",
  cons_note="LeetCode's limits", lc="contiguous-array")

# ---------------------------------------------------------------- P07 left/right best
Q("P07", "Trim the hedges", "infosys", "In-person test, 29 Nov 2026, Q2",
  ["N hedges stand in a row; hedge i has height h[i] and a flag fence[i]. A hedge with fence[i] = 1 has a post in it and cannot be trimmed. Trimming only makes a hedge shorter.",
   "After trimming, every two neighbouring hedges must differ in height by at most S. Find the minimum total height you must cut, or -1 if it cannot be done."],
  ["N", "N lines: h[i] fence[i]", "S"], "One integer: the minimum total cut, or -1.",
  ["1 ≤ N ≤ 10^5", "0 ≤ h[i], S ≤ 10^9"],
  [S("5\n3 0\n9 0\n4 1\n10 0\n2 0\n2", 10, "Final heights 3 5 4 4 2: cut 4 from the second hedge and 6 from the fourth."),
   S("3\n9 1\n1 1\n9 0\n3", -1, "Hedge 1 (height 9) is next to hedge 2 (height 1, fenced), so it would have to come down to 4, but it is fenced too.")],
  "n:int; rows(n) h:long f:int; S:long", "Day1.minTrim($h, $f, $S)", "minTrim",
  src=["rd-29-pune", "rd-29-sandwich"], cons_note="N ≤ 10^5 reported in a comment; the rest is my estimate",
  note="My samples. A commenter who passed 12/12 used two passes, left to right and right to left, with the -1 check on fenced hedges: the same as this template.")

Q("P07", "Two advertising slots", "infosys", "In-person test, 22 and 29 Nov 2026",
  ["A broadcast lasts N minutes and minute i is worth v[i] (possibly negative). An advertiser buys two slots: each is a run of at least L consecutive minutes, and at least G minutes must separate them.",
   "Find the largest total worth of the two slots, or -1 if two such slots do not fit."],
  ["N L G", "N lines: v[i]"], "One integer: the maximum total worth, or -1.",
  ["1 ≤ N ≤ 10^5", "1 ≤ L ≤ N, 0 ≤ G ≤ N", "-10^9 ≤ v[i] ≤ 10^9"],
  [S("6 2 1\n2\n-1\n3\n-4\n5\n1", 10, "Slot 1 = minutes 1-3 (2 − 1 + 3 = 4), gap = minute 4, slot 2 = minutes 5-6 (6)."),
   S("3 2 1\n5\n5\n5", -1, "Two slots of 2 minutes and a 1-minute gap need 5 minutes.")],
  "n:int; L:int; G:int; a:long[n]", "long r = Day1.twoSlots($a, $L, $G); return String.valueOf(r == Day1.NONE ? -1 : r);", "twoSlots",
  src=["rd-compendium"])

Q("P07", "Best ordered triplet", "infosys", "Online round, Aug 2026, Q1",
  ["Given an array that may contain negative numbers and zeros, find the largest value of (a[i] − a[j]) × a[k] over indices i < j < k. The expected solution is O(N)."],
  ["N", "N lines: a[i]"], "One integer: the maximum value.",
  ["3 ≤ N ≤ 10^5", "-10^9 ≤ a[i] ≤ 10^9"],
  [S("5\n12\n6\n1\n2\n7", 77, "(12 − 1) × 7 = 77."),
   S("4\n-5\n3\n-2\n-4", 32, "(−5 − 3) × (−4) = 32: a negative difference times a negative number.")],
  "n:int; a:long[n]", "Day1.maxTriplet($a)", "maxTriplet",
  src=["lc-aug14"], note="The candidate who reported it passed every test by keeping both the minimum and the maximum on the left.")

# ---------------------------------------------------------------- P08 Kadane
Q("P08", "Best sum with one sign flip", "infosys", "Online round, 1 Aug 2026, Q2",
  ["An array holds positive, negative and zero values. You may change the sign of at most one element.",
   "Find the largest sum of a non-empty block of consecutive elements."],
  ["N", "N lines: a[i]"], "One integer: the maximum sum.",
  ["1 ≤ N ≤ 10^5", "|a[i]| ≤ 10^9"],
  [S("3\n2\n-3\n4", 9, "Flip −3: 2 + 3 + 4 = 9."),
   S("2\n-1\n-2", 2, "Flip −2 and take it alone.")],
  "n:int; a:long[n]", "Day1.maxSumOneFlip($a)", "maxSumOneFlip",
  src=["lc-aug1"], cons_note="reported")

Q("P08", "Best block of days", "practice", "Same task as LC 53",
  ["Given N daily profits (some negative), find the largest total over a block of one or more consecutive days."],
  ["N", "N lines: a[i]"], "One integer: the maximum total.",
  ["1 ≤ N ≤ 10^5", "-10^4 ≤ a[i] ≤ 10^4"],
  [S("9\n-2\n1\n-3\n4\n-1\n2\n1\n-5\n4", 6, "4 − 1 + 2 + 1 = 6."),
   S("3\n-3\n-1\n-2", -1, "All values are negative: take the largest one alone.")],
  "n:int; a:long[n]", "Day1.kadane($a)", "kadane", cons_note="LeetCode's limits", lc="maximum-subarray")

# ---------------------------------------------------------------- P09 sliding window
Q("P09", "Andy's vacation", "repeat", "Infosys SP repeat, 5 reports 2021-2025",
  ["Andy's calendar has days 1..N and M obligations, each on a given day; several can fall on the same day. He may cancel at most K obligations.",
   "Find the longest run of consecutive free days he can get."],
  ["N", "M", "M lines: day[i]", "K"], "One integer: the longest free run.",
  ["1 ≤ N ≤ 10^6", "0 ≤ M ≤ 10^6", "0 ≤ K ≤ M"],
  [S("10\n5\n6\n9\n3\n2\n7\n2", 5, "Cancel days 6 and 7: days 4-8 are free."),
   S("7\n2\n3\n4\n0", 3, "Nothing can be cancelled: days 5-7 are free.")],
  "N:int; m:int; d:int[m]; K:long", "Day1.vacation($N, $d, $K)", "vacation",
  src=["qb", "plan29"], cons_note="reported",
  note="Trap: two obligations on one day must both be cancelled to free it.")

Q("P09", "Stretches with exactly K genres", "practice", "Same task as LC 992",
  ["A playlist of N songs lists each song's genre. Count the stretches of consecutive songs that contain exactly K different genres."],
  ["N", "N lines: g[i]", "K"], "One integer: the number of stretches.",
  ["1 ≤ N ≤ 2·10^4", "1 ≤ g[i], K ≤ N"],
  [S("5\n1\n2\n1\n2\n3\n2", 7, "[1,2], [2,1], [1,2], [2,3], [1,2,1], [2,1,2], [1,2,1,2]."),
   S("5\n1\n2\n1\n3\n4\n3", 3, "[1,2,1,3], [2,1,3], [1,3,4].")],
  "n:int; a:int[n]; K:int", "Day1.exactlyKDistinct($a, $K)", "exactlyKDistinct",
  cons_note="LeetCode's limits", lc="subarrays-with-k-different-integers")

Q("P09", "Longest run after K repairs", "practice", "Same task as LC 1004",
  ["A row of N lights is given as 1 (working) and 0 (broken). You can repair at most K broken lights. Find the longest run of consecutive working lights you can get."],
  ["N", "N lines: b[i]", "K"], "One integer: the longest run.",
  ["1 ≤ N ≤ 10^5", "0 ≤ K ≤ N"],
  [S("11\n1\n1\n1\n0\n0\n0\n1\n1\n1\n1\n0\n2", 6, "Repair the lights at positions 6 and 11, or 5 and 6: six in a row either way.")],
  "n:int; b:int[n]; K:long", "int[] b = $b; int[] c = new int[b.length]; for (int i = 0; i < c.length; i++) c[i] = 1 - b[i]; return String.valueOf(Day1.longestAtMostK(c, $K));", "longestAtMostK",
  cons_note="LeetCode's limits", lc="max-consecutive-ones-iii")

# ---------------------------------------------------------------- P10 two pointers
Q("P10", "Saplings and pots", "infosys", "In-person test, 22 Nov 2026, Q1-Q2",
  ["There are N saplings with root widths r[i] and M pots with widths p[j]. A sapling fits a pot when r ≤ p ≤ 2r. Each pot holds at most one sapling.",
   "Find the largest number of saplings that can be potted."],
  ["N", "M", "N lines: r[i]", "M lines: p[j]"], "One integer: the most saplings potted.",
  ["1 ≤ N, M ≤ 10^5", "1 ≤ r[i], p[j] ≤ 10^9"],
  [S("3\n3\n2\n3\n4\n3\n5\n8", 3, "2→3, 3→5, 4→8."),
   S("3\n3\n2\n5\n10\n3\n4\n12", 2, "2→3 and 10→12. Pot 4 is too small for 5, and 12 is more than 2 × 5.")],
  "n:int; m:int; s:long[n]; p:long[m]", "Day1.plantSeeds($s, $p)", "plantSeeds",
  src=["rd-22-s2", "rd-22-bells"], cons_note="reported",
  note="One post wrote the rule as p < 2r, but its own sample needs p ≤ 2r; a later comment confirms r ≤ p ≤ 2r.")

Q("P10", "Tandem vehicles", "infosys", "In-person test, 29 Nov 2026, Q1 (second shift)",
  ["Each tandem vehicle needs a Captain and a Supporter, and each person rides at most one vehicle. Person i has weight w[i] and licensed[i] (1 or 0).",
   "A pair can ride if the Captain is licensed, the Captain is at least as heavy as the Supporter, and their weights differ by at most D. Find the largest number of vehicles that can ride at the same time."],
  ["N D", "w[0] … w[N−1] (one line)", "licensed[0] … licensed[N−1] (one line)"], "One integer: the most vehicles.",
  ["1 ≤ N ≤ 10^5", "0 ≤ D ≤ 10^9", "1 ≤ w[i] ≤ 10^9"],
  [S("5 10\n50 60 65 70 80\n0 1 0 1 1", 2, "60 (licensed) captains 50, 70 (licensed) captains 65; 80 has nobody within 10 below it.")],
  "n:int; D:long; w:long[n]; l:int[n]", "Day1.maxTandems($w, $l, $D)", "maxTandems",
  src=["rd-29-python", "rd-compendium"], cons_note="reported",
  note="A candidate who paired riders with nested loops passed 2 tests: taking the first valid partner is not always best.")

# ---------------------------------------------------------------- P11 binary search on answer
Q("P11", "Dustbins on a mountain road", "infosys", "In-person test, 12 Nov 2026, Q2",
  ["N houses stand along a road; house i is at position pos[i] km and approved[i] says whether a dustbin may be installed there. You must install K dustbins (at approved houses only).",
   "Every house walks to its nearest dustbin. Minimise the longest walk."],
  ["N", "N lines: pos[i] approved[i]", "K"], "One integer: the smallest possible longest walk.",
  ["1 ≤ N ≤ 10^6", "0 ≤ pos[i] ≤ 10^9", "1 ≤ K ≤ N"],
  [S("3\n0 1\n5 1\n10 1\n3", 0, "A bin at every house."),
   S("3\n0 1\n5 1\n10 1\n2", 5, "Bins at 0 and 10 (or 5 and 10): the worst walk is 5."),
   S("3\n0 1\n5 0\n10 1\n1", 10, "One bin, at 0 or 10: the house at the other end walks 10.")],
  "n:int; rows(n) pos:long ok:int; K:int", "Day1.minMaxDistance($pos, $ok, $K)", "minMaxDistance",
  src=["rd-12-lift"], cons_note="N ≤ 10^6 reported",
  note="The candidate who posted it passed 3/12 and was unsure of the check(D) logic.")

Q("P11", "Ship within D days", "practice", "Same task as LC 1011",
  ["N packages must be shipped in the given order within D days. Each day the ship loads packages in order until the next one would exceed its capacity.",
   "Find the smallest capacity that ships everything within D days."],
  ["N", "N lines: w[i]", "D"], "One integer: the smallest capacity.",
  ["1 ≤ D ≤ N ≤ 5·10^4", "1 ≤ w[i] ≤ 500"],
  [S("10\n1\n2\n3\n4\n5\n6\n7\n8\n9\n10\n5", 15, "Days: 1-5, 6-7, 8, 9, 10."),
   S("6\n3\n2\n2\n4\n1\n4\n3", 6, "Days: 3+2, 2+4, 1+4.")],
  "n:int; w:long[n]; D:int", "Day1.shipWithinDays($w, $D)", "shipWithinDays",
  cons_note="LeetCode's limits", lc="capacity-to-ship-packages-within-d-days")

# ---------------------------------------------------------------- P12 heap of passed options
Q("P12", "Reactor stabilisers", "infosys", "In-person test, 22 and 29 Nov 2026, Q2",
  ["A reactor's strain must never be above T. Modules are processed in order; module i adds strain a[i] and unlocks its stabiliser, which can later remove b[i] strain once.",
   "Whenever the strain goes above T you must use unlocked, unused stabilisers until it is back at T or below. Find the fewest stabilisers used, or -1 if the strain cannot be kept down."],
  ["N", "T", "N lines: a[i]", "N lines: b[i]"], "One integer: the fewest stabilisers, or -1.",
  ["1 ≤ N ≤ 10^5", "1 ≤ T, a[i], b[i] ≤ 10^9"],
  [S("3\n5\n3\n2\n4\n3\n1\n1", 2, "Strain 3, then 5, then 9 > 5: use 3 (strain 6), still above, use 1 (strain 5)."),
   S("4\n6\n4\n3\n2\n5\n1\n5\n2\n1", 3, "After module 2 the strain is 7: use 5 (strain 2). After module 4 it is 9: use 2, then 1.")],
  "n:int; T:long; a:long[n]; b:long[n]", "Day1.minStabilizers($a, $b, $T)", "minStabilizers",
  src=["rd-29-python", "rd-29-s2b", "rd-29-s2c"],
  note="The reports print 1 for the first sample. The max-heap rule gives 2, and a candidate who used exactly this rule passed 12/12, so the reported '1' is probably a memory slip. On the day, check the sample against your reading first.")

Q("P12", "Fewest refuelling stops", "practice", "Same task as LC 871 (Infosys 2 Aug 2026 asked a variant)",
  ["A car drives from position 0 to target with startFuel litres; one litre covers one unit. Station i is at position pos[i] and holds fuel[i] litres, and the car can take all of it when it passes.",
   "Find the fewest stops needed to reach the target, or -1."],
  ["target", "startFuel", "N", "N lines: pos[i] fuel[i]"], "One integer: the fewest stops, or -1.",
  ["1 ≤ target, startFuel ≤ 10^9", "0 ≤ N ≤ 500", "stations sorted by position"],
  [S("1\n1\n0", 0, "The car reaches the target without stopping."),
   S("100\n1\n1\n10 100", -1, "The car cannot reach the first station."),
   S("100\n10\n4\n10 60\n20 30\n30 30\n60 40", 2, "Stop at 10 (now 70 km of fuel left from there) and at 60 (40 more).")],
  "target:long; fuel:long; n:int; st:long[n][2]", "Day1.minRefuelStops($target, $fuel, $st)", "minRefuelStops",
  src=["lc-aug2", "lc-battery"], cons_note="LeetCode's limits", lc="minimum-number-of-refueling-stops",
  note="The 2 Aug version forbade refuelling at two neighbouring stations; the Sep battery version replaces the fuel instead of adding to it. Both need a DP on top of this idea.")

# ---------------------------------------------------------------- P13 interval sweep
Q("P13", "Neutralise the signals", "infosys", "In-person test, 22 and 29 Nov 2026, Q2",
  ["Signal i is neutralised by any integer frequency f with A[i] ≤ f ≤ B[i]. One frequency can neutralise at most K signals, and a signal needs only one frequency.",
   "Find the largest number of signals that can be neutralised."],
  ["N", "K", "N lines: A[i]", "N lines: B[i]"], "One integer: the most signals neutralised.",
  ["1 ≤ N ≤ 10^5", "1 ≤ K ≤ N", "1 ≤ A[i] ≤ B[i] ≤ 10^9"],
  [S("3\n1\n5\n5\n5\n5\n5\n5", 1, "Every signal needs frequency 5, and 5 serves only one signal."),
   S("4\n1\n1\n1\n1\n1\n2\n2\n2\n2", 2, "Only frequencies 1 and 2 are usable, one signal each.")],
  "n:int; K:int; A:long[n]; B:long[n]", "Day1.maxSignals($A, $B, $K)", "maxSignals",
  src=["rd-29-s2a", "rd-compendium"], cons_note="K ≤ N and B ≤ 10^9 from the compendium; the rest is my estimate")

Q("P13", "Attend the most events", "practice", "Same task as LC 1353 (K = 1 above)",
  ["Event i runs from day start[i] to day end[i]. You can attend one event per day, on any single day it runs. Find the most events you can attend."],
  ["N", "N lines: start end"], "One integer: the most events.",
  ["1 ≤ N ≤ 10^5", "1 ≤ start ≤ end ≤ 10^5"],
  [S("3\n1 2\n2 3\n3 4", 3, "Days 1, 2 and 3."),
   S("4\n1 2\n2 3\n3 4\n1 2", 4, "Days 1, 2, 3 and 4.")],
  "n:int; rows(n) A:long B:long", "Day1.maxSignals($A, $B, 1)", "maxSignals",
  cons_note="LeetCode's limits", lc="maximum-number-of-events-that-can-be-attended")

# ---------------------------------------------------------------- P14 intervals
Q("P14", "Minimum railway platforms", "repeat", "Infosys SP repeat, 8 reports 2022-2026",
  ["Train i arrives at arr[i] and departs at dep[i] (times as HHMM numbers). Find the fewest platforms so that no train waits. A train arriving at the minute another departs needs its own platform."],
  ["N", "N lines: arr[i]", "N lines: dep[i]"], "One integer: the fewest platforms.",
  ["1 ≤ N ≤ 10^5", "0 ≤ arr[i] ≤ dep[i] ≤ 2359"],
  [S("6\n900\n940\n950\n1100\n1500\n1800\n910\n1200\n1120\n1130\n1900\n2000", 3, "Between 11:00 and 11:20 the trains of 9:40, 9:50 and 11:00 are all in."),
   S("3\n900\n1100\n1235\n1000\n1200\n1240", 1, "No two trains overlap.")],
  "n:int; a:int[n]; d:int[n]", "Day1.minPlatforms($a, $d)", "minPlatforms",
  src=["qb"], cons_note="limits of the classic version (GeeksforGeeks)",
  note="Read the statement for the 'same minute' rule: if a train may use a platform freed in the same minute, change <= to < in the template.")

Q("P14", "Merge bookings", "repeat", "Infosys SP repeat, 11 reports (same task as LC 56)",
  ["N room bookings are given as [start, end]. Merge every group of overlapping bookings and print the merged list in order of start."],
  ["N", "N lines: start end"], "One line per merged booking: start end.",
  ["1 ≤ N ≤ 10^4", "0 ≤ start ≤ end ≤ 10^4"],
  [S("4\n1 3\n2 6\n8 10\n15 18", "1 6\n8 10\n15 18", "[1,3] and [2,6] overlap."),
   S("2\n1 4\n4 5", "1 5", "Touching bookings merge here.")],
  "n:int; iv:int[n][2]", "StringBuilder sb = new StringBuilder(); for (int[] x : Day1.merge($iv)) sb.append(x[0]).append(' ').append(x[1]).append('\\n'); return sb.toString().trim();", "merge",
  src=["qb"], cons_note="LeetCode's limits", lc="merge-intervals")

Q("P14", "Remove the fewest meetings", "practice", "Same task as LC 435",
  ["Remove the fewest meetings so that the rest do not overlap. Meetings that only touch, such as [1,2] and [2,3], do not overlap."],
  ["N", "N lines: start end"], "One integer: the fewest meetings to remove.",
  ["1 ≤ N ≤ 10^5", "-5·10^4 ≤ start < end ≤ 5·10^4"],
  [S("4\n1 2\n2 3\n3 4\n1 3", 1, "Remove [1,3]."),
   S("3\n1 2\n1 2\n1 2", 2, "Keep one copy.")],
  "n:int; iv:int[n][2]", "$n - Day1.maxNonOverlapping($iv)", "maxNonOverlapping",
  cons_note="LeetCode's limits", lc="non-overlapping-intervals")

# ---------------------------------------------------------------- P15 monotonic stack
Q("P15", "Clear stretches of buildings", "infosys", "In-person test, 29 Nov 2026, Q1-Q2",
  ["N buildings stand in a row with heights h[i]. A stretch is a block of 2 or more consecutive buildings. A stretch is clear if exactly one building in it has the stretch's greatest height.",
   "Count the clear stretches."],
  ["N", "N lines: h[i]"], "One integer: the number of clear stretches.",
  ["1 ≤ N ≤ 10^5", "1 ≤ h[i] ≤ 10^9"],
  [S("2\n1\n2", 1, "[1,2]: 2 is the only tallest."),
   S("2\n2\n2", 0, "Both buildings share the tallest height."),
   S("3\n3\n1\n3", 2, "[3,1] and [1,3]; in [3,1,3] the height 3 appears twice."),
   S("3\n1\n2\n4", 3, "[1,2], [2,4] and [1,2,4]: every stretch counts, including shorter ones inside longer ones.")],
  "n:int; h:int[n]", "Day1.clearStretches($h)", "clearStretches",
  src=["rd-29-stretch", "rd-29-s1a"],
  note="The poster passed 1/12. Counting each stretch directly is O(N²) or worse; each building's left and right reach as the unique tallest gives the count in O(N).")

Q("P15", "Sum of ranges over all stretches", "infosys", "In-person test, 5 Sep 2026, Q3 (same task as LC 2104)",
  ["For every block of consecutive elements of the array, take its largest value minus its smallest value. Print the sum over all blocks.",
   "(The Infosys version told this as levels ranked with a union-find story; the samples showed it was this sum.)"],
  ["N", "N lines: a[i]"], "One integer: the sum.",
  ["1 ≤ N ≤ 10^5", "-10^9 ≤ a[i] ≤ 10^9"],
  [S("3\n1\n2\n3", 4, "[1,2] 1, [2,3] 1, [1,2,3] 2; single elements add 0."),
   S("5\n4\n-2\n-3\n4\n1", 59, "Each element is counted as a maximum in some blocks and as a minimum in others.")],
  "n:int; a:long[n]", "Day1.sumMaxMinusMin($a)", "sumMaxMinusMin",
  src=["lc-sep5"], lc="sum-of-subarray-ranges")

# ---------------------------------------------------------------- P16 monotonic deque
Q("P16", "Window maximum", "repeat", "Infosys SP repeat, 6 reports (same task as LC 239)",
  ["For every window of K consecutive readings, print the largest reading in it."],
  ["N", "N lines: a[i]", "K"], "N − K + 1 numbers on one line.",
  ["1 ≤ K ≤ N ≤ 10^5", "-10^4 ≤ a[i] ≤ 10^4"],
  [S("8\n1\n3\n-1\n-3\n5\n3\n6\n7\n3", "3 3 5 5 6 7", "Windows [1,3,−1], [3,−1,−3], [−1,−3,5], …")],
  "n:int; a:long[n]; K:int", "return join(Day1.windowMax($a, $K));", "windowMax",
  src=["qb"], cons_note="LeetCode's limits", lc="sliding-window-maximum")

Q("P16", "Jump with the best score", "practice", "Same task as LC 1696",
  ["You stand on index 0 of an array and want to reach the last index. From index i you may jump to any index i+1 … i+K. Your score is the sum of the values on every index you stand on. Find the highest score."],
  ["N", "N lines: a[i]", "K"], "One integer: the highest score.",
  ["1 ≤ N, K ≤ 10^5", "-10^4 ≤ a[i] ≤ 10^4"],
  [S("6\n1\n-1\n-2\n4\n-7\n3\n2", 7, "Indices 0, 1, 3, 5: 1 − 1 + 4 + 3 = 7."),
   S("6\n10\n-5\n-2\n4\n0\n3\n3", 17, "Indices 0, 3, 5: 10 + 4 + 3 = 17.")],
  "n:int; a:long[n]; K:int", "Day1.jumpGameVI($a, $K)", "jumpGameVI",
  cons_note="LeetCode's limits", lc="jump-game-vi")

# ---------------------------------------------------------------- P17 bits
Q("P17", "Largest OR after doublings", "infosys", "HackWithInfy 2026 round 2, Easy (same task as LC 2680)",
  ["You may double elements of the array K times in total (the same element can be doubled again). Find the largest possible bitwise OR of the whole array."],
  ["N", "N lines: a[i]", "K"], "One integer: the largest OR.",
  ["1 ≤ N ≤ 10^5", "1 ≤ a[i] ≤ 10^9", "1 ≤ K ≤ 15"],
  [S("2\n12\n9\n1", 30, "Double 9 into 18: 12 | 18 = 30."),
   S("3\n8\n1\n2\n2", 35, "Double 8 twice into 32: 32 | 1 | 2 = 35.")],
  "n:int; a:long[n]; K:int", "Day1.maxOrAfterDoubling($a, $K)", "maxOrAfterDoubling",
  src=["lc-hwi2"], cons_note="LeetCode's limits", lc="maximum-or",
  note="The reporter's own idea (double the element whose double beats the maximum) is not always right; trying every element with prefix and suffix ORs is.")

Q("P17", "Sum of XOR over all pairs", "practice", "Bit counting (as in LC 477)",
  ["Print the sum of a[i] XOR a[j] over all pairs i < j."],
  ["N", "N lines: a[i]"], "One integer: the sum.",
  ["1 ≤ N ≤ 10^5", "0 ≤ a[i] < 2^31"],
  [S("3\n1\n2\n3", 6, "1^2 = 3, 1^3 = 2, 2^3 = 1.")],
  "n:int; a:int[n]", "Day1.sumPairXor($a)", "sumPairXor", lc="total-hamming-distance")

# ---------------------------------------------------------------- P18 number theory
Q("P18", "Pairs with a prime sum", "infosys", "Interview coding task, Oct 2026 (Wingspan)",
  ["Count the pairs i < j where a[i] XOR a[j] is less than K and a[i] + a[j] is a prime number."],
  ["N", "N lines: a[i]", "K"], "One integer: the number of pairs.",
  ["1 ≤ N ≤ 5000", "0 ≤ a[i] ≤ 10^6", "0 ≤ K ≤ 2^21"],
  [S("4\n1\n2\n3\n4\n8", 4, "(1,2) sum 3, (1,4) sum 5, (2,3) sum 5, (3,4) sum 7; every XOR is below 8.")],
  "n:int; a:int[n]; K:int", "Day1.primeSumPairs($a, $K)", "primeSumPairs",
  src=["tuf-2026"],
  note="The candidate's nested loops with trial-division primality timed out. Sieve once up to 2·max.")

Q("P18", "Count good digit strings", "practice", "Same task as LC 1922",
  ["A digit string of length N is good if digits at even positions (0, 2, 4, …) are even and digits at odd positions are prime (2, 3, 5 or 7). Count the good strings modulo 10^9+7."],
  ["N"], "One integer: the count mod 10^9+7.",
  ["1 ≤ N ≤ 10^15"],
  [S("1", 5, "0, 2, 4, 6, 8."), S("4", 400, "5 × 4 × 5 × 4."), S("50", 564908303, "5^25 × 4^25 mod 10^9+7, with fast power.")],
  "N:long", "long n = $N; return String.valueOf(Day1.power(5, (n + 1) / 2, Day1.MOD) * Day1.power(4, n / 2, Day1.MOD) % Day1.MOD);", "power",
  cons_note="LeetCode's limits", lc="count-good-numbers")

# ---------------------------------------------------------------- P19 brute force
Q("P19", "Load the truck (small N)", "practice", "Brute force over subsets",
  ["A truck can carry W kg. There are N crates with given weights. Load crates so the total weight is as large as possible without going over W."],
  ["N", "N lines: w[i]", "W"], "One integer: the heaviest load.",
  ["1 ≤ N ≤ 20", "1 ≤ w[i], W ≤ 10^9"],
  [S("3\n5\n9\n3\n12", 12, "9 + 3 = 12.")],
  "n:int; a:long[n]; W:long", "Day1.bestSubsetBrute($a, $W)", "bestSubsetBrute",
  note="N ≤ 20 means 2^20 ≈ 10^6 subsets. In the exam, use this on the small tests while you look for the real idea.")

Q("P19", "Next arrangement", "repeat", "Infosys SP repeat, 6 reports (same task as LC 31)",
  ["Print the next arrangement of the numbers in dictionary order. If the given one is the last, print the first (sorted) arrangement."],
  ["N", "N lines: p[i]"], "N numbers on one line.",
  ["1 ≤ N ≤ 100", "0 ≤ p[i] ≤ 100"],
  [S("3\n1\n2\n3", "1 3 2"), S("3\n3\n2\n1", "1 2 3", "3 2 1 is the last arrangement."), S("3\n1\n1\n5", "1 5 1")],
  "n:int; p:int[n]", "int[] p = $p; if (!Day1.nextPermutation(p)) java.util.Arrays.sort(p); return join(p);", "nextPermutation",
  src=["qb"], cons_note="LeetCode's limits", lc="next-permutation")

# =========================================================================== Day 2
# ---------------------------------------------------------------- P20 take or skip
Q("P20", "TV shows with a cooldown", "infosys", "In-person test, 22 Nov 2026, Q2 (Bengaluru)",
  ["N shows are broadcast in order and show i gives enjoyment v[i]. You may watch at most K shows. After watching a show you must skip at least D shows before the next one.",
   "Find the largest total enjoyment."],
  ["N K D", "N lines: v[i]"], "One integer: the maximum enjoyment.",
  ["1 ≤ N ≤ 10^5", "0 ≤ K ≤ 100", "0 ≤ D ≤ N", "0 ≤ v[i] ≤ 10^9"],
  [S("5 2 2\n10\n20\n30\n40\n50", 70, "Watch show 2 (20), skip shows 3 and 4, watch show 5 (50).")],
  "n:int; K:int; D:int; v:long[n]", "Day2.bestShows($v, $K, $D)", "bestShows",
  src=["rd-22-klh", "rd-compendium"],
  note="The posts were unsure whether K limits the number of shows or the gap; this version has both, and either rule on its own is a special case.")

Q("P20", "House robber", "repeat", "Infosys SP and Power Programmer repeat, 8 reports (same task as LC 198)",
  ["Houses on a street hold v[i] money each. Robbing two neighbouring houses sets off the alarm. Find the most money you can take."],
  ["N", "N lines: v[i]"], "One integer: the maximum amount.",
  ["1 ≤ N ≤ 100", "0 ≤ v[i] ≤ 400"],
  [S("4\n1\n2\n3\n1", 4, "Houses 1 and 3."), S("5\n2\n7\n9\n3\n1", 12, "Houses 1, 3 and 5: 2 + 9 + 1.")],
  "n:int; v:long[n]", "Day2.bestShows($v, $n, 1)", "bestShows (K = N, D = 1)",
  src=["qb"], cons_note="LeetCode's limits", lc="house-robber")

# ---------------------------------------------------------------- P21 tilings
Q("P21", "Hallway tiling", "infosys", "In-person test, 29 Nov 2026, Q2 (first shift)",
  ["A hallway of length L is covered with tiles of length 1 and 3 laid in a row. Every 3-metre tile must have a 1-metre tile right before it or right after it.",
   "Count the valid tilings modulo 10^9+7."],
  ["L"], "One integer: the count mod 10^9+7.",
  ["1 ≤ L ≤ 10^5"],
  [S("4", 3, "1111, 13 and 31."), S("3", 1, "Only 111; a lone 3-tile has no 1-tile beside it."),
   S("6", 5, "111111, 1113, 1131, 1311, 3111. The tiling 33 is not allowed: neither 3-tile touches a 1-tile.")],
  "L:int", "Day2.hallway($L)", "hallway",
  src=["rd-29-s1b", "rd-29-s1c"],
  note="My samples. The reporters found the post's own explanation hard to match with the text, so check the 'start or end' rule against the real samples.")

Q("P21", "Paths with steps of 1, 2 or 3", "practice", "Counting version of the Nov 2026 'tiling with widths 1, 2 and 3'",
  ["Count the ordered ways to cover length L with tiles of widths 1, 2 and 3, modulo 10^9+7."],
  ["L"], "One integer: the count mod 10^9+7.",
  ["1 ≤ L ≤ 10^5"],
  [S("4", 7, "1111, 112, 121, 211, 22, 13, 31.")],
  "L:int", "Day2.tilingWays($L, new int[]{1, 2, 3})", "tilingWays",
  src=["lc-dse-nov"], lc="climbing-stairs",
  note="The Nov 2026 online round asked the minimum-cost version (each width has a price). Replace the sum with a minimum: f[x] = min over widths s of f[x − s] + cost[s].")

# ---------------------------------------------------------------- P22 position DP
Q("P22", "Stones with loose ones", "infosys", "In-person test, 29 Nov 2026, Q2",
  ["You stand on the left bank (position 0) and want to reach the right bank (position N+1). Stones 1..N lie between, described by a string s: s[i] = '1' means stone i+1 is loose.",
   "A jump of 1 costs A and a jump of 2 costs B. If you land on a loose stone you slide back one place. Find the minimum cost to reach the right bank, or -1."],
  ["N A B", "s"], "One integer: the minimum cost, or -1.",
  ["1 ≤ N ≤ 10^5", "1 ≤ A, B ≤ 10^9"],
  [S("3 1 3\n010", 5, "Jump 1 to stone 1 (1), jump 2 to stone 3 (3), jump 1 to the bank (1). Stone 2 is loose.")],
  "n:int; A:long; B:long; s:str", "Day2.looseStones($s, $A, $B)", "looseStones",
  src=["rd-29-travel", "rd-compendium"],
  note="The reporter found the movement rule the hard part. Where the far bank is matters: this sample only works if it is at N+1.")

Q("P22", "Cheapest climb", "practice", "Same task as LC 746",
  ["Stair i costs cost[i] to step on. From a stair you climb 1 or 2 steps. You may start on stair 0 or 1, and you finish when you pass the last stair. Find the minimum cost."],
  ["N", "N lines: cost[i]"], "One integer: the minimum cost.",
  ["2 ≤ N ≤ 1000", "0 ≤ cost[i] ≤ 999"],
  [S("3\n10\n15\n20", 15, "Start on stair 1 (15) and climb 2."),
   S("10\n1\n100\n1\n1\n1\n100\n1\n1\n100\n1", 6, "Step on every 1 and skip every 100.")],
  "n:int; c:long[n]", "Day2.minCostClimbing($c)", "minCostClimbing",
  cons_note="LeetCode's limits", lc="min-cost-climbing-stairs")

# ---------------------------------------------------------------- P23 0/1 knapsack
Q("P23", "0/1 knapsack", "repeat", "Infosys SP repeat, 14 reports 2023-2025",
  ["N items have weights w[i] and values v[i]. Choose items with total weight at most W and the largest total value. Each item can be taken once."],
  ["N", "W", "N lines: w[i]", "N lines: v[i]"], "One integer: the largest value.",
  ["1 ≤ N ≤ 1000", "1 ≤ W ≤ 10^5", "1 ≤ w[i] ≤ W, 0 ≤ v[i] ≤ 10^9"],
  [S("4\n7\n1\n3\n4\n5\n1\n4\n5\n7", 9, "Weights 3 + 4 = 7 give values 4 + 5 = 9.")],
  "n:int; W:int; w:int[n]; v:long[n]", "Day2.knapsack01($w, $v, $W)", "knapsack01", src=["qb"])

Q("P23", "Count subsequences with a given sum", "infosys", "HackWithInfy interview coding question (2025), and Subset Sum repeats",
  ["Count the subsequences (any subset of positions) of the array whose sum is exactly T, modulo 10^9+7."],
  ["N", "N lines: a[i]", "T"], "One integer: the count mod 10^9+7.",
  ["1 ≤ N ≤ 1000", "0 ≤ a[i] ≤ 1000", "0 ≤ T ≤ 10^5"],
  [S("4\n1\n2\n3\n3\n6", 3, "{1,2,3} with either 3, and {3,3}."),
   S("4\n1\n1\n1\n1\n2", 6, "Any 2 of the 4 ones.")],
  "n:int; a:int[n]; T:int", "Day2.countSubsets($a, $T, 1_000_000_007L)", "countSubsets", src=["qb"])

Q("P23", "Split into two equal halves", "repeat", "Infosys SP repeat, 6 reports (same task as LC 416)",
  ["Can the array be split into two groups with the same sum? Print true or false."],
  ["N", "N lines: a[i]"], "true or false.",
  ["1 ≤ N ≤ 200", "1 ≤ a[i] ≤ 100"],
  [S("4\n1\n5\n11\n5", "true", "{1, 5, 5} and {11}."), S("4\n1\n2\n3\n5", "false", "The total is 11, which is odd.")],
  "n:int; a:int[n]", "int s = 0; for (int x : $a) s += x; return (s % 2 == 0 && Day2.countSubsets($a, s / 2, 1_000_000_007L) > 0) ? \"true\" : \"false\";", "countSubsets",
  src=["qb"], cons_note="LeetCode's limits", lc="partition-equal-subset-sum")

# ---------------------------------------------------------------- P24 coin change
Q("P24", "Fewest coins", "repeat", "Infosys SP repeat, 12 reports 2022-2026 (also asked on paper in a Jan 2026 SP L3 interview)",
  ["Coins come in N denominations with an unlimited supply of each. Find the fewest coins that make exactly V, or -1."],
  ["N", "N lines: coin[i]", "V"], "One integer: the fewest coins, or -1.",
  ["1 ≤ N ≤ 12", "1 ≤ coin[i] ≤ 2^31 − 1", "0 ≤ V ≤ 10^4"],
  [S("3\n1\n2\n5\n11", 3, "5 + 5 + 1."), S("1\n2\n3", -1, "An odd amount cannot be made from 2s.")],
  "n:int; c:int[n]; V:int", "Day2.minCoins($c, $V)", "minCoins", src=["qb", "lc-jan19"], cons_note="LeetCode's limits", lc="coin-change")

Q("P24", "Ways to make change", "practice", "Same task as LC 518",
  ["Count the combinations of coins (order does not matter) that make exactly V."],
  ["N", "N lines: coin[i]", "V"], "One integer: the number of combinations.",
  ["1 ≤ N ≤ 300", "1 ≤ coin[i] ≤ 5000, all different", "0 ≤ V ≤ 5000"],
  [S("3\n1\n2\n5\n5", 4, "5, 2+2+1, 2+1+1+1, 1+1+1+1+1."), S("1\n2\n3", 0)],
  "n:int; c:int[n]; V:int", "Day2.countWays($c, $V, 1_000_000_007L)", "countWays", cons_note="LeetCode's limits", lc="coin-change-ii")

# ---------------------------------------------------------------- P25 knapsack + one dimension
Q("P25", "Longest subsequence with an exact sum and a cooldown", "infosys", "Online round, 2 Aug 2026, Q1",
  ["Given positive integers a[0..N−1] and a target T, choose a subsequence whose sum is exactly T, as long as possible. If you choose a[i], you may not choose any of the next a[i] % 4 elements.",
   "Print the greatest length, or -1 if no such subsequence exists."],
  ["N", "N lines: a[i]", "T"], "One integer: the greatest length, or -1.",
  ["1 ≤ N ≤ 1000", "1 ≤ a[i] ≤ 1000", "1 ≤ T ≤ 1000"],
  [S("6\n4\n1\n2\n3\n1\n4\n5", 2, "4 + 1 (positions 1 and 2): 4 % 4 = 0 bans nothing. No 3 elements reach 5 under the bans."),
   S("3\n2\n2\n2\n4", -1, "Choosing a 2 bans the next two elements, so two 2s can never both be chosen.")],
  "n:int; a:int[n]; T:int", "Day2.longestWithSum($a, $T)", "longestWithSum",
  src=["lc-aug2"], note="My samples. The post did not give constraints.")

Q("P25", "Books with a page threshold", "infosys", "HackWithInfy 2026 round 1, Medium",
  ["N books are on a shelf in order; book i has pages[i] pages and gives joy[i]. You must read at least N/2 books (rounded down). If you read a book with more than T pages, you must skip the next book.",
   "Find the largest total joy, or -1."],
  ["N", "N lines: pages[i]", "N lines: joy[i]", "T"], "One integer: the largest joy, or -1.",
  ["1 ≤ N ≤ 1000", "1 ≤ pages[i], joy[i] ≤ 10^6"],
  [S("4\n100\n300\n150\n400\n5\n9\n4\n8\n200", 22, "Read books 1, 2 and 4 (5 + 9 + 8). Book 2 has 300 pages, so book 3 is skipped."),
   S("2\n500\n500\n3\n7\n100", 7, "At least 1 book: reading book 1 would force skipping book 2, so read book 2.")],
  "n:int; p:long[n]; j:long[n]; T:long", "Day2.bestBooks($p, $j, $T)", "bestBooks",
  src=["lc-hwi1"], note="My samples; the reporter passed 9/12.")

# ---------------------------------------------------------------- P26 last-choice state
Q("P26", "Trophy stack (at most K same-colour neighbours)", "infosys", "In-person test, 29 Nov 2026, Q3 (also 22 Nov as 'conveyor belt cakes')",
  ["A machine produces N trophies in order; trophy i has a colour (0 or 1) and a value. A worker builds a stack by keeping or skipping each trophy as it comes, so the order stays the same.",
   "Among neighbouring trophies in the stack, at most K pairs may have the same colour. Find the largest total value."],
  ["N", "K", "N lines: colour value"], "One integer: the maximum total value.",
  ["1 ≤ N ≤ 10^5", "0 ≤ K ≤ 100", "1 ≤ value ≤ 10^9"],
  [S("5\n1\n0 10\n1 20\n0 30\n0 40\n1 50", 150, "Keep all five: colours 0 1 0 0 1 have one same-colour pair (0, 0)."),
   S("4\n0\n0 5\n0 6\n1 1\n1 7", 13, "K = 0, so colours must alternate: 6 (colour 0) then 7 (colour 1).")],
  "n:int; K:int; rows(n) c:int v:long", "Day2.maxWithViolations($c, $v, $K)", "maxWithViolations",
  src=["rd-29-s2a", "rd-29-s2b", "rd-29-s2c", "rd-compendium"])

Q("P26", "Good stack (at most K in a row)", "infosys", "In-person test, 29 Nov 2026, second slot, Q1",
  ["Same setting with cups of type 0 or 1, kept or skipped in order. This time no more than K selected cups in a row may have the same type; the count restarts when the type changes.",
   "Find the largest total value."],
  ["N K", "N lines: type value"], "One integer: the maximum total value.",
  ["1 ≤ N ≤ 10^5", "0 ≤ K ≤ 100", "1 ≤ value ≤ 10^9"],
  [S("5 1\n1 9\n0 8\n1 8\n1 5\n0 3", 28, "K = 1 means the types must alternate: 9 (1), 8 (0), 8 (1), 3 (0).")],
  "n:int; K:int; rows(n) c:int v:long", "Day2.maxWithRunLimit($c, $v, $K)", "maxWithRunLimit",
  src=["rd-29-s2c"],
  note="The post's other sample (K = 0, output 11) fits neither this rule nor the one above, so it was probably remembered wrongly. The state changes from 'pairs used' to 'current run length'.")

# ---------------------------------------------------------------- P27 automaton DP
Q("P27", "Strings over a, b, c, d", "infosys", "Online round, 21 Aug 2026, Q3 (21 LPA track)",
  ["Count the strings of length N over {a, b, c, d} where no two neighbouring characters are next to each other in the alphabet (ab, ba, bc, cb, cd, dc are banned) and the letter a appears an odd number of times.",
   "Print the count modulo 10^9+7."],
  ["N"], "One integer: the count mod 10^9+7.",
  ["1 ≤ N ≤ 10^5"],
  [S("1", 1, "Only 'a'."), S("2", 4, "ac, ad, ca, da."), S("3", 11)],
  "N:int", "Day2.countStrings($N)", "countStrings",
  src=["lc-abcd"], cons_note="reported",
  note="The post also lists 29 for N = 4, but the stated rules give 30 (checked by brute force). Expect at least one sample like this on the day; trust the rules that match most samples.")

Q("P27", "Pulses with no three zeros", "infosys", "In-person test, 29 Nov 2026, Q3",
  ["A signal is a string of N bits. Every two neighbouring 1s form one pulse (so 111 has two pulses). The signal may never contain three 0s in a row.",
   "Count the signals with exactly P pulses, modulo 10^9+7."],
  ["N", "P"], "One integer: the count mod 10^9+7.",
  ["1 ≤ N ≤ 1000", "0 ≤ P ≤ N"],
  [S("3\n1", 2, "011 and 110."), S("2\n1", 1, "11."),
   S("5\n1", 8, "00110, 01011, 01100, 01101, 10011, 10110, 11001, 11010.")],
  "N:int; P:int", "Day2.countPulses($N, $P)", "countPulses",
  src=["rd-29-python", "rd-29-s2c"],
  note="Two posts describe it differently ('double doses', 'pulses'); the reading here reproduces all three remembered samples (N = 2, 3, 5).")

# ---------------------------------------------------------------- P28 matrix power
Q("P28", "Sequences with cost divisible by 4", "infosys", "Online round, 2 Aug 2026, Q2",
  ["Build a sequence of length N from the letters A, B and C. Placing A adds 1 to the cost, B and C add 0. C may not be placed while the current cost % 4 is 3.",
   "Count the sequences whose final cost is divisible by 4, modulo 10^9+7."],
  ["N"], "One integer: the count mod 10^9+7.",
  ["1 ≤ N ≤ 10^18"],
  [S("1", 2, "B or C."), S("4", 17), S("1000000000000000000", 197730188, "Matrix power: about 60 squarings of a 4 × 4 matrix.")],
  "N:long", "Day2.countMod4($N)", "countMod4",
  src=["lc-mod4"],
  note="The post said N ≤ 10^5, but a candidate who precomputed up to 10^6 still timed out on 7 of 12 tests: the hidden N was far larger. The modulus was not reported.")

Q("P28", "The a-d strings for huge N", "practice", "P27's question with N up to 10^18",
  ["Same rules as 'Strings over a, b, c, d', but N can be up to 10^18."],
  ["N"], "One integer: the count mod 10^9+7.",
  ["1 ≤ N ≤ 10^18"],
  [S("3", 11), S("1000000000000000000", 489239818)],
  "N:long", "Day2.countStringsHuge($N)", "countStringsHuge")

# ---------------------------------------------------------------- P29 grid DP
Q("P29", "Snowplow", "infosys", "In-person test, 29 Nov 2026, Q3 (Pune)",
  ["A snowplow starts at the top-left cell of an R × C grid and must reach the bottom-right cell, moving only right or down. Every cell it enters, the start included, costs the snow in that cell. Changing direction costs T.",
   "On an icy cell the plow cannot change direction. Find the minimum cost, or -1."],
  ["R C T", "R·C lines, row by row: snow icy"], "One integer: the minimum cost, or -1.",
  ["1 ≤ R, C ≤ 1000", "0 ≤ snow ≤ 10^6", "0 ≤ T ≤ 10^9"],
  [S("3 3 2\n1 0\n9 0\n9 0\n1 0\n1 0\n9 0\n9 0\n1 0\n1 0", 11, "Down, right, down, right: snow 1+1+1+1+1 = 5 and three turns = 6."),
   S("3 3 2\n1 0\n9 0\n9 0\n1 1\n1 0\n9 0\n9 0\n1 0\n1 0", 15, "Cell (2,1) is icy now, so the plow cannot turn there: down, down, right, right costs 1+1+9+1+1 + one turn (2) = 15.")],
  "R:int; C:int; T:long; rows(R*C) sn:long ic:int",
  "long[][] g = new long[$R][$C]; boolean[][] ice = new boolean[$R][$C]; long[] s = $sn; int[] c = $ic; for (int i = 0; i < s.length; i++) { g[i / $C][i % $C] = s[i]; ice[i / $C][i % $C] = c[i] == 1; } return String.valueOf(Day2.snowplow(g, ice, $T));",
  "snowplow", src=["rd-29-pune"],
  note="My samples. A commenter says this paper gave 2D inputs one cell per line, row by row, so you build the grid yourself; check the given input code before writing logic.")

Q("P29", "Minimum path sum", "practice", "Same task as LC 64 (snowplow with T = 0 and no ice)",
  ["Move from the top-left to the bottom-right cell of a grid, only right or down, and minimise the sum of the cells you pass."],
  ["R C", "R lines of C numbers"], "One integer: the minimum sum.",
  ["1 ≤ R, C ≤ 200", "0 ≤ cell ≤ 200"],
  [S("3 3\n1 3 1\n1 5 1\n4 2 1", 7, "1 → 3 → 1 → 1 → 1.")],
  "R:int; C:int; g:long[R][C]", "Day2.snowplow($g, new boolean[$R][$C], 0)", "snowplow",
  cons_note="LeetCode's limits", lc="minimum-path-sum")

# ---------------------------------------------------------------- P30 stock state machines
Q("P30", "Stock with a cooldown", "practice", "Same task as LC 309 (Infosys 6 Aug 2026 asked a variable-cooldown version)",
  ["Prices of a stock are given for N days. You may buy and sell many times, holding at most one share, and the day after a sale you cannot buy. Find the largest profit."],
  ["N", "N lines: price[i]"], "One integer: the largest profit.",
  ["1 ≤ N ≤ 5000", "0 ≤ price[i] ≤ 1000"],
  [S("5\n1\n2\n3\n0\n2", 3, "Buy at 1, sell at 2, rest, buy at 0, sell at 2.")],
  "n:int; p:long[n]", "Day2.stockCooldown($p)", "stockCooldown",
  src=["lc-aug6"], cons_note="LeetCode's limits", lc="best-time-to-buy-and-sell-stock-with-cooldown")

Q("P30", "At most K trades", "practice", "Same task as LC 188",
  ["Same prices, but you may complete at most K buy-sell trades. Find the largest profit."],
  ["K", "N", "N lines: price[i]"], "One integer: the largest profit.",
  ["1 ≤ K ≤ 100", "1 ≤ N ≤ 1000", "0 ≤ price[i] ≤ 1000"],
  [S("2\n3\n2\n4\n1", 2, "Buy at 2, sell at 4."), S("2\n6\n3\n2\n6\n5\n0\n3", 7, "2 → 6 and 0 → 3.")],
  "K:int; n:int; p:long[n]", "Day2.stockK($p, $K)", "stockK", cons_note="LeetCode's limits", lc="best-time-to-buy-and-sell-stock-iv")

# ---------------------------------------------------------------- P31 LIS
Q("P31", "Longest increasing subsequence", "repeat", "Infosys Power Programmer repeat, 9 reports (asked on paper in SP L1 interviews too)",
  ["Find the length of the longest strictly increasing subsequence."],
  ["N", "N lines: a[i]"], "One integer: the length.",
  ["1 ≤ N ≤ 10^5", "-10^9 ≤ a[i] ≤ 10^9"],
  [S("8\n10\n9\n2\n5\n3\n7\n101\n18", 4, "2, 3, 7, 101.")],
  "n:int; a:long[n]", "Day2.lis($a, true)", "lis", src=["qb"], lc="longest-increasing-subsequence")

Q("P31", "Increasing subsequence with a bitwise rule", "repeat", "Infosys SP repeat, 4 reports",
  ["Find the longest strictly increasing subsequence in which every two neighbours x, y satisfy (x AND y) × 2 < (x OR y)."],
  ["N", "N lines: a[i]"], "One integer: the length.",
  ["1 ≤ N ≤ 10^5", "1 ≤ a[i] ≤ 10^9"],
  [S("5\n15\n6\n5\n12\n1", 2), S("6\n9\n17\n2\n15\n5\n2", 2), S("7\n17\n16\n12\n2\n8\n17\n17", 3)],
  "n:int; a:long[n]", "Day2.lisWithRule($a)", "lisWithRule",
  src=["plan29"], cons_note="reported samples; limits are my estimate",
  note="The O(N²) template passes small tests. For N = 10^5: the rule holds exactly when x and y have different highest set bits, so the answer is at most 31 (see the 29-day plan).")

# ---------------------------------------------------------------- P32 two-string DP
Q("P32", "Longest common subsequence", "repeat", "Infosys SP and DSE repeat, 14 reports",
  ["Find the length of the longest sequence of characters that appears, in order, in both strings."],
  ["a", "b"], "One integer: the length.",
  ["1 ≤ |a|, |b| ≤ 1000"],
  [S("abcde\nace", 3, "a, c, e."), S("abc\ndef", 0)],
  "a:str; b:str", "Day2.lcs($a, $b)", "lcs", src=["qb"], lc="longest-common-subsequence")

Q("P32", "Edit distance", "repeat", "Infosys SP repeat, 8 reports",
  ["Find the fewest single-character inserts, deletes and replacements that turn string a into string b."],
  ["a", "b"], "One integer: the edit distance.",
  ["0 ≤ |a|, |b| ≤ 500"],
  [S("horse\nros", 3, "horse → rorse → rose → ros.")],
  "a:str; b:str", "Day2.editDistance($a, $b)", "editDistance", src=["qb"], lc="edit-distance")

Q("P32", "Palindromic subsequence with one mismatch", "infosys", "In-person test, 25 Oct 2026, Q4",
  ["Find the longest subsequence of s that reads the same forwards and backwards, except that at most one mirrored pair of characters may differ."],
  ["s"], "One integer: the length.",
  ["1 ≤ |s| ≤ 1000"],
  [S("abcdba", 6, "The whole string: a-a and b-b match, c-d is the one mismatch."),
   S("abcde", 3, "For example 'abc' with the pair a-c mismatched.")],
  "s:str", "Day2.lpsMismatch($s, 1)", "lpsMismatch", src=["rd-25-oct"], note="My samples; the candidate passed 12/12.")

Q("P32", "Fewest insertions to make a palindrome", "infosys", "Asked on paper in an SP/DSE interview, Nov 2026 (same task as LC 1312)",
  ["Find the fewest characters to insert anywhere in s so that it becomes a palindrome."],
  ["s"], "One integer: the fewest insertions.",
  ["1 ≤ |s| ≤ 500"],
  [S("mbadm", 2, "mbdadbm: |s| − longest palindromic subsequence (mam or mdm, length 3) = 2."), S("zzazz", 0)],
  "s:str", "$s.length() - Day2.lpsMismatch($s, 0)", "lpsMismatch (0 mismatches)",
  src=["lc-dse-nov"], cons_note="LeetCode's limits", lc="minimum-insertion-steps-to-make-a-string-palindrome")

# ---------------------------------------------------------------- P33 partition DP
Q("P33", "Fewest weeks for ordered tasks", "infosys", "In-person test, 22 Nov 2026, Q3 (Hyderabad)",
  ["N tasks must be done in order; task i takes h[i] hours and has a flag f[i]. Split the tasks into weeks (consecutive groups) so that each week has at most W hours and no week ends on a task with flag 1.",
   "Find the fewest weeks, or -1."],
  ["N W", "N lines: h[i] f[i]"], "One integer: the fewest weeks, or -1.",
  ["1 ≤ N ≤ 10^5", "1 ≤ h[i], W ≤ 10^9"],
  [S("4 4\n2 0\n2 1\n2 0\n2 0", 3, "Week 1 cannot end on task 2 (flag 1), and tasks 1-3 take 6 > 4 hours. So: [1], [2, 3], [4].")],
  "n:int; W:long; rows(n) h:long f:int", "Day2.minWeeks($h, $f, $W)", "minWeeks", src=["rd-compendium"])

Q("P33", "Split into K parts", "infosys", "Online round, 1 Aug 2026, Q3",
  ["Cut the array into exactly K non-empty consecutive parts. A part costs (its maximum − its minimum) + |its first element − its last element|. Minimise the total cost, or print -1."],
  ["N K", "N lines: a[i]"], "One integer: the minimum total cost.",
  ["1 ≤ K ≤ N ≤ 500", "|a[i]| ≤ 10^9"],
  [S("5 2\n1\n5\n2\n8\n3", 8, "[1] costs 0; [5, 2, 8, 3] costs (8 − 2) + |5 − 3| = 8."),
   S("3 3\n4\n4\n4", 0, "Every element is its own part.")],
  "n:int; K:int; a:long[n]", "Day2.splitK($a, $K)", "splitK", src=["lc-aug1"], cons_note="reported")

# ---------------------------------------------------------------- P34 partition counting
Q("P34", "Bells without repeats", "infosys", "In-person test, 22 Nov 2026, Q2 (slot 2)",
  ["N bells ring in a row; bell i makes sound a[i]. Split the row into groups of consecutive bells so that every group has at least 2 bells and no sound repeats inside a group.",
   "Count the splits modulo 10^9+7."],
  ["N", "N lines: a[i]"], "One integer: the count mod 10^9+7.",
  ["1 ≤ N ≤ 10^5", "1 ≤ a[i] ≤ 10^9"],
  [S("4\n1\n2\n1\n2", 1, "Only [1 2][1 2]; the whole row repeats sounds."),
   S("5\n3\n1\n2\n3\n4", 2, "[3 1][2 3 4] and [3 1 2][3 4]."),
   S("3\n5\n5\n6", 0, "The first two bells must share a group.")],
  "n:int; a:int[n]", "Day2.bellSplits($a)", "bellSplits",
  src=["rd-22-bells", "rd-22-klu"], cons_note="reported", note="My samples; the statement and limits come from a comment by someone who sat the same slot.")

Q("P34", "Chorus and helm notes", "infosys", "In-person test, 22 and 29 Nov 2026",
  ["Cut a string into pieces where each piece is either a chorus (a palindrome of length at least 2) or a helm note (one vowel). Two helm notes may not be next to each other.",
   "Count the ways modulo 10^9+7."],
  ["N", "s"], "One integer: the count mod 10^9+7.",
  ["1 ≤ N ≤ 5000"],
  [S("4\nabba", 2, "[abba] and [a][bb][a]."), S("2\naa", 1, "[aa]; [a][a] has two helm notes side by side.")],
  "n:int; s:str", "Day2.countCuts($s)", "countCuts", src=["rd-compendium"])

# ---------------------------------------------------------------- P35 interval DP
Q("P35", "Cut a stick", "practice", "Same task as LC 1547 (paper folding, 29 Nov 2026, has the same shape)",
  ["A stick of length L must be cut at the given positions, in any order. Each cut costs the length of the piece being cut. Find the minimum total cost."],
  ["L", "M", "M lines: cut[i]"], "One integer: the minimum cost.",
  ["2 ≤ L ≤ 10^6", "1 ≤ M ≤ 100"],
  [S("7\n4\n1\n3\n4\n5", 16, "Cut 3 (7), then 5 (4), then 1 (3), then 4 (2).")],
  "L:int; m:int; c:int[m]", "Day2.minCutCost($L, $c)", "minCutCost",
  src=["rd-29-s1b"], cons_note="LeetCode's limits", lc="minimum-cost-to-cut-a-stick")

Q("P35", "Matrix chain multiplication", "repeat", "Infosys SP repeat, 2 reports",
  ["Matrix i has size d[i] × d[i+1]. Find the fewest scalar multiplications needed to multiply all of them in order."],
  ["N", "N lines: d[i]"], "One integer: the fewest multiplications.",
  ["2 ≤ N ≤ 500", "1 ≤ d[i] ≤ 500"],
  [S("5\n40\n20\n30\n10\n30", 26000, "(A (B C)) D: 20·30·10 + 40·20·10 + 40·10·30 = 26000.")],
  "n:int; d:int[n]", "Day2.matrixChain($d)", "matrixChain", src=["qb"])

# ---------------------------------------------------------------- P36 range-sum DP
Q("P36", "Birdsong picks", "infosys", "In-person test, 29 Nov 2026, Q3 (simplified)",
  ["A bird picks M positions out of N, with strictly increasing indices, and may wait at most G positions between two picks.",
   "Count the ways modulo 10^9+7."],
  ["N", "M", "G"], "One integer: the count mod 10^9+7.",
  ["1 ≤ N ≤ 10^5", "1 ≤ M ≤ 100", "1 ≤ G ≤ N"],
  [S("5\n3\n2", 8, "Triples of positions from 1..5 with gaps of at most 2: 123, 124, 134, 135, 234, 235, 245, 345.")],
  "N:int; M:int; G:int", "Day2.countGappedPicks($N, $M, $G)", "countGappedPicks",
  src=["rd-29-s1b", "rd-29-s1c"],
  note="The posts say the picks come from a string S, but not how the letters matter. This version keeps the part they agree on: a range of previous positions feeds each new one.")

Q("P36", "Dice totals", "practice", "Same task as LC 1155",
  ["Roll N dice with faces 1..K. Count the rolls whose total is exactly T, modulo 10^9+7."],
  ["N K T"], "One integer: the count mod 10^9+7.",
  ["1 ≤ N, K ≤ 30", "1 ≤ T ≤ 1000"],
  [S("2 6 7", 6, "1+6, 2+5, 3+4, 4+3, 5+2, 6+1."), S("30 30 500", 222616187)],
  "N:int; K:int; T:int", "Day2.diceWays($N, $K, $T)", "diceWays", cons_note="LeetCode's limits", lc="number-of-dice-rolls-with-target-sum")

# ---------------------------------------------------------------- P37 circles
Q("P37", "Guard the fort towers", "infosys", "In-person test, 22 Nov 2026, Q3",
  ["N towers stand in a circle. Placing a soldier at tower i costs cost[i]. A soldier at a tower with a lookout (flag 1) guards it and 2 towers on each side; otherwise 1 tower on each side.",
   "Find the minimum cost to guard every tower."],
  ["N", "N lines: cost[i] lookout[i]"], "One integer: the minimum cost.",
  ["1 ≤ N ≤ 5000", "1 ≤ cost[i] ≤ 10^9"],
  [S("5\n1 0\n1 0\n1 0\n1 0\n1 0", 2, "Each soldier covers 3 towers, so 2 are needed."),
   S("5\n1 1\n1 0\n1 0\n1 0\n1 0", 1, "The lookout at tower 1 covers all 5."),
   S("5\n3 1\n4 0\n4 0\n4 0\n4 0", 3)],
  "n:int; rows(n) c:long l:int", "Day2.guardCircle($c, $l)", "guardCircle",
  src=["rd-22-s2", "rd-22-klu"], cons_note="N ≤ 5000 reported")

Q("P37", "Houses in a circle", "practice", "Same task as LC 213",
  ["House robber again, but the houses stand in a circle, so the first and last houses are neighbours."],
  ["N", "N lines: v[i]"], "One integer: the maximum amount.",
  ["1 ≤ N ≤ 100", "0 ≤ v[i] ≤ 1000"],
  [S("3\n2\n3\n2", 3), S("4\n1\n2\n3\n1", 4, "Houses 1 and 3.")],
  "n:int; v:long[n]", "Day2.robCircle($v)", "robCircle", cons_note="LeetCode's limits", lc="house-robber-ii")

# ---------------------------------------------------------------- P38 bitmask / digit DP
Q("P38", "Visit every city once", "repeat", "Infosys Power Programmer repeat (travelling salesman, small N)",
  ["Starting at city 1, visit every city exactly once (no need to return). d[i][j] is the travel cost. Find the cheapest route."],
  ["N", "N lines of N numbers"], "One integer: the cheapest route.",
  ["1 ≤ N ≤ 16", "0 ≤ d[i][j] ≤ 10^6"],
  [S("4\n0 10 15 20\n10 0 35 25\n15 35 0 30\n20 25 30 0", 65, "1 → 2 → 4 → 3: 10 + 25 + 30.")],
  "n:int; d:long[n][n]", "Day2.tspPath($d)", "tspPath", src=["qb"])

Q("P38", "Count numbers by digit sum", "practice", "Digit DP",
  ["Count the integers x with 0 ≤ x ≤ N whose digit sum is divisible by K."],
  ["N", "K"], "One integer: the count.",
  ["0 ≤ N ≤ 10^18", "1 ≤ K ≤ 100"],
  [S("20\n5", 4, "0, 5, 14, 19."), S("100\n10", 10, "0, 19, 28, …, 91.")],
  "N:long; K:int", "Day2.countDigitSum($N, $K)", "countDigitSum", lc="count-special-integers")

# ---------------------------------------------------------------- P39 DP over values
Q("P39", "Arrays where each element divides the next", "repeat", "Infosys DSE repeat, 13 reports 2021-2025",
  ["Count the arrays of length K with values in 1..N where every element divides the next one. Print the count modulo 10000."],
  ["N", "K"], "One integer: the count mod 10000.",
  ["1 ≤ N ≤ 10^5", "1 ≤ K ≤ 10^5 (small K in the easy tests)"],
  [S("2\n1", 2), S("2\n2", 3, "[1,1], [1,2], [2,2]."), S("3\n2", 5, "[1,1], [1,2], [1,3], [2,2], [3,3].")],
  "N:int; K:int", "Day2.countDivisorArrays($N, $K, 10000)", "countDivisorArrays",
  src=["qb", "plan29"], cons_note="samples reported",
  note="For large K, count chains of distinct values (at most 17) and multiply by binomials built with Pascal's triangle, since 10000 is not prime. The 29-day plan has the details.")

Q("P39", "Largest XOR using at most N/2 elements", "repeat", "Infosys SP repeat, 13 reports 2021-2026",
  ["N is even. Choose at most N/2 elements (any positions) so that their XOR is as large as possible."],
  ["N", "N lines: a[i]"], "One integer: the largest XOR.",
  ["2 ≤ N ≤ 120, N even", "0 ≤ a[i] ≤ 10^6"],
  [S("2\n1\n2", 2, "Only one element may be chosen."), S("4\n1\n2\n4\n7", 7, "7 alone, or 1 ^ 2 ^ 4 with 3 elements (too many).")],
  "n:int; a:int[n]", "int[] f = Day2.fewestForXor($a, 20); int best = 0; for (int x = 0; x < f.length; x++) if (f[x] <= $n / 2) best = x; return String.valueOf(best);", "fewestForXor",
  src=["qb", "plan29"], cons_note="reported")

# =========================================================================== Day 3
# ---------------------------------------------------------------- P40 BFS
Q("P40", "Rotting oranges", "practice", "Same task as LC 994 (often listed in Infosys prep threads)",
  ["In a grid, 0 is empty, 1 is a fresh orange and 2 is a rotten one. Every minute, fresh oranges next to a rotten one (up, down, left, right) rot.",
   "Print the minutes until no fresh orange is left, or -1 if some never rot."],
  ["R C", "R lines of C numbers"], "One integer: the minutes, or -1.",
  ["1 ≤ R, C ≤ 10"],
  [S("3 3\n2 1 1\n1 1 0\n0 1 1", 4), S("3 3\n2 1 1\n0 1 1\n1 0 1", -1, "The orange in the bottom-left corner is cut off.")],
  "R:int; C:int; g:int[R][C]", "Day3.orangesRotting($g)", "orangesRotting", cons_note="LeetCode's limits", lc="rotting-oranges")

Q("P40", "Halve or subtract one", "infosys", "Online round, Sep 2026, Q4",
  ["Start from num. In one operation, if the number is even you may halve it, and if it is positive you may subtract 1. Count the distinct numbers you can see using at most s operations (num itself included)."],
  ["num", "s"], "One integer: the number of distinct values.",
  ["1 ≤ num ≤ 10^9", "0 ≤ s ≤ 60"],
  [S("10\n2", 5, "10; after one step 5 or 9; after two, 4 (from 5) or 8 (from 9)."), S("10\n3", 8, "Adds 2 and 3 (from 4) and 7 (from 8).")],
  "num:long; s:int", "Day3.distinctWithin($num, $s)", "distinctWithin",
  src=["lc-sep10"], cons_note="reported",
  note="The reporter expected the state space to explode, but BFS with a HashSet sees only about a thousand numbers even for num = 10^9 and s = 60.")

# ---------------------------------------------------------------- P41 Dijkstra
Q("P41", "Shortest trip with a VIP pass", "infosys", "Online round, Aug 2026, Q4",
  ["N cities are joined by M two-way roads, and entering city i costs cost[i] (the start and the destination are paid too). You have a VIP pass you may use once, at any city on your route: that city becomes free, but the next city you enter costs double.",
   "Find the cheapest trip from city S to city D."],
  ["N M", "cost[1] … cost[N] (one line)", "M lines: u v", "S D"], "One integer: the cheapest cost, or -1.",
  ["1 ≤ N ≤ 10^5", "0 ≤ M ≤ 2·10^5", "0 ≤ cost[i] ≤ 10^9"],
  [S("5 5\n3 8 2 6 4\n1 2\n2 5\n1 3\n3 4\n4 5\n1 5", 11, "Without the pass both routes cost 15. Route 1-2-5 with the pass at city 2: 3 + 0 + 2 × 4 = 11.")],
  "n:int; m:int; cost:long[n]; e:int[m][2]; s:int; t:int", "Day3.vipPass($n, dec($e), $cost, $s - 1, $t - 1)", "vipPass",
  src=["rd-aug-recon"], note="My sample; the post gives no samples or limits.")

Q("P41", "Network delay", "practice", "Same task as LC 743",
  ["N nodes are joined by M one-way links; link i goes from u to v and takes w time. A signal starts at node K. Print the time until every node has it, or -1."],
  ["N M", "M lines: u v w", "K"], "One integer: the time, or -1.",
  ["1 ≤ K ≤ N ≤ 100", "1 ≤ M ≤ 6000", "0 ≤ w ≤ 100"],
  [S("4 3\n2 1 1\n2 3 1\n3 4 1\n2", 2), S("2 1\n1 2 1\n2", -1, "Node 1 is never reached from node 2.")],
  "n:int; m:int; e:int[m][3]; K:int", "Day3.networkDelay($n, $e, $K)", "networkDelay", cons_note="LeetCode's limits", lc="network-delay-time")

# ---------------------------------------------------------------- P42 topological order
Q("P42", "Longest increasing path in a grid", "infosys", "Asked on paper in an SP L1 interview, Oct 2026 (same task as LC 329)",
  ["From any cell, move up, down, left or right to a strictly larger value. Find the length of the longest such path."],
  ["R C", "R lines of C numbers"], "One integer: the longest path length.",
  ["1 ≤ R, C ≤ 200", "0 ≤ value ≤ 2^31 − 1"],
  [S("3 3\n9 9 4\n6 6 8\n2 1 1", 4, "1 → 2 → 6 → 9."), S("3 3\n3 4 5\n3 2 6\n2 2 1", 4, "3 → 4 → 5 → 6.")],
  "R:int; C:int; g:int[R][C]", "Day3.longestIncreasingPath($g)", "longestIncreasingPath",
  src=["rd-oct-l1"], cons_note="LeetCode's limits", lc="longest-increasing-path-in-a-matrix")

Q("P42", "Heaviest path in a task graph", "practice", "DP on a DAG (HackWithInfy 2026 round 2 had a DAG DP as its Complex problem)",
  ["N tasks have weights w[i] (possibly negative), and M one-way edges u → v say v may follow u. Find the heaviest path (sum of weights of its tasks). If the edges contain a cycle, print -1."],
  ["N M", "w[1] … w[N] (one line)", "M lines: u v"], "One integer: the heaviest path, or -1.",
  ["1 ≤ N ≤ 10^5", "0 ≤ M ≤ 2·10^5", "|w[i]| ≤ 10^9"],
  [S("5 5\n2 -1 4 3 1\n1 2\n1 3\n2 4\n3 4\n4 5", 10, "1 → 3 → 4 → 5: 2 + 4 + 3 + 1."), S("2 2\n1 1\n1 2\n2 1", -1, "1 → 2 → 1 is a cycle.")],
  "n:int; m:int; w:long[n]; e:int[m][2]", "Day3.heaviestPathDag($n, dec($e), $w)", "heaviestPathDag", src=["lc-hwi2"])

# ---------------------------------------------------------------- P43 union-find
Q("P43", "Connect the cities cheaply", "repeat", "Infosys SP and Power Programmer repeat, 6 reports 2021-2026",
  ["N cities and M possible roads; road i joins u and v and costs w. Build roads so every city can reach every other at the minimum total cost, or print -1."],
  ["N M", "M lines: u v w"], "One integer: the minimum cost, or -1.",
  ["1 ≤ N ≤ 10^5", "0 ≤ M ≤ 2·10^5", "1 ≤ w ≤ 10^9"],
  [S("4 5\n1 2 3\n1 3 1\n2 3 7\n2 4 5\n3 4 4", 8, "Roads 1-3 (1), 1-2 (3) and 3-4 (4)."), S("3 1\n1 2 5", -1, "City 3 has no road.")],
  "n:int; m:int; e:int[m][3]", "Day3.kruskal($n, dec($e))", "kruskal", src=["qb"])

Q("P43", "Friend groups", "practice", "Union-find counting",
  ["N people and M friendships; friends of friends are in the same group. Count the groups."],
  ["N M", "M lines: u v"], "One integer: the number of groups.",
  ["1 ≤ N ≤ 10^5", "0 ≤ M ≤ 2·10^5"],
  [S("6 3\n1 2\n2 3\n4 5", 3, "{1, 2, 3}, {4, 5}, {6}.")],
  "n:int; m:int; e:int[m][2]", "Day3.dsuInit($n); int groups = $n; for (int[] p : dec($e)) if (Day3.union(p[0], p[1])) groups--; return String.valueOf(groups);", "union")

# ---------------------------------------------------------------- P44 trees
Q("P44", "Guards with no two on one road", "practice", "Tree DP (House Robber III on any tree; the 19 Jan 2026 Complex problem had this shape)",
  ["A tree of N villages; village i has value w[i]. Choose villages with the largest total value so that no two chosen villages are joined by a road."],
  ["N", "w[1] … w[N] (one line)", "N − 1 lines: u v"], "One integer: the largest total.",
  ["1 ≤ N ≤ 10^5", "0 ≤ w[i] ≤ 10^9"],
  [S("5\n3 2 1 4 5\n1 2\n1 3\n3 4\n3 5", 12, "Villages 1, 4 and 5.")],
  "n:int; w:long[n]; e:int[n-1][2]", "Day3.maxIndependentSet($n, dec($e), $w)", "maxIndependentSet", src=["lc-jan19"])

Q("P44", "Subtree totals", "practice", "Bottom-up over a BFS order",
  ["A tree is rooted at node 1 and node i has value w[i]. For every node print the total value of its subtree."],
  ["N", "w[1] … w[N] (one line)", "N − 1 lines: u v"], "N numbers on one line.",
  ["1 ≤ N ≤ 10^5 (a path of 10^5 nodes breaks a recursive DFS in Java)"],
  [S("5\n3 2 1 4 5\n1 2\n1 3\n3 4\n3 5", "15 2 10 4 5")],
  "n:int; w:long[n]; e:int[n-1][2]",
  "Day3.rootTree($n, dec($e), 0); long[] s = $w.clone(); for (int k = $n - 1; k > 0; k--) s[Day3.par[Day3.order[k]]] += s[Day3.order[k]]; return join(s);", "rootTree")

# ---------------------------------------------------------------- P45 rerooting
Q("P45", "Best root for leaf paths", "infosys", "In-person test, Nov 2026, Q3",
  ["A tree has N nodes and node i has value A[i]. For a root r, look at every path from r down to a leaf and add up the values on it, leaving out r itself. F(r) is the total over all those paths.",
   "Print the smallest F(r) over all roots."],
  ["N", "A[1] … A[N] (one line)", "N − 1 lines: u v"], "One integer: min F(r).",
  ["1 ≤ N ≤ 10^5", "|A[i]| ≤ 10^9"],
  [S("5\n1 2 3 4 5\n1 2\n1 3\n3 4\n3 5", 12, "Root 3: paths 3-1-2 (1 + 2), 3-4 (4), 3-5 (5) give 12.")],
  "n:int; A:long[n]; e:int[n-1][2]", "Day3.minRootCost($n, dec($e), $A)", "minRootCost",
  src=["lc-nov-trees"], note="My sample; the statement is from a reply by a candidate who sat the test.")

Q("P45", "Sum of distances from every node", "practice", "Same task as LC 834 (the standard rerooting question)",
  ["A tree has N nodes. For every node print the sum of its distances (in edges) to all other nodes."],
  ["N", "N − 1 lines: u v"], "N numbers on one line.",
  ["1 ≤ N ≤ 3·10^4"],
  [S("6\n1 2\n1 3\n3 4\n3 5\n3 6", "8 12 6 10 10 10", "From node 1: 1 + 1 + 2 + 2 + 2 = 8.")],
  "n:int; e:int[n-1][2]", "return join(Day3.sumOfDistances($n, dec($e)));", "sumOfDistances",
  cons_note="LeetCode's limits", lc="sum-of-distances-in-tree")

# ---------------------------------------------------------------- P46 LCA
Q("P46", "LCA with a different root each time", "infosys", "In-person test, Nov 2026, Q2",
  ["A tree has N nodes. Each of Q queries gives r, u, v: root the tree at r and print the lowest common ancestor of u and v."],
  ["N", "N − 1 lines: x y", "Q", "Q lines: r u v"], "Q lines, one answer each.",
  ["1 ≤ N, Q ≤ 10^5"],
  [S("5\n1 2\n1 3\n3 4\n3 5\n4\n1 4 5\n4 2 5\n2 4 5\n5 5 2", "3\n3\n3\n5")],
  "n:int; e:int[n-1][2]; q:int; qs:int[q][3]",
  "Day3.buildLca($n, dec($e)); StringBuilder sb = new StringBuilder(); for (int[] x : $qs) sb.append(Day3.lcaWithRoot(x[0] - 1, x[1] - 1, x[2] - 1) + 1).append('\\n'); return sb.toString().trim();",
  "lcaWithRoot", src=["lc-nov-trees"], note="My sample; the statement is from the same reply as above.")

Q("P46", "K-th boss up the chain", "practice", "Same task as LC 1483",
  ["A company tree is rooted at employee 1. Each query gives an employee v and a number k: print the employee k levels above v, or -1 if there is none."],
  ["N", "N − 1 lines: u v", "Q", "Q lines: v k"], "Q lines, one answer each.",
  ["1 ≤ k ≤ N ≤ 5·10^4", "1 ≤ Q ≤ 5·10^4"],
  [S("5\n1 2\n1 3\n3 4\n3 5\n3\n4 1\n5 2\n2 3", "3\n1\n-1", "4's boss is 3; two levels above 5 is 1; 2 has only one boss above it.")],
  "n:int; e:int[n-1][2]; q:int; qs:int[q][2]",
  "Day3.buildLca($n, dec($e)); StringBuilder sb = new StringBuilder(); for (int[] x : $qs) { int r = Day3.kthAncestor(x[0] - 1, x[1]); sb.append(r < 0 ? -1 : r + 1).append('\\n'); } return sb.toString().trim();",
  "kthAncestor", cons_note="LeetCode's limits", lc="kth-ancestor-of-a-tree-node")

# ---------------------------------------------------------------- P47 segment / Fenwick tree
Q("P47", "Increasing subsequence with small steps", "practice", "Same task as LC 2407 (listed in the 2026 Infosys question bank)",
  ["Find the longest strictly increasing subsequence in which neighbouring elements differ by at most K."],
  ["N", "N lines: a[i]", "K"], "One integer: the length.",
  ["1 ≤ N ≤ 10^5", "1 ≤ a[i], K ≤ 10^5"],
  [S("9\n4\n2\n1\n4\n3\n4\n5\n8\n15\n3", 5, "1, 3, 4, 5, 8."), S("8\n7\n4\n5\n1\n8\n12\n4\n7\n5", 4, "4, 5, 8, 12.")],
  "n:int; a:int[n]; K:int", "Day3.lisDiffAtMostD($a, $K)", "lisDiffAtMostD", src=["qb"], cons_note="LeetCode's limits", lc="longest-increasing-subsequence-ii")

Q("P47", "Count inversions", "repeat", "Infosys SP repeat ('count smaller elements to the right', 2024-2025)",
  ["Count the pairs i < j with a[i] > a[j]."],
  ["N", "N lines: a[i]"], "One integer: the count.",
  ["1 ≤ N ≤ 10^5", "|a[i]| ≤ 10^9"],
  [S("5\n2\n4\n1\n3\n5", 3, "(2,1), (4,1), (4,3)."), S("5\n5\n4\n3\n2\n1", 10)],
  "n:int; a:int[n]", "Day3.countInversions($a)", "countInversions", src=["qb"])

# ---------------------------------------------------------------- P48 XOR trie
Q("P48", "Largest XOR of two numbers", "practice", "Same task as LC 421 (in the 2026 Infosys question bank)",
  ["Find the largest a[i] XOR a[j] over all pairs."],
  ["N", "N lines: a[i]"], "One integer: the largest XOR.",
  ["1 ≤ N ≤ 2·10^5", "0 ≤ a[i] < 2^30"],
  [S("6\n3\n10\n5\n25\n2\n8", 28, "5 XOR 25 = 28.")],
  "n:int; a:int[n]", "Day3.maxXorPair($a)", "maxXorPair", src=["qb"], lc="maximum-xor-of-two-numbers-in-an-array")

Q("P48", "Pairs with XOR below K", "practice", "As in LC 1803 (the Oct 2026 interview task needed this for large N)",
  ["Count the pairs i < j with a[i] XOR a[j] < K."],
  ["N", "N lines: a[i]", "K"], "One integer: the count.",
  ["1 ≤ N ≤ 2·10^5", "0 ≤ a[i], K < 2^30"],
  [S("4\n1\n4\n2\n7\n5", 2, "1 ^ 2 = 3 and 4 ^ 7 = 3.")],
  "n:int; a:int[n]; K:int", "Day3.pairsXorBelow($a, $K)", "pairsXorBelow", lc="count-pairs-with-xor-in-a-range")

# ---------------------------------------------------------------- P49 games
Q("P49", "Take 1 to 3 coins from the front", "practice", "Same game as LC 1406 (29 Nov 2026 had a coin-picking game)",
  ["Coins with values (possibly negative) lie in a row. Two players alternate; on a turn a player takes 1, 2 or 3 coins from the front. Both play to maximise their own total. Print the first player's total minus the second's."],
  ["N", "N lines: a[i]"], "One integer: the difference.",
  ["1 ≤ N ≤ 5·10^4", "-1000 ≤ a[i] ≤ 1000"],
  [S("4\n1\n2\n3\n7", -1, "Whatever the first player takes, the second gets the 7."), S("4\n1\n2\n3\n-9", 15, "Take 1, 2 and 3 (6) and leave the −9 to the other player: 6 − (−9) = 15."), S("4\n1\n2\n3\n6", 0)],
  "n:int; a:long[n]", "Day3.frontGame($a, 3)", "frontGame", src=["rd-compendium"], lc="stone-game-iii",
  note="The 29 Nov game reportedly printed −7 for coins 1 1 9 1 with a parameter 2. None of the usual rules (1..2 from the front, one from either end) give −7, so its rules are unknown.")

Q("P49", "Several piles, Grundy numbers", "practice", "Sprague-Grundy (the 22 Nov Pune Q4 named this theorem)",
  ["There are N piles. On a turn a player removes 1, 3 or 4 stones from one pile; whoever cannot move loses. Print First if the first player wins with best play, otherwise Second."],
  ["N", "N lines: pile[i]"], "First or Second.",
  ["1 ≤ N ≤ 10^5", "0 ≤ pile[i] ≤ 1000"],
  [S("2\n2\n3", "First", "Grundy values: g(2) = 0, g(3) = 1; XOR = 1."), S("1\n7", "Second", "g(7) = 0."), S("3\n1\n2\n5", "First", "1 XOR 0 XOR 3 = 2.")],
  "n:int; p:int[n]", "int[] g = Day3.grundySubtraction(1000, new int[]{1, 3, 4}); int x = 0; for (int v : $p) x ^= g[v]; return x != 0 ? \"First\" : \"Second\";", "grundySubtraction",
  src=["rd-22-pune"], lc="stone-game-iv")

# ---------------------------------------------------------------- P50 convex hull trick
Q("P50", "At most K jumps, squared cost", "infosys", "In-person test, Sep 2026, Q4 and offline Nov 2026",
  ["Arrays a (sorted, non-decreasing) and b have length N. Start at index 1 and reach index N using at most K jumps. A jump from i to j (i < j) costs (a[i] − a[j])² + b[j].",
   "Find the minimum total cost."],
  ["N K", "a[1] … a[N] (one line)", "b[1] … b[N] (one line)"], "One integer: the minimum cost.",
  ["1 ≤ N ≤ 10^5", "1 ≤ K ≤ 100", "|a[i]| ≤ 10^6, 0 ≤ b[i] ≤ 10^9"],
  [S("4 2\n1 2 4 7\n0 5 1 3", 22, "1 → 3 → 4: (1 − 4)² + 1 + (4 − 7)² + 3 = 22."), S("4 1\n1 2 4 7\n0 5 1 3", 39, "One jump: (1 − 7)² + 3.")],
  "n:int; K:int; a:long[n]; b:long[n]", "Day3.minJumpCost($a, $b, $K)", "minJumpCost",
  src=["lc-sep5", "lc-cht-nov"], cons_note="N ≤ 10^5 and K ≤ 100 reported; value bounds are my estimate",
  note="A candidate got 5/12 with the O(K·N²) DP. The full solution needs the Li Chao tree.")

Q("P50", "Frog 3", "practice", "AtCoder EDPC Z",
  ["Stones 1..N have heights h[i] (increasing). A frog on stone i can jump to any j > i, paying (h[j] − h[i])² + C. Find the minimum cost to reach stone N."],
  ["N C", "h[1] … h[N] (one line)"], "One integer: the minimum cost.",
  ["2 ≤ N ≤ 2·10^5", "1 ≤ C ≤ 10^12", "1 ≤ h[i] ≤ 10^6"],
  [S("5 6\n1 2 3 4 5", 20, "1 → 3 → 5: (4 + 6) + (4 + 6)."), S("2 1000000000000\n0 1000000", 2000000000000)],
  "n:int; C:long; h:long[n]", "long[] b = new long[$n]; java.util.Arrays.fill(b, $C); return String.valueOf(Day3.minJumpCost($h, b, $n - 1));", "minJumpCost",
  cons_note="AtCoder's limits",
  note="With no limit on jumps, drop the K loop: keep one Li Chao tree and insert each stone's line right after computing dp[j]. Calling the template with K = N − 1 is only fine for small N.")

# =========================================================================== sample origin
# For Infosys questions (2026 papers and repeats): which samples are NOT from the reports.
# They come from LeetCode / GeeksforGeeks / SPOJ, or I wrote them; their outputs are computed
# by the tested code and, for my own samples, also by an independent brute force.
ADDED = {
    "Anagram repair": [2], "RPG: most monsters defeated": [0, 1], "Largest number from the array": [1],
    "Trim the hedges": [0, 1], "Two advertising slots": [1], "Best ordered triplet": [0, 1],
    "Best sum with one sign flip": [0, 1], "Reactor stabilisers": [1], "Neutralise the signals": [1],
    "Minimum railway platforms": [0, 1], "Merge bookings": [0, 1], "Clear stretches of buildings": [3],
    "Sum of ranges over all stretches": [0, 1], "Window maximum": [0], "Largest OR after doublings": [0, 1],
    "Pairs with a prime sum": [0], "Next arrangement": [0, 1, 2], "House robber": [0, 1],
    "Hallway tiling": [0, 1, 2], "0/1 knapsack": [0], "Count subsequences with a given sum": [0, 1],
    "Split into two equal halves": [0, 1], "Fewest coins": [0, 1],
    "Longest subsequence with an exact sum and a cooldown": [0, 1], "Books with a page threshold": [0, 1],
    "Sequences with cost divisible by 4": [2], "Snowplow": [0, 1], "Longest increasing subsequence": [0],
    "Longest common subsequence": [0, 1], "Edit distance": [0], "Palindromic subsequence with one mismatch": [0, 1],
    "Fewest insertions to make a palindrome": [0, 1], "Split into K parts": [0, 1], "Bells without repeats": [0, 1, 2],
    "Matrix chain multiplication": [0], "Birdsong picks": [0], "Visit every city once": [0],
    "Halve or subtract one": [0, 1], "Shortest trip with a VIP pass": [0], "Longest increasing path in a grid": [0, 1],
    "Connect the cities cheaply": [0, 1], "Best root for leaf paths": [0], "LCA with a different root each time": [0],
    "Count inversions": [0, 1], "At most K jumps, squared cost": [0, 1], "Wine between houses": [0],
    "Rounds of 2 or 3 tasks": [0, 1],
}
_titles = {q["title"] for q in QUESTIONS}
for _t in ADDED:
    assert _t in _titles, _t
for q in QUESTIONS:
    added = set(ADDED.get(q["title"], [])) if q["kind"] != "practice" else set()
    q["added"] = [i in added for i in range(len(q["samples"]))]
