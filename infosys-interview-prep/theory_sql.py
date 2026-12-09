"""SQL for the theory companion, run on SQLite against the same sample tables as
sql_checks.py. Each entry has the SQL printed in the book and the expected result
worked out by hand; run_all() fails on any mismatch. Every query runs on a fresh
copy of the tables, so the order doesn't matter.

Fields: id, title, sql, expected (rows of the last SELECT), note,
        check (optional SELECT run after the sql, whose rows are compared instead),
        errors (optional statements that must be rejected), plan (EXPLAIN QUERY PLAN).
"""
import sqlite3

from sql_checks import SCHEMA

EXTRA = """
CREATE TABLE project (id INTEGER PRIMARY KEY, name TEXT NOT NULL);
CREATE TABLE emp_project (emp_id INTEGER REFERENCES employee(id),
                          project_id INTEGER REFERENCES project(id),
                          PRIMARY KEY (emp_id, project_id));
INSERT INTO project VALUES (1,'Payments'),(2,'Search'),(3,'Mobile');
INSERT INTO emp_project VALUES (1,1),(2,1),(2,2),(3,2),(5,1),(9,3);
CREATE TABLE wallet (id INTEGER PRIMARY KEY, owner TEXT, balance INTEGER CHECK (balance >= 0));
INSERT INTO wallet VALUES (1,'Asha',1000),(2,'Ravi',500);
"""

Q = []


def q(**kw):
    Q.append(kw)


q(id="TQ01", title="CREATE TABLE with constraints",
  sql="""CREATE TABLE account (
  id       INTEGER PRIMARY KEY,
  email    TEXT    NOT NULL UNIQUE,
  balance  INTEGER NOT NULL DEFAULT 0 CHECK (balance >= 0),
  dept_id  INTEGER REFERENCES department(id)
);
INSERT INTO account (id, email, dept_id) VALUES (1, 'asha@x.com', 1);
SELECT * FROM account;""",
  expected=[(1, "asha@x.com", 0, 1)],
  errors=["INSERT INTO account (id, email, balance) VALUES (2, 'asha@x.com', 10)",
          "INSERT INTO account (id, email, balance) VALUES (3, 'neg@x.com', -5)",
          "INSERT INTO account (id, balance) VALUES (4, 10)"],
  note="DEFAULT filled balance with 0. The build also checks that the database rejects a duplicate email (UNIQUE), "
       "a negative balance (CHECK) and a missing email (NOT NULL). Oracle uses NUMBER/VARCHAR2; MySQL INT/VARCHAR(n).")

q(id="TQ02", title="How many rows each kind of join returns",
  sql="""SELECT
 (SELECT COUNT(*) FROM employee e JOIN department d ON e.dept_id = d.id)       AS inner_join,
 (SELECT COUNT(*) FROM employee e LEFT JOIN department d ON e.dept_id = d.id)  AS left_join,
 (SELECT COUNT(*) FROM employee e RIGHT JOIN department d ON e.dept_id = d.id) AS right_join,
 (SELECT COUNT(*) FROM employee e FULL JOIN department d ON e.dept_id = d.id)  AS full_join,
 (SELECT COUNT(*) FROM employee e CROSS JOIN department d)                     AS cross_join;""",
  expected=[(9, 10, 10, 11, 40)],
  note="10 employees, 4 departments. Dev has no department and Legal has no employees: INNER drops both, "
       "LEFT keeps Dev, RIGHT keeps Legal, FULL keeps both, CROSS pairs everything (10 x 4).")

q(id="TQ03", title="LEFT JOIN: unmatched rows get NULLs",
  sql="""SELECT d.name AS dept, e.name AS employee
FROM department d
LEFT JOIN employee e ON e.dept_id = d.id
WHERE d.id IN (3, 4)
ORDER BY d.id;""",
  expected=[("HR", "Arjun"), ("Legal", None)], note="")

q(id="TQ04", title="A filter in ON keeps the outer rows",
  sql="""SELECT d.name, e.name AS high_earner
FROM department d
LEFT JOIN employee e ON e.dept_id = d.id AND e.salary > 80000
ORDER BY d.name, e.name;""",
  expected=[("Engineering", "Asha"), ("HR", None), ("Legal", None), ("Sales", "Meera"), ("Sales", "Sara")],
  note="Every department appears; those without a high earner show NULL.")

