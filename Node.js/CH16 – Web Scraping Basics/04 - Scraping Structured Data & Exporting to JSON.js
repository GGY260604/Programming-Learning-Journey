/**
 * ============================================================
 * 04 - Scraping Structured Data & Exporting to JSON.js
 * ============================================================
 *
 * Goal:
 * - Build an end-to-end web scraping pipeline
 * - Extract multi-field structured records from product cards
 * - Clean and transform raw strings into typed data (numbers, booleans)
 * - Save the scraped dataset to a JSON file using Node 'fs'
 * - Understand multi-page pagination patterns
 *
 * Run:
 * node "04 - Scraping Structured Data & Exporting to JSON.js"
 *
 * ============================================================
 */

const fs = require("fs");
const path = require("path");
const cheerio = require("cheerio");

console.log("===== End-to-End Scraper Pipeline: HTML -> JSON =====");

/**
 * ============================================================
 * Sample E-Commerce Page HTML
 * ============================================================
 */
const htmlCatalog = `
<!DOCTYPE html>
<html>
<body>
  <div class="store-container">
    <h1>Computer Accessories Store</h1>

    <div class="product-grid">
      <div class="product-card" data-sku="MOU-01">
        <h2 class="name">Wireless Ergonomic Mouse</h2>
        <div class="pricing">
          <span class="sale-price">$49.99</span>
          <span class="original-price">$69.99</span>
        </div>
        <div class="meta">
          <span class="rating">4.8</span>
          <span class="review-count">(124 reviews)</span>
          <span class="badge in-stock">In Stock</span>
        </div>
        <a class="buy-link" href="/products/wireless-mouse">View Product</a>
      </div>

      <div class="product-card" data-sku="KBD-02">
        <h2 class="name">Mechanical Gaming Keyboard (RGB)</h2>
        <div class="pricing">
          <span class="sale-price">$89.00</span>
          <span class="original-price">$110.00</span>
        </div>
        <div class="meta">
          <span class="rating">4.6</span>
          <span class="review-count">(89 reviews)</span>
          <span class="badge out-of-stock">Backorder</span>
        </div>
        <a class="buy-link" href="/products/mechanical-keyboard">View Product</a>
      </div>

      <div class="product-card" data-sku="CAM-03">
        <h2 class="name">4K Ultra HD Webcam with Microphone</h2>
        <div class="pricing">
          <span class="sale-price">$75.50</span>
          <span class="original-price">$99.00</span>
        </div>
        <div class="meta">
          <span class="rating">4.9</span>
          <span class="review-count">(310 reviews)</span>
          <span class="badge in-stock">In Stock</span>
        </div>
        <a class="buy-link" href="/products/4k-webcam">View Product</a>
      </div>
    </div>

    <!-- Pagination Link Example -->
    <div class="pagination">
      <span class="current-page">1</span>
      <a class="next-page" href="/store?page=2">Next Page &raquo;</a>
    </div>
  </div>
</body>
</html>
`;

/**
 * ============================================================
 * Scraper Function
 * ============================================================
 */
function scrapeCatalog(html) {
  const $ = cheerio.load(html);
  const products = [];

  $(".product-card").each((_, element) => {
    const card = $(element);

    // Extract attributes
    const sku = card.attr("data-sku");

    // Extract and sanitize text
    const name = card.find(".name").text().trim();

    // Parse numeric prices from strings like "$49.99"
    const salePriceStr = card.find(".sale-price").text().replace("$", "").trim();
    const origPriceStr = card.find(".original-price").text().replace("$", "").trim();
    const price = parseFloat(salePriceStr) || 0;
    const originalPrice = parseFloat(origPriceStr) || 0;

    // Calculate discount percentage
    const discountPercent = originalPrice > price
      ? Math.round(((originalPrice - price) / originalPrice) * 100)
      : 0;

    // Parse rating and reviews count
    const rating = parseFloat(card.find(".rating").text().trim()) || 0;
    const reviewText = card.find(".review-count").text();
    const reviewCountMatch = reviewText.match(/\d+/);
    const reviews = reviewCountMatch ? parseInt(reviewCountMatch[0], 10) : 0;

    // Parse boolean availability
    const inStock = card.find(".badge").hasClass("in-stock");

    // Product URL
    const relativeUrl = card.find(".buy-link").attr("href");
    const fullUrl = `https://myshop.example.com${relativeUrl}`;

    products.push({
      sku,
      name,
      price,
      originalPrice,
      discountPercent: `${discountPercent}%`,
      rating,
      reviews,
      inStock,
      url: fullUrl
    });
  });

  // Extract next page URL for pagination
  const nextPageUrl = $(".pagination .next-page").attr("href") || null;

  return {
    products,
    nextPageUrl
  };
}

/**
 * ============================================================
 * Execute Pipeline
 * ============================================================
 */
console.log("\n1. Parsing HTML catalog...");
const result = scrapeCatalog(htmlCatalog);

console.log(`2. Extracted ${result.products.length} products:`);
console.table(result.products);

if (result.nextPageUrl) {
  console.log(`\nNext Page Link found: ${result.nextPageUrl}`);
  console.log("Tip: For multi-page scrapers, repeat this process in a while loop!");
}

/**
 * ============================================================
 * Export to JSON File
 * ============================================================
 */
const outputPath = path.join(__dirname, "scraped-products.json");

console.log(`\n3. Saving structured data to ${path.basename(outputPath)}...`);
fs.writeFileSync(outputPath, JSON.stringify(result.products, null, 2), "utf-8");

console.log("✔ File saved successfully!");

// Read back to verify
const savedData = JSON.parse(fs.readFileSync(outputPath, "utf-8"));
console.log(`Verified: Read ${savedData.length} records back from disk.`);

/**
 * ============================================================
 * KEY TAKEAWAYS
 * ============================================================
 *
 * ✔ Transform extracted raw strings to correct data types (Number, Boolean).
 * ✔ Calculate derived metrics (e.g. discountPercent, full absolute URLs).
 * ✔ Extract pagination links (a.next-page) to crawl multiple pages.
 * ✔ Use fs.writeFileSync() to export scraped datasets into clean JSON files.
 *
 * ============================================================
 */
