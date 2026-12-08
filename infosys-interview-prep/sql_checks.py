"""Run every SQL answer in the guide against SQLite (3.25+ has window functions) and
check the result against the answer worked out by hand. build.py imports QUERIES and
run_all(); the result tables printed in the guide come from this run.

The queries use standard SQL that also runs on MySQL 8 and PostgreSQL. Where Oracle or
MySQL differ, the guide says so next to the query.
"""
import sqlite3

SCHEMA = """
CREATE TABLE department (id INTEGER PRIMARY KEY, name TEXT NOT NULL);
CREATE TABLE employee (
  id INTEGER PRIMARY KEY, name TEXT NOT NULL, gender TEXT, salary INTEGER,
  dept_id INTEGER REFERENCES department(id), manager_id INTEGER REFERENCES employee(id));
CREATE TABLE customer (id INTEGER PRIMARY KEY, first_name TEXT, last_name TEXT);
CREATE TABLE orders (
  id INTEGER PRIMARY KEY, customer_id INTEGER REFERENCES customer(id),
  emp_id INTEGER REFERENCES employee(id), amount INTEGER, order_date TEXT);
CREATE TABLE signup (id INTEGER PRIMARY KEY, email TEXT);

INSERT INTO department VALUES (1,'Engineering'),(2,'Sales'),(3,'HR'),(4,'Legal');
INSERT INTO employee VALUES
 (1,'Asha','F',90000,1,NULL),(2,'Ravi','M',75000,1,1),(3,'Neha','F',75000,1,1),
 (4,'Karan','M',60000,1,2),(5,'Meera','F',82000,2,1),(6,'Vikram','M',50000,2,5),
 (7,'Pooja','F',50000,2,5),(8,'Arjun','M',45000,3,1),(9,'Sara','F',95000,2,5),
 (10,'Dev','M',40000,NULL,8);
INSERT INTO customer VALUES (1,'Rahul','Shah'),(2,'Anita','Desai'),(3,'Imran','Khan'),
 (4,'Divya','Patel'),(5,'Kiran','Rao');
INSERT INTO orders VALUES
 (1,1,5,1200,'2026-11-01'),(2,2,6,800,'2026-11-02'),(3,1,5,1500,'2026-11-03'),
 (4,3,9,1500,'2026-11-03'),(5,2,7,300,'2026-11-05'),(6,4,9,2200,'2026-11-06');
INSERT INTO signup VALUES (1,'a@x.com'),(2,'b@x.com'),(3,'a@x.com'),(4,'c@x.com'),(5,'b@x.com');
"""

