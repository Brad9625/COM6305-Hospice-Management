# Release Plan

This plan divides development into five releases. Each release will be committed and tagged after its scope has been implemented and checked. The project history will reflect work completed from this point onward; it will not imply that these stages were completed earlier.

## Release 0: Requirements and Secure Design

This release records the project requirements, user roles and permissions, threat analysis, acceptance criteria, and release plan. It is ready when the design documents have been reviewed and the planned scope is clear enough to guide implementation.

## Release 1: Patient Registration and Basic Security

This release will implement patient profile creation, viewing, updating, and deletion, including identifiers, contact details, next-of-kin details, referral and admission dates, and assigned care teams. It will add input validation, local Room persistence, staff sign-in, and initial role checks. It is ready when valid fictional patient data can be saved and retrieved, invalid input is rejected clearly, and basic access restrictions have been checked.

## Release 2: Appointments and Core Security

This release will implement appointment or visit booking and management, including viewing, changing, and cancelling bookings. It will check for conflicting bookings and enforce role permissions for appointment actions. It is ready when the booking workflow and conflict behaviour have been exercised and access restrictions have been checked for each role.

## Release 3: Care Records and Advanced Functionality

This release will implement authorised clinical workflows for creating, viewing, and updating care records such as symptoms, observations, care notes, and care plans. It will connect records to the correct fictional patient and preserve them locally. It is ready when the care-record workflow works for authorised roles and is blocked for roles without permission.

## Release 4: Advanced Security and Assurance

This release will strengthen protection of sensitive records, key management, session handling, audit information, and any configured application-integrity or server controls. It will include security and functional testing, remediation of issues found, and a record of remaining limitations. It is ready when the selected controls have been checked, findings and fixes are documented, and the final build and demonstration are prepared.

## Evidence for each release

Each release will have dated Git commits, a GitHub release or tag, a short summary of completed changes, and relevant test or demonstration evidence. Any feature that is incomplete or not configured will be identified as a limitation rather than presented as complete.