q(id="TQ05", title="The same filter in WHERE turns it into an inner join",
  sql="""SELECT d.name, e.name AS high_earner
FROM department d
LEFT JOIN employee e ON e.dept_id = d.id
WHERE e.salary > 80000
ORDER BY d.name, e.name;""",
  expected=[("Engineering", "Asha"), ("Sales", "Meera"), ("Sales", "Sara")],
  note="WHERE runs after the join; NULL > 80000 is not true, so HR and Legal disappear.")

q(id="TQ06", title="Scalar subquery: above the company average",
  sql="""SELECT name, salary
FROM employee
WHERE salary > (SELECT AVG(salary) FROM employee)
ORDER BY salary DESC;""",
  expected=[("Sara", 95000), ("Asha", 90000), ("Meera", 82000), ("Ravi", 75000), ("Neha", 75000)],
  note="The average is 66,200. The subquery runs once.")

q(id="TQ07", title="Correlated subquery: above their own department's average",
  sql="""SELECT e.name, e.dept_id, e.salary
FROM employee e
WHERE e.salary > (SELECT AVG(x.salary) FROM employee x
                  WHERE x.dept_id = e.dept_id)
ORDER BY e.dept_id, e.name;""",
  expected=[("Asha", 1, 90000), ("Meera", 2, 82000), ("Sara", 2, 95000)],
  note="The inner query refers to e, so it runs once per outer row. Engineering's average is 75,000, so Ravi and "
       "Neha (exactly 75,000) are not above it; Sales averages 69,250; HR has only Arjun; Dev has no department, "
       "and dept_id = NULL matches nothing.")

q(id="TQ08", title="IN vs EXISTS",
  sql="""SELECT d.name FROM department d
WHERE d.id IN (SELECT dept_id FROM employee WHERE salary > 80000)
ORDER BY d.name;

-- same answer:
SELECT d.name FROM department d
WHERE EXISTS (SELECT 1 FROM employee e
              WHERE e.dept_id = d.id AND e.salary > 80000)
ORDER BY d.name;""",
  expected=[("Engineering",), ("Sales",)],
  note="EXISTS stops at the first match and is safe with NULLs; NOT IN returns nothing if the subquery yields a NULL. "
       "Modern optimisers often run both the same way.")

q(id="TQ09", title="Set operations",
  sql="""SELECT
 (SELECT COUNT(*) FROM (SELECT customer_id FROM orders
                        UNION ALL SELECT id FROM customer))  AS union_all,
 (SELECT COUNT(*) FROM (SELECT customer_id FROM orders
                        UNION     SELECT id FROM customer))  AS union_distinct,
 (SELECT COUNT(*) FROM (SELECT id FROM customer
                        INTERSECT SELECT customer_id FROM orders)) AS intersect_rows,
 (SELECT GROUP_CONCAT(id) FROM (SELECT id FROM customer
                        EXCEPT    SELECT customer_id FROM orders)) AS never_ordered;""",
  expected=[(11, 5, 4, "5")],
  note="UNION ALL keeps duplicates (6 + 5 rows); UNION removes them. INTERSECT: customers who ordered. "
       "EXCEPT (Oracle: MINUS): customers who never ordered. Both sides need the same number and types of columns.")

q(id="TQ10", title="CASE: salary bands",
  sql="""SELECT name, salary,
       CASE WHEN salary >= 90000 THEN 'A'
            WHEN salary >= 70000 THEN 'B'
            WHEN salary >= 50000 THEN 'C'
            ELSE 'D' END AS band
FROM employee
ORDER BY salary DESC, name
LIMIT 6;""",
  expected=[("Sara", 95000, "A"), ("Asha", 90000, "A"), ("Meera", 82000, "B"), ("Neha", 75000, "B"),
            ("Ravi", 75000, "B"), ("Karan", 60000, "C")],
  note="CASE checks the WHEN branches top to bottom and stops at the first true one.")

q(id="TQ11", title="LAG and LEAD: compare with the previous row",
  sql="""SELECT id, order_date, amount,
       LAG(amount)  OVER (ORDER BY order_date, id) AS prev_amount,
       amount - LAG(amount) OVER (ORDER BY order_date, id) AS change,
       LEAD(amount) OVER (ORDER BY order_date, id) AS next_amount
FROM orders
ORDER BY order_date, id;""",
  expected=[(1, "2026-11-01", 1200, None, None, 800), (2, "2026-11-02", 800, 1200, -400, 1500),
            (3, "2026-11-03", 1500, 800, 700, 1500), (4, "2026-11-03", 1500, 1500, 0, 300),
            (5, "2026-11-05", 300, 1500, -1200, 2200), (6, "2026-11-06", 2200, 300, 1900, None)],
  note="LAG/LEAD(col, n, default) look n rows back or ahead in the window order. Used for day-over-day changes and gaps.")

