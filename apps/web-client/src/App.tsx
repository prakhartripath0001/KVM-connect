import { Clipboard, Monitor, Plug, Power, RefreshCcw, Send, Upload } from "lucide-react";
import { useMemo, useState } from "react";
import { disconnect, getClipboard, heartbeat, pair, setClipboard, uploadFile } from "./api";

type ConnectionState = {
  connected: boolean;
  sessionToken: string;
  trustedDeviceId: string;
  message: string;
};

const initialConnection: ConnectionState = {
  connected: false,
  sessionToken: "",
  trustedDeviceId: "",
  message: "Ready"
};

export function App() {
  const [baseUrl, setBaseUrl] = useState("");
  const [deviceId, setDeviceId] = useState(() => crypto.randomUUID());
  const [deviceName, setDeviceName] = useState(() => `${navigator.platform || "browser"} client`);
  const [password, setPassword] = useState("");
  const [connection, setConnection] = useState<ConnectionState>(initialConnection);
  const [clipboardText, setClipboardText] = useState("");
  const [uploadedPath, setUploadedPath] = useState("");
  const [busy, setBusy] = useState(false);

  const apiBaseUrl = baseUrl.trim().replace(/\/$/, "");
  const websocketUrl = useMemo(() => {
    const origin = apiBaseUrl || window.location.origin;
    return origin.replace(/^http/, "ws") + "/ws/screen";
  }, [apiBaseUrl]);

  async function run(action: () => Promise<void>) {
    setBusy(true);
    try {
      await action();
    } catch (error) {
      setConnection((current) => ({ ...current, message: error instanceof Error ? error.message : "Request failed" }));
    } finally {
      setBusy(false);
    }
  }

  return (
    <main className="app-shell">
      <aside className="sidebar">
        <div className="brand">
          <Monitor size={28} />
          <div>
            <h1>KVM Connect</h1>
            <p>LAN remote access console</p>
          </div>
        </div>

        <label>
          Host URL
          <input value={baseUrl} onChange={(event) => setBaseUrl(event.target.value)} />
        </label>
        <label>
          Device ID
          <input value={deviceId} onChange={(event) => setDeviceId(event.target.value)} />
        </label>
        <label>
          Device name
          <input value={deviceName} onChange={(event) => setDeviceName(event.target.value)} />
        </label>
        <label>
          Pairing password
          <input type="password" value={password} onChange={(event) => setPassword(event.target.value)} />
        </label>

        <div className="button-row">
          <button
            onClick={() =>
              run(async () => {
                const response = await pair(apiBaseUrl, deviceId, deviceName, password);
                setConnection({
                  connected: true,
                  sessionToken: response.sessionToken,
                  trustedDeviceId: response.trustedDeviceId,
                  message: "Connected"
                });
              })
            }
            disabled={busy}
          >
            <Plug size={16} /> Connect
          </button>
          <button
            className="secondary"
            onClick={() =>
              run(async () => {
                if (connection.sessionToken) {
                  await disconnect(apiBaseUrl, connection.sessionToken);
                }
                setConnection(initialConnection);
              })
            }
          >
            <Power size={16} /> Disconnect
          </button>
        </div>
      </aside>

      <section className="workspace">
        <header className="topbar">
          <div>
            <span className={connection.connected ? "status online" : "status"} />
            {connection.message}
          </div>
          <button
            className="icon-button"
            title="Check heartbeat"
            onClick={() =>
              run(async () => {
                const response = await heartbeat(apiBaseUrl, connection.sessionToken);
                setConnection((current) => ({ ...current, message: `Heartbeat: ${response.status}` }));
              })
            }
            disabled={!connection.sessionToken || busy}
          >
            <RefreshCcw size={18} />
          </button>
        </header>

        <div className="stream-panel">
          <div>
            <Monitor size={52} />
            <h2>Remote Desktop Stream</h2>
            <p>WebSocket endpoint: {websocketUrl}</p>
          </div>
        </div>

        <div className="tool-grid">
          <section>
            <h3><Clipboard size={18} /> Clipboard</h3>
            <textarea value={clipboardText} onChange={(event) => setClipboardText(event.target.value)} />
            <div className="button-row">
              <button className="secondary" onClick={() => run(async () => setClipboardText(await getClipboard(apiBaseUrl)))}>
                Pull
              </button>
              <button onClick={() => run(async () => setClipboard(apiBaseUrl, clipboardText))}>
                <Send size={16} /> Push
              </button>
            </div>
          </section>

          <section>
            <h3><Upload size={18} /> File Transfer</h3>
            <input
              type="file"
              onChange={(event) => {
                const file = event.target.files?.[0];
                if (file) {
                  run(async () => {
                    const response = await uploadFile(apiBaseUrl, file);
                    setUploadedPath(response.path);
                  });
                }
              }}
            />
            <p className="muted">{uploadedPath || "No uploaded file yet."}</p>
          </section>
        </div>
      </section>
    </main>
  );
}
