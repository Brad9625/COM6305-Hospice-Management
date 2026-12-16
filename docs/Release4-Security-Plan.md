# Release 4: Advanced Security and Assurance

## Scope

Release 4 will strengthen the protection of the local coursework prototype and record what remains outside its scope. Demonstrations use fictional data only; the application is not suitable for real patient information.

## Planned controls

- Encrypt clinical record text at rest with authenticated encryption and protect the encryption key using Android Keystore.
- Sign out after the app has remained in the background for two minutes; return to the sign-in screen and clear unsaved clinical-record form state.
- Exclude the local database and sensitive application data from Android cloud backup and device transfer.
- Keep security event information free of patient details, credentials, and encryption keys.
- Review role checks and validation; record the manual checks performed, issues fixed, and remaining limitations.

## Prototype limitations to report

- Sign-in uses offline sample accounts whose credentials are included in the application. It demonstrates role-based navigation, not real identity verification or production authentication.
- A tamper-resistant security audit trail is not implemented; local event data would be alterable by someone with control of the device.
- No server, remote authorisation, or production monitoring is configured.
- Encryption covers the four clinical note fields (symptoms, observations, care notes, and care plan). Patient profiles and appointment data remain unencrypted in Room.

## Completion evidence

Record the build outcome and manual checks for encrypted clinical-record storage, record retrieval after restart, inactivity sign-out, backup configuration, role restrictions, and absence of sensitive details in logs. Document any failed checks and remaining limitations before creating the Release 4 tag.


## Implementation and check results

The selected Release 4 controls are implemented in the staged project and were manually checked:

- **Build and database migration:** Assemble Project succeeded. After updating the installed app, the existing fictional care record remained visible.
- **Clinical note encryption:** Database Inspector showed the `symptoms`, `observations`, `careNotes`, and `carePlan` fields stored as `enc1:` ciphertext. The app displayed the note after the migration.
- **Session handling:** Returning to the backgrounded app after two minutes required signing in again.
- **Role restriction:** The Receptionist account did not show a clinical-record option.
- **Backup and logging review:** Android backup is disabled and database/app data are excluded by the backup rules. A source review found no `Log.*` or `println` calls in the app source; Logcat was not separately audited.

## Remaining limitations

The offline sample passwords are included in the app and demonstrate role navigation only. Patient profile and appointment fields remain unencrypted. The application has no server-side authorisation or tamper-resistant audit trail, and loss of the Android Keystore key would make encrypted clinical notes unrecoverable. The app remains a coursework prototype for fictional data only.