q(id="TQ12", title="Aggregate as a window: each row next to its group",
  sql="""SELECT name, dept_id, salary,
       AVG(salary) OVER (PARTITION BY dept_id) AS dept_avg,
       salary - AVG(salary) OVER (PARTITION BY dept_id) AS diff,
       ROUND(100.0 * salary / SUM(salary) OVER (), 1) AS pct_of_payroll
FROM employee
WHERE dept_id = 2
ORDER BY salary DESC, name;""",
  expected=[("Sara", 2, 95000, 69250.0, 25750.0, 34.3), ("Meera", 2, 82000, 69250.0, 12750.0, 29.6),
            ("Pooja", 2, 50000, 69250.0, -19250.0, 18.1), ("Vikram", 2, 50000, 69250.0, -19250.0, 18.1)],
  note="GROUP BY would collapse the rows; OVER keeps them. SUM(salary) OVER () is the total of the rows "
       "left after WHERE (Sales: 277,000). Window functions run after WHERE, GROUP BY and HAVING.")

q(id="TQ13", title="NTILE: split into buckets",
  sql="""SELECT name, salary,
       NTILE(4) OVER (ORDER BY salary DESC, name) AS quartile
FROM employee
ORDER BY salary DESC, name;""",
  expected=[("Sara", 95000, 1), ("Asha", 90000, 1), ("Meera", 82000, 1), ("Neha", 75000, 2), ("Ravi", 75000, 2),
            ("Karan", 60000, 2), ("Pooja", 50000, 3), ("Vikram", 50000, 3), ("Arjun", 45000, 4), ("Dev", 40000, 4)],
  note="10 rows into 4 buckets: sizes 3, 3, 2, 2 (the first buckets get the extra rows).")

q(id="TQ14", title="CTE (WITH): name a step, then use it",
  sql="""WITH dept_pay AS (
  SELECT dept_id, SUM(salary) AS total, COUNT(*) AS staff
  FROM employee
  WHERE dept_id IS NOT NULL
  GROUP BY dept_id
)
SELECT d.name, p.total, p.staff
FROM dept_pay p JOIN department d ON d.id = p.dept_id
WHERE p.total > 100000
ORDER BY p.total DESC;""",
  expected=[("Engineering", 300000, 4), ("Sales", 277000, 4)],
  note="A CTE is a named subquery for one statement: easier to read than nesting, and can be referenced twice.")

q(id="TQ15", title="Recursive CTE: the whole reporting chain under Asha",
  sql="""WITH RECURSIVE chain(id, name, level, path) AS (
  SELECT id, name, 0, name FROM employee WHERE manager_id IS NULL   -- anchor
  UNION ALL
  SELECT e.id, e.name, c.level + 1, c.path || ' > ' || e.name       -- step
  FROM employee e JOIN chain c ON e.manager_id = c.id
)
SELECT level, name, path FROM chain ORDER BY path;""",
  expected=[(0, "Asha", "Asha"), (1, "Arjun", "Asha > Arjun"), (2, "Dev", "Asha > Arjun > Dev"),
            (1, "Meera", "Asha > Meera"), (2, "Pooja", "Asha > Meera > Pooja"), (2, "Sara", "Asha > Meera > Sara"),
            (2, "Vikram", "Asha > Meera > Vikram"), (1, "Neha", "Asha > Neha"), (1, "Ravi", "Asha > Ravi"),
            (2, "Karan", "Asha > Ravi > Karan")],
  note="The anchor gives the starting rows; the step joins the table to the rows found so far, until it adds nothing. "
       "Oracle also has CONNECT BY PRIOR. Used for org charts, category trees, bill of materials.")

q(id="TQ16", title="String functions and LIKE",
  sql="""SELECT name,
       UPPER(name)              AS upper_name,
       LENGTH(name)             AS len,
       SUBSTR(name, 1, 3)       AS first3,
       name || '@infy.com'      AS email,
       REPLACE(name, 'a', '*')  AS masked
FROM employee
WHERE name LIKE 'A%' OR name LIKE '_e%'
ORDER BY name;""",
  expected=[("Arjun", "ARJUN", 5, "Arj", "Arjun@infy.com", "Arjun"),
            ("Asha", "ASHA", 4, "Ash", "Asha@infy.com", "Ash*"),
            ("Dev", "DEV", 3, "Dev", "Dev@infy.com", "Dev"),
            ("Meera", "MEERA", 5, "Mee", "Meera@infy.com", "Meer*"),
            ("Neha", "NEHA", 4, "Neh", "Neha@infy.com", "Neh*")],
  note="% = any run of characters, _ = exactly one. MySQL: CONCAT(a, b); Oracle and PostgreSQL also use ||. "
       "SUBSTR is 1-based. REPLACE is case-sensitive, so the capital A in Arjun and Asha stays.")

