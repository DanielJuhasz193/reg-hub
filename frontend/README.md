# RegHub Frontend

React 19 + TypeScript SPA for the RegHub multi-tenant member registration platform.

## Features

- **Organization management** — register your org, invite staff, manage roles
- **Registration links** — generate shareable links and QR codes for athlete self-registration
- **Dashboard** — paginated submission history with success/error breakdown
- **Bilingual** — English and Hungarian, switchable at runtime
- **JWT-aware** — handles three session types (`AUTHENTICATED`, `FIRST_LOGIN`, `REGISTRATION`)

## Tech Stack

| Concern | Library |
|---------|---------|
| Framework | React 19 |
| Build | Vite 6 |
| Language | TypeScript 5.8 |
| Routing | React Router v7 |
| Styling | Tailwind CSS v4 |
| Icons | Lucide React |
| Animations | Motion (Framer Motion) |
| i18n | Custom context (`translations.ts`, EN + HU) |
| HTTP | `src/lib/api.ts` — typed wrappers over native `fetch` |
| State | React Context API |
| Testing | Vitest + Testing Library |

## Local Development

**Prerequisites:** Node.js 20+, a running RegHub backend on port 8080.

```bash
# Install dependencies
npm install

# Start dev server (proxies /api/v1/ → http://localhost:8080/v1/)
npm run dev

# Type-check
npx tsc --noEmit

# Run tests
npm test

# Production build
npm run build
```

## Project Structure

```
src/
├── App.tsx                    # Routes + ErrorBoundary
├── translations.ts            # EN/HU strings
├── types/api.ts               # TypeScript interfaces for all API responses
├── lib/
│   ├── api.ts                 # Typed API functions + ApiError class
│   └── utils.ts               # cn(), formatDate(), getTokenExpiry()
├── context/
│   ├── AuthContext.tsx         # Token, user/org state, authFetch
│   └── LanguageContext.tsx     # t(), language, setLanguage
├── components/
│   ├── ErrorBoundary.tsx       # Class component — catches render errors
│   ├── AppLayout.tsx           # Sidebar nav for authenticated pages
│   └── ui/                    # Button, Card, ConfirmModal, Input, Modal, Pagination
└── pages/                     # One file per route
```

## Routes

| Path | Component | Access |
|------|-----------|--------|
| `/` | LandingPage | Public — org registration |
| `/login` | LoginPage | Public |
| `/setup-password` | SetupPasswordPage | Public — FIRST_LOGIN token |
| `/register` | AthleteRegistration | Public — REGISTRATION token via `?token=` |
| `/dashboard` | Dashboard | Authenticated |
| `/invitations` | InvitationManagement | Authenticated |
| `/users` | UserManagement | Authenticated (Admin sees add/delete) |
