# Configuration files for local setup

The config server (native mode) serves the files in this folder, mounted at `/mosip-config`. admin-service and keymanager load their configuration from it with profiles `default,local`.

Local values are not here: admin-service keeps them in its own `admin-service/src/main/resources/application-local.properties` (see "admin-service" below); keymanager's are in `../keymanager/keymanager-local.properties`, which the config server also serves (mounted at `/keymanager-config`).

## Naming convention

| Pattern | Meaning | Edit? |
|---|---|---|
| `<name>-default.properties` | Verbatim copy from the `mosip-config` repo: the configuration every environment starts from | No |
| Other files (`identity-mapping.json`, `applicanttype.mvel`) | Verbatim copies from `mosip-config`, fetched by the app at runtime | No |

`<name>` is the config name a service asks for (`admin`, `kernel`, `application`, `keymanager`). The suffix is the Spring profile: `default` for the shared files.

## Files

| File | Type | Used by | Contents |
|---|---|---|---|
| `application-default.properties` | copy | admin-service, keymanager | Settings shared by all MOSIP services |
| `kernel-default.properties` | copy | admin-service, keymanager | Kernel settings (DB, keymanager, auth, roles) |
| `admin-default.properties` | copy | admin-service | admin-service settings |
| `identity-mapping.json` | copy | admin-service | Identity field mapping (`mosip.admin.identityMappingJson`) |
| `applicanttype.mvel` | copy | admin-service | Applicant type rules (`mosip.kernel.applicantType.mvel.file`) |

There is no `keymanager-default.properties`: keymanager reads `kernel-default` and `application-default`, and its overlay on top.

## Override order

### admin-service

admin-service (`spring.cloud.config.name=application,kernel,admin`) imports the config server with `spring.config.import` and sets `spring.cloud.config.override-none=true` in its `application-local.properties`, so its local values win over the files served from here. Highest first:

1. `-D` options and environment variables
2. `application-local.properties` in the app (`local` profile)
3. `admin-default.properties`
4. `kernel-default.properties`
5. `application-default.properties`

### keymanager

keymanager (`spring.cloud.config.name=keymanager,kernel`) loads the files for each config name under both profiles. A file under the `local` profile beats every `default` file; config server values also win over `-D` options. Highest first:

1. `keymanager-local.properties` (from `../keymanager/`)
2. `kernel-default.properties`
3. `application-default.properties`

To see the files the config server serves, highest priority first:

```bash
curl -s http://localhost:51200/config/keymanager,kernel/default,local | python3 -m json.tool | grep '"name"'
```

## Making a change

A service reads its configuration only when it starts, so after editing restart that service. The config server itself needs no restart: it re-reads the files on every request.

| You edited | Restart | How (from `local-dev-setup/`) |
|---|---|---|
| admin-service `application-local.properties` | admin-service, which runs on the host | IDE: stop and run again. Jar: Ctrl+C, `./run-local-stack.sh build`, then `run` (the file is packaged in the jar) |
| `keymanager-local.properties` | the keymanager container | `docker compose -f deps/docker-compose.yml restart keymanager`, then `./run-local-stack.sh status` until keymanager is `healthy` |
| a `*-default` file or other copy (refresh only) | both | Both rows above |

Steps:

1. Put the key in the local file of the service that needs it: admin-service's `application-local.properties` or `keymanager-local.properties`.
2. For keymanager, check that the config server serves it: `curl -s http://localhost:51200/config/keymanager,kernel/default,local | grep <key>`
3. Restart that service as shown in the table.
4. Run `./run-local-stack.sh smoke`; every line should be `[ OK ]`.

## Rules

- Never edit the `*-default` files or the other copied files. A local value goes in admin-service's `application-local.properties` or in `keymanager-local.properties`, even when it replaces a value from a `-default` file.
- Do not add `-local` files here (`admin-local`, `kernel-local`, `application-local`, `keymanager-local`). `kernel-local` and `application-local` would apply to every service that reads `kernel` or `application`.
- Local files hold only values for a developer machine: localhost addresses, the local DB, and placeholders for secrets. Never real secrets or `{cipher}` values.

## Refreshing the copies

1. Replace the `*-default.properties` files, `identity-mapping.json` and `applicanttype.mvel` with the current versions from the `mosip-config` repo, unchanged.
2. Check whether anything needs to be added to the local files: a service that stops with `Could not resolve placeholder` needs that key in its local file.
3. Restart admin-service and the keymanager container (see "Making a change"), then run `./run-local-stack.sh smoke` and the API test rig.
