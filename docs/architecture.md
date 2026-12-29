# Architecture

## Modules

The application is one WAR deployed on Open Liberty: a modular monolith of two modules, `auth` and `user`, each a
hexagon in Gradle subprojects of its own, assembled by `app`. Each subproject's folder bears its name, such as
`modules/auth/auth-domain`.

| Module          | Subprojects                                                                | Holds                                                                               |
|-----------------|----------------------------------------------------------------------------|-------------------------------------------------------------------------------------|
| `auth`          | `auth-contracts`, `auth-domain`, `auth-application`, `auth-infrastructure` | sign-in through Keycloak, the browser's session, token verification and access      |
| `user`          | `user-domain`, `user-application`, `user-infrastructure`                   | the accounts mirrored from Keycloak, in MongoDB, and `GET /users/me`                |
| `app`           | —                                                                          | the JAX-RS application, the health check, the legal pages and Liberty's setup       |
| `common`        | —                                                                          | the RFC 9457 problem document and the exception mappers that produce it             |
| `session-store` | —                                                                          | the Redisson name mapper that prefixes session keys; loaded by Liberty, not the WAR |

`session-store` is separate because Liberty's session cache loads it from a shared library next to Redisson, outside the
application's class loader.

## Inside a module

| Layer            | Holds                                                                                    |
|------------------|------------------------------------------------------------------------------------------|
| `domain`         | the model and its rules, such as `Identity`, `AuthSession` or `UserAccount`; plain Java  |
| `application`    | the use cases behind inbound ports, and the outbound ports they need; plain Java         |
| `infrastructure` | the adapters: JAX-RS resources and filters, Keycloak, Redis, MongoDB, and the CDI wiring |

Dependencies point inwards: `infrastructure` implements the ports of `application`, which uses `domain`. The domain and
the application carry no CDI annotation; each module's `infrastructure.config` package produces its service, so the
container wires adapters to ports and nothing else names a concrete adapter.

## Between modules

`user` depends on `auth`, never the reverse, and only on `auth-contracts`: the person signed in (`SignedInPerson`, read
from the request as `SignedInPrincipal`) and the port a module implements to hear of a sign-in (`SignedInAccounts`). At
every sign-in the `auth` application calls that port, and `user`'s adapter `SignedInUsers` turns it into its own use
case, mirroring the account.

The Gradle dependencies make anything else fail to compile, and `ModuleBoundariesTest` in `app` checks with ArchUnit
that the modules form no cycle, that `user` uses no more of `auth` than its contracts, and that no domain or application
imports an adapter or a framework.

## Routes

The resources are `AuthResource` (`/auth`, in `auth`), `UserResource` (`/users`, in `user`) and `HealthResource`
(`/health`, in `app`). `LegalResource` in `app` serves the legal pages from
`modules/app/src/main/webapp/WEB-INF/legal`, as the API takes every path from the root (`HelloApplication`) and leaves
none to the container's static files.

The API is described by OpenAPI from the MicroProfile annotations on the resources. Nothing of it runs in the server:
`ApiDescriptionTest` writes the description to `modules/app/build/openapi/openapi.json`, and CI lints it with Spectral
by the rules in `config/spectral/ruleset.yaml`, most of which follow the Zalando guidelines. By hand, after the tests:

```bash
npx --yes @stoplight/spectral-cli@6.17.1 lint modules/app/build/openapi/openapi.json --ruleset config/spectral/ruleset.yaml --fail-severity warn
```

The endpoints keep to one shape:

- The paths stand at the root, without a version or an `/api` prefix; the address the API is served at belongs to the
  deployment.
- Fields and parameters are in `snake_case`, which JSON-B makes of the names in the code (`SnakeCaseJson` in `common`),
  and so are the names of rejected fields.
- An answer of 2 KB or more is compressed, which the `compression` of the endpoint in `server.xml` does.
- An identifier is a string in JSON.

## Access is declared on the resource

`RoleAuthorizationFilter` reads the standard annotations on the method, then on the class: `@PermitAll` lets anyone
in, `@DenyAll` nobody, and `@RolesAllowed` the listed realm roles. A resource with none of them requires a signed-in
caller, so a new endpoint is closed until it says otherwise. A refusal is `401` without a caller and `403` with the
wrong roles.

## Accounts mirror Keycloak

Keycloak owns the person: credentials, email, name and realm roles. The `users` collection in MongoDB holds a copy,
unique by Keycloak identifier, by email and by username, rewritten at every sign-in and on every `GET /users/me`. The
unique indexes are named `uk_users_<field>` (`uk_users_keycloak_id`, `uk_users_email`, `uk_users_username`);
`MongoUserRepository` creates them when it starts, after dropping an index an earlier release created on the same field
under MongoDB's own name, such as `email_1`, since MongoDB allows one index on the same keys. A write is acknowledged
once a majority of the replica set holds it, UUIDs are stored in the standard binary subtype, and connecting, choosing
a server and reading a reply each have a timeout (`MongoProducer`).

## Errors

Every refusal is an RFC 9457 problem document carrying a message key: [Error responses](mechanisms/error-responses.md).
