/**
 * ============================================================
 * 03 - Broadcasting to Multiple Clients.js
 * ============================================================
 *
 * Goal:
 * - Understand the concept of "Broadcasting"
 * - Use wss.clients to iterate over connected sockets
 * - Check client.readyState before sending (WebSocket.OPEN)
 * - Implement broadcasting to all clients vs. all clients EXCEPT sender
 *
 * Prerequisites:
 * npm install ws
 *
 * Run:
 * node "03 - Broadcasting to Multiple Clients.js"
 *
 * ============================================================
 */

const { WebSocketServer, WebSocket } = require("ws");

const PORT = 8081;

console.log("===== Broadcasting in WebSockets =====");

const wss = new WebSocketServer({ port: PORT });
console.log(`WebSocket Server listening on ws://localhost:${PORT}`);

/**
 * ============================================================
 * What is wss.clients?
 * ============================================================
 *
 * 'wss.clients' is a JavaScript Set containing every active
 * WebSocket client currently connected to this server.
 *
 * WebSocket Ready States:
 * - 0 : CONNECTING
 * - 1 : OPEN (ready to send and receive)
 * - 2 : CLOSING
 * - 3 : CLOSED
 */

/**
 * ============================================================
 * Helper: Broadcast Function
 * ============================================================
 *
 * @param {string} message - Content to send
 * @param {WebSocket} [senderWs=null] - If provided, exclude this sender
 */
function broadcast(message, senderWs = null) {
  let recipientCount = 0;

  wss.clients.forEach((client) => {
    // Only send if the socket connection is OPEN
    const isOpen = client.readyState === WebSocket.OPEN;
    const isSender = client === senderWs;

    if (isOpen && !isSender) {
      client.send(message);
      recipientCount++;
    }
  });

  return recipientCount;
}

/**
 * ============================================================
 * Server Connection Handler
 * ============================================================
 */
wss.on("connection", (ws) => {
  console.log(`[Server] Total clients connected: ${wss.clients.size}`);

  ws.on("message", (data) => {
    const text = data.toString();
    console.log(`[Server] Received message: "${text}"`);

    // Broadcast to all other clients except the sender
    const deliveredCount = broadcast(text, ws);
    console.log(`[Server] Broadcasted message to ${deliveredCount} other client(s)`);
  });

  ws.on("close", () => {
    console.log(`[Server] A client disconnected. Remaining clients: ${wss.clients.size}`);
  });
});

/**
 * ============================================================
 * Automated Multi-Client Demonstration
 * ============================================================
 *
 * We simulate three clients:
 * - Alice
 * - Bob
 * - Charlie
 */

setTimeout(() => {
  console.log("\n--- Starting Multi-Client Simulation ---\n");

  const alice = new WebSocket(`ws://localhost:${PORT}`);
  const bob = new WebSocket(`ws://localhost:${PORT}`);
  const charlie = new WebSocket(`ws://localhost:${PORT}`);

  bob.on("message", (msg) => console.log(`[Bob's Screen]     Received: "${msg.toString()}"`));
  charlie.on("message", (msg) => console.log(`[Charlie's Screen] Received: "${msg.toString()}"`));
  alice.on("message", (msg) => console.log(`[Alice's Screen]   Received: "${msg.toString()}"`));

  // Once all are connected, Alice broadcasts
  setTimeout(() => {
    console.log("[Action] Alice sends: 'Hey everyone, can you hear me?'");
    alice.send("Alice: Hey everyone, can you hear me?");
  }, 400);

  // Next, the server sends a system-wide announcement to EVERYONE
  setTimeout(() => {
    console.log("\n[Action] Server broadcasts system announcement to ALL clients:");
    broadcast("[SYSTEM ANNOUNCEMENT] Server restart scheduled in 10 minutes.");
  }, 900);

  // Clean shutdown
  setTimeout(() => {
    console.log("\n--- Cleaning up connections ---");
    alice.close();
    bob.close();
    charlie.close();

    setTimeout(() => {
      console.log("[Server] Closing server.");
      wss.close();
    }, 300);
  }, 1600);
}, 200);

/**
 * ============================================================
 * KEY TAKEAWAYS
 * ============================================================
 *
 * ✔ wss.clients is a Set of all active client sockets.
 * ✔ Always check if (client.readyState === WebSocket.OPEN) before sending.
 * ✔ To broadcast to everyone EXCEPT sender: check client !== senderWs.
 * ✔ To broadcast to EVERYONE: loop over all clients without exclusion.
 *
 * ============================================================
 */
