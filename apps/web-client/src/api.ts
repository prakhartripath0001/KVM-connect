export type PairingResponse = {
  trustedDeviceId: string;
  sessionToken: string;
  expiresAtEpochSecond: number;
};

export type HeartbeatResponse = {
  status: string;
  deviceId?: string;
};

export type FileTransferRequest = {
  fileName: string;
  size: number;
  checksumSha256: string;
};

export async function pair(baseUrl: string, deviceId: string, deviceName: string, password: string): Promise<PairingResponse> {
  const response = await fetch(apiUrl(baseUrl, "/api/pair"), {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ deviceId, deviceName, password })
  });
  return readJson(response);
}

export async function heartbeat(baseUrl: string, sessionToken: string): Promise<HeartbeatResponse> {
  const response = await fetch(apiUrl(baseUrl, "/api/heartbeat"), {
    headers: { "X-Session-Token": sessionToken }
  });
  return readJson(response);
}

export async function disconnect(baseUrl: string, sessionToken: string): Promise<void> {
  const response = await fetch(apiUrl(baseUrl, "/api/disconnect"), {
    method: "POST",
    headers: { "X-Session-Token": sessionToken }
  });
  if (!response.ok) {
    throw new Error(`Disconnect failed with HTTP ${response.status}`);
  }
}

export async function getClipboard(baseUrl: string): Promise<string> {
  const response = await fetch(apiUrl(baseUrl, "/api/clipboard"));
  if (!response.ok) {
    throw new Error(`Clipboard read failed with HTTP ${response.status}`);
  }
  return response.text();
}

export async function setClipboard(baseUrl: string, text: string): Promise<void> {
  const response = await fetch(apiUrl(baseUrl, "/api/clipboard"), {
    method: "PUT",
    headers: { "Content-Type": "text/plain" },
    body: text
  });
  if (!response.ok) {
    throw new Error(`Clipboard update failed with HTTP ${response.status}`);
  }
}

export async function uploadFile(baseUrl: string, file: File): Promise<{ path: string }> {
  const bytes = await file.arrayBuffer();
  const metadata: FileTransferRequest = {
    fileName: file.name,
    size: file.size,
    checksumSha256: await sha256(bytes)
  };
  const form = new FormData();
  form.append("metadata", new Blob([JSON.stringify(metadata)], { type: "application/json" }));
  form.append("file", file);

  const response = await fetch(apiUrl(baseUrl, "/api/files"), {
    method: "POST",
    body: form
  });
  return readJson(response);
}

function apiUrl(baseUrl: string, path: string): string {
  return `${baseUrl.replace(/\/$/, "")}${path}`;
}

async function readJson<T>(response: Response): Promise<T> {
  if (!response.ok) {
    const body = await response.text();
    throw new Error(body || `HTTP ${response.status}`);
  }
  return response.json() as Promise<T>;
}

async function sha256(data: ArrayBuffer): Promise<string> {
  const digest = await crypto.subtle.digest("SHA-256", data);
  return Array.from(new Uint8Array(digest))
    .map((byte) => byte.toString(16).padStart(2, "0"))
    .join("");
}
