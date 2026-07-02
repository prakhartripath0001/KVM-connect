# KVM Connect

KVM Connect is a local-network remote access prototype. It includes a React client, a Spring Boot host service, shared DTO/protocol utilities, UDP discovery, pairing/session endpoints, clipboard/file-transfer services, and a WebSocket screen relay placeholder.

## Modules

- `common`: shared DTOs, discovery protocol, AES-GCM encryption, checksum helpers.
- `server`: Spring Boot service for pairing, trusted devices, sessions, discovery broadcasts, clipboard, file upload, and screen relay.
- `client`: React app for manual connection, pairing, heartbeat checks, clipboard sync, file upload, and stream status.

## Run

Run everything with Docker:

```bash
docker compose up --build
```

Open `http://localhost:5173`.

Docker Desktop or another Docker daemon must be running before this command.

Build and test:

```bash
mvn test
```

Start the host service:

```bash
mvn -pl server -am spring-boot:run
```

The `-am` flag is important because the server depends on the sibling `common` module. Alternatively, run `mvn install` once and then `mvn -pl server spring-boot:run`.

Start the React client:

```bash
cd client
npm install
npm run dev
```

Open `http://127.0.0.1:5173`.

## Current Scope

This repository implements the project foundation and the first working flows. Native screen capture, OS-level input injection, image clipboard sync, and multi-monitor support remain behind the roadmap because they require platform-specific adapters and runtime permissions on Windows, macOS, and Linux.
