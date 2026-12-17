<p align="center">
  <a href="Nginx反代控制台.md">中文</a>
  &nbsp;|&nbsp;
  <a href="Nginx反代控制台_en.md">English</a>
</p>

# Nginx 反代控制台

用 Nginx 把 Web 控制台（默认端口 `27403`）代理到自定义域名 / 端口 / HTTPS。产品已内置统一路径：页面路由挂在 `/databuff`、接口统一 `/webapi`，页面内全部为同域相对路径，因此**整域代理不需要改产品任何配置**，也不需要在 nginx 上做路径改写。

## 最简配置（推荐）

```nginx
server {
    listen 8443 ssl;
    ssl_certificate     /etc/nginx/ssl/fullchain.pem;
    ssl_certificate_key /etc/nginx/ssl/privkey.pem;

    location / {
        proxy_pass http://127.0.0.1:27403;
        proxy_buffering off;   # AI 对话为流式输出，不关会被 nginx 攒着一起吐
    }
}
```

纯 HTTP 同理：`listen 80;` + 同样的 `location /`。

两条纪律：

- **不要加 `proxy_set_header Host $host;`**，原因见下一节。网上抄的反代模板十有八九带这行，带了就会复现"跳转丢协议丢端口"。
- AI 对话长时间无输出被掐断时，在 `location /` 里补 `proxy_read_timeout 300s;`（默认 60s）。

## 为什么不要改写 Host

访问 `/` 时后端会 302 到登录页，`Location` 由后端按收到的 Host 拼成**绝对地址**。nginx 默认的 `proxy_redirect` 会以 `proxy_pass` 里写的地址为基准，把 `Location` 自动改写回当前站点——协议和端口就是在这里自动变对的。

一旦加了 `Host $host`，后端拼出的 `Location` 变成 `http://<host>/...`（端口没了、协议固定 http），与改写基准对不上，nginx 原样放行，浏览器就被带到一个不可达的地址。

实测对照（HTTPS 非标端口 8443，访问 `/`）：

| 配置 | 302 Location | 结果 |
|------|--------------|------|
| 最简配置 | `https://<host>:8443/databuff/login` | 正常进入登录页 |
| 加 `Host $host` | `http://<host>/databuff/login` | 丢 https 与端口，无法访问 |

## 必须改写 Host 时的兜底

同一台 nginx 上还有别的虚拟主机逻辑、必须透传真实 Host 时，补一行 `proxy_redirect` 把跳转地址改回来：

```nginx
location / {
    proxy_pass http://127.0.0.1:27403;
    proxy_set_header Host $host;
    proxy_redirect http://$host/ https://$http_host/;
}
```

## 验证

```bash
curl -kI https://<host>:8443/
# 期望：HTTP/1.1 302，Location 为 https://<host>:8443/databuff/login（或相对路径 /databuff/login）
```

浏览器打开后应落在登录页且地址栏保持 `https://<host>:<端口>`；登录后依次打开各菜单页确认接口与静态资源正常。

## 边界说明

- `/databuff` 是**同域内的路由前缀**，不是子路径部署：把一个域名 / 端口整个代理给 DataBuff（上文方式）没有问题；要挂在其他站点的子路径下（如 `https://portal.example.com/ops/`）目前不支持。
- 登录会话基于同域 Cookie，代理层无需额外配置；后端也未启用 `X-Forwarded-*` 解析，无需传这些头。

## 相关文档

- [参数配置](参数配置.md)
- [常见问题](常见问题.md)
- [Nginx 接入（OTLP 链路，非本篇的控制台反代）](../使用手册/Nginx接入.md)
