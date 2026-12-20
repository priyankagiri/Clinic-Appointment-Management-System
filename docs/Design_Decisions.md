# Design Decisions

- The application uses separate entity, service, utility, contract, constants, and exception packages to keep domain data separate from operations and validation.
- The contract package is named `contracts` because `interface` is a reserved Java keyword and cannot be used as a package identifier.
- `MedicalEntity` centralizes immutable identifiers and identity equality; `Person` adds validated mutable personal details. `Doctor` and `Patient` specialize `Person`.
- Generic `DataStore<T>` uses a `HashMap` for ID-based CRUD and returns `ArrayList` snapshots for safe iteration. Services expose domain-specific search and validation.
- Appointment booking is synchronized so concurrent requests cannot claim the same doctor's exact time slot. Cancelled appointments release their slots.
- Doctors use `Specialization`; visits use `AppointmentStatus`. Patient and appointment cloning create independent objects, including nested appointment people.
- Standard bills apply the configured 5% tax. `FollowUpBill` overrides bill generation to apply a 50% consultation-fee discount before tax. `BillSummary` is an immutable record.
- CSV files are the app's primary persistence format; Java object serialization is separately demonstrated with a package-restricted input filter. `--loadData` reads existing CSV rows, and normal exit saves current records.
- The bonus features implemented are CSV/file persistence and Java streams/lambda analytics. Other design patterns and AI recommendations remain optional extensions.