# (id, title, sql, expected rows or None when the query changes data, note)
QUERIES = [
    ("S01", "Second highest salary: subquery",
     """SELECT MAX(salary) AS second_highest
FROM employee
WHERE salary < (SELECT MAX(salary) FROM employee);""",
     [(90000,)], "Works everywhere. Returns NULL (not an empty result) when there is no second value."),

    ("S02", "Second highest salary: LIMIT / OFFSET",
     """SELECT DISTINCT salary
FROM employee
ORDER BY salary DESC
LIMIT 1 OFFSET 1;""",
     [(90000,)], "MySQL/PostgreSQL. Oracle 12c+: OFFSET 1 ROWS FETCH NEXT 1 ROWS ONLY. DISTINCT matters when the top salary repeats."),

    ("S03", "N-th highest salary (N = 3) with DENSE_RANK",
     """SELECT DISTINCT salary
FROM (SELECT salary,
             DENSE_RANK() OVER (ORDER BY salary DESC) AS rnk
      FROM employee) t
WHERE rnk = 3;""",
     [(82000,)], "Change 3 to N. DENSE_RANK gives equal salaries the same rank with no gaps, so it answers 'N-th highest distinct salary'."),

    ("S04", "ROW_NUMBER vs RANK vs DENSE_RANK",
     """SELECT name, salary,
       ROW_NUMBER() OVER (ORDER BY salary DESC, name) AS row_num,
       RANK()       OVER (ORDER BY salary DESC) AS rnk,
       DENSE_RANK() OVER (ORDER BY salary DESC) AS dense_rnk
FROM employee
WHERE dept_id IN (1, 2)
ORDER BY salary DESC, name;""",
     [("Sara", 95000, 1, 1, 1), ("Asha", 90000, 2, 2, 2), ("Meera", 82000, 3, 3, 3),
      ("Neha", 75000, 4, 4, 4), ("Ravi", 75000, 5, 4, 4), ("Karan", 60000, 6, 6, 5),
      ("Pooja", 50000, 7, 7, 6), ("Vikram", 50000, 8, 7, 6)],
     "Ties: ROW_NUMBER still counts 1,2,3... (add a tie-breaker such as name, or the order among ties is arbitrary), RANK leaves a gap after a tie (4,4,6), DENSE_RANK does not (4,4,5)."),

    ("S05", "Top 3 salaries in each department",
     """SELECT d.name AS dept, e.name, e.salary
FROM (SELECT e.*,
             DENSE_RANK() OVER (PARTITION BY dept_id
                                ORDER BY salary DESC) AS rnk
      FROM employee e) e
JOIN department d ON d.id = e.dept_id
WHERE e.rnk <= 3
ORDER BY d.name, e.salary DESC, e.name;""",
     [("Engineering", "Asha", 90000), ("Engineering", "Neha", 75000), ("Engineering", "Ravi", 75000),
      ("Engineering", "Karan", 60000), ("HR", "Arjun", 45000), ("Sales", "Sara", 95000),
      ("Sales", "Meera", 82000), ("Sales", "Pooja", 50000), ("Sales", "Vikram", 50000)],
     "PARTITION BY restarts the ranking for each department. Use ROW_NUMBER instead if they want exactly 3 rows per department."),

    ("S06", "Highest paid employee in each department (ties kept), no window function",
     """SELECT d.name AS dept, e.name, e.salary
FROM employee e
JOIN department d ON d.id = e.dept_id
WHERE e.salary = (SELECT MAX(salary) FROM employee x
                  WHERE x.dept_id = e.dept_id)
ORDER BY d.name;""",
     [("Engineering", "Asha", 90000), ("HR", "Arjun", 45000), ("Sales", "Sara", 95000)],
     "A correlated subquery: it runs once per outer row. Interviewers like asking for both this and the window version."),

    ("S07", "Departments with more than one employee (GROUP BY + HAVING)",
     """SELECT d.name, COUNT(*) AS headcount
FROM employee e
JOIN department d ON d.id = e.dept_id
GROUP BY d.name
HAVING COUNT(*) > 1
ORDER BY d.name;""",
     [("Engineering", 4), ("Sales", 4)],
     "WHERE filters rows before grouping; HAVING filters groups after. You cannot use an aggregate in WHERE."),

    ("S08", "Head count per department with male and female counts (LEFT JOIN keeps empty ones)",
     """SELECT d.name,
       COUNT(e.id) AS total,
       SUM(CASE WHEN e.gender = 'M' THEN 1 ELSE 0 END) AS male,
       SUM(CASE WHEN e.gender = 'F' THEN 1 ELSE 0 END) AS female
FROM department d
LEFT JOIN employee e ON e.dept_id = d.id
GROUP BY d.name
ORDER BY d.name;""",
     [("Engineering", 4, 2, 2), ("HR", 1, 1, 0), ("Legal", 0, 0, 0), ("Sales", 4, 1, 3)],
     "COUNT(e.id) counts only matched rows, so Legal shows 0. COUNT(*) would show 1 for Legal."),

    ("S09", "Employees who handled no orders (anti-join)",
     """SELECT e.name
FROM employee e
LEFT JOIN orders o ON o.emp_id = e.id
WHERE o.id IS NULL
ORDER BY e.name;""",
     [("Arjun",), ("Asha",), ("Dev",), ("Karan",), ("Neha",), ("Ravi",)],
     "Same result: WHERE NOT EXISTS (SELECT 1 FROM orders o WHERE o.emp_id = e.id). Avoid NOT IN when the subquery can return NULL: then NOT IN returns no rows."),

    ("S10", "Employees who earn more than their manager (self join)",
     """SELECT e.name AS employee, e.salary, m.name AS manager, m.salary AS manager_salary
FROM employee e
JOIN employee m ON m.id = e.manager_id
WHERE e.salary > m.salary;""",
     [("Sara", 95000, "Meera", 82000)],
     "A self join uses the same table twice with two aliases."),

    ("S11", "Manager name or a default with COALESCE",
     """SELECT e.name, COALESCE(m.name, 'No manager') AS manager
FROM employee e
LEFT JOIN employee m ON m.id = e.manager_id
WHERE e.id IN (1, 2, 10)
ORDER BY e.id;""",
     [("Asha", "No manager"), ("Ravi", "Asha"), ("Dev", "Arjun")],
     "COALESCE returns the first non-NULL argument. Oracle also has NVL(a, b); MySQL has IFNULL(a, b)."),

    ("S12", "Orders with the second highest amount, with customer names",
     """SELECT o.id, c.first_name, c.last_name, o.amount
FROM orders o
JOIN customer c ON c.id = o.customer_id
WHERE o.amount = (SELECT DISTINCT amount FROM orders
                  ORDER BY amount DESC LIMIT 1 OFFSET 1)
ORDER BY o.id;""",
     [(3, "Rahul", "Shah", 1500), (4, "Imran", "Khan", 1500)],
     "Asked in Hyderabad on 2 Dec 2026 in three steps: 2nd highest, then N-th with DENSE_RANK, then join to customers."),

    ("S13", "Customers who never ordered",
     """SELECT c.first_name, c.last_name
FROM customer c
WHERE NOT EXISTS (SELECT 1 FROM orders o WHERE o.customer_id = c.id);""",
     [("Kiran", "Rao")], ""),

    ("S14", "Running total of sales by date",
     """SELECT order_date, amount,
       SUM(amount) OVER (ORDER BY order_date, id) AS running_total
FROM orders
ORDER BY order_date, id;""",
     [("2026-11-01", 1200, 1200), ("2026-11-02", 800, 2000), ("2026-11-03", 1500, 3500),
      ("2026-11-03", 1500, 5000), ("2026-11-05", 300, 5300), ("2026-11-06", 2200, 7500)],
     "Without a PARTITION BY the window is the whole table; ORDER BY inside OVER makes the sum cumulative."),

    ("S15", "Total sales per employee, highest first, only those above 1,000",
     """SELECT e.name, SUM(o.amount) AS total, COUNT(*) AS orders
FROM orders o
JOIN employee e ON e.id = o.emp_id
GROUP BY e.name
HAVING SUM(o.amount) > 1000
ORDER BY total DESC;""",
     [("Sara", 3700, 2), ("Meera", 2700, 2)], "Join + GROUP BY + SUM/COUNT: the Pune 26 Nov question type."),

    ("S16", "Find duplicate emails",
     """SELECT email, COUNT(*) AS times
FROM signup
GROUP BY email
HAVING COUNT(*) > 1
ORDER BY email;""",
     [("a@x.com", 2), ("b@x.com", 2)], ""),

    ("S17", "Delete duplicate rows, keep the lowest id",
     """DELETE FROM signup
WHERE id NOT IN (SELECT keep_id FROM
                   (SELECT MIN(id) AS keep_id FROM signup GROUP BY email) k);""",
     None,
     "The extra derived table k is needed in MySQL (error 1093: you can't select from the table you delete from). Afterwards ids 1, 2, 4 remain."),
]

AFTER_DELETE = ("SELECT id, email FROM signup ORDER BY id;", [(1, "a@x.com"), (2, "b@x.com"), (4, "c@x.com")])


def run_all():
    """Returns {id: (column names, rows)} and raises AssertionError on any mismatch."""
    con = sqlite3.connect(":memory:")
    con.executescript(SCHEMA)
    out = {}
    for qid, title, sql, expected, note in QUERIES:
        cur = con.execute(sql)
        if expected is None:
            con.commit()
            cur = con.execute(AFTER_DELETE[0])
            rows = cur.fetchall()
            assert rows == AFTER_DELETE[1], (qid, rows)
        else:
            rows = cur.fetchall()
            assert rows == expected, (qid, rows, expected)
        cols = [d[0] for d in cur.description]
        out[qid] = (cols, rows)
    con.close()
    return out


if __name__ == "__main__":
    res = run_all()
    for k, (cols, rows) in res.items():
        print(k, cols, rows)
    print("SQL OK", len(res), "queries checked, sqlite", sqlite3.sqlite_version)
