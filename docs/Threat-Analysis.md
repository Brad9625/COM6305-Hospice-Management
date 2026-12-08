# Threat Analysis

## Scope and assumptions

This analysis covers the Android hospice-management coursework prototype. It assumes that all patient and staff records used during development and demonstration are fictional or anonymised. The first version will store data locally using Room. Any server or cloud connection will be treated as optional until it is configured and tested.

The controls below are design plans. Their effectiveness must be checked during implementation and testing.

## Assets to protect

The main assets are patient identifiers and contact details, next-of-kin information, appointment details, clinical records, staff credentials and sessions, encryption keys, and security audit information. The application source code and configuration are also assets because they may contain settings needed to connect to external services.

## Threats and planned controls

| Threat | Possible impact | Planned control | Residual risk |
|---|---|---|---|
| A staff member accesses records outside their role | Confidential patient or clinical information could be viewed or changed without a work-related need. | Apply role-based access checks to screens and actions. Follow least privilege and test each role against the permissions table. | A prototype sign-in system may not provide production-grade identity verification. |
| A phone is lost or accessed by another person | Locally stored patient or clinical information could be exposed. | Minimise stored sensitive data, encrypt protected records, manage encryption keys with Android Keystore, and review backup settings. | A compromised or unlocked device may still expose information available to the signed-in user. |
| Credentials or session tokens are exposed | Another person could impersonate a staff user. | Do not store passwords in plain text or include credentials and tokens in logs. Clear the local session on sign-out. If a server is used, protect tokens and define expiry behaviour. | The local coursework authentication approach may not be suitable for real staff accounts. |
| Invalid or malicious input is submitted | Incorrect records, application errors, or unintended database behaviour could result. | Validate input before saving, use parameterised database operations, and show clear validation errors. | Validation cannot prevent every device-level or database-level attack. |
| Sensitive details appear in logs or backups | Patient details or protected notes could be copied outside the app. | Avoid logging patient data, passwords, keys, or tokens. Review Android backup rules and test what the app includes in backups. | Device backups and diagnostic tools may behave differently across Android versions. |
| Data is sent to an insecure or incorrectly authorised service | Data could be intercepted or accepted by a service that should not have access. | Use HTTPS for any configured connection. Enforce authorisation on the server as well as in the app; do not trust the client alone to decide access. | Until a real service is configured and tested, synchronisation must be described as incomplete. |
| Local audit information is altered or deleted | Security events may no longer provide a reliable account of activity. | Record relevant security events and restrict access to audit views. Document that local audit data can be changed by someone with sufficient device access. | Stronger audit assurance would require protected server-side logging. |

## Risk priorities

Unauthorised access to clinical records, device loss, and exposure of credentials are treated as high-priority risks because they could disclose sensitive information. Invalid input, accidental logging, insecure synchronisation, and altered audit information also require testing and documented mitigations.

## Review and testing

The threat analysis will be reviewed as features are implemented. Testing should check role restrictions, invalid input handling, local data protection, logs, backups, and any configured network communication. The final evaluation will record issues found, changes made, and risks that remain.