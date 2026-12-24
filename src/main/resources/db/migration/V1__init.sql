create table product (
    id          bigint generated always as identity primary key,
    sku         varchar(40)  not null unique,
    name        varchar(200) not null,
    category    varchar(80),
    active      boolean      not null,
    created_at  timestamptz  not null,
    updated_at  timestamptz  not null
);

-- base_units is the number of single units inside one of these.
-- gtin is always stored with 14 digits, padded with zeros on the left.
create table product_format (
    id          bigint generated always as identity primary key,
    product_id  bigint       not null references product (id) on delete cascade,
    code        varchar(40)  not null,
    packaging   varchar(20)  not null check (packaging in ('UNIT', 'BOX', 'PALLET')),
    base_units  integer      not null check (base_units > 0),
    gtin        varchar(14)  unique,
    active      boolean      not null,
    created_at  timestamptz  not null,
    updated_at  timestamptz  not null,
    unique (product_id, code)
);

create table supplier (
    id          bigint generated always as identity primary key,
    code        varchar(40)  not null unique,
    name        varchar(200) not null,
    country     varchar(2)   not null,
    email       varchar(200),
    active      boolean      not null,
    created_at  timestamptz  not null,
    updated_at  timestamptz  not null
);

create table site (
    id          bigint generated always as identity primary key,
    code        varchar(40)  not null unique,
    name        varchar(200) not null,
    type        varchar(30)  not null check (type in ('CENTRAL_WAREHOUSE', 'REGIONAL_WAREHOUSE', 'STORE')),
    city        varchar(120) not null,
    country     varchar(2)   not null,
    timezone    varchar(60)  not null,
    active      boolean      not null,
    created_at  timestamptz  not null,
    updated_at  timestamptz  not null
);
