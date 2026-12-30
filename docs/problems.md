# Problems

The kinds of problem the API answers with. The `type` of a problem document (RFC 9457) is the address of its section
here, its `title` is the heading, and its `code` is the key of the text a client shows: [Error
responses](mechanisms/error-responses.md).

A refusal that says no more than its status, such as a path that leads nowhere or a missing permission, has no
section: its type is `about:blank`, and the status says it all.

An address here is part of the API: a heading is never changed once released.

## Auth csrf token invalid

**Status 403**, code `errors.auth.csrfTokenInvalid`. The request changes something, came with a session cookie and
lacks the token that proves its page sent it. Send the CSRF token of the session in its header.

## Auth identity provider unavailable

**Status 503**, code `errors.auth.identityProviderUnavailable`. Keycloak cannot be reached. Send the same request
later.

## Auth session expired

**Status 401**, code `errors.auth.sessionExpired`. The session cannot be prolonged any more. Sign in again.

## Auth sign in rejected

**Status 401**, code `errors.auth.signInRejected`. Keycloak refused to finish the sign-in, for example because it was
started too long ago. Start the sign-in again.

## Auth token invalid

**Status 401**, code `errors.auth.tokenInvalid`. The access token is malformed, expired or meant for another
application. Get a new one from Keycloak.

## Validation failed

**Status 400**, code `errors.validation.failed`. Fields of the request are not valid; `errors` names each with the
keys of its texts. Correct those fields and send the request again.
