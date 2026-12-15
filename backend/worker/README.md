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
