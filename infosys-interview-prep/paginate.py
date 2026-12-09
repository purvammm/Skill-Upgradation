#!/usr/bin/env python3
"""Fill the theory book's contents with real page numbers.

Prints ../infosys-interview-theory.html to PDF with headless Chromium (Playwright for
Node.js), finds the invisible "@@PG:<chapter id>@@" marker that build.py puts at the start
of every chapter, writes content/theory/pages.json, rebuilds, and repeats until the numbers
stop changing. The fonts are embedded, so Chrome and Edge print the same pages.

Needs: Node.js with the `playwright` package (set PLAYWRIGHT_NODE_DIR to the folder that
contains node_modules/playwright) and Python with PyMuPDF (`pip install pymupdf`).
Run it with that Python:  PLAYWRIGHT_NODE_DIR=... python paginate.py
"""
import json, os, pathlib, re, subprocess, sys, tempfile

import pymupdf

HERE = pathlib.Path(__file__).resolve().parent
BOOK = HERE.parent / "infosys-interview-theory.html"
PAGES = HERE / "content" / "theory" / "pages.json"

PRINT_JS = r"""
const { chromium } = require(process.env.PLAYWRIGHT_NODE_DIR + '/node_modules/playwright');
(async () => {
  const b = await chromium.launch();
  const p = await (await b.newContext()).newPage();
  await p.goto('file://' + process.argv[1]);
  await p.emulateMedia({ media: 'print' });
  await p.pdf({ path: process.argv[2], preferCSSPageSize: true, printBackground: true });
  await b.close();
})().catch(e => { console.error(e); process.exit(1); });
"""


def print_pdf(out):
    subprocess.run(["node", "-e", PRINT_JS, str(BOOK), str(out)], check=True)


def find_pages(pdf):
    doc = pymupdf.open(pdf)
    pages = {}
    for i, page in enumerate(doc):
        for raw in re.findall(r"@@PG:([\w\s-]+?)@@", page.get_text()):
            pages.setdefault(re.sub(r"\s+", "", raw), i + 1)   # tiny text may be split by spaces
    return pages, doc.page_count


def main():
    if "PLAYWRIGHT_NODE_DIR" not in os.environ:
        sys.exit("set PLAYWRIGHT_NODE_DIR")
    previous = None
    for attempt in range(4):
        subprocess.run(["python3", str(HERE / "build.py")], check=True,
                       stdout=subprocess.DEVNULL)
        with tempfile.TemporaryDirectory() as tmp:
            pdf = pathlib.Path(tmp, "theory.pdf")
            print_pdf(pdf)
            pages, total = find_pages(pdf)
        print(f"pass {attempt + 1}: {total} pages, {len(pages)} chapters found")
        if pages == previous:
            print("stable:", pages)
            return
        PAGES.write_text(json.dumps(pages, indent=1) + "\n")
        previous = pages
    sys.exit("page numbers did not settle")


if __name__ == "__main__":
    main()
