# Release Plan

The assessment requires Release 0 and four subsequent releases (Releases 0–4). This project includes Release 5 as an additional release for remaining staff and visit workflows. Each release will be committed and tagged after its scope has been implemented and checked. The project history will reflect work completed from this point onward; it will not imply that these stages were completed earlier.

## Release 0: Requirements and Secure Design

This release records the project requirements, user roles and permissions, threat analysis, acceptance criteria, and release plan. It is ready when the design documents have been reviewed and the planned scope is clear enough to guide implementation.

## Release 1: Patient Registration and Basic Security

This release will implement patient profile creation, viewing, updating, and deletion, including identifiers, contact details, next-of-kin details, referral and admission dates, and assigned care teams. It will add input validation, local Room persistence, staff sign-in, and initial role checks. It is ready when valid fictional patient data can be saved and retrieved, invalid input is rejected clearly, and basic access restrictions have been checked.

## Release 2: Appointments and Core Security

This release will implement appointment or visit booking and management, including viewing, changing, and cancelling bookings. It will check for conflicting bookings and enforce role permissions for appointment actions. It is ready when the booking workflow and conflict behaviour have been exercised and access restrictions have been checked for each role.

## Release 3: Care Records and Advanced Functionality

This release will implement authorised clinical workflows for creating, viewing, and updating care records such as symptoms, observations, care notes, and care plans. It will connect records to the correct fictional patient and preserve them locally. It is ready when the care-record workflow works for authorised roles and is blocked for roles without permission.

## Release 4: Advanced Security and Assurance

This release added encryption for clinical records and uses Android Keystore to protect the encryption key. The app signs staff out after it has been in the background for two minutes, and app data is excluded from backups. Existing care records stayed available after the database update.

The build succeeded. I checked that the clinical record data was encrypted, the timeout worked, and the Receptionist could not access clinical records. The app does not have a tamper-resistant audit trail, server sign-in, or app-integrity checks. Patient and appointment details are not encrypted. These limits are documented.

## Release 5: Staff and Visit Management

This extra release will add the staff and visit features that are still missing. The administrator will be able to add, view, edit, and deactivate staff accounts. Each account will have a staff ID, username or email, role, active status, and dates showing when it was added and last updated. The app will use the account’s role and status to decide what the user can access.

Staff will also be able to link an appointment to a clinician and record when the visit has taken place. This release is ready when the staff details are validated, only the administrator can manage accounts, inactive accounts are blocked, and a fictional visit can be saved and viewed. The sample accounts use fixed credentials for this local coursework demonstration and are not production authentication.

## Evidence for each release

Each release will have dated Git commits, a GitHub release or tag, a short summary of completed changes, and relevant test or demonstration evidence. Any feature that is incomplete or not configured will be identified as a limitation rather than presented as complete.

