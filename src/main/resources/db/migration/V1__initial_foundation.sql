create table validation_rules (
    id uuid primary key,
    rule_code varchar(100) not null,
    rule_name varchar(255) not null,
    message_standard varchar(10) not null,
    message_family varchar(50),
    message_type varchar(35),
    message_version varchar(35),
    category varchar(50) not null,
    severity varchar(20) not null,
    execution_order integer not null,
    rule_version varchar(50) not null,
    status varchar(30) not null,
    created_by varchar(120) not null,
    approved_by varchar(120),
    created_at timestamptz,
    approved_at timestamptz,
    rule_json text not null,
    version bigint not null default 0,
    constraint uq_validation_rule_version unique (rule_code, rule_version),
    constraint ck_validation_rule_status check (status in ('DRAFT','SUBMITTED','APPROVED','REJECTED','PUBLISHED','ACTIVE','SUSPENDED','RETIRED'))
);

create index ix_validation_rules_lookup on validation_rules (message_standard, message_family, message_type, message_version, status);

create table rule_sets (
    id uuid primary key,
    rule_set_code varchar(100) not null,
    rule_set_version varchar(50) not null,
    status varchar(30) not null,
    created_by varchar(120) not null,
    approved_by varchar(120),
    created_at timestamptz,
    approved_at timestamptz,
    version bigint not null default 0,
    constraint uq_rule_set_version unique (rule_set_code, rule_set_version)
);

create table rule_set_rules (
    rule_set_id uuid not null references rule_sets(id),
    validation_rule_id uuid not null references validation_rules(id),
    primary key (rule_set_id, validation_rule_id)
);

create table validation_requests (
    id uuid primary key,
    request_id varchar(120) not null unique,
    message_standard varchar(10) not null,
    message_family varchar(50),
    message_type varchar(35),
    message_version varchar(35),
    raw_message_hash varchar(128) not null,
    status varchar(30) not null,
    created_at timestamptz not null,
    rule_set_version varchar(50),
    schema_version varchar(50),
    model_version varchar(100)
);

create table validation_errors (
    id uuid primary key,
    validation_request_id uuid not null references validation_requests(id),
    code varchar(100) not null,
    field_path varchar(255),
    stage varchar(50) not null,
    source varchar(50) not null,
    severity varchar(20) not null,
    rule_code varchar(100),
    ai_generated boolean not null default false,
    model_version varchar(100),
    confidence numeric(8,6)
);
