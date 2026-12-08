# Role Permissions

| Permission | Administrator | Doctor or clinician | Nurse | Healthcare assistant | Receptionist |
|---|---|---|---|---|---|
| Manage staff accounts | Yes | No | No | No | No |
| Register or update patient details | Yes | Yes | Yes | No | Yes |
| View patient contact details | Yes | Yes | Yes | Assigned patients | Yes |
| Manage appointments | Yes | Yes | Yes | No | Yes |
| View clinical records | Only if separately authorised | Yes | Yes | Limited assigned-care information | No |
| Create or update clinical records | No by default | Yes | Yes | Only permitted routine observations | No |
| View protected notes | No by default | Yes | Yes | No | No |
| View security audit information | Yes | No | No | No | No |

## Design rationale

Permissions follow the principle of least privilege. Each role receives access only to information and actions needed for its responsibilities. Reception staff can manage appropriate patient and appointment details but cannot view clinical records or protected notes. Administrative access does not automatically grant access to clinical content.

## Review note

These permissions are a prototype design. They should be checked against the apps workflows and adjusted before implementation.