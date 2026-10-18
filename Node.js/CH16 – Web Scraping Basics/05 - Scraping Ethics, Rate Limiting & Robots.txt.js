/**
 * ============================================================
 * 05 - Scraping Ethics, Rate Limiting & Robots.txt.js
 * ============================================================
 *
 * Goal:
 * - Understand how robots.txt instructs scrapers and bots
 * - Build a lightweight robots.txt parser and rule checker
 * - Implement request rate-limiting with delays and jitter
 * - Handle HTTP 429 (Too Many Requests) with exponential backoff
 * - Know when Cheerio is not enough and when to use Headless Browsers
 *
 * Run:
 * node "05 - Scraping Ethics, Rate Limiting & Robots.txt.js"
 *
 * ============================================================
 */

console.log("===== Scraping Ethics, Rate Limiting & Robots.txt =====");

/**
 * ============================================================
 * 1. Understanding robots.txt
 * ============================================================
 *
 * Websites publish a text file at /robots.txt specifying which paths
 * crawlers and automated bots are permitted or forbidden to visit.
 */

const sampleRobotsTxt = `
User-agent: *
Disallow: /admin
Disallow: /checkout
Disallow: /api/internal/
Disallow: /private/
Crawl-delay: 1
`;

console.log("\nSample robots.txt file:\n" + sampleRobotsTxt.trim());

/**
 * Helper: Check if a path is permitted by robots.txt
 */
function isPathAllowed(path, robotsContent) {
  const disallowLines = robotsContent
    .split("\n")
    .map((line) => line.trim())
    .filter((line) => line.startsWith("Disallow:"))
    .map((line) => line.replace("Disallow:", "").trim());

  for (const rule of disallowLines) {
    if (rule && path.startsWith(rule)) {
      return false; // Forbidden!
    }
  }
  return true; // Allowed!
}

console.log("\nChecking Path Permissions against robots.txt:");
const testUrls = ["/products", "/articles/tech", "/admin/users", "/checkout/pay", "/api/internal/secrets"];

testUrls.forEach((testPath) => {
  const allowed = isPathAllowed(testPath, sampleRobotsTxt);
  const status = allowed ? "✔ ALLOWED" : "✖ DISALLOWED";
  console.log(` ${status.padEnd(14)} -> ${testPath}`);
});

/**
 * ============================================================
 * 2. Implementing Rate Limiting (Polite Crawling)
 * ============================================================
 *
 * Sending hundreds of requests in a tight loop can overload
 * the target server and lead to immediate IP bans.
 * Always add a delay with random 'jitter' between requests.
 */

const sleep = (ms) => new Promise((resolve) => setTimeout(resolve, ms));

async function simulatePoliteScraper(urls) {
  console.log("\n--- Starting Polite Scraper Simulation ---");

  for (let i = 0; i < urls.length; i++) {
    const url = urls[i];

    // Check robots.txt first
    if (!isPathAllowed(url, sampleRobotsTxt)) {
      console.log(`[Skipped] robots.txt forbids crawling: ${url}`);
      continue;
    }

    // Add polite delay (e.g. 300ms + random jitter for demo)
    const delay = 300 + Math.floor(Math.random() * 200);
    await sleep(delay);

    console.log(`[Scraped] ${url} (waited ${delay}ms before request)`);
  }
}

/**
 * ============================================================
 * 3. Handling HTTP 429: Too Many Requests
 * ============================================================
 *
 * If a server responds with HTTP 429:
 * 1. Read the 'Retry-After' response header if provided.
 * 2. If not provided, apply exponential backoff (wait 2s, then 4s, then 8s).
 * 3. Never immediately retry!
 */

console.log("\nHandling HTTP 429 Too Many Requests:");
console.log("- Respect 'Retry-After' header if present.");
console.log("- Back off exponentially: wait 2^attempt seconds.");
console.log("- Reduce overall request concurrency.");

/**
 * ============================================================
 * 4. When Cheerio is NOT Enough: Headless Browsers
 * ============================================================
 *
 * Cheerio parses raw static HTML. It CANNOT:
 * - Execute client-side JavaScript (React, Vue, Angular hydration)
 * - Click buttons, scroll infinite-scroll feeds, or fill forms
 * - Solve Cloudflare Turnstile / CAPTCHA challenges
 *
 * When facing JavaScript-rendered pages:
 * 1. First check DevTools -> Network tab (often there is an internal JSON API!).
 * 2. If no API exists, use Headless Browsers:
 *    - Puppeteer (Google's official Chromium automation library)
 *    - Playwright (Microsoft's modern multi-browser framework)
 */

console.log("\nWhen to choose which tool:");
const toolMatrix = [
  { Scenario: "Static blogs, news, Wikipedia", Tool: "fetch() + Cheerio", Speed: "Extremely Fast" },
  { Scenario: "E-commerce catalog with static HTML", Tool: "fetch() + Cheerio", Speed: "Fast & Lightweight" },
  { Scenario: "React / Vue Single Page App (SPA)", Tool: "Puppeteer / Playwright", Speed: "Moderate (Full browser)" },
  { Scenario: "Requires login, clicks, or scrolling", Tool: "Puppeteer / Playwright", Speed: "Moderate" }
];
console.table(toolMatrix);

/**
 * ============================================================
 * Run the simulation
 * ============================================================
 */
simulatePoliteScraper([
  "/products",
  "/admin/settings",
  "/articles/tech",
  "/private/files",
  "/about-us"
]);

/**
 * ============================================================
 * KEY TAKEAWAYS
 * ============================================================
 *
 * ✔ Always inspect /robots.txt before scraping a domain.
 * ✔ Never hammer target servers in a tight loop; add rate limits & jitter.
 * ✔ Always identify your scraper with a clear User-Agent header.
 * ✔ If hit with HTTP 429, back off exponentially.
 * ✔ Use Cheerio for static HTML (fastest) and Puppeteer/Playwright for SPAs.
 *
 * ============================================================
 */
