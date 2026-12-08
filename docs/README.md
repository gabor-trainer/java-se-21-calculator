# Documentation

This folder holds the English user guide of the Calculator program. The guide is written in Markdown and distributed as
a PDF: [Calculator-User-Guide.pdf](Calculator-User-Guide.pdf).

## Layout

```
docs/
├── README.md                       this description
├── Calculator-User-Guide.pdf       the finished user guide (copied from build/)
├── user-guide/                     source of the guide
│   ├── user-guide.json             title data and the order of the chapters
│   ├── chapters/                   one Markdown file per chapter (01–12)
│   ├── appendices/                 appendices (A, B)
│   └── images/                     screenshots
├── tools/
│   ├── pdf/                        PDF build tool (Node.js)
│   │   ├── build-pdf.mjs
│   │   ├── user-guide.css          print stylesheet
│   │   └── package.json
│   └── screenshots/
│       └── CaptureScreenshots.java screenshot tool
└── build/                          generated output (not under version control)
    └── Calculator-User-Guide.pdf
```

## Building the PDF

Requirements: Node.js 20 or newer, and a Chromium-based browser (Microsoft Edge or Google Chrome). The tool looks for the
browser in the usual locations. If it does not find one, set the `BROWSER_PATH` environment variable to the browser
executable.

```shell
cd docs/tools/pdf
npm install
npm run build
```

The result is `docs/build/Calculator-User-Guide.pdf`. The intermediate `docs/build/user-guide.html` is kept next to it;
opened in a browser, it shows the page layout of the PDF. To publish a new version, copy the PDF over
`docs/Calculator-User-Guide.pdf`.

The tool performs these steps:

1. Converts the chapters and appendices to HTML, in the order given in `user-guide.json` (`marked`).
2. Numbers the chapters and figures, gives the headings anchors, and turns `*.md` links between chapters into links
   within the document. The build stops on a broken link.
3. Creates the cover and the table of contents.
4. Paged.js lays out the pages: A4 size, running header with the chapter title, page numbers, and page numbers in the
   table of contents.
5. The browser prints the PDF (`playwright-core`). The PDF gets bookmarks and is tagged (accessible).

## Updating the screenshots

The images in the `images` folder are produced from the compiled program by `CaptureScreenshots.java`. The tool clicks
the keys to reach the required state, then saves the window content as a PNG image, with the US English number format.
It does not change the program's source code. From the project root:

```shell
mvnw.cmd package -DskipTests
java -cp target/calculator-1.0.0-SNAPSHOT.jar docs/tools/screenshots/CaptureScreenshots.java docs/user-guide/images
```

## Writing rules

- One chapter is one file, and the file starts with a single `#` heading. The build adds the chapter number, so the
  title does not contain it.
- The `#` and `##` headings go into the table of contents.
- A link between chapters points to the target file, with an anchor if needed, for example `[Memory](07-memory.md)` or
  `[Order of execution](04-entering-numbers-and-basic-operations.md#order-of-execution)`. The anchor is the lowercase,
  hyphenated form of the heading, without accents or punctuation.
- A paragraph that contains only an image becomes a numbered figure, and the image's alternative text becomes the
  caption.
- Blockquotes that start with `> **Tip:**`, `> **Note:**` or `> **Important:**` become coloured callout boxes.
- Keys are marked with the `<kbd>` element, and key press sequences with code spans of the form `` `5` `+` `3` `=` ``.
- Text shown by the program is quoted in italics, exactly as it appears on screen.
- Numbers are written in the US English format (`1,234.5`), as on the screenshots.
