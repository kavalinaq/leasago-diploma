# LaesaGo database design

Coursework §2.5.1 and figures 2.10–2.11 define 14 tables. This document uses the figures’ table names so each entry can be checked against the source. Entity primary keys and foreign keys are BIGINT. The diagrams generally use NUMERIC(12,2) for amounts, DATE for calendar dates and TIMESTAMP for event times.

## Accounts and catalogue

| Table | Key and relationships | Fields and behavior |
| --- | --- | --- |
| `Users` | PK `user_id`. Unique, required `msi_id`. Unique `identification_number`. | Name, date of birth, gender, citizenship, identity document details, registered and residential addresses, phone, email, avatar, role, block flag and creation time. Each account has **one role**. |
| `PropertyOffers` | PK `offer_id`. `seller_id` references Users. | Title, category, brand, model, description, price, image URL, active/inactive status and creation time. |
| `Favorites` | PK `favorite_id`. `user_id` and `offer_id` reference Users and PropertyOffers with cascading deletion. | Records when a user saved an offer. |
| `LeaseCalculations` | PK `calculation_id`. References user and offer. | Asset price, lease term, initial payment, estimated monthly payment, total cost and calculation time. Provides the user's calculation history. |

Figure 2.10 gives the stored role values as `Client` (default), `Manager`, `RiskManager`, `ContractSpecialist` and `Administration`. A client can publish their own offers and apply for leasing. A guest is an unauthenticated visitor.

## Applications, scoring and servicing

| Table | Key and relationships | Fields and behavior |
| --- | --- | --- |
| `LeaseApplications` | PK `application_id`. References applicant and offer. | Application number, term, initial payment, monthly income, monthly expenses, credit history, status and submission time. Status values are Submitted, UnderReview, DocumentsRequired, Scoring, Approved, Rejected and Completed. |
| `Documents` | PK `document_id`. References application. | File name, file URL, document type, upload time and review status (Uploaded, UnderReview, Accepted or Rejected). |
| `ApplicationComments` | PK `comment_id`. References application and author in Users. | Staff comment text and creation time. |
| `ScoringResults` | PK `result_id`. References application. Figure 2.10 also shows an evaluator FK; see below. | Score NUMERIC(6,2), risk level (Low, Medium or High), risk factors, recommendation and creation time. Section 2.6 requires staff to use scoring as decision support. |
| `LeaseContracts` | PK `contract_id`. References application. Unique contract number. | Term, initial payment, monthly payment, total cost, start and end dates, and status (Active, Completed or Terminated). |
| `Payments` | PK `payment_id`. References contract. | One row per scheduled payment holds the due date, amount due, amount paid, payment time, penalty amount and status (Pending, Paid, PartiallyPaid or Overdue). Amount paid and penalty default to zero. |

## Chats and notifications

| Table | Key and relationships | Fields and behavior |
| --- | --- | --- |
| `Chats` | PK `chat_id`. | Conversation type (ClientManager or SellerBuyer) and creation time. |
| `ChatMembers` | `chat_id` and `user_id` reference Chats and Users. | Join time. This table represents the many-to-many membership relationship. |
| `Messages` | PK `message_id`. References chat and sender in Users. | Message content, send time and deletion flag. |
| `Notifications` | PK `notification_id`. References recipient in Users. | Title, message, type, creation time and read flag. The four types are ApplicationStatusChanged, DocumentsRequested, PaymentDue and PaymentOverdue. |

## PostgreSQL mapping of the diagrams

- Figure 2.11 types `LeaseCalculations.monthly_payment` as TEXT. Figure 2.10 uses NUMERIC(12,2) for the corresponding contract amount.
- Figure 2.10 requires `Payments.paid_at` even though a newly scheduled payment can be Pending with zero paid. The coursework gives no timestamp convention for that state.
- Figure 2.10 labels a BIGINT foreign key in ScoringResults `evaluated_at` and separately lists `created_at` as a timestamp. The migration keeps this spelling and references the evaluator in Users.
- Section 2.1 requires staff-change logging, and §3.2 describes chat attachments. The database diagrams do not specify how those features persist their data. Keep those requirements visible when designing their respective features.

The [V1 migration](../backend/src/main/resources/db/migration/V1__create_coursework_schema.sql) preserves mixed-case table names and PostgreSQL enum values. Inserts supply BIGINT IDs. The [V2 migration](../backend/src/main/resources/db/migration/V2__allocate_workflow_ids.sql) creates `workflow_id_seq` above existing IDs for offers, favorites, applications and staff comments. The coursework leaves `ChatMembers` without a primary key.

Figure 2.10 contains an invalid spelling of VARCHAR for msi_id and leaves the contract status field unnamed. V1 uses VARCHAR(100) and names the field status. It enforces the diagram’s one-to-one application–contract relationship with a unique application_id. The offer image column retains the spelling image_utr shown in figure 2.11.
