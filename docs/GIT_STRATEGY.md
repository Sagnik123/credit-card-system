# Git Branch Strategy

This document outlines the branching strategy for the Credit Card API Gateway project.

## Branch Structure

### Main Branches

#### `main` (Production-ready)
- **Purpose**: Production-ready code that has been tested and approved
- **Protection**: Protected branch - requires pull request review before merging
- **Deployment**: Automatically deployed to production environments
- **Merging**: Only from `develop` branch via release branches

#### `develop` (Integration)
- **Purpose**: Integration branch for features and bug fixes
- **Protection**: Protected branch - requires pull request review
- **Deployment**: Deployed to development/staging environments
- **Merging**: From `feature/*`, `bugfix/*`, and `hotfix/*` branches

### Supporting Branches

#### `feature/*` (Feature Development)
- **Naming Convention**: `feature/JIRA-123-short-description` or `feature/add-rate-limiting-ui`
- **Purpose**: New features or enhancements
- **Base Branch**: `develop`
- **Merge Back**: To `develop` when complete
- **Lifetime**: Deleted after merge

**Examples:**
- `feature/add-circuit-breaker`
- `feature/implement-redis-cluster`
- `feature/enhance-logging`

#### `bugfix/*` (Bug Fixes)
- **Naming Convention**: `bugfix/JIRA-456-fix-health-check` or `bugfix/fix-memory-leak`
- **Purpose**: Bug fixes for issues in `develop` branch
- **Base Branch**: `develop`
- **Merge Back**: To `develop` when complete
- **Lifetime**: Deleted after merge

**Examples:**
- `bugfix/fix-jwt-validation-error`
- `bugfix/resolve-redis-connection-timeout`

#### `hotfix/*` (Critical Production Fixes)
- **Naming Convention**: `hotfix/CRITICAL-789-security-patch` or `hotfix/fix-payment-timeout`
- **Purpose**: Critical fixes that need immediate deployment to production
- **Base Branch**: `main`
- **Merge Back**: To both `main` and `develop`
- **Lifetime**: Deleted after merge

**Examples:**
- `hotfix/fix-authentication-bypass`
- `hotfix/resolve-downtime-issue`

#### `release/*` (Release Preparation)
- **Naming Convention**: `release/v1.0.0` or `release/1.2.3`
- **Purpose**: Prepare for a new production release
- **Base Branch**: `develop`
- **Merge Back**: To both `main` (tagged) and `develop`
- **Lifetime**: Deleted after merge

**Examples:**
- `release/v1.1.0`
- `release/v2.0.0`

## Workflow Examples

### Feature Development
```bash
# Create feature branch from develop
git checkout develop
git pull origin develop
git checkout -b feature/add-new-endpoint

# Work on feature and commit
git add .
git commit -m "feat: add new payment endpoint"

# Push and create PR
git push origin feature/add-new-endpoint
# Create Pull Request: feature/add-new-endpoint → develop
```

### Bug Fix
```bash
# Create bugfix branch from develop
git checkout develop
git pull origin develop
git checkout -b bugfix/fix-null-pointer

# Fix and commit
git add .
git commit -m "fix: resolve null pointer in authentication filter"

# Push and create PR
git push origin bugfix/fix-null-pointer
# Create Pull Request: bugfix/fix-null-pointer → develop
```

### Hotfix
```bash
# Create hotfix branch from main
git checkout main
git pull origin main
git checkout -b hotfix/critical-security-patch

# Fix and commit
git add .
git commit -m "fix: patch critical security vulnerability"

# Push and create PRs
git push origin hotfix/critical-security-patch
# Create Pull Request 1: hotfix/critical-security-patch → main
# Create Pull Request 2: hotfix/critical-security-patch → develop
```

### Release
```bash
# Create release branch from develop
git checkout develop
git pull origin develop
git checkout -b release/v1.1.0

# Update version numbers, changelog, etc.
# Commit changes
git add .
git commit -m "chore: bump version to 1.1.0"

# Merge to main and tag
git checkout main
git merge --no-ff release/v1.1.0
git tag -a v1.1.0 -m "Release version 1.1.0"
git push origin main --tags

# Merge back to develop
git checkout develop
git merge --no-ff release/v1.1.0
git push origin develop
```

## Branch Protection Rules

### Main Branch
- Require pull request reviews (minimum 1 approver)
- Require status checks to pass
- Require branches to be up to date before merging
- Include administrators

### Develop Branch
- Require pull request reviews (minimum 1 approver)
- Require status checks to pass

## Best Practices

1. **Keep branches small**: One feature/bugfix per branch
2. **Regular updates**: Rebase frequently with base branch to avoid conflicts
3. **Clear naming**: Use descriptive branch names following conventions
4. **Clean history**: Squash commits when merging to maintain clean history
5. **Delete merged branches**: Remove feature/bugfix branches after merge
6. **Never force push to main/develop**: Protect production branches