q(id="TQ17", title="GROUP BY two columns, HAVING on an aggregate",
  sql="""SELECT dept_id, gender, COUNT(*) AS n, MAX(salary) AS top
FROM employee
WHERE dept_id IS NOT NULL
GROUP BY dept_id, gender
HAVING COUNT(*) >= 2
ORDER BY dept_id, gender;""",
  expected=[(1, "F", 2, 90000), (1, "M", 2, 75000), (2, "F", 3, 95000)],
  note="Every non-aggregated column in SELECT must be in GROUP BY (MySQL with ONLY_FULL_GROUP_BY, Oracle, PostgreSQL).")

q(id="TQ18", title="N-th highest without LIMIT or window functions",
  sql="""-- 3rd highest distinct salary: exactly 2 distinct salaries are bigger
SELECT DISTINCT e1.salary
FROM employee e1
WHERE 2 = (SELECT COUNT(DISTINCT e2.salary)
           FROM employee e2
           WHERE e2.salary > e1.salary);""",
  expected=[(82000,)],
  note="For the N-th, use N - 1. Works on any SQL database; O(n^2) without an index.")

q(id="TQ19", title="Employees who share a salary (self join)",
  sql="""SELECT a.name, b.name AS same_as, a.salary
FROM employee a
JOIN employee b ON a.salary = b.salary AND a.id < b.id
ORDER BY a.salary DESC;""",
  expected=[("Ravi", "Neha", 75000), ("Vikram", "Pooja", 50000)],
  note="a.id < b.id lists each pair once and skips pairing a row with itself.")

q(id="TQ20", title="Many-to-many: employees and their projects",
  sql="""SELECT p.name AS project, COUNT(ep.emp_id) AS members,
       GROUP_CONCAT(e.name, ', ') AS who
FROM project p
LEFT JOIN emp_project ep ON ep.project_id = p.id
LEFT JOIN employee e     ON e.id = ep.emp_id
GROUP BY p.id, p.name
ORDER BY p.id;""",
  expected=[("Payments", 3, "Asha, Ravi, Meera"), ("Search", 2, "Ravi, Neha"), ("Mobile", 1, "Sara")],
  note="A many-to-many relation needs a junction table (emp_project) whose primary key is the pair. "
       "MySQL: GROUP_CONCAT(name SEPARATOR ', '); Oracle: LISTAGG(name, ', '); PostgreSQL: STRING_AGG. "
       "The order of names inside GROUP_CONCAT is not guaranteed.")

q(id="TQ21", title="UPDATE with a subquery",
  sql="""UPDATE employee
SET salary = salary + salary / 10
WHERE dept_id = (SELECT id FROM department WHERE name = 'Sales');""",
  check="SELECT name, salary FROM employee WHERE dept_id = 2 ORDER BY name;",
  expected=[("Meera", 90200), ("Pooja", 55000), ("Sara", 104500), ("Vikram", 55000)],
  note="Always run the WHERE as a SELECT first. Without WHERE, UPDATE changes every row.")

q(id="TQ22", title="INSERT ... SELECT: copy rows into another table",
  sql="""CREATE TABLE big_orders AS SELECT * FROM orders WHERE 0;   -- same columns, no rows
INSERT INTO big_orders
SELECT * FROM orders WHERE amount >= 1500;""",
  check="SELECT id, amount FROM big_orders ORDER BY id;",
  expected=[(3, 1500), (4, 1500), (6, 2200)],
  note="Oracle and MySQL: CREATE TABLE big_orders AS SELECT * FROM orders WHERE 1 = 0.")

