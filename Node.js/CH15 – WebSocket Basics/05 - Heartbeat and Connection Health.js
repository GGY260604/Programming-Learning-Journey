/**
 * ============================================================
 * 05 - Heartbeat and Connection Health.js
 * ============================================================
 *
 * Goal:
 * - Understand why WebSocket connections can silently die (zombie connections)
 * - Implement Ping / Pong heartbeats using ws
 * - Automatically detect and terminate dead connections to prevent memory leaks
 * - Understand client reconnection strategies (exponential backoff & jitter)
 *
 * Prerequisites:
 * npm install ws
 *
 * Run:
 * node "05 - Heartbeat and Connection Health.js"
 *
 * ============================================================
 */

const { WebSocketServer, WebSocket } = require("ws");

const PORT = 8082;

console.log("===== WebSocket Heartbeat & Connection Health =====");

/**
 * ============================================================
 * Why Do We Need Heartbeats?
 * ============================================================
 *
 * In real networks:
 * - A user goes through a tunnel or loses mobile signal
 * - A laptop lid is closed
 * - An idle TCP connection is silently severed by a firewall / NAT router
 *
 * When this happens, TCP FIN packets are NEVER sent!
 * The server thinks the client is still connected, leading to:
 * - "Zombie" connections accumulating in memory
 * - Memory leaks
 * - Failed broadcasts sent to dead sockets
 */

console.log("\nWhy heartbeats matter:");
const reasons = [
  "TCP connections can die without sending disconnect packets (TCP FIN)",
  "Silent network drops leave 'zombie' sockets on the server",
  "Ping / Pong frames verify that the client is still active and responsive",
  "Unresponsive sockets can be safely pruned with ws.terminate()"
];
reasons.forEach((r) => console.log("-", r));

/**
 * ============================================================
 * Server Setup with Heartbeat (Ping / Pong)
 * ============================================================
 */
const wss = new WebSocketServer({ port: PORT });

function heartbeat() {
  this.isAlive = true;
}

wss.on("connection", (ws) => {
  // Mark newly connected client as alive
  ws.isAlive = true;

  // Whenever the client responds with a pong, mark it alive again
  ws.on("pong", heartbeat);

  ws.on("close", () => {
    console.log("[Server] Connection closed");
  });
});

/**
 * ============================================================
 * Periodic Health Check (Interval)
 * ============================================================
 *
 * Every X seconds (e.g. 30 seconds in production, 800ms for demo):
 * 1. Check if ws.isAlive === false. If false -> terminate!
 * 2. Set ws.isAlive = false.
 * 3. Send ws.ping(). If client is alive, its pong sets isAlive = true.
 */

const interval = setInterval(() => {
  wss.clients.forEach((ws) => {
    if (ws.isAlive === false) {
      console.log("[Server] Pruning dead/unresponsive socket (ws.terminate)");
      return ws.terminate();
    }

    // Set to false and expect a pong before next interval tick
    ws.isAlive = false;
    ws.ping();
  });
}, 800);

wss.on("close", () => {
  clearInterval(interval);
});

/**
 * ============================================================
 * Reconnection Strategy: Exponential Backoff (Concept)
 * ============================================================
 */
console.log("\nClient Reconnection Strategy (Exponential Backoff):");
console.log("When client disconnects, do NOT immediately reconnect in a tight loop.");
console.log("Increase wait time exponentially to prevent server overload:\n");

let delay = 1000; // start at 1 second
for (let attempt = 1; attempt <= 4; attempt++) {
  const jitter = Math.floor(Math.random() * 200); // small random jitter
  console.log(` Attempt ${attempt}: wait ${delay + jitter} ms before retry`);
  delay *= 2; // double delay for next attempt
}

/**
 * ============================================================
 * Automated Demonstration: Active Client vs Zombie Client
 * ============================================================
 */
setTimeout(() => {
  console.log("\n--- Starting Heartbeat Demonstration ---\n");

  // Client 1: Normal healthy client (responds to pings automatically)
  const healthyClient = new WebSocket(`ws://localhost:${PORT}`);
  healthyClient.on("open", () => console.log("[Client 1] Healthy client connected"));

  // Client 2: Simulated zombie/broken client
  const zombieClient = new WebSocket(`ws://localhost:${PORT}`);
  zombieClient.on("open", () => {
    console.log("[Client 2] Zombie client connected");
    // Override internal pong response to simulate a frozen client
    zombieClient.pong = () => { };
    // Disable listener so it ignores incoming server pings
    zombieClient.removeAllListeners("ping");
  });

  // After 2.5 seconds, verify server pruned the unresponsive socket
  setTimeout(() => {
    console.log(`\n[Server] Active client count remaining: ${wss.clients.size}`);

    healthyClient.close();
    zombieClient.close();
    wss.close();
    console.log("[Server] Demo finished and server closed.");
  }, 2400);
}, 300);

/**
 * ============================================================
 * KEY TAKEAWAYS
 * ============================================================
 *
 * ✔ Zombie connections silently waste server resources.
 * ✔ Implement ping/pong heartbeats to detect disconnected clients.
 * ✔ Use ws.ping() from server and listen for ws.on("pong").
 * ✔ If a client misses a heartbeat cycle, call ws.terminate().
 * ✔ Clients should use exponential backoff + jitter when reconnecting.
 *
 * ============================================================
 */
