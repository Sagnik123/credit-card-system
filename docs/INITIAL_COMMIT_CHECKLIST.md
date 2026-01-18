# Initial Commit Checklist

Use this checklist before making your initial commit to ensure the repository is properly set up.

## Pre-Commit Checks

### ✅ Code Quality
- [ ] Code compiles without errors
- [ ] All tests pass (if applicable)
- [ ] No hardcoded secrets, passwords, or API keys
- [ ] Sensitive configuration files are excluded (use `.gitignore`)
- [ ] No commented-out code that shouldn't be there

### ✅ Configuration Files

#### `.gitignore`
- [ ] Created and includes Java/Maven patterns
- [ ] Excludes `target/` directory
- [ ] Excludes IDE-specific files (`.idea/`, `.vscode/`, etc.)
- [ ] Excludes log files (`*.log`)
- [ ] Excludes compiled files (`*.class`, `*.jar`)
- [ ] Excludes environment-specific configs (`.env`, `application-local.yml`)

#### `pom.xml`
- [ ] Includes project metadata (name, description, version)
- [ ] All dependencies are properly defined
- [ ] Version numbers are consistent
- [ ] SCM information is configured (optional, see below)

#### `README.md`
- [ ] Contains project description
- [ ] Includes setup/installation instructions
- [ ] Documents build and run commands
- [ ] Includes API endpoint documentation
- [ ] Mentions required environment variables
- [ ] Includes links to relevant documentation

### ✅ Documentation

- [ ] `README.md` is complete and accurate
- [ ] `BOOTSTRAP.md` or equivalent setup guide exists
- [ ] API documentation is included (if applicable)
- [ ] Architecture or design decisions documented
- [ ] Git strategy documented (if not using default)
- [ ] Commit conventions documented

### ✅ Security

- [ ] No secrets in code or configuration files
- [ ] `.gitignore` excludes sensitive files
- [ ] Environment variables used for secrets
- [ ] Default passwords changed (if any)
- [ ] Security best practices documented

### ✅ Project Structure

- [ ] Source code is organized properly
- [ ] Resources (config files, schemas) are in correct locations
- [ ] Test directories exist (if applicable)
- [ ] Documentation is in appropriate folders
- [ ] Build artifacts are excluded

### ✅ License

- [ ] License file is included (`LICENSE` or `LICENSE.txt`)
- [ ] License type is appropriate for your use case
- [ ] Copyright information is included (if applicable)

## Files to Include in Initial Commit

### Core Files
- [x] `pom.xml` - Maven configuration
- [x] `README.md` - Project documentation
- [x] `BOOTSTRAP.md` - Setup guide (if exists)
- [ ] `.gitignore` - Git ignore patterns
- [ ] `LICENSE` - License file (recommended)

### Source Code
- [x] `src/main/java/` - All Java source files
- [x] `src/main/resources/` - Configuration and resource files
  - [x] `application.yml` - Main configuration
  - [x] `application-prod.yml` - Production profile
  - [x] `logback-spring.xml` - Logging configuration
  - [x] `schemas/` - JSON schemas
- [ ] `src/test/` - Test files (if exists)

### Documentation
- [ ] `docs/` - Additional documentation
  - [ ] `GIT_STRATEGY.md` - Branch strategy
  - [ ] `COMMIT_CONVENTIONS.md` - Commit message guidelines
  - [ ] `INITIAL_COMMIT_CHECKLIST.md` - This file

### Configuration
- [ ] `.editorconfig` - Editor configuration (optional)
- [ ] `.gitattributes` - Git attributes (optional)

## Files to EXCLUDE (should be in .gitignore)

### Build Artifacts
- [ ] `target/` - Maven build output
- [ ] `*.jar`, `*.war`, `*.class` - Compiled files

### IDE Files
- [ ] `.idea/` - IntelliJ IDEA
- [ ] `.vscode/` - VS Code
- [ ] `.eclipse/` - Eclipse
- [ ] `*.iml`, `*.ipr`, `*.iws` - IntelliJ files

### Logs and Temporary Files
- [ ] `*.log` - Log files
- [ ] `*.tmp`, `*.temp` - Temporary files
- [ ] `.DS_Store` - macOS system files

### Sensitive Data
- [ ] `application-local.yml` - Local configuration
- [ ] `.env` - Environment variables
- [ ] `*.pem`, `*.key` - Private keys

## Git Repository Setup

### GitHub Repository
- [ ] Repository created on GitHub (e.g., `Sagnik123/credit-card-system`)
- [ ] Repository is private or public (as appropriate)
- [ ] Description is set on GitHub
- [ ] Topics/tags are added (e.g., `java`, `spring-boot`, `api-gateway`)

### Local Git Setup
```bash
# Initialize Git (if not already done)
git init

# Add remote repository
git remote add origin https://github.com/Sagnik123/credit-card-system.git

# Verify remote
git remote -v
```

### SCM Configuration in pom.xml (Optional)
Add to `pom.xml` if you want Maven to recognize Git info:

```xml
<scm>
    <connection>scm:git:git://github.com/Sagnik123/credit-card-system.git</connection>
    <developerConnection>scm:git:ssh://github.com:Sagnik123/credit-card-system.git</developerConnection>
    <url>https://github.com/Sagnik123/credit-card-system</url>
</scm>
```

### Developer Information (Optional)
Add to `pom.xml`:

```xml
<developers>
    <developer>
        <id>Sagnik123</id>
        <name>Your Name</name>
        <email>your.email@example.com</email>
        <url>https://github.com/Sagnik123</url>
    </developer>
</developers>
```

## Initial Commit Commands

Once all checks are complete:

```bash
# Stage all files
git add .

# Verify what will be committed
git status

# Create initial commit
git commit -m "chore: initial project setup

- Add Spring Cloud Gateway API gateway implementation
- Configure OAuth2/JWT authentication
- Add rate limiting with Redis
- Include health check endpoints
- Add comprehensive documentation"

# Push to main branch
git branch -M main
git push -u origin main
```

## Post-Commit Tasks

### Repository Settings
- [ ] Enable branch protection for `main` branch
- [ ] Configure branch protection rules
- [ ] Set up branch strategy (if using GitHub Flow or Git Flow)
- [ ] Add repository description and topics
- [ ] Enable GitHub Actions (if applicable)
- [ ] Configure issues and project boards (if applicable)

### Documentation Links
- [ ] Update README with GitHub repository link
- [ ] Add badges (build status, version, etc.) to README
- [ ] Link to documentation in repository description

### Collaboration
- [ ] Add collaborators (if applicable)
- [ ] Set up code review process
- [ ] Document contribution guidelines

## Verification

After initial commit, verify:

```bash
# Check commit history
git log --oneline

# Verify remote is set correctly
git remote -v

# Check current branch
git branch

# Verify all files are tracked correctly
git ls-files
```

## Common Issues to Avoid

1. **Don't commit build artifacts**: Ensure `target/` is in `.gitignore`
2. **Don't commit secrets**: Double-check for passwords, API keys, tokens
3. **Don't commit IDE files**: Add IDE-specific patterns to `.gitignore`
4. **Don't commit large binary files**: Use Git LFS if necessary
5. **Don't skip the `.gitignore`**: This is critical for clean repository

## Need Help?

If you're unsure about any item:
- Check similar open-source projects on GitHub
- Review GitHub's documentation on best practices
- Consult your team's coding standards (if applicable)
