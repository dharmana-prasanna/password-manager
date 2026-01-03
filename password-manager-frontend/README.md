# Password Manager Frontend

React + TypeScript frontend implementing zero-knowledge cryptography in the browser.

## Technology Stack

- React 18
- TypeScript 5
- Vite 5
- Web Crypto API
- IndexedDB (via idb)
- React Router

## Project Structure

```
src/
├── components/         # React components
│   ├── SignUp.tsx
│   ├── Login.tsx
│   └── VaultDashboard.tsx
├── contexts/          # React contexts
│   └── AuthContext.tsx
├── services/          # Business logic
│   ├── CryptoService.ts    # 2SKD, AES encryption
│   ├── SRPService.ts       # SRP protocol
│   ├── StorageService.ts   # IndexedDB management
│   └── AuthAPI.ts          # API client
├── types/             # TypeScript types
│   └── index.ts
├── App.tsx
└── main.tsx
```

## Development

```bash
# Install dependencies
npm install

# Start development server
npm run dev

# Build for production
npm run build

# Preview production build
npm run preview
```

## Security Features

- **Secret Key Storage**: Encrypted in IndexedDB with device-specific key
- **2SKD**: Two-Secret Key Derivation for MUK and SRP-X
- **SRP Client**: Browser implementation of SRP protocol
- **Web Crypto API**: All cryptography uses native browser APIs
- **Memory Management**: Sensitive data cleared after use
- **Content Security Policy**: Restrictive CSP headers

## Browser Requirements

- Modern browser with Web Crypto API support
- IndexedDB support
- BigInt support (for SRP calculations)

## Environment Variables

- `VITE_API_URL` - Backend API URL (default: /api)

## Build

```bash
# Production build
npm run build

# Docker build
docker build -t password-manager-frontend .
```

## Deployment

The built application is a static SPA that can be served by any web server. The included nginx configuration handles:
- SPA routing
- API proxying
- Security headers
- Static asset caching
