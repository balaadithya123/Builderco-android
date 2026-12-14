# Contributing

## Before you start

- Read [`docs/architecture.md`](docs/architecture.md) to see where code belongs.
- Check open issues and pull requests to avoid duplicate work.
- Use the project's existing components and theme; do not introduce a parallel
  design system.

## Branches

- `main` is protected. Never push to it directly.
- One branch per task: `task/<short-name>`.
- Keep the branch focused; split unrelated fixes into separate pull requests.

## Commits

Use a short imperative subject, optionally with a scope:

```text
feat(supplier): add catalogue price editing
fix(worker): show rate range when min equals max
docs: add release checklist
test(location): cover 60 km radius fallback
```

Keep commits small and reviewable. Do not commit generated build output,
keystores, `.env` files or local configuration.

## Code style

- Kotlin: follow the surrounding file; four-space indent; explicit imports.
- Put pure rules in `data/domain` and keep them free of Android/network code.
- Compose: keep state inside the screen; hoist only what must be shared.
- Add KDoc only where the reason is not obvious.
- Keep user-visible strings in `ui/i18n` and update every language pack.

## Tests

```powershell
.\gradlew.bat testDebugUnitTest
.\gradlew.bat assembleDebug
```

- Add or update unit tests for logic changes.
- For UI changes, include device screenshots or a short screen recording in the
  pull request.
- State clearly if something was not run.

## Pull request checklist

- [ ] Branch is `task/<short-name>` and up to date with `main`.
- [ ] `testDebugUnitTest` passes.
- [ ] `assembleDebug` passes.
- [ ] No secrets, keystores or local paths in the diff.
- [ ] Documentation updated for behaviour changes.
- [ ] Screenshots attached for UI changes.
- [ ] `CHANGELOG.md` updated for user-visible changes.

## Review

- One approval is required before merge.
- Merge with a squash commit unless the branch contains meaningful separate
  commits.
- Delete the task branch after merge.

## Security

Read [`SECURITY.md`](SECURITY.md). Never paste tokens, customer data or private
keys into issues, pull requests or chat.
