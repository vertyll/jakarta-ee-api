# Cross-site requests

Why a forged request from another site cannot act with the user's session. Three layers stand in its way: the
session cookie's `SameSite=Lax`, a CSRF token bound to the session, and `Sec-Fetch-Site`.

## The session cookie stays home

The session cookie is `SameSite=Lax`, so the browser leaves it off a request another site starts, except a top-level
navigation by `GET`, which changes nothing. `Lax` is defense in depth, not a defense on its own: an older browser
ignores it, and a sibling subdomain counts as the same site.

## The CSRF token

Every unsafe request (`POST`, `PUT`, `PATCH`, `DELETE`) that the session would authorize must carry the session's CSRF
token in the `X-XSRF-TOKEN` header, or it is refused before it reaches a resource:

```http
HTTP/1.1 403 Forbidden
Content-Type: application/problem+json

{"type":"about:blank","title":"Forbidden","status":403,"detail":"errors.auth.csrfTokenInvalid","instance":"/auth/logout","code":"errors.auth.csrfTokenInvalid"}
```

| Step            | What happens                                                                                                  |
|-----------------|---------------------------------------------------------------------------------------------------------------|
| Sign-in         | `BrowserSessions.establish` starts a new HTTP session holding the tokens and 32 fresh random bytes, base64url |
| Handing it over | the callback's redirect and `GET /auth/session` set the `XSRF-TOKEN` cookie to that value                     |
| Sending it back | the front end reads the cookie and copies it into `X-XSRF-TOKEN` on every unsafe request                      |
| Checking it     | `AuthenticationFilter` compares the header with the value in the HTTP session in constant time (`CsrfTokens`) |
| Signing out     | the HTTP session ends with its token, and the response sets `XSRF-TOKEN` with `Max-Age=0`                     |

The `XSRF-TOKEN` cookie is not `HttpOnly`, so the application's scripts can read it, and is otherwise like the
session cookie: `SameSite=Lax`, `Path=/`, no `Domain`, and `Secure` exactly when the session cookie is, which the
local settings turn off for plain HTTP (`session_cookie_secure=false`). It carries no `__Host-` prefix, so a front end
reads it by the same name everywhere.

Another site can make the browser send both cookies, but cannot read either, so it cannot fill in the header. The value
that counts is the one in the server-side session, not the cookie: a cookie planted by a sibling subdomain holds a
value the session never issued and is refused. Each sign-in issues a new token on a new HTTP session, so a token
learned before it is worthless after it. A session signed in before tokens were issued is given one by
`GET /auth/session`.

A request with `Authorization: Bearer` needs no token, as no browser adds that header to a forged request. Any other
scheme, such as `Basic`, spares nothing: the request is still authorized by the session cookie, and still needs the
token. `GET`, `HEAD` and `OPTIONS` change nothing and need none.

A front end on the API's own origin sends the header as Angular's `HttpClient` and Axios do by default, as they read
`XSRF-TOKEN` and write `X-XSRF-TOKEN`; the repository has no browser client of its own, and serves no OpenAPI page.

## `Sec-Fetch-Site`

`FetchMetadata` adds the last check: an unsafe request whose `Sec-Fetch-Site` is neither `same-origin` nor `none` is
not given the session's token, whatever else it carries, and a logout from another site is refused with `403`.
