// @vitest-environment node

import { mkdtemp, mkdir, rm, writeFile } from "node:fs/promises";
import { tmpdir } from "node:os";
import path from "node:path";
import type { AddressInfo } from "node:net";
import type { Server } from "node:http";
import { afterEach, beforeEach, describe, expect, it } from "vitest";
import { createStaticServer } from "../server.mjs";

let staticRoot: string;
let server: Server;
let baseUrl: string;

beforeEach(async () => {
  staticRoot = await mkdtemp(path.join(tmpdir(), "laesago-static-"));
  await writeFile(path.join(staticRoot, "index.html"), "<main>catalog</main>");
  server = createStaticServer(staticRoot, "https://api.example.test");
  await new Promise<void>((resolve) => {
    server.listen(0, "127.0.0.1", resolve);
  });
  const address = server.address() as AddressInfo;
  baseUrl = `http://127.0.0.1:${address.port}`;
});

afterEach(async () => {
  await new Promise<void>((resolve, reject) => {
    server.close((error) => (error ? reject(error) : resolve()));
  });
  await rm(staticRoot, { recursive: true, force: true });
});

describe("static server", () => {
  it("serves runtime API configuration without caching", async () => {
    const response = await fetch(`${baseUrl}/config.js`);

    expect(response.status).toBe(200);
    expect(response.headers.get("cache-control")).toBe("no-store");
    expect(response.headers.get("content-type")).toContain("javascript");
    expect(await response.text()).toContain(
      '"apiBaseUrl":"https://api.example.test"',
    );
  });

  it("serves the index document and falls back to it for client routes", async () => {
    for (const pathname of ["/", "/catalog/offers"]) {
      const response = await fetch(`${baseUrl}${pathname}`);

      expect(response.status).toBe(200);
      expect(response.headers.get("content-type")).toContain("text/html");
      expect(await response.text()).toBe("<main>catalog</main>");
    }
  });

  it("serves assets with their content types and rejects missing assets", async () => {
    await mkdir(path.join(staticRoot, "assets"));
    await writeFile(path.join(staticRoot, "assets", "app.js"), "export {};");

    const asset = await fetch(`${baseUrl}/assets/app.js`);
    expect(asset.headers.get("content-type")).toContain("javascript");
    expect(await asset.text()).toBe("export {};");

    expect((await fetch(`${baseUrl}/missing.js`)).status).toBe(404);
  });

  it("serves directory indexes and uses a binary content type for unknown extensions", async () => {
    await mkdir(path.join(staticRoot, "nested"));
    await writeFile(path.join(staticRoot, "nested", "index.html"), "nested");
    await writeFile(path.join(staticRoot, "asset.bin"), "binary");

    expect(await (await fetch(`${baseUrl}/nested/`)).text()).toBe("nested");
    const asset = await fetch(`${baseUrl}/asset.bin`);
    expect(asset.headers.get("content-type")).toBe("application/octet-stream");
  });

  it("supports HEAD, rejects unsupported methods and malformed paths", async () => {
    const head = await fetch(baseUrl, { method: "HEAD" });
    expect(head.status).toBe(200);
    expect(await head.text()).toBe("");

    expect((await fetch(baseUrl, { method: "POST" })).status).toBe(405);
    expect((await fetch(`${baseUrl}/%E0%A4%A`)).status).toBe(400);
    expect((await fetch(`${baseUrl}/%2e%2e%2foutside`)).status).toBe(404);
  });
});
