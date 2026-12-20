# Design Decisions

- The application uses separate entity, service, utility, contract, and exception packages to keep domain data separate from operations and validation.
- The contract package is named `contracts` because `interface` is a reserved Java keyword and cannot be used as a package identifier.
- Doctor and patient records are held in concurrent maps for fast ID lookup. Appointment booking is synchronized so concurrent requests cannot claim the same doctor's slot.
- Appointment times use `LocalDateTime` and must be in the future. A doctor can have only one active appointment at an exact date and time; cancelled appointments release that slot.
- Bills are calculated from the doctor's consultation fee and cannot be created for cancelled appointments.
- Data is in-memory by design. Restarting the process clears registrations and appointments; persistence and authentication are not implemented.
