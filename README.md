# login-authentication-boilerplate

A Spring Boot application that supports **several logins per account** on standard Spring Security classes, without a custom `UserDetails` implementation.

The account is identified by a UUID stored in the standard `users.username` column. Logins (for example, email addresses) live in a separate `logins` table and are resolved to the account UUID at sign-in. Adding, removing or changing a login never changes the account key.

Related project: [auth-server-boilerplate](https://github.com/java-backend-architecture/auth-server-boilerplate) applies the same model to a separate authorization server (Spring Authorization Server), where the account UUID becomes the `sub` claim of the issued tokens.

The reasoning and trade-offs are described in the article [*Spring Security: Multiple Logins per Account Without a Custom UserDetails Implementation*](https://dmitrii-russu.github.io/posts/spring-security-multiple-logins-per-account/).

## The idea

Nothing in Spring's JDBC user model requires `username` to be a login typed by a person. So the account UUID is stored there, and the logins move to their own table:

```
users(username = account UUID, password, enabled)
authorities(username -> users, authority)
logins(login, user_id -> users.username)
```

Only one small component is custom: the `loginUserDetailsService` bridge in [`SecurityConfig`](src/main/java/dev/dmitriirussu/securitybase/support/SecurityConfig.java). It looks up the account by the login a user enters and delegates to the standard `JdbcUserDetailsManager`. Everything else works as usual.

| Component | Responsibility |
|---|---|
| `JdbcUserDetailsManager` | Stores users, passwords and authorities; creates accounts and changes passwords |
| `loginUserDetailsService` (bridge) | Finds the account UUID by the entered login |
| `DaoAuthenticationProvider` | Verifies the password, using the bridge |
| PostgreSQL | Uniqueness of logins, referential integrity |
| Account UUID | Stable identity of the account: principal name and, later, token `sub` |

Logins are normalized (`strip()` and `toLowerCase(Locale.ROOT)`) before every write and lookup. The `CHECK` constraint on `logins` is only a safety net for writes that bypass the code.

## Features

| Endpoint | Description |
|---|---|
| `GET`, `POST /login` | Sign in with any of the account's logins |
| `GET`, `POST /register` | Create an account: a UUID key plus the first login, in one transaction |
| `GET /` | Profile: account UUID, roles, logins |
| `GET`, `POST /logins/add` | Add a login to the account |
| `POST /logins/delete` | Remove a login; the last login cannot be removed |
| `GET`, `POST /password` | Change the password through the standard manager |
| `POST /logout` | Sign out (Spring Security default) |

## Stack

- Java 25
- Spring Boot 4.0.10 (Spring Security 7, Spring MVC, Spring JDBC with `JdbcClient`)
- PostgreSQL, with an embedded PostgreSQL ([zonky](https://github.com/zonkyio/embedded-postgres)) on the classpath
- [JTE](https://jte.gg/) templates with Bootstrap 5
- Lombok
- Maven

## Run

```bash
mvn spring-boot:run
```

Then open <http://localhost:8080>. The schema and demo data are loaded on startup from `schema.sql` and `data.sql`.

### Demo accounts

Fixed UUIDs make account ids predictable in tests and demos. The `{noop}` passwords are for the demo only.

| Account UUID | Logins | Password | Role |
|---|---|---|---|
| `11111111-1111-1111-1111-111111111111` | `a@gmail.com`, `a.alt@gmail.com` | `123` | `ROLE_USER` |
| `22222222-2222-2222-2222-222222222222` | `b@gmail.com` | `456` | `ROLE_ADMIN` |

Signing in with either login of the first account produces the same account.

## Tests

```bash
mvn test
```

The tests run against a real PostgreSQL, not mocks.

| Test | What it checks |
|---|---|
| `AccountKeyTest` | Registration creates an account keyed by a UUID in the standard tables; every login of an account signs in as the same account; adding and removing logins never changes the account key; the last login cannot be removed; the password belongs to the account, not to a login; the sign-in page matches the contract form login expects; the profile page shows the account key and offers removal only when there are several logins |
| `RegistrationAtomicityTest` | A failed registration (duplicate login) rolls back the `users` and `authorities` rows, so no account is left without a login |
| `LoginRemovalConcurrencyTest` | Concurrent removals cannot leave an account without logins |

## Project layout

```
src/main/java/dev/dmitriirussu/securitybase
  application/            services: registration, account logins, password change
    form/                 request forms
    result/               result enums returned by the services
    support/Logins.java   login normalization
  presentation/           MVC controllers
  support/SecurityConfig  security configuration and the login bridge
src/main/jte              JTE templates
src/main/resources        schema.sql, data.sql, application.yml
src/test/java             tests
```

## Trade-offs

- An extra query at sign-in: login, then UUID, then user.
- `getName()` returns the UUID, so the display name is loaded separately (for example, from `logins`).
- Registration writes to `users`, `authorities` and `logins` in one transaction.
- Login normalization is the application's responsibility.
- Removing a login does not revoke sessions or tokens that have already been issued: they are bound to the account, not to the login.
