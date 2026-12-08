# Requirements

## Purpose and scope
This project will produce an Android application to help hospice staff manage fictional patient information, appointments or visits, and care records. It will use fake data only. The application is an Assignment submission and is not intended for use with real patients or as a production clinical system. The project will focus on patient and staff management, role-based access, appointment scheduling, and secure handling of care information. It will use Kotlin and Jetpack Compose, with Room for local data storage. Any cloud or server connection will be investigated and its limitations documented.

## User roles
Administrator:
The administrator manages staff accounts and has access to appropriate administrative functions.

Doctor/Clinician:
A doctor or clinician can view relevant patient information and create or update clinical records.

Nurse:
A nurse can view relevant patient information and create or update clinical observations.

Healthcare Assistant:
A healthcare assistant can view information needed for assigned care tasks, with limited access to sensitive clinical records.

Receptionist:
A receptionist can manage appropriate patient contact and appointment tasks but cannot access clinical notes.

Access will be limited to what each role needs. the final permissions will be in a role-permissions table

## Functional requirements
### FR-01: Patient profiles
the app allows authorised staff to create, view, update and remove patient profiles. A profile needs to support an identifier, contact details, next-of-kin details, referral and admission dates, and an assigned care team.

### FR-02: Staff accounts
The application supports staff accounts with a unique identifier, username or email, assigned role, account status, and relevant audit timestamps. An administrator can also identify an account’s role and whether it is active.

### FR-03: Authentication and role permissions
The application will authenticate staff and restrict screens and actions according to their role. A receptionist cannot open a clinical-record screen, while an authorised clinician can.

### FR-04: Appointments and visits
The application will let authorised staff book, view, change, and cancel appointments or visits. It will check for conflicting bookings where appropriate. A booking that overlaps an existing booking for the same resource is rejected or clearly flagged.

### FR-05: Care records
The application will allow authorised clinical staff to create, view, and update care records such as symptoms, observations, care notes, and care plans. Authorised users can save a fictional care entry and retrieve it for the correct patient.

### FR-06: Input validation and local storage
The application will validate user input and store appropriate application data locally using Room. Valid data remains available after the app is closed and reopened. Invalid data is not saved.

### FR-07: Protection of sensitive data
The application will protect sensitive records using encryption and suitable key management. It will avoid exposing passwords, tokens, or patient details in logs. Stored protected notes are not readable as plain text, and unauthorised roles cannot access them through the app.

### FR-08: Cloud or server investigation
The project will investigate an appropriate cloud service, database, authentication service, or API for possible integration. The report describes the option investigated, its suitability, and any prototype limitations.

## Security and quality requirements
The app uses least privilege access where each role only receives the access needed for their tasks. the Interface provides clear validation and access denied messages. Sensitive local information uses encryption with keys which are managed securely through Android.

the app needs to be maintainable with its functionality organised into understandable areas. testing should cover normal use, invalid inputs, role restrictions and the relevant security behaviour.

only FICTIONAL and anonymised data will be used during the development and demonstration.

## Acceptance criteria
### Staff access
The staff can sign in using the prototype authentication approach and see role-appropriate functions

### Patient profiles
An authorised user can add a valid fictional patient profile and retrieve it after restarting the app.

### Validation and appointment conflicts
Invalid profile and appointments are rejected with understandable feedback. Appointment conflicts are detected or clearly reported.

### Care records
Clinical records can be created and viewed only by authorised roles.

### Data protection
Protected information is stored using the chosen encryption approach and is not exposed in ordinary logs.

### Testing and evaluation
The main workflows have been checked, and test findings, fixes, and remaining limitations are documented.

## Assumptions and constraints
this app is an educational prototype and not a production healthcare system. all demonstrations data will be either fictional or anonymous.

the 1st version will prioritise local Android functionality and room persistence.

Role permissions and security choices will be documented and reviewed as the application develops.