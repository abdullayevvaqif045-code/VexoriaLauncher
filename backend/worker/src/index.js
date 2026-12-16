const cors = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Methods": "GET,POST,PATCH,DELETE,OPTIONS",
  "Access-Control-Allow-Headers": "Content-Type, Authorization, X-Plugin-Key",
  "Content-Type": "application/json; charset=utf-8"
};

const json = (data, status = 200) => new Response(JSON.stringify(data), { status, headers: cors });
const fail = (message, status = 400) => json({ error: message }, status);
const enc = new TextEncoder();
const b64u = (bytes) => btoa(String.fromCharCode(...new Uint8Array(bytes))).replace(/=/g, "").replace(/\+/g, "-").replace(/\//g, "_");
const fromB64u = (value) => Uint8Array.from(atob(value.replace(/-/g, "+").replace(/_/g, "/") + "===".slice((value.length + 3) % 4)), c => c.charCodeAt(0));

async function passwordHash(password, salt = crypto.getRandomValues(new Uint8Array(16))) {
  const key = await crypto.subtle.importKey("raw", enc.encode(password), "PBKDF2", false, ["deriveBits"]);
  const bits = await crypto.subtle.deriveBits({ name: "PBKDF2", salt, iterations: 310000, hash: "SHA-256" }, key, 256);
  return { salt: b64u(salt), hash: b64u(bits) };
}
async function verifyPassword(password, salt, expected) {
  const result = await passwordHash(password, fromB64u(salt));
  const a = fromB64u(result.hash), b = fromB64u(expected);
  if (a.length !== b.length) return false;
  let diff = 0;
  for (let i = 0; i < a.length; i++) diff |= a[i] ^ b[i];
  return diff === 0;
}
async function sign(payload, secret) {
  const key = await crypto.subtle.importKey("raw", enc.encode(secret), { name: "HMAC", hash: "SHA-256" }, false, ["sign"]);
  const body = b64u(enc.encode(JSON.stringify(payload)));
  const sig = b64u(await crypto.subtle.sign("HMAC", key, enc.encode(body)));
  return body + "." + sig;
}
async function verifyToken(token, secret) {
  try {
    const [body, signature] = token.split(".");
    const key = await crypto.subtle.importKey("raw", enc.encode(secret), { name: "HMAC", hash: "SHA-256" }, false, ["verify"]);
    const valid = await crypto.subtle.verify("HMAC", key, fromB64u(signature), enc.encode(body));
    if (!valid) return null;
    const payload = JSON.parse(new TextDecoder().decode(fromB64u(body)));
    return payload.exp > Date.now() ? payload : null;
  } catch { return null; }
}
async function encryptSecret(value, secret) {
  const raw = Uint8Array.from(atob(secret), c => c.charCodeAt(0));
  if (raw.length !== 32) throw new Error("AI_ENCRYPTION_KEY must be base64 for 32 bytes");
  const iv = crypto.getRandomValues(new Uint8Array(12));
  const key = await crypto.subtle.importKey("raw", raw, "AES-GCM", false, ["encrypt"]);
  const ciphertext = await crypto.subtle.encrypt({ name: "AES-GCM", iv }, key, enc.encode(value));
  return { iv: b64u(iv), ciphertext: b64u(ciphertext) };
}
async function decryptSecret(ivText, ciphertextText, secret) {
  const raw = Uint8Array.from(atob(secret), c => c.charCodeAt(0));
  if (raw.length !== 32) throw new Error("AI_ENCRYPTION_KEY must be base64 for 32 bytes");
  const key = await crypto.subtle.importKey("raw", raw, "AES-GCM", false, ["decrypt"]);
  const plain = await crypto.subtle.decrypt({ name: "AES-GCM", iv: fromB64u(ivText) }, key, fromB64u(ciphertextText));
  return new TextDecoder().decode(plain);
}
async function ensureOwner(db, env) {
  if (!env.OWNER_USERNAME || !env.OWNER_PASSWORD) return;
  const exists = await db.prepare("SELECT id FROM admins WHERE role='OWNER' LIMIT 1").first();
  if (!exists) {
    const creds = await passwordHash(env.OWNER_PASSWORD);
    try {
      await db.prepare("INSERT INTO admins (minecraft_name, username, password_hash, password_salt, role, permissions, created_at) VALUES (?, ?, ?, ?, 'OWNER', ?, ?)")
        .bind("Owner", env.OWNER_USERNAME, creds.hash, creds.salt, JSON.stringify(["*"]), Date.now()).run();
    } catch {
      // Another cold start may have created the single Owner at the same time.
      const ownerNowExists = await db.prepare("SELECT id FROM admins WHERE role='OWNER' LIMIT 1").first();
      if (!ownerNowExists) throw new Error("Owner initialization failed");
    }
  }
}
async function auth(request, env) {
  const token = (request.headers.get("Authorization") || "").replace(/^Bearer\s+/i, "");
  return token ? verifyToken(token, env.JWT_SECRET) : null;
}
function has(user, permission) {
  return user.role === "OWNER" || (user.permissions || []).includes("*") || (user.permissions || []).includes(permission);
}
async function audit(db, actor, action, target) {
  await db.prepare("INSERT INTO audit_log (actor, action, target, created_at) VALUES (?, ?, ?, ?)")
    .bind(actor.username, action, target || "", Date.now()).run();
}
export default {
  async fetch(request, env) {
    if (request.method === "OPTIONS") return new Response(null, { headers: cors });
    if (!env.DB || !env.JWT_SECRET) return fail("Backend konfiqurasiyası tamamlanmayıb.", 503);
    await ensureOwner(env.DB, env);
    const url = new URL(request.url);
    const path = url.pathname.replace(/\/$/, "") || "/";
    try {
      if (path === "/api/health" && request.method === "GET") return json({ ok: true, service: "Vexoria Admin API" });
      // Public read endpoint: every launcher installation can fetch the current global theme.
      // Only authenticated admins with theme.change may update it below.
      if (path === "/api/settings/theme" && request.method === "GET") {
        const setting = await env.DB.prepare("SELECT value FROM settings WHERE key='launcher_theme'").first();
        return json({ theme: setting?.value || "classic", themes: [
          "classic", "new_year", "halloween", "novruz", "summer", "winter",
          "ramadan", "qurban", "christmas", "easter", "valentines",
          "azerbaijan_independence", "azerbaijan_victory", "azerbaijan_solidarity",
          "turkey_republic", "turkey_children", "turkey_youth"
        ] });
      }
      if (path === "/api/admin/login" && request.method === "POST") {
        const body = await request.json();
        if (!body.username || !body.password) return fail("İstifadəçi adı və şifrə tələb olunur.");
        const row = await env.DB.prepare("SELECT * FROM admins WHERE username = ?").bind(String(body.username).trim()).first();
        if (!row || !(await verifyPassword(String(body.password), row.password_salt, row.password_hash))) return fail("Giriş məlumatları yanlışdır.", 401);
        const permissions = JSON.parse(row.permissions || "[]");
        const token = await sign({ sub: row.id, username: row.username, role: row.role, permissions, exp: Date.now() + 8 * 60 * 60 * 1000 }, env.JWT_SECRET);
        return json({ token, profile: { username: row.username, minecraftName: row.minecraft_name, role: row.role, permissions } });
      }
      // Player account registration and login used directly by the Vexoria Android launcher.
      if (path === "/api/player/register" && request.method === "POST") {
        const b = await request.json();
        const minecraftName = String(b.minecraftName || "").trim();
        const discordName = String(b.discordName || "").trim();
        const username = String(b.username || "").trim().toLowerCase();
        const password = String(b.password || "");
        if (!/^[A-Za-z0-9_]{3,16}$/.test(minecraftName)) return fail("Minecraft adı 3-16 simvol olmalı və yalnız hərf, rəqəm, _ qəbul edilir.");
        if (discordName.length < 2 || discordName.length > 64) return fail("Discord adı 2-64 simvol olmalıdır.");
        if (!/^[a-z0-9_]{3,24}$/.test(username)) return fail("Sayt istifadəçi adı 3-24 simvol olmalı, kiçik hərf, rəqəm və _ istifadə etməlidir.");
        if (password.length < 10 || password.length > 128) return fail("Şifrə 10-128 simvol arasında olmalıdır.");
        const c = await passwordHash(password);
        try {
          const result = await env.DB.prepare("INSERT INTO players (minecraft_name, discord_name, username, password_hash, password_salt, created_at) VALUES (?, ?, ?, ?, ?, ?)")
            .bind(minecraftName, discordName, username, c.hash, c.salt, Date.now()).run();
          const token = await sign({ sub: result.meta.last_row_id, username, role: "PLAYER", exp: Date.now() + 30 * 24 * 60 * 60 * 1000 }, env.JWT_SECRET);
          return json({ ok: true, playerId: result.meta.last_row_id, token, message: "Qeydiyyat tamamlandı." }, 201);
        } catch (error) {
          if (/UNIQUE constraint failed/i.test(String(error?.message || error))) {
            return fail("Bu sayt istifadəçi adı, Minecraft adı və ya Discord adı artıq qeydiyyatdadır.", 409);
          }
          throw error;
        }
      }
      if (path === "/api/player/login" && request.method === "POST") {
        const b = await request.json();
        const username = String(b.username || "").trim().toLowerCase();
        const password = String(b.password || "");
        if (!username || !password) return fail("İstifadəçi adı və şifrə tələb olunur.");
        const row = await env.DB.prepare("SELECT * FROM players WHERE username=?").bind(username).first();
        if (!row || !(await verifyPassword(password, row.password_salt, row.password_hash))) return fail("İstifadəçi adı və ya şifrə yanlışdır.", 401);
        const token = await sign({ sub: row.id, username: row.username, role: "PLAYER", exp: Date.now() + 30 * 24 * 60 * 60 * 1000 }, env.JWT_SECRET);
        return json({ token, profile: { id: row.id, minecraftName: row.minecraft_name, discordName: row.discord_name, username: row.username } });
      }
      const user = await auth(request, env);
      if (!user) return fail("Giriş tələb olunur.", 401);

      if (path === "/api/player/me" && request.method === "GET") {
        if (user.role !== "PLAYER") return fail("Bu endpoint oyunçu hesabı üçündür.", 403);
        const player = await env.DB.prepare("SELECT id, minecraft_name, discord_name, username, created_at FROM players WHERE id=?")
          .bind(Number(user.sub)).first();
        if (!player) return fail("Oyunçu hesabı tapılmadı.", 401);
        return json({ profile: {
          id: player.id,
          minecraftName: player.minecraft_name,
          discordName: player.discord_name,
          username: player.username,
          createdAt: player.created_at
        } });
      }

      if (path === "/api/admin/players" && request.method === "GET") {
        if (user.role !== "OWNER") return fail("Oyunçu məlumatlarını yalnız Owner görə bilər.", 403);
        const { results } = await env.DB.prepare("SELECT id, minecraft_name, discord_name, username, created_at FROM players ORDER BY created_at DESC LIMIT 500").all();
        return json({ players: results });
      }
      if (path === "/api/admin/me" && request.method === "GET") return json({ username: user.username, role: user.role, permissions: user.permissions });
      if (path === "/api/admin/ai-key-status" && request.method === "GET") {
        if (user.role !== "OWNER") return fail("Yalnız Owner AI açarını idarə edə bilər.", 403);
        const row = await env.DB.prepare("SELECT value FROM settings WHERE key='gemini_key_cipher'").first();
        return json({ configured: !!row });
      }
      if (path === "/api/admin/ai-key" && request.method === "PUT") {
        if (user.role !== "OWNER") return fail("Gemini açarını yalnız Owner dəyişə bilər.", 403);
        if (!env.AI_ENCRYPTION_KEY) return fail("AI şifrələmə açarı serverdə qurulmayıb.", 503);
        const body = await request.json();
        const apiKey = String(body.apiKey || "").trim();
        if (apiKey.length < 20 || apiKey.length > 300) return fail("Gemini API açarı düzgün deyil.");
        const encrypted = await encryptSecret(apiKey, env.AI_ENCRYPTION_KEY);
        await env.DB.prepare("INSERT INTO settings (key, value, updated_by, updated_at) VALUES ('gemini_key_cipher', ?, ?, ?) ON CONFLICT(key) DO UPDATE SET value=excluded.value, updated_by=excluded.updated_by, updated_at=excluded.updated_at")
          .bind(JSON.stringify(encrypted), user.username, Date.now()).run();
        await audit(env.DB, user, "GEMINI_KEY_UPDATE", "Gemini API key");
        return json({ ok: true, configured: true });
      }
      if (path === "/api/ai/chat" && request.method === "POST") {
        if (!env.AI_ENCRYPTION_KEY) return fail("AI xidməti serverdə konfiqurasiya edilməyib.", 503);
        const row = await env.DB.prepare("SELECT value FROM settings WHERE key='gemini_key_cipher'").first();
        if (!row) return fail("Vexoria AI hələ aktiv edilməyib.", 503);
        const body = await request.json();
        const message = String(body.message || "").trim();
        if (!message || message.length > 2000) return fail("Mesaj 1-2000 simvol arasında olmalıdır.");
        const encrypted = JSON.parse(row.value);
        const apiKey = await decryptSecret(encrypted.iv, encrypted.ciphertext, env.AI_ENCRYPTION_KEY);
        const response = await fetch("https://generativelanguage.googleapis.com/v1beta/interactions", {
          method: "POST",
          headers: { "Content-Type": "application/json", "x-goog-api-key": apiKey },
          body: JSON.stringify({
            model: "gemini-3.8-flash",
            store: false,
            input: [{ role: "user", content: [{ type: "text", text: "Sən VexoriaLauncher daxilində oyunçulara kömək edən Vexoria AI köməkçisisən. Azərbaycan dilində aydın və qısa cavab ver. Minecraft, launcher, server qaydaları və texniki suallarda kömək et. Təhlükəli və qanunsuz işlərə dair təlimat vermə.\n\nOyunçunun mesajı: " + message }] }]
          })
        });
        const data = await response.json();
        if (!response.ok) return fail("Gemini xidməti cavab vermədi. API açarını və limitləri yoxla.", 502);
        const answer = (data.steps || []).filter(x => x.type === "model_output").flatMap(x => x.content || []).filter(x => x.type === "text").map(x => x.text).join("\\n").trim();
        return json({ answer: answer || "Cavab alınmadı. Yenidən yoxla." });
      }

      if (path === "/api/admins" && request.method === "GET") {
        if (!has(user, "admins.read")) return fail("İcazə yoxdur.", 403);
        const { results } = await env.DB.prepare("SELECT id, minecraft_name, username, role, permissions, created_at FROM admins ORDER BY created_at ASC").all();
        return json({ admins: results.map(a => ({ ...a, permissions: JSON.parse(a.permissions || "[]") })) });
      }
      if (path === "/api/admins" && request.method === "POST") {
        if (user.role !== "OWNER") return fail("Admin yaratmaq yalnız Owner üçün açıqdır.", 403);
        const b = await request.json();
        if (!b.username || !b.password || !b.minecraftName || !Array.isArray(b.permissions)) return fail("Minecraft adı, istifadəçi adı, şifrə və icazələr tələb olunur.");
        if (String(b.password).length < 12) return fail("Şifrə ən azı 12 simvol olmalıdır.");
        if (!["ADMIN", "MODERATOR"].includes(b.role)) return fail("Rol düzgün deyil.");
        const c = await passwordHash(String(b.password));
        try {
          const r = await env.DB.prepare("INSERT INTO admins (minecraft_name, username, password_hash, password_salt, role, permissions, created_at) VALUES (?, ?, ?, ?, ?, ?, ?)")
            .bind(String(b.minecraftName), String(b.username), c.hash, c.salt, b.role, JSON.stringify(b.permissions), Date.now()).run();
          await audit(env.DB, user, "ADMIN_CREATE", b.username);
          return json({ ok: true, id: r.meta.last_row_id }, 201);
        } catch (error) {
          if (/UNIQUE constraint failed/i.test(String(error?.message || error))) return fail("Bu istifadəçi adı artıq mövcuddur.", 409);
          throw error;
        }
      }
      const match = path.match(/^\/api\/admins\/(\d+)$/);
      if (match && request.method === "PATCH") {
        if (user.role !== "OWNER") return fail("Admin məlumatlarını yalnız Owner dəyişə bilər.", 403);
        const id = Number(match[1]);
        const target = await env.DB.prepare("SELECT * FROM admins WHERE id=?").bind(id).first();
        if (!target) return fail("Admin tapılmadı.", 404);
        if (target.role === "OWNER") return fail("Owner hesabı bu paneldən dəyişdirilə bilməz.", 403);
        const b = await request.json();
        const minecraftName = b.minecraftName ?? target.minecraft_name;
        const role = b.role ?? target.role;
        const permissions = b.permissions ?? JSON.parse(target.permissions || "[]");
        if (!["ADMIN", "MODERATOR"].includes(role) || !Array.isArray(permissions)) return fail("Rol və ya icazələr yanlışdır.");
        if (b.password && String(b.password).length < 12) return fail("Yeni şifrə ən azı 12 simvol olmalıdır.");
        if (b.password) {
          const c = await passwordHash(String(b.password));
          await env.DB.prepare("UPDATE admins SET minecraft_name=?, role=?, permissions=?, password_hash=?, password_salt=? WHERE id=?")
            .bind(minecraftName, role, JSON.stringify(permissions), c.hash, c.salt, id).run();
        } else {
          await env.DB.prepare("UPDATE admins SET minecraft_name=?, role=?, permissions=? WHERE id=?")
            .bind(minecraftName, role, JSON.stringify(permissions), id).run();
        }
        await audit(env.DB, user, "ADMIN_UPDATE", target.username);
        return json({ ok: true });
      }
      if (match && request.method === "DELETE") {
        if (user.role !== "OWNER") return fail("Admin silmək yalnız Owner üçün açıqdır.", 403);
        const id = Number(match[1]);
        const target = await env.DB.prepare("SELECT * FROM admins WHERE id=?").bind(id).first();
        if (!target) return fail("Admin tapılmadı.", 404);
        if (target.role === "OWNER") return fail("Owner hesabı silinə bilməz.", 403);
        await env.DB.prepare("DELETE FROM admins WHERE id=?").bind(id).run();
        await audit(env.DB, user, "ADMIN_DELETE", target.username);
        return json({ ok: true });
      }
      if (path === "/api/settings/theme" && request.method === "PUT") {
        if (!has(user, "theme.change")) return fail("Mövzunu dəyişmək icazən yoxdur.", 403);
        const body = await request.json();
        const allowed = [
          "classic", "new_year", "halloween", "novruz", "summer", "winter",
          "ramadan", "qurban", "christmas", "easter", "valentines",
          "azerbaijan_independence", "azerbaijan_victory", "azerbaijan_solidarity",
          "turkey_republic", "turkey_children", "turkey_youth"
        ];
        if (!allowed.includes(body.theme)) return fail("Bu tema mövcud deyil.");
        await env.DB.prepare("INSERT INTO settings (key, value, updated_by, updated_at) VALUES ('launcher_theme', ?, ?, ?) ON CONFLICT(key) DO UPDATE SET value=excluded.value, updated_by=excluded.updated_by, updated_at=excluded.updated_at")
          .bind(body.theme, user.username, Date.now()).run();
        await audit(env.DB, user, "THEME_CHANGE", body.theme);
        return json({ ok: true, theme: body.theme });
      }
      return fail("Endpoint tapılmadı.", 404);
    } catch (error) {
      return fail("Server xətası.", 500);
    }
  }
};