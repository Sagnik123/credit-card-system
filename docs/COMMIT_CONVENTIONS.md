# Commit Message Conventions

This document defines the commit message conventions for the Credit Card API Gateway project, following the [Conventional Commits](https://www.conventionalcommits.org/) specification.

## Format

```
<type>(<scope>): <subject>

<body>

<footer>
```

## Type

The type must be one of the following:

### `feat`
A new feature
```
feat(gateway): add circuit breaker for downstream services
feat(auth): implement OAuth2 client credentials flow
```

### `fix`
A bug fix
```
fix(health): resolve health check returning DOWN status
fix(rate-limit): fix Redis connection timeout issue
```

### `docs`
Documentation only changes
```
docs(readme): update installation instructions
docs(api): add API endpoint documentation
```

### `style`
Changes that do not affect the meaning of the code (white-space, formatting, missing semi-colons, etc.)
```
style: format code according to Google Java Style Guide
style(config): fix indentation in application.yml
```

### `refactor`
A code change that neither fixes a bug nor adds a feature
```
refactor(filter): extract common authentication logic
refactor(config): simplify JWT decoder configuration
```

### `perf`
A code change that improves performance
```
perf(gateway): optimize route matching algorithm
perf(redis): improve connection pooling configuration
```

### `test`
Adding missing tests or correcting existing tests
```
test(auth): add unit tests for JWT validation
test(gateway): add integration tests for routing
```

### `chore`
Changes to the build process or auxiliary tools and libraries
```
chore(deps): update Spring Boot to 3.2.1
chore(ci): add GitHub Actions workflow
chore(maven): update plugin versions
```

### `ci`
Changes to CI configuration files and scripts
```
ci: add automated testing workflow
ci: configure code coverage reporting
```

### `build`
Changes that affect the build system or external dependencies
```
build: update Maven wrapper version
build: add Docker build configuration
```

## Scope

The scope is optional and should be the area of the codebase affected:

- `gateway` - Spring Cloud Gateway configuration
- `auth` - Authentication and authorization
- `security` - Security configuration
- `rate-limit` - Rate limiting features
- `health` - Health check endpoints
- `config` - Configuration files
- `filter` - Gateway filters
- `docs` - Documentation
- `deps` - Dependencies

**Examples:**
```
feat(gateway): add new route for payment service
fix(auth): resolve JWT token expiration issue
refactor(rate-limit): improve Redis connection handling
```

## Subject

The subject contains a concise description of the change:

- Use imperative, present tense: "change" not "changed" nor "changes"
- Don't capitalize the first letter
- No period (.) at the end
- Maximum 72 characters

**Good:**
```
feat(gateway): add circuit breaker pattern
fix(health): resolve DOWN status issue
```

**Bad:**
```
feat(gateway): Added circuit breaker pattern
fix(health): Resolves DOWN status issue.
feat(gateway): add circuit breaker pattern with Hystrix fallback mechanism and timeout configuration
```

## Body (Optional)

The body should include:

- Motivation for the change
- What changed vs. what was before
- Reference to related issues

Separate the body from the subject with a blank line.

**Example:**
```
feat(gateway): add request validation filter

Add JSON schema validation filter to validate incoming requests
before routing to downstream services. This prevents invalid
requests from reaching backend services and improves error handling.

Closes #123
```

## Footer (Optional)

The footer should contain:

- Breaking changes (prefixed with `BREAKING CHANGE:`)
- References to issues (e.g., `Closes #123`, `Fixes #456`)

**Example:**
```
feat(api): change authentication mechanism

BREAKING CHANGE: JWT validation now requires issuer-uri configuration.
Previous jwk-set-uri only approach is no longer supported.

Closes #789
Fixes #456
```

## Examples

### Simple Feature
```
feat(gateway): add request rate limiting per merchant
```

### Bug Fix with Issue Reference
```
fix(health): resolve health check DOWN status

The health endpoint was returning DOWN due to Redis connection
failures. Disabled Redis health indicator and made it optional
to prevent false negatives.

Fixes #42
```

### Breaking Change
```
feat(security): migrate to Spring Security 6.0

BREAKING CHANGE: Configuration method names have changed.
Update security config to use new DSL format.

Migration guide: docs/migration/security-6.0.md
```

### Refactoring
```
refactor(filter): extract common JWT validation logic

Extract JWT validation logic from individual filters into
a shared utility class to reduce code duplication and improve
maintainability.
```

### Documentation
```
docs(readme): add deployment instructions

Add comprehensive deployment guide including Docker setup,
environment variables, and production considerations.
```

### Chore
```
chore(deps): update Spring Boot to 3.2.1

Update Spring Boot from 3.2.0 to 3.2.1 for security patches
and bug fixes.
```

## Multiple Commits in One PR

When a PR contains multiple logical changes, use separate commits:

```
feat(gateway): add circuit breaker configuration
feat(gateway): implement fallback mechanism
test(gateway): add circuit breaker integration tests
docs(gateway): update circuit breaker documentation
```

## Commit Message Validation

Consider using Git hooks or CI checks to enforce these conventions:

```bash
# Install commit-msg hook (optional)
npm install -g @commitlint/cli @commitlint/config-conventional
# or use pre-commit hooks
```

## Benefits

- **Automated changelog generation**: Tools can parse commit messages
- **Better code review**: Clear understanding of changes
- **Easier debugging**: Can quickly identify when bugs were introduced
- **Professional workflow**: Industry-standard approach
- **Semantic versioning**: Automatic version bumping based on commit types

## Resources

- [Conventional Commits Specification](https://www.conventionalcommits.org/)
- [Angular Commit Message Guidelines](https://github.com/angular/angular/blob/main/CONTRIBUTING.md#commit)
- [Semantic Versioning](https://semver.org/)
