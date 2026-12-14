# Auth and roles

## Roles

`UserRole` has four values:

| Role | Shell | Landing route |
| --- | --- | --- |
| `CUSTOMER` | Customer shell | Home |
| `WORKER` | Worker shell | Worker dashboard |
| `AGENCY` | Agency shell | Agency dashboard |
| `SUPPLIER` | Supplier shell | Supplier dashboard |

## Session

`AuthSession` carries the access token, user id, name, phone, role and the
role-specific metadata (category, location, experience). `MainActivity` chooses
the shell from `state.activeRolePreference`.

Sign-in uses Supabase GoTrue through `SupabaseAuthClient`. The metadata key
`role` maps to `worker`, `agency` or `supplier`; anything else is treated as a
customer.

## Registration

`RegisterRoleScreen` has three tabs: Worker, Agency, Supplier.

- Worker and Agency registration can create a real Supabase account when an
  email and password are supplied.
- Supplier registration currently creates a **local** supplier row and a local
  supplier session so the workspace is usable on-device. There is no password
  account yet.

## Supplier auth status

The native supplier session is a stub:

- the supplier row id doubles as `AuthSession.userId`;
- no password is stored, so signing out cannot be followed by a password sign-in;
- the supplier row is not linked to an `auth.users` record.

The web parity prompt defines the real contract: a Supabase account with
`role = supplier` and `suppliers.owner_user_id = auth.uid()`. Once that ships,
replace the local stub with the shared auth flow and remove the stub comment in
`AppViewModel.registerSupplierAccount`.

## Rules

- Never store passwords or service-role keys on the device.
- Treat the publishable Supabase key as public; RLS is the security boundary.
- A role must never be able to open another role's workspace.
