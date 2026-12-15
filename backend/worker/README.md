# Vexoria Admin API

Cloudflare Worker + D1 backend scaffold for the VexoriaLauncher admin panel.

## Features
- Owner is created once from encrypted Worker secrets `OWNER_USERNAME` and `OWNER_PASSWORD`.
- Passwords are stored as PBKDF2-SHA256 hashes (310,000 iterations), never as plaintext.
- 8-hour HMAC-signed sessions.
- Owner-only admin creation, editing, role/permission changes and deletion.
- Owner record cannot be edited or deleted through the API.
- Chat announcements are queued for the Velocity plugin to retrieve using `PLUGIN_SHARED_KEY`.
- Audit log for administrative changes.

## Setup
1. Create a Cloudflare D1 database named `vexoria-admin`.
2. Run `schema.sql` against that D1 database.
3. Replace `database_id` in `wrangler.toml`.
4. Add encrypted Worker secrets:
   - `OWNER_PASSWORD`: set the initial Owner password privately in Cloudflare; do not commit it.
   - `JWT_SECRET`: long random secret (at least 32 random bytes).
   - `PLUGIN_SHARED_KEY`: another long random secret shared only with the Velocity plugin.
5. Deploy with Wrangler: `npx wrangler deploy`.

The Owner username is preconfigured as `45_abdullayefff0`. The first Owner password must be entered as a Cloudflare secret; it is intentionally not stored in this repository or APK.

## API
- `POST /api/admin/login` { username, password }
- `GET /api/admin/me` (Bearer token)
- `GET /api/admins` (Bearer token; admins.read permission)
- `POST /api/admins` (Owner only; create ADMIN/MODERATOR)
- `PATCH /api/admins/:id` (Owner only)
- `DELETE /api/admins/:id` (Owner only)
- `POST /api/chat/announce` (chat.announce permission)
- `GET /api/plugin/announcements` (Velocity plugin key)

## Permission names
Suggested permissions: `admins.read`, `chat.announce`, `server.status`, `server.manage`.
