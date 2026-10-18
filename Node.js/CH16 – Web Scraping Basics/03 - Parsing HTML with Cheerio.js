/**
 * ============================================================
 * 03 - Parsing HTML with Cheerio.js
 * ============================================================
 *
 * Goal:
 * - Understand what Cheerio is and why it is fast
 * - Load raw HTML strings into Cheerio using cheerio.load()
 * - Query elements using CSS selectors (tags, classes, IDs, attributes)
 * - Extract text (.text()), HTML (.html()), and attributes (.attr())
 * - Loop through multiple elements using .each()
 *
 * Prerequisites:
 * npm install cheerio
 *
 * Run:
 * node "03 - Parsing HTML with Cheerio.js"
 *
 * ============================================================
 */

const cheerio = require("cheerio");

console.log("===== Parsing HTML with Cheerio =====");

/**
 * ============================================================
 * What is Cheerio?
 * ============================================================
 *
 * Cheerio parses markup and provides a jQuery-like API
 * for traversing and extracting data in Node.js.
 *
 * Unlike a browser, Cheerio does NOT:
 * - render graphics or CSS
 * - download images or stylesheets
 * - execute client-side JavaScript
 *
 * Because of this, Cheerio is extremely lightweight and fast!
 */

// Sample HTML page to parse
const sampleHtml = `
<!DOCTYPE html>
<html lang="en">
<head>
  <title>Developer Bookstore</title>
</head>
<body>
  <header id="main-header">
    <h1 class="logo">DevBooks</h1>
    <nav>
      <a href="/home" class="nav-link">Home</a>
      <a href="/deals" class="nav-link">Special Deals</a>
    </nav>
  </header>

  <main>
    <section class="catalog">
      <h2>Featured Programming Books</h2>
      
      <div class="book-card" data-id="101">
        <h3 class="title">Node.js Design Patterns</h3>
        <span class="author">Mario Casciaro</span>
        <span class="price">$39.99</span>
        <a href="/books/nodejs-patterns" class="details-link">View Details</a>
      </div>

      <div class="book-card" data-id="102">
        <h3 class="title">Clean Code</h3>
        <span class="author">Robert C. Martin</span>
        <span class="price">$32.50</span>
        <a href="/books/clean-code" class="details-link">View Details</a>
      </div>

      <div class="book-card" data-id="103">
        <h3 class="title">You Don't Know JS</h3>
        <span class="author">Kyle Simpson</span>
        <span class="price">$27.00</span>
        <a href="/books/ydkjs" class="details-link">View Details</a>
      </div>
    </section>
  </main>
</body>
</html>
`;

/**
 * ============================================================
 * 1. Load HTML into Cheerio
 * ============================================================
 */
const $ = cheerio.load(sampleHtml);

/**
 * ============================================================
 * 2. Basic Selectors: Tag, ID, and Class
 * ============================================================
 */
console.log("\n--- Basic Selectors ---");

// Tag selector
const pageTitle = $("title").text();
console.log("Page Title (<title>):", pageTitle);

// ID selector (#id)
const headerId = $("#main-header").prop("tagName");
console.log("Header Tag (#main-header):", headerId);

// Class selector (.class)
const sectionHeading = $(".catalog h2").text();
console.log("Catalog Heading (.catalog h2):", sectionHeading);

/**
 * ============================================================
 * 3. Extracting Attributes (.attr)
 * ============================================================
 */
console.log("\n--- Extracting Attributes ---");

// Get the href attribute of the first navigation link
const firstLinkHref = $("nav .nav-link").first().attr("href");
console.log("First Nav Link Href:", firstLinkHref);

/**
 * ============================================================
 * 4. Iterating Multiple Elements with .each()
 * ============================================================
 */
console.log("\n--- Extracting Books List (.each) ---");

const books = [];

$(".book-card").each((index, element) => {
  // Wrap raw DOM element with $(element) to use Cheerio methods
  const card = $(element);

  const id = card.attr("data-id");
  const title = card.find(".title").text().trim();
  const author = card.find(".author").text().trim();
  const rawPrice = card.find(".price").text().trim();
  const link = card.find(".details-link").attr("href");

  // Convert "$39.99" to numeric 39.99
  const price = parseFloat(rawPrice.replace("$", ""));

  books.push({
    id,
    title,
    author,
    price,
    link
  });
});

console.log(`Extracted ${books.length} books successfully:\n`);
console.table(books);

/**
 * ============================================================
 * 5. Useful Cheerio Navigation Methods
 * ============================================================
 */
console.log("\n--- Useful Cheerio Methods ---");

console.log("first() :", $(".book-card .title").first().text());
console.log("last()  :", $(".book-card .title").last().text());
console.log("eq(1)   :", $(".book-card .title").eq(1).text());
console.log("parent():", $(".title").first().parent().attr("class"));

/**
 * ============================================================
 * KEY TAKEAWAYS
 * ============================================================
 *
 * ✔ cheerio.load(html) initializes the jQuery-like '$' function.
 * ✔ CSS selectors: tag ('h1'), class ('.title'), ID ('#header'), attribute ('[data-id]').
 * ✔ .text().trim() extracts text content without surrounding whitespace.
 * ✔ .attr("attributeName") extracts attributes like href, src, data-*.
 * ✔ .each((i, el) => $(el)...) loops through lists of elements.
 * ✔ .find(), .first(), .last(), .parent() help navigate the DOM hierarchy.
 *
 * ============================================================
 */