q(id="TQ23", title="A transaction: ROLLBACK undoes, COMMIT keeps",
  sql="""BEGIN;
UPDATE wallet SET balance = balance - 300 WHERE owner = 'Asha';
UPDATE wallet SET balance = balance + 300 WHERE owner = 'Ravi';
ROLLBACK;                       -- both updates are undone

BEGIN;
UPDATE wallet SET balance = balance - 200 WHERE owner = 'Asha';
UPDATE wallet SET balance = balance + 200 WHERE owner = 'Ravi';
COMMIT;                         -- both updates are kept""",
  check="SELECT owner, balance FROM wallet ORDER BY id;",
  expected=[("Asha", 800), ("Ravi", 700)],
  note="Atomicity: the two updates succeed or fail together. A transfer that would make a balance negative "
       "fails the CHECK constraint, and the application rolls the whole transaction back.")

q(id="TQ24", title="A view: a saved query",
  sql="""CREATE VIEW dept_summary AS
SELECT d.name AS dept, COUNT(e.id) AS staff, COALESCE(SUM(e.salary), 0) AS payroll
FROM department d LEFT JOIN employee e ON e.dept_id = d.id
GROUP BY d.name;

SELECT * FROM dept_summary ORDER BY payroll DESC;""",
  expected=[("Engineering", 4, 300000), ("Sales", 4, 277000), ("HR", 1, 45000), ("Legal", 0, 0)],
  note="A view stores the query, not the data, so it always shows current rows. Uses: hide joins, restrict columns "
       "for security. A materialized view (Oracle, PostgreSQL) stores the result and must be refreshed.")

q(id="TQ25", title="What an index changes (EXPLAIN QUERY PLAN)",
  sql="""EXPLAIN QUERY PLAN SELECT name FROM employee WHERE salary = 75000;
CREATE INDEX idx_employee_salary ON employee(salary);
EXPLAIN QUERY PLAN SELECT name FROM employee WHERE salary = 75000;""",
  plan=True,
  expected=[("before", "SCAN employee"), ("after", "SEARCH employee USING INDEX idx_employee_salary (salary=?)")],
  note="Without the index the database reads every row (a full scan). With it, it searches the B-tree. "
       "MySQL: EXPLAIN shows type=ALL vs type=ref; Oracle: EXPLAIN PLAN / DBMS_XPLAN.")

q(id="TQ26", title="Biggest spender, ties kept",
  sql="""SELECT first_name, total FROM (
  SELECT c.first_name, SUM(o.amount) AS total,
         RANK() OVER (ORDER BY SUM(o.amount) DESC) AS rnk
  FROM customer c JOIN orders o ON o.customer_id = c.id
  GROUP BY c.id, c.first_name
) t
WHERE rnk = 1;""",
  expected=[("Rahul", 2700)],
  note="A window function can use an aggregate: GROUP BY runs first, then RANK over the grouped rows.")


def fresh():
    con = sqlite3.connect(":memory:")
    con.executescript(SCHEMA + EXTRA)
    return con


def run_one(item):
    con = fresh()
    if item.get("plan"):
        stmts = [s.strip() for s in item["sql"].split(";") if s.strip()]
        rows, label = [], iter(["before", "after"])
        for s in stmts:
            cur = con.execute(s)
            if s.upper().startswith("EXPLAIN"):
                rows.append((next(label), " ".join(r[-1] for r in cur.fetchall())))
        cols = ["when", "plan"]
    elif item.get("check"):
        con.executescript(item["sql"])
        cur = con.execute(item["check"])
        rows = cur.fetchall()
        cols = [d[0] for d in cur.description]
    else:
        script, last = ";".join(item["sql"].split(";")[:-2]), item["sql"].split(";")[-2]
        if script.strip():
            con.executescript(script + ";")
        cur = con.execute(last)
        rows = cur.fetchall()
        cols = [d[0] for d in cur.description]
    for bad in item.get("errors", []):
        try:
            con.execute(bad)
        except sqlite3.IntegrityError:
            continue
        raise AssertionError(f"{item['id']}: expected an error for {bad}")
    con.close()
    return cols, rows


def run_all():
    out = {}
    for item in Q:
        cols, rows = run_one(item)
        assert rows == item["expected"], (item["id"], rows, item["expected"])
        out[item["id"]] = (cols, rows)
    return out


QUERIES = [(i["id"], i["title"], i["sql"], i["expected"], i["note"]) for i in Q]

if __name__ == "__main__":
    for item in Q:
        try:
            cols, rows = run_one(item)
        except Exception as e:
            print(item["id"], "ERROR", e)
            continue
        flag = "ok" if rows == item["expected"] else "MISMATCH"
        print(item["id"], flag, cols, rows)
    run_all()
    print("THEORY SQL OK", len(Q), "queries checked, sqlite", sqlite3.sqlite_version)
