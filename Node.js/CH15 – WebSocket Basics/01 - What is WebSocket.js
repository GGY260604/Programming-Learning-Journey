/**
 * ============================================================
 * 01 - What is WebSocket.js
 * ============================================================
 *
 * Goal:
 * - Understand the limitation of standard HTTP (request/response)
 * - Learn what WebSocket is and how it enables real-time communication
 * - Compare HTTP Polling, Long Polling, and WebSockets
 * - Identify common real-world use cases
 *
 * Run:
 * node "01 - What is WebSocket.js"
 *
 * ============================================================
 */

console.log("===== Introduction to WebSockets =====");

/**
 * ============================================================
 * The Limitation of Standard HTTP
 * ============================================================
 *
 * HTTP follows a Request - Response model:
 * 1. The CLIENT sends a request to the server.
 * 2. The SERVER processes it and sends a response back.
 * 3. The connection is closed (or kept idle for reuse).
 *
 * Problem:
 * - The server CANNOT initiate a message to the client on its own.
 * - If new data arrives on the server (e.g. a new chat message),
 *   the client has no way to know until it asks again.
 */

console.log("\nStandard HTTP (Half-Duplex):");
const httpSteps = [
  "Client -> 'Do you have new messages?' -> Server",
  "Server -> 'No new messages.' -> Client",
  "Connection ends. The server cannot push unrequested updates."
];
httpSteps.forEach((step) => console.log(" ", step));

/**
 * ============================================================
 * How Developers Solved This Before WebSockets
 * ============================================================
 */

console.log("\nApproaches to real-time data before WebSockets:");

const oldApproaches = [
  "Short Polling : Client repeatedly sends HTTP requests every X seconds (wastes CPU & bandwidth)",
  "Long Polling  : Client requests data, server holds connection open until new data arrives, then client reconnects immediately",
  "Server-Sent Events (SSE): One-way stream from server to client (good for feeds, but not bi-directional)"
];
oldApproaches.forEach((item) => console.log("-", item));

/**
 * ============================================================
 * What is WebSocket?
 * ============================================================
 *
 * WebSocket is a computer communications protocol providing:
 * - Full-Duplex communication (both sides can send simultaneously)
 * - Persistent connection (stays open once established)
 * - Low latency & minimal header overhead (2-10 bytes per frame vs kilobytes of HTTP headers)
 */

console.log("\nWhat makes WebSocket different?");

const wsFeatures = [
  "Bi-directional: Server can push data to client anytime without client asking",
  "Single persistent TCP connection: Handshake happens once, then stays connected",
  "Extremely low latency: No HTTP header overhead sent with every message",
  "Protocol scheme: ws:// (unencrypted) or wss:// (encrypted via TLS, recommended for production)"
];
wsFeatures.forEach((feature) => console.log("✔", feature));

/**
 * ============================================================
 * How the WebSocket Handshake Works
 * ============================================================
 *
 * 1. Client connects via standard HTTP with special upgrade headers:
 *    GET /chat HTTP/1.1
 *    Host: example.com
 *    Upgrade: websocket
 *    Connection: Upgrade
 *    Sec-WebSocket-Key: dGhlIHNhbXBsZSBub25jZQ==
 *    Sec-WebSocket-Version: 13
 *
 * 2. Server agrees and responds:
 *    HTTP/1.1 101 Switching Protocols
 *    Upgrade: websocket
 *    Connection: Upgrade
 *    Sec-WebSocket-Accept: s3pPLMBiTxaQ9kYGzzhZRbK+xOo=
 *
 * 3. The protocol is now upgraded from HTTP to WebSocket!
 */

console.log("\nHandshake process:");
console.log("Client sends: HTTP GET with 'Upgrade: websocket' header");
console.log("Server responds: HTTP 101 Switching Protocols");
console.log("Result: Persistent two-way TCP pipe opened!");

/**
 * ============================================================
 * Real-World Use Cases
 * ============================================================
 */

console.log("\nCommon real-time use cases:");

const useCases = [
  "Live Chat & Messaging (WhatsApp Web, Discord, Slack)",
  "Multiplayer Online Browser Games",
  "Collaborative Document Editing (Google Docs, Figma cursor tracking)",
  "Financial / Crypto Live Price Tickers",
  "Live Location Tracking (Ride-sharing, delivery tracking)",
  "Real-Time Dashboards & System Monitoring alerts"
];
useCases.forEach((u) => console.log("-", u));

/**
 * ============================================================
 * When to Use HTTP vs WebSockets
 * ============================================================
 */

console.log("\nSummary Comparison:");

const comparison = {
  "REST / HTTP": "Best for CRUD operations, static resources, authentication, batch data",
  "WebSocket": "Best for real-time, low-latency, high-frequency, bidirectional communication"
};

console.table(comparison);

/**
 * ============================================================
 * KEY TAKEAWAYS
 * ============================================================
 *
 * ✔ HTTP is request/response (client asks, server replies).
 * ✔ WebSocket provides full-duplex, persistent two-way communication.
 * ✔ WebSockets start with an HTTP handshake, then switch to the ws protocol.
 * ✔ Ideal for chat, live notifications, collaborative apps, and gaming.
 *
 * ============================================================
 */
