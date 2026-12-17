<p align="center">
  <a href="Nginx反代控制台.md">中文</a>
  &nbsp;|&nbsp;
  <a href="Nginx反代控制台_en.md">English</a>
</p>

# Nginx Reverse Proxy for the Web Console

Serve the Web console (default port `27403`) behind Nginx on a custom domain / port / HTTPS. The product ships with unified paths out of the box: page routes live under `/databuff`, APIs under `/webapi`, and every in-page reference is a same-origin relative path. **Proxying a whole domain therefore requires zero product changes** and no path rewriting in Nginx.

## Minimal configuration (recommended)

```nginx
server {
    listen 8443 ssl;
    ssl_certificate     /etc/nginx/ssl/fullchain.pem;
    ssl_certificate_key /etc/nginx/ssl/privkey.pem;

    location / {
        proxy_pass http://127.0.0.1:27403;
        proxy_buffering off;   # AI chat streams its output; buffering would stall it
    }
}
```

Plain HTTP works the same way: `listen 80;` plus the same `location /`.

Two rules:

- **Do not add `proxy_set_header Host $host;`** — see the next section. Copy-pasted proxy templates usually include this line, and it reproduces the "redirect loses scheme and port" bug.
- If AI chat gets cut off during long quiet periods, add `proxy_read_timeout 300s;` inside `location /` (default is 60s).

## Why the Host header must stay untouched

When `/` is requested, the backend 302-redirects to the login page, and the `Location` is an **absolute URL** built from the Host the backend received. Nginx's default `proxy_redirect` rewrites that `Location` back to the current site using the address in `proxy_pass` as the baseline — that is how the scheme and port come out right automatically.

Once `Host $host` is set, the backend builds `http://<host>/...` (port dropped, scheme forced to http). It no longer matches the rewrite baseline, Nginx passes it through untouched, and the browser lands on an unreachable address.

Measured comparison (HTTPS on non-standard port 8443, requesting `/`):

| Configuration | 302 Location | Result |
|---------------|--------------|--------|
| Minimal config | `https://<host>:8443/databuff/login` | Login page loads |
| With `Host $host` | `http://<host>/databuff/login` | Scheme and port lost; unreachable |

## Fallback when Host must be rewritten

If other virtual hosts on the same Nginx require passing the real Host header, add one `proxy_redirect` line to fix the redirect:

```nginx
location / {
    proxy_pass http://127.0.0.1:27403;
    proxy_set_header Host $host;
    proxy_redirect http://$host/ https://$http_host/;
}
```

## Verification

```bash
curl -kI https://<host>:8443/
# Expected: HTTP/1.1 302 with Location https://<host>:8443/databuff/login (or the relative path /databuff/login)
```

In a browser you should land on the login page with the address bar still showing `https://<host>:<port>`; after signing in, walk through the menu pages to confirm APIs and static assets load.

## Scope notes

- `/databuff` is a **route prefix within the same domain**, not sub-path deployment: proxying an entire domain / port to DataBuff (as above) is fully supported; mounting under another site's sub-path (e.g. `https://portal.example.com/ops/`) is not supported yet.
- Sessions rely on same-domain cookies; no extra proxy configuration is needed. The backend does not enable `X-Forwarded-*` processing, so those headers are not required either.

## Related documents

- [Parameter Configuration](参数配置_en.md)
- [FAQ](常见问题_en.md)
- [Nginx Ingestion (OTLP traces, not the console proxy covered here)](../使用手册/Nginx接入_en.md)
