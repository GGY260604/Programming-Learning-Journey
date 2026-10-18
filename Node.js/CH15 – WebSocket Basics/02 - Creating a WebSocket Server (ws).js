/**
 * ============================================================
 * 02 - Creating a WebSocket Server (ws).js
 * ============================================================
 *
 * Goal:
 * - Install and import the 'ws' library in Node.js
 * - Create a standalone WebSocket Server
 * - Handle core WebSocket events: 'connection', 'message', 'close', 'error'
 * - Send messages to a connected client
 *
 * Prerequisites:
 * npm install ws
 *
 * Run:
 * node "02 - Creating a WebSocket Server (ws).js"
 *
 * ============================================================
 */

const { WebSocketServer, WebSocket } = require("ws");

const PORT = 8080;

console.log("===== Creating a WebSocket Server with 'ws' =====");

/**
 * ============================================================
 * 1. Initialize the WebSocket Server
 * ============================================================
 *
 * WebSocketServer listens for incoming WebSocket connections
 * on a specified port.
 */

const wss = new WebSocketServer({ port: PORT });

console.log(`WebSocket server is listening on ws://localhost:${PORT}`);

/**
 * ============================================================
 * 2. Handle 'connection' Event
 * ============================================================
 *
 * Fired whenever a new client connects.
 * - 'ws'  : Represents the individual socket connection to this specific client.
 * - 'req' : The initial HTTP upgrade request (useful for headers, cookies, IP).
 */

wss.on("connection", (ws, req) => {
  const clientIp = req.socket.remoteAddress;
  console.log(`\n[Server] New client connected from ${clientIp}`);

  // 3. Send a welcome message to this specific client
  ws.send("Hello from the WebSocket Server! You are connected.");

  /**
   * ============================================================
   * 4. Handle 'message' Event
   * ============================================================
   *
   * Fired when the client sends data to the server.
   * Note: In modern 'ws', data is delivered as a Buffer by default.
   * We convert it to a string using data.toString().
   */
  ws.on("message", (data) => {
    const message = data.toString();
    console.log(`[Server] Received message: "${message}"`);

    // Echo the message back to the client
    ws.send(`Echo from server: ${message}`);
  });

  /**
   * ============================================================
   * 5. Handle 'close' Event
   * ============================================================
   *
   * Fired when the client disconnects (tab closed, network dropped, ws.close()).
   */
  ws.on("close", (code, reason) => {
    console.log(`[Server] Client disconnected (code: ${code}, reason: ${reason || "none"})`);
  });

  /**
   * ============================================================
   * 6. Handle 'error' Event
   * ============================================================
   *
   * Always listen for errors on each individual socket to prevent uncaught exceptions.
   */
  ws.on("error", (error) => {
    console.error("[Server] Socket error:", error.message);
  });
});

/**
 * ============================================================
 * Automated Demonstration Client
 * ============================================================
 *
 * To see the server in action immediately without a browser,
 * we create a simulated client below.
 */

setTimeout(() => {
  console.log("\n[Demo Client] Connecting to ws://localhost:" + PORT + "...");
  const client = new WebSocket(`ws://localhost:${PORT}`);

  client.on("open", () => {
    console.log("[Demo Client] Connected! Sending message to server...");
    client.send("Hello Server, I am a test client!");
  });

  client.on("message", (data) => {
    console.log(`[Demo Client] Received from server: "${data.toString()}"`);
  });

  // After 1.5 seconds, disconnect and stop server so the script finishes cleanly
  setTimeout(() => {
    console.log("\n[Demo Client] Closing connection...");
    client.close();

    setTimeout(() => {
      console.log("[Server] Shutting down demo server.");
      wss.close();
    }, 500);
  }, 1500);
}, 300);

/**
 * ============================================================
 * KEY TAKEAWAYS
 * ============================================================
 *
 * ✔ const wss = new WebSocketServer({ port }) creates the server.
 * ✔ wss.on("connection", (ws) => ...) runs for every connecting client.
 * ✔ ws.send("text") sends data to a specific connected client.
 * ✔ ws.on("message", (data) => ...) receives incoming client data.
 * ✔ Always call data.toString() because 'ws' provides data as a Buffer.
 * ✔ Handle ws.on("close") and ws.on("error") for safe connection lifecycle.
 *
 * ============================================================
 */
