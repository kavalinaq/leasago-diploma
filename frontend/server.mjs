import { createReadStream } from "node:fs";
import { stat } from "node:fs/promises";
import { createServer } from "node:http";
import path from "node:path";
import { fileURLToPath } from "node:url";

const root = path.join(path.dirname(fileURLToPath(import.meta.url)), "dist");
const contentTypes = new Map([
  [".css", "text/css; charset=utf-8"],
  [".html", "text/html; charset=utf-8"],
  [".ico", "image/x-icon"],
  [".js", "text/javascript; charset=utf-8"],
  [".json", "application/json; charset=utf-8"],
  [".png", "image/png"],
  [".svg", "image/svg+xml"],
  [".webp", "image/webp"],
]);

export function createStaticServer(
  staticRoot = root,
  apiBaseUrl = process.env.API_BASE_URL ?? "",
) {
  return createServer(async (request, response) => {
    const url = new URL(request.url ?? "/", "http://localhost");

    if (request.method !== "GET" && request.method !== "HEAD") {
      response.writeHead(405).end();
      return;
    }

    if (url.pathname === "/config.js") {
      response.writeHead(200, {
        "Cache-Control": "no-store",
        "Content-Type": "text/javascript; charset=utf-8",
      });
      response.end(
        `window.__LAESAGO_CONFIG__ = ${JSON.stringify({
          apiBaseUrl,
        })};`,
      );
      return;
    }

    let pathname;
    try {
      pathname = decodeURIComponent(url.pathname);
    } catch {
      response.writeHead(400).end();
      return;
    }

    let filePath =
      pathname === "/"
        ? path.join(staticRoot, "index.html")
        : path.resolve(staticRoot, `.${pathname}`);
    if (
      filePath !== path.join(staticRoot, "index.html") &&
      !filePath.startsWith(`${staticRoot}${path.sep}`)
    ) {
      response.writeHead(404).end();
      return;
    }

    try {
      if (!(await stat(filePath)).isFile()) filePath = path.join(filePath, "index.html");
      await stat(filePath);
    } catch {
      if (path.extname(url.pathname)) {
        response.writeHead(404).end();
        return;
      }
      filePath = path.join(staticRoot, "index.html");
    }

    response.writeHead(200, {
      "Cache-Control": "no-cache",
      "Content-Type":
        contentTypes.get(path.extname(filePath)) ?? "application/octet-stream",
    });
    if (request.method === "HEAD") {
      response.end();
      return;
    }
    createReadStream(filePath).pipe(response);
  });
}

if (process.argv[1] && path.resolve(process.argv[1]) === fileURLToPath(import.meta.url)) {
  createStaticServer().listen(Number(process.env.PORT ?? 8080), "0.0.0.0");
}
