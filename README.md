# kcsocial

A minimal, working reference for **social login with Keycloak in Spring Boot** — Google, GitHub, or any
OIDC provider — without wiring provider-specific OAuth flows into your own application code.

Built for and presented as a talk session at the **Nigeria Java User Group (Naija JUG)**.

📺 **[Watch the talk →](https://youtu.be/xmoLFOuSV9Y)**

---

## Why this exists

Adding "Sign in with Google" to a Spring Boot service is a routine requirement, but the documentation
for doing it *through Keycloak* is scattered across version-specific blog posts and admin-console
screenshots. It's easy to lose a day to trial and error.

This repository is the smallest complete thing that works: Keycloak brokers the social provider, your
service does nothing but validate the resulting token.

## How it works

The important idea is that **your application never talks to Google**.

```
Browser ──▶ Keycloak ──▶ Google / GitHub / any OIDC provider
              │
              │ issues a signed JWT
              ▼
        Spring Boot API  (validates signature via Keycloak's JWKS)
```

Keycloak acts as an *identity broker*. It owns the redirect dance, the client secrets, and the provider
quirks. Your Spring Boot service is a plain **OAuth2 resource server**: it receives a bearer token,
fetches Keycloak's public keys once, and verifies the signature. Adding a second social provider later
is a change in the Keycloak console — not a code change and not a redeploy.

## Stack

| | |
|---|---|
| Java | 21 |
| Spring Boot | 3.5.5 |
| Keycloak | 26.3.3 |
| Database | PostgreSQL 15 (Keycloak's own storage) |
| Realm | `naijajug` |

## Running it

**Prerequisites:** JDK 21 and Docker.

```bash
git clone https://github.com/ojov/kcsocial.git
cd kcsocial
./mvnw spring-boot:run
```

`spring-boot-docker-compose` is on the classpath, so Boot starts `compose.yaml` (Keycloak + Postgres)
automatically. If you'd rather manage the containers yourself, run `docker compose up -d` first.

| Service | URL |
|---|---|
| Spring Boot API | http://localhost:8080 |
| Keycloak admin console | http://localhost:8088 |

Dev admin credentials are `admin` / `admin`, set in `compose.yaml`. They are for local development only.

## Configuring Keycloak

The application expects a realm named `naijajug`. In the admin console:

1. **Create the realm** — name it `naijajug` so it matches `application.yml`.
2. **Add an identity provider** — *Identity providers* → Google (or GitHub, or any OIDC provider) →
   paste in the client ID and secret you obtained from that provider's developer console.
3. **Set the redirect URI** — copy the redirect URI Keycloak displays and register it with the provider.
   Mismatches here are the single most common source of failure.
4. **Create a client** for whatever will actually log users in — your SPA or mobile app — and enable the
   standard authorization code flow.

To add another provider later, repeat step 2. Nothing in this repository changes.

## Endpoints

| Method | Path | Access |
|---|---|---|
| `GET` | `/public/hello` | Open — no token required |
| `GET` | `/user/profile` | Any authenticated user; returns the `name` and `email` claims |
| `GET` | `/admin/dashboard` | Any authenticated user; returns the token's `roles` claim |

Try the open endpoint first to confirm the service is up:

```bash
curl http://localhost:8080/public/hello
```

Then call a protected one with a token obtained from Keycloak:

```bash
curl -H "Authorization: Bearer $TOKEN" http://localhost:8080/user/profile
```

> **Note:** `/admin/dashboard` is named for the role-based access it is *intended* to demonstrate, but
> as written it only requires authentication — it reads roles from the JWT rather than enforcing them.
> `@EnableMethodSecurity` is already active, so adding `@PreAuthorize("hasRole('admin')")` is the
> natural next step, and a useful exercise if you're following along with the talk.

## Layout

```
src/main/java/com/ojo/kcsocial/
├── KcsocialApplication.java   Entry point
├── SecurityConfig.java        Resource server + JWT decoder
└── Controller.java            Public, authenticated, and role-reading endpoints

src/main/resources/
└── application.yml            Issuer and JWKS configuration

compose.yaml                   Keycloak 26.3.3 + PostgreSQL 15
```

## License

Shared as teaching material — read it, copy it, adapt it.
