# Security Policy

## Supported versions

Security fixes are applied to the current development branch. Older APKs may not receive fixes; users should update only from this repository's verified releases and review the release notes.

## Reporting a vulnerability

Please do not disclose exploitable vulnerabilities in public issues, discussions or pull requests.

Preferred channel: use GitHub's **Security** tab and choose **Report a vulnerability** to create a private vulnerability report (if private vulnerability reporting is enabled for this repository).

If that option is unavailable, contact the maintainer at **gikoko611@gmail.com** with the subject `GI-CODE security report`. Include:
- affected version or commit;
- affected component and Android version/device, if relevant;
- concise reproduction steps and impact;
- proof-of-concept only when safe and necessary.

Do not include real API keys, passwords, personal data or other users' private information. Allow reasonable time for triage and a fix before public disclosure. The maintainer will acknowledge reports as soon as practical; no fixed response-time SLA is currently offered.

## Security expectations

- Never commit provider API keys, signing keys, keystores or credentials.
- Treat model output, remote skill files, workspace files and external API responses as untrusted input.
- Keep Android permissions scoped to the feature that needs them.
- Require explicit user confirmation for destructive or externally visible actions.
