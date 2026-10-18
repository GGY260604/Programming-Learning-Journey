/**
 * ============================================================
 * 02 - Fetching Web Pages (fetch & axios).js
 * ============================================================
 *
 * Goal:
 * - Fetch raw HTML using Node.js native global fetch()
 * - Understand why the User-Agent header is critical for web scraping
 * - Inspect response status codes (200, 403, 404, 429)
 * - Implement request timeout using AbortController
 * - Handle network errors gracefully
 *
 * Run:
 * node "02 - Fetching Web Pages (fetch & axios).js"
 *
 * ============================================================
 */

const http = require("http");

console.log("===== Fetching Web Pages in Node.js =====");

/**
 * ============================================================
 * The Role of the User-Agent Header
 * ============================================================
 *
 * Websites and CDNs (Cloudflare, Akamai, CloudFront) inspect
 * incoming HTTP request headers to identify who is making requests.
 *
 * Default Node.js fetch() sends no browser User-Agent or an undici identifier,
 * causing many websites to immediately block the request with HTTP 403.
 *
 * Always set a valid User-Agent header when fetching web pages!
 */

const BROWSER_USER_AGENT =
  "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36";

/**
 * ============================================================
 * Fetch Function with Timeout & Custom Headers
 * ============================================================
 */
async function fetchPage(url, timeoutMs = 5000) {
  // AbortController prevents scraper from hanging if server does not respond
  const controller = new AbortController();
  const timeoutId = setTimeout(() => controller.abort(), timeoutMs);

  try {
    const response = await fetch(url, {
      signal: controller.signal,
      headers: {
        "User-Agent": BROWSER_USER_AGENT,
        "Accept": "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8",
        "Accept-Language": "en-US,en;q=0.5"
      }
    });

    clearTimeout(timeoutId);

    // Check status code
    if (!response.ok) {
      throw new Error(`HTTP Error ${response.status}: ${response.statusText}`);
    }

    const html = await response.text();
    return {
      status: response.status,
      contentType: response.headers.get("content-type"),
      html
    };
  } catch (error) {
    clearTimeout(timeoutId);

    if (error.name === "AbortError") {
      throw new Error(`Request timed out after ${timeoutMs}ms`);
    }
    throw error;
  }
}

/**
 * ============================================================
 * Mock Web Server for Demonstration
 * ============================================================
 *
 * To ensure this file runs reliably offline and without external
 * internet dependencies, we start a local mock website server.
 */

const PORT = 4000;
const mockServer = http.createServer((req, res) => {
  const userAgent = req.headers["user-agent"] || "";

  // 1. Endpoint testing User-Agent inspection
  if (req.url === "/articles") {
    if (!userAgent || userAgent.includes("undici") || userAgent.includes("node")) {
      res.writeHead(403, { "Content-Type": "text/plain" });
      return res.end("403 Forbidden: Automated bot detected!");
    }

    res.writeHead(200, { "Content-Type": "text/html" });
    return res.end(`
      <!DOCTYPE html>
      <html>
        <head><title>Node.js News</title></head>
        <body>
          <h1>Latest Tech Articles</h1>
          <article class="post">
            <h2>Understanding Node 22 Features</h2>
            <p>Node.js continues to enhance performance and security.</p>
          </article>
        </body>
      </html>
    `);
  }

  // 2. Endpoint simulating 404
  if (req.url === "/not-found") {
    res.writeHead(404, { "Content-Type": "text/plain" });
    return res.end("Page Not Found");
  }

  res.writeHead(200, { "Content-Type": "text/plain" });
  res.end("Home");
});

mockServer.listen(PORT, async () => {
  console.log(`Mock web server running at http://localhost:${PORT}`);

  try {
    // Test 1: Successful HTML fetch with proper headers
    console.log("\n[Test 1] Fetching /articles with User-Agent...");
    const result = await fetchPage(`http://localhost:${PORT}/articles`);
    console.log("Status:", result.status);
    console.log("Content-Type:", result.contentType);
    console.log("HTML Preview (first 120 chars):");
    console.log(result.html.trim().slice(0, 120) + "...\n");

    // Test 2: Handling 404 response
    console.log("[Test 2] Fetching invalid URL (/not-found)...");
    try {
      await fetchPage(`http://localhost:${PORT}/not-found`);
    } catch (err) {
      console.log("Caught expected error:", err.message);
    }

    // Test 3: Fetching without User-Agent (demonstrating bot rejection)
    console.log("\n[Test 3] Fetching without custom User-Agent header...");
    const rawRes = await fetch(`http://localhost:${PORT}/articles`, {
      headers: { "User-Agent": "node-fetch-bot" }
    });
    console.log("Response status:", rawRes.status);
    console.log("Server response:", await rawRes.text());
  } finally {
    mockServer.close(() => {
      console.log("\nMock server closed. Finished demonstration.");
    });
  }
});

/**
 * ============================================================
 * KEY TAKEAWAYS
 * ============================================================
 *
 * ✔ Node 18+ has built-in global fetch() (no external library required).
 * ✔ Always supply a realistic or descriptive 'User-Agent' header.
 * ✔ Inspect response.ok and response.status before parsing.
 * ✔ Use AbortController to set a safety timeout for slow responses.
 * ✔ Use try/catch to handle network failures, timeouts, and HTTP errors.
 *
 * ============================================================
 */
