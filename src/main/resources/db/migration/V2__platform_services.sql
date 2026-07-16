create table if not exists schema_registry (
    id uuid primary key,
    message_identifier varchar(80) not null,
    message_version varchar(50) not null,
    namespace varchar(255) not null,
    xsd_object_path varchar(500),
    xsd_checksum varchar(128),
    status varchar(30) not null,
    active boolean not null default false,
    uploaded_by varchar(120) not null,
    created_at timestamptz not null default now(),
    approved_by varchar(120),
    approved_at timestamptz,
    activated_at timestamptz
);

create table if not exists reference_data_sets (
    id uuid primary key,
    set_name varchar(100) not null,
    set_version varchar(50) not null,
    status varchar(30) not null,
    created_by varchar(120) not null,
    created_at timestamptz not null default now(),
    unique (set_name, set_version)
);

create table if not exists reference_data_entries (
    id uuid primary key,
    set_id uuid not null references reference_data_sets(id),
    entry_key varchar(150) not null,
    entry_value text not null,
    effective_from date,
    effective_to date
);

create table if not exists duplicate_records (
    id uuid primary key,
    duplicate_key varchar(256) not null unique,
    first_seen_at timestamptz not null,
    last_seen_at timestamptz not null,
    duplicate_count integer not null default 0
);

create table if not exists settlement_linkages (
    id uuid primary key,
    instruction_reference_hash varchar(128) not null,
    linked_reference_hash varchar(128) not null,
    relationship varchar(50) not null,
    status varchar(30) not null,
    created_at timestamptz not null default now()
);

create table if not exists model_artifacts (
    id uuid primary key,
    model_name varchar(120) not null,
    model_version varchar(80) not null,
    checksum varchar(128) not null,
    status varchar(30) not null,
    created_by varchar(120) not null,
    created_at timestamptz not null default now(),
    unique (model_name, model_version)
);

create table if not exists manual_reviews (
    id uuid primary key,
    validation_request_id uuid,
    status varchar(30) not null,
    assigned_to varchar(120),
    created_at timestamptz not null default now(),
    resolved_at timestamptz
);

create table if not exists model_feedback (
    id uuid primary key,
    validation_request_id uuid,
    finding_id varchar(120),
    decision varchar(80) not null,
    reviewer varchar(120) not null,
    comment text,
    created_at timestamptz not null default now()
);

create table if not exists audit_events (
    id uuid primary key,
    event_type varchar(120) not null,
    entity_type varchar(120) not null,
    entity_id varchar(120) not null,
    actor varchar(120),
    event_timestamp timestamptz not null,
    correlation_id varchar(120) not null,
    result varchar(50) not null,
    reason text
);
