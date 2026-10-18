/**
 * ============================================================
 * 01 - What is Web Scraping.js
 * ============================================================
 *
 * Goal:
 * - Understand what web scraping is and how it works
 * - Compare Web Scraping vs Official REST APIs
 * - Understand Static HTML vs Dynamic (Client-Side Rendered) pages
 * - Learn the standard web scraping pipeline
 * - Understand legal, ethical, and polite scraping principles
 *
 * Run:
 * node "01 - What is Web Scraping.js"
 *
 * ============================================================
 */

console.log("===== Introduction to Web Scraping =====");

/**
 * ============================================================
 * What is Web Scraping?
 * ============================================================
 *
 * Web scraping is the automated process of extracting unstructured
 * data from websites and transforming it into structured formats
 * (such as JSON, CSV, or database records).
 */

console.log("\nWhat is Web Scraping?");
console.log("Automating the browser or HTTP requests to extract data from public web pages.");

/**
 * ============================================================
 * APIs vs Web Scraping
 * ============================================================
 *
 * Whenever possible, prefer an official API.
 * Use scraping only when no official API exists or when the API is restricted.
 */

console.log("\nAPIs vs Web Scraping Comparison:");

const comparison = [
  {
    Aspect: "Data Format",
    "Official API": "Structured JSON / XML",
    "Web Scraping": "Raw HTML / Unstructured markup"
  },
  {
    Aspect: "Stability",
    "Official API": "Versioned (v1, v2) - rarely breaks",
    "Web Scraping": "Fragile (breaks if website redesigns HTML)"
  },
  {
    Aspect: "Permissions",
    "Official API": "Authorized via API keys / tokens",
    "Web Scraping": "Public access (must check Terms of Service)"
  },
  {
    Aspect: "Rate Limits",
    "Official API": "Explicit quota in HTTP headers",
    "Web Scraping": "Must be self-throttled to avoid bans"
  }
];

console.table(comparison);

/**
 * ============================================================
 * The 4-Step Scraping Pipeline
 * ============================================================
 */

console.log("\nThe Standard 4-Step Scraping Pipeline:");

const pipeline = [
  "1. Fetch   : Download raw HTML using HTTP GET (fetch, axios)",
  "2. Parse   : Load HTML into a DOM-like query tree (Cheerio)",
  "3. Extract : Query elements using CSS selectors (.price, h2, a[href])",
  "4. Store   : Clean and save structured data (JSON, CSV, Database)"
];

pipeline.forEach((step) => console.log(step));

/**
 * ============================================================
 * Static HTML vs Dynamic Pages (SPA)
 * ============================================================
 */

console.log("\nTypes of Web Pages:");

const pageTypes = [
  "Static HTML (Server-Side Rendered):",
  " - The server sends complete HTML with all text and images already present.",
  " - Best tools: Node native fetch() + Cheerio (Super fast, lightweight, low CPU).",
  "",
  "Dynamic / Single Page Applications (React, Vue, Angular):",
  " - Server sends empty <div id='root'></div>; JavaScript loads data via AJAX.",
  " - Cheerio cannot execute client-side JavaScript.",
  " - Best tools: Headless browsers like Puppeteer or Playwright (or inspect Network tab for hidden JSON APIs!)."
];

pageTypes.forEach((line) => console.log(line));

/**
 * ============================================================
 * Golden Rules of Scraping Ethics
 * ============================================================
 */

console.log("\nGolden Rules of Ethical Scraping:");

const rules = [
  "Respect robots.txt (check what the website permits)",
  "Add delay between requests (don't overwhelm the target server)",
  "Set a descriptive User-Agent header so website owners can identify you",
  "Don't scrape sensitive personal data (GDPR / privacy laws)",
  "Cache responses locally during development so you don't re-download 100 times"
];

rules.forEach((rule) => console.log("✔", rule));

/**
 * ============================================================
 * KEY TAKEAWAYS
 * ============================================================
 *
 * ✔ Web scraping converts raw HTML markup into structured data.
 * ✔ If an official API exists, always prefer it over scraping.
 * ✔ Static HTML can be scraped efficiently with fetch() + Cheerio.
 * ✔ Dynamic JavaScript apps require Puppeteer or finding internal APIs.
 * ✔ Always scrape responsibly: rate limit your requests and respect robots.txt.
 *
 * ============================================================
 */
