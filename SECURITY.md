# Security policy

## Reporting

Do not open a public issue for a security problem. Report it privately to the
repository owner with:

- affected version or commit;
- reproduction steps;
- impact and any suggested fix.

Do not include live tokens, customer data or private keys in the report.

## Secrets

Never commit:

- `.env` files or API keys;
- Supabase service-role keys;
- keystores, `*.jks`, `*.keystore`;
- `local.properties`;
- customer data or production dumps.

The Android app may hold only the Supabase **publishable** key and user access
tokens. Service-role operations must go through the Builderco API.

## Security model

- RLS is the security boundary for direct Supabase access.
- `job_records` and `worker_rates` have no client policies; use the API.
- `home_items` is per-user and requires the user token.
- Supplier access is expected to be scoped by
  `suppliers.owner_user_id = auth.uid()`; until that ships, supplier data is
  device-local.
- Never trust an id supplied by the client for authorization.

## Dependencies

- Review new dependencies before adding them.
- Keep Gradle, the Android Gradle Plugin and Compose libraries on supported
  versions.
- Do not downgrade security-related libraries without a documented reason.
