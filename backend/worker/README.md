# Vexoria Admin API

Cloudflare Worker + D1 backend scaffold for the VexoriaLauncher admin panel.

## Features
- Owner is created once from encrypted Worker secrets `OWNER_USERNAME` and `OWNER_PASSWORD`.
- Passwords are stored as PBKDF2-SHA256 hashes (310,000 iterations), never as plaintext.
- 8-hour HMAC-signed sessions.
- Owner-only admin creation, editing, role/permission changes and deletion.
- Owner record cannot be edited or deleted through the API.
- Gemini API keys are encrypted with AES-GCM before storage in D1.
- Player AI chat is proxied through the Worker; the Gemini key is never sent to launcher clients.
- Audit log for administrative changes.

## Setup
1. Create a Cloudflare D1 database named `vexoria-admin`.
2. Run `schema.sql` against that D1 database.
3. Replace `database_id` in `wrangler.toml`.
4. Add encrypted Worker secrets:
   - `OWNER_PASSWORD`: set the initial Owner password privately in Cloudflare; do not commit it.
   - `JWT_SECRET`: long random secret (at least 32 random bytes).
   - `AI_ENCRYPTION_KEY`: base64-encoded 32 random bytes, used to encrypt the Gemini key at rest.
5. Deploy with Wrangler: `npx wrangler deploy`.

The Owner username is preconfigured as `45_abdullayefff0`. The first Owner password must be entered as a Cloudflare secret; it is intentionally not stored in this repository or APK.

## API
- `POST /api/admin/login` { username, password }
- `GET /api/admin/me` (Bearer token)
- `GET /api/admins` (Bearer token; admins.read permission)
- `POST /api/admins` (Owner only; create ADMIN/MODERATOR)
- `PATCH /api/admins/:id` (Owner only)
- `DELETE /api/admins/:id` (Owner only)
- `GET /api/admin/ai-key-status` (Owner only)
- `PUT /api/admin/ai-key` { apiKey } (Owner only; encrypted before saving)
- `POST /api/ai/chat` { message } (player AI chat; server-side Gemini request)

## Permission names
Suggested permissions: `admins.read`, `chat.announce`, `server.status`, `server.manage`.

## Player website accounts

The Worker now supports public player registration/login:
- `POST /api/player/register` with `minecraftName`, `discordName`, `username`, `password`.
- `POST /api/player/login` with `username`, `password`; returns a 30-day bearer token and profile.
- `GET /api/admin/players` (Owner only) lists player Minecraft names, Discord names, site usernames and registration dates. Passwords and password hashes are never returned.
- Passwords are PBKDF2-SHA256 hashes with per-account random salts.

The static website page is in `site/index.html`. It uses `https://api.vexoriamc.xyz` as its API origin. Before publishing the page, configure that hostname as a custom domain/route for this Worker in Cloudflare, or change the `API_BASE` constant in `site/index.html` to the actual Worker URL.

## Applying the database update

For an existing D1 database, apply the updated `schema.sql` using Wrangler or the Cloudflare dashboard. The added `players` table is created with `IF NOT EXISTS`, so it preserves existing admin and settings records.

## Publishing the website

Deploy the contents of the `site/` directory to Cloudflare Pages with `site` as the project root/output directory. Set the Worker API custom domain to `api.vexoriamc.xyz` and point `site.vexoriamc.xyz` to the Pages project. Do not put account records, passwords, API secrets, or D1 exports in GitHub.
