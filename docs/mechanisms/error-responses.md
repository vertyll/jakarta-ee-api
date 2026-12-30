# Error responses

What the API answers when it refuses a request, and how a client turns that into text.

Every refusal is an RFC 9457 problem document (`application/problem+json`, `common/problem`), and none carries a
sentence a person reads:

| Field    | Holds                                                                                                                 |
|----------|-----------------------------------------------------------------------------------------------------------------------|
| `type`   | the address of the problem's description in [Problems](../problems.md), or `about:blank` where the status says it all |
| `title`  | the heading of that description, or the status's reason phrase                                                        |
| `status` | the HTTP status                                                                                                       |
| `code`   | a message key, e.g. `errors.auth.csrfTokenInvalid`                                                                    |
| `args`   | the arguments of that key, in order                                                                                   |
| `errors` | in a validation error, the message keys of each invalid field                                                         |

There is no `detail`, as the text is the client's to render, and no `instance`, as `X-Flow-ID` names the request.
`ProblemDescriptionsTest` fails when a message key has no description.

| Refusal                         | `code`                                                                   |
|---------------------------------|--------------------------------------------------------------------------|
| a business exception            | the key of the `BaseBusinessException` subclass                          |
| no caller, or the wrong roles   | `errors.auth.authenticationRequired`, `errors.auth.accessDenied`         |
| a change without the CSRF token | `errors.auth.csrfTokenInvalid`                                           |
| a bean validation failure       | `errors.validation.failed`; each field gets its constraint's message key |
| an error JAX-RS raises itself   | `errors.status.{status}`                                                 |
| anything unexpected             | `errors.unexpected`, without internals                                   |

The server keeps no translation catalog: the client maps `code` and `args` to text in its own language.

## The id of a request

Every response, a refusal included, returns the id its request was followed by in `X-Flow-ID`, and every line logged for
the request has it, so whoever reports a fault can say which request it was. The id is the one the caller sent, if it is
1 to 128 letters, digits and `/`, `+`, `_`, `-` or `=`, and a new UUID otherwise. `FlowIdFilter`, a servlet
filter, takes it before every JAX-RS one, and the pattern in `logback.xml` prints it.
