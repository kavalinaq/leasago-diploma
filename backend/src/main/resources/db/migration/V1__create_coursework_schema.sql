CREATE TYPE user_role AS ENUM ('Client', 'Manager', 'RiskManager', 'ContractSpecialist', 'Administration');
CREATE TYPE offer_status AS ENUM ('active', 'inactive');
CREATE TYPE application_status AS ENUM ('Submitted', 'UnderReview', 'DocumentsRequired', 'Scoring', 'Approved', 'Rejected', 'Completed');
CREATE TYPE document_status AS ENUM ('Uploaded', 'UnderReview', 'Accepted', 'Rejected');
CREATE TYPE risk_level AS ENUM ('Low', 'Medium', 'High');
CREATE TYPE contract_status AS ENUM ('Active', 'Completed', 'Terminated');
CREATE TYPE payment_status AS ENUM ('Pending', 'Paid', 'PartiallyPaid', 'Overdue');
CREATE TYPE chat_type AS ENUM ('ClientManager', 'SellerBuyer');
CREATE TYPE notification_type AS ENUM ('ApplicationStatusChanged', 'DocumentsRequested', 'PaymentDue', 'PaymentOverdue');

CREATE TABLE "Users" (
    user_id bigint PRIMARY KEY,
    msi_id varchar(100) UNIQUE NOT NULL,
    last_name varchar(100) NOT NULL,
    first_name varchar(100) NOT NULL,
    middle_name varchar(100) NOT NULL,
    date_of_birth date NOT NULL,
    gender varchar(20),
    citizenship varchar(80),
    identification_number varchar(50) UNIQUE,
    document_type varchar(50),
    document_series varchar(30),
    document_number varchar(50),
    document_issue_date date,
    document_expiry_date date,
    issuing_authority varchar(255),
    registration_address text,
    residential_address text,
    phone varchar(30),
    email varchar(255),
    avatar_url varchar(500),
    role user_role DEFAULT 'Client',
    is_blocked boolean DEFAULT false,
    created_at timestamp NOT NULL
);

CREATE TABLE "PropertyOffers" (
    offer_id bigint PRIMARY KEY,
    seller_id bigint REFERENCES "Users" (user_id),
    title varchar(255) NOT NULL,
    category varchar(100),
    brand varchar(100),
    model varchar(100),
    description text,
    price numeric(12,2) NOT NULL,
    image_utr varchar(500),
    status offer_status DEFAULT 'active',
    created_at timestamp NOT NULL
);

CREATE TABLE "Favorites" (
    favorite_id bigint PRIMARY KEY,
    user_id bigint REFERENCES "Users" (user_id) ON DELETE CASCADE,
    offer_id bigint REFERENCES "PropertyOffers" (offer_id) ON DELETE CASCADE,
    added_at timestamp NOT NULL
);

CREATE TABLE "LeaseCalculations" (
    calculation_id bigint PRIMARY KEY,
    user_id bigint REFERENCES "Users" (user_id),
    offer_id bigint REFERENCES "PropertyOffers" (offer_id),
    object_price numeric(12,2) NOT NULL,
    lease_term integer NOT NULL,
    initial_payment numeric(12,2) NOT NULL,
    monthly_payment text,
    total_cost numeric(12,2) NOT NULL,
    calculated_at timestamp NOT NULL
);

CREATE TABLE "LeaseApplications" (
    application_id bigint PRIMARY KEY,
    user_id bigint REFERENCES "Users" (user_id),
    offer_id bigint REFERENCES "PropertyOffers" (offer_id),
    application_number varchar(100),
    lease_term integer,
    initial_payment numeric(12,2),
    monthly_income numeric(12,2),
    monthly_expenses numeric(12,2),
    credit_history text,
    status application_status DEFAULT 'Submitted',
    submitted_at timestamp NOT NULL
);

CREATE TABLE "Documents" (
    document_id bigint PRIMARY KEY,
    application_id bigint REFERENCES "LeaseApplications" (application_id),
    file_name varchar(255),
    file_url varchar(500) NOT NULL,
    document_type varchar(100),
    uploaded_at timestamp NOT NULL,
    status document_status DEFAULT 'Uploaded'
);

CREATE TABLE "ApplicationComments" (
    comment_id bigint PRIMARY KEY,
    application_id bigint REFERENCES "LeaseApplications" (application_id),
    author_id bigint REFERENCES "Users" (user_id),
    text text NOT NULL,
    created_at timestamp NOT NULL
);

CREATE TABLE "ScoringResults" (
    result_id bigint PRIMARY KEY,
    application_id bigint REFERENCES "LeaseApplications" (application_id),
    score numeric(6,2),
    risk_level risk_level DEFAULT 'Low',
    risk_factors text,
    recommendation text,
    evaluated_at bigint REFERENCES "Users" (user_id),
    created_at timestamp NOT NULL
);

CREATE TABLE "LeaseContracts" (
    contract_id bigint PRIMARY KEY,
    application_id bigint UNIQUE REFERENCES "LeaseApplications" (application_id),
    contract_number varchar(50) UNIQUE,
    lease_term integer,
    initial_payment numeric(12,2),
    monthly_payment numeric(12,2),
    total_cost numeric(12,2),
    start_date date,
    end_date date,
    status contract_status DEFAULT 'Active'
);

CREATE TABLE "Payments" (
    payment_id bigint PRIMARY KEY,
    contract_id bigint REFERENCES "LeaseContracts" (contract_id),
    due_date date NOT NULL,
    amount_due numeric(12,2) NOT NULL,
    amount_paid numeric(12,2) DEFAULT 0,
    paid_at timestamp NOT NULL,
    penalty_amount numeric(12,2) DEFAULT 0,
    status payment_status DEFAULT 'Pending'
);

CREATE TABLE "Chats" (
    chat_id bigint PRIMARY KEY,
    chat_type chat_type,
    created_at timestamp NOT NULL
);

CREATE TABLE "ChatMembers" (
    chat_id bigint REFERENCES "Chats" (chat_id),
    user_id bigint REFERENCES "Users" (user_id),
    joined_at timestamp NOT NULL
);

CREATE TABLE "Messages" (
    message_id bigint PRIMARY KEY,
    chat_id bigint REFERENCES "Chats" (chat_id),
    sender_id bigint REFERENCES "Users" (user_id),
    content text,
    sent_at timestamp NOT NULL,
    is_deleted boolean NOT NULL
);

CREATE TABLE "Notifications" (
    notification_id bigint PRIMARY KEY,
    user_id bigint REFERENCES "Users" (user_id),
    title varchar(255),
    message text,
    type notification_type,
    created_at timestamp NOT NULL,
    is_read boolean DEFAULT false
);
