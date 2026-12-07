# admin-services: Crewline context

Read by the Crewline agents (https://github.com/mosip/mosip-labs/tree/develop/crewline) before they work on this repository. One folder per role:

- `development/` - build, test and coverage commands, CI, DB scripts, default approved paths
- `qa/` - API/UI test context, known issues, validator profile
- other roles (`product/`, `ui-ux/`, `devops/`, `security/`, ...) are added when the module has something to say

Verified at 60c9c46bee on 2026-12-07. Refresh with the `module-onboarding` task; every fact cites the file it came from. The repository's own guidance (AGENTS.md, CONTRIBUTING.md) wins.

This repository also holds the PMS code under `pms/` while it is consolidated into admin-services (#1384). `pms/.crewline/` is
the PMS context from its own onboarding (PMS API-test profile: `pms/.crewline/qa/profile.yaml`); this root context wins where they differ.
