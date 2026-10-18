/**
 * ============================================================
 * 04 - Building a Real-Time Chat Server.js
 * ============================================================
 *
 * Goal:
 * - Attach WebSocketServer to an Express / HTTP server on the SAME port
 * - Implement structured JSON messaging ({ type, payload, timestamp })
 * - Handle user events: JOIN, MESSAGE, LEAVE
 * - Associate state (username, room) directly on the ws socket object
 * - Safely parse incoming JSON with try / catch
 *
 * Prerequisites:
 * npm install express ws
 *
 * Run:
 * node "04 - Building a Real-Time Chat Server.js"
 *
 * ============================================================
 */

const http = require("http");
const express = require("express");
const { WebSocketServer, WebSocket } = require("ws");

const PORT = 3000;

console.log("===== Real-Time Chat Server (Express + WebSockets) =====");

/**
 * ============================================================
 * 1. Combine Express with Node's http.Server
 * ============================================================
 *
 * In production, Express handles standard REST endpoints,
 * while WebSocket handles real-time streams on the SAME PORT.
 */

const app = express();
app.use(express.json());

// Standard REST Endpoint
app.get("/api/health", (req, res) => {
  res.json({ status: "ok", activeSockets: wss.clients.size });
});

// Create HTTP server wrapping Express
const server = http.createServer(app);

// Attach WebSocketServer to the existing HTTP server
const wss = new WebSocketServer({ server });

/**
 * ============================================================
 * 2. Helper: Send Structured JSON to a socket
 * ============================================================
 */
function sendJSON(ws, data) {
  if (ws.readyState === WebSocket.OPEN) {
    ws.send(JSON.stringify(data));
  }
}

/**
 * ============================================================
 * 3. Helper: Broadcast JSON to all clients (or except sender)
 * ============================================================
 */
function broadcastJSON(data, excludeWs = null) {
  wss.clients.forEach((client) => {
    if (client.readyState === WebSocket.OPEN && client !== excludeWs) {
      sendJSON(client, data);
    }
  });
}

/**
 * ============================================================
 * 4. Connection & Message Dispatcher
 * ============================================================
 */
wss.on("connection", (ws) => {
  // Store custom properties on the socket instance
  ws.username = "Anonymous";

  console.log("[Server] Client connected to chat");

  ws.on("message", (raw) => {
    let message;

    // Guard against malformed JSON payloads
    try {
      message = JSON.parse(raw.toString());
    } catch (err) {
      return sendJSON(ws, {
        type: "ERROR",
        message: "Invalid JSON format"
      });
    }

    const { type, payload } = message;

    switch (type) {
      /**
       * Event: User joins the chat with a chosen username
       */
      case "JOIN": {
        ws.username = payload.username || "Anonymous";
        console.log(`[Chat] ${ws.username} joined`);

        // Welcome the newly joined user
        sendJSON(ws, {
          type: "SYSTEM",
          text: `Welcome to the chat room, ${ws.username}!`
        });

        // Notify everyone else
        broadcastJSON(
          {
            type: "USER_JOINED",
            username: ws.username,
            timestamp: new Date().toISOString()
          },
          ws
        );
        break;
      }

      /**
       * Event: User sends a chat message
       */
      case "MESSAGE": {
        if (!payload.text || payload.text.trim() === "") return;

        const chatPayload = {
          type: "CHAT_MESSAGE",
          sender: ws.username,
          text: payload.text.trim(),
          timestamp: new Date().toLocaleTimeString()
        };

        console.log(`[Chat] [${chatPayload.timestamp}] ${ws.username}: ${chatPayload.text}`);

        // Broadcast chat message to everyone in the room
        broadcastJSON(chatPayload);
        break;
      }

      default: {
        sendJSON(ws, { type: "ERROR", message: `Unknown event type: ${type}` });
      }
    }
  });

  ws.on("close", () => {
    if (ws.username !== "Anonymous") {
      console.log(`[Chat] ${ws.username} left`);
      broadcastJSON({
        type: "USER_LEFT",
        username: ws.username,
        timestamp: new Date().toISOString()
      });
    }
  });
});

/**
 * ============================================================
 * Start HTTP & WebSocket Server
 * ============================================================
 */
server.listen(PORT, () => {
  console.log(`HTTP & WebSocket Server running at http://localhost:${PORT}`);
});

/**
 * ============================================================
 * Automated Demonstration: 2 Chatters (Alice & Bob)
 * ============================================================
 */
setTimeout(() => {
  console.log("\n--- Starting Chat Session Simulation ---\n");

  const alice = new WebSocket(`ws://localhost:${PORT}`);
  const bob = new WebSocket(`ws://localhost:${PORT}`);

  alice.on("message", (raw) => {
    const data = JSON.parse(raw.toString());
    console.log(`[Alice receives] <${data.type}>:`, data.text || data.username || "");
  });

  bob.on("message", (raw) => {
    const data = JSON.parse(raw.toString());
    console.log(`[Bob receives]   <${data.type}>:`, data.text || data.username || "");
  });

  // 1. Alice joins
  setTimeout(() => {
    alice.send(JSON.stringify({ type: "JOIN", payload: { username: "Alice" } }));
  }, 200);

  // 2. Bob joins
  setTimeout(() => {
    bob.send(JSON.stringify({ type: "JOIN", payload: { username: "Bob" } }));
  }, 400);

  // 3. Alice chats
  setTimeout(() => {
    alice.send(JSON.stringify({ type: "MESSAGE", payload: { text: "Hello Bob! Welcome!" } }));
  }, 700);

  // 4. Bob replies
  setTimeout(() => {
    bob.send(JSON.stringify({ type: "MESSAGE", payload: { text: "Hi Alice! Real-time WebSockets are fast!" } }));
  }, 1000);

  // Clean shutdown
  setTimeout(() => {
    console.log("\n--- Closing Chat Demonstration ---");
    alice.close();
    bob.close();

    setTimeout(() => {
      server.close();
      console.log("[Server] Server stopped.");
    }, 400);
  }, 1600);
}, 300);

/**
 * ============================================================
 * KEY TAKEAWAYS
 * ============================================================
 *
 * ✔ http.createServer(app) lets Express and WebSockets share one port.
 * ✔ new WebSocketServer({ server }) hooks into HTTP upgrade requests.
 * ✔ Use structured JSON payloads ({ type, payload }) for clear protocol design.
 * ✔ Always wrap JSON.parse() in try/catch to protect server from invalid data.
 * ✔ Store client state (e.g. ws.username, ws.userId) directly on the ws object.
 *
 * ============================================================
 */
