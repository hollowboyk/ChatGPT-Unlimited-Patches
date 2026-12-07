# GitHub Packages authentication for CI

The Morphe Patches Gradle plugin is distributed through GitHub Packages. The repository workflow now accepts a dedicated read-only package token through GitHub Actions secrets.

## One-time repository setup

1. On GitHub, open **Settings → Secrets and variables → Actions** for this repository.
2. Select **New repository secret**.
3. Create `MORPHE_GPR_TOKEN` with a GitHub personal access token (classic) that has only the `read:packages` scope.
4. If needed, create `MORPHE_GPR_USER` with the GitHub username that owns the token. If omitted, the workflow uses the triggering GitHub actor.
5. Re-run the **Build Morphe patches** workflow on branch `dev`.

The token is consumed only as an environment variable by Gradle. Do not paste it into source files, commit it, place it in workflow logs, or share it in chat.

## Why this is needed

The plugin is hosted in the MorpheApp GitHub Packages registry, which is a different repository/package owner from this project. The automatically provided `GITHUB_TOKEN` may not have permission to read that external package. The dedicated token must be authorized to read the package.

## Local builds

For a local build, put credentials in the user's Gradle properties file (not this repository):

```properties
gpr.user=YOUR_GITHUB_USERNAME
gpr.key=YOUR_READ_PACKAGES_TOKEN
```

The project settings prefer Gradle properties, then `MORPHE_GPR_USER` / `MORPHE_GPR_TOKEN`, and finally the workflow's `GITHUB_ACTOR` / `GITHUB_TOKEN` fallback.
