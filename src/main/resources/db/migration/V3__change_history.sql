-- Hibernate Envers: one row per change. revtype is 0 for insert, 1 for update and 2 for delete.
create sequence revinfo_seq increment by 50;
create table revinfo (
    rev       integer primary key,
    revtstmp  bigint
);

create table product_aud (
    id            bigint   not null,
    rev           integer  not null references revinfo (rev),
    revtype       smallint,
    sku           varchar(40),
    name          varchar(200),
    category      varchar(80),
    active        boolean,
    created_at    timestamptz,
    updated_at    timestamptz,
    primary key (rev, id)
);
create index on product_aud (id);

create table product_format_aud (
    id            bigint   not null,
    rev           integer  not null references revinfo (rev),
    revtype       smallint,
    product_id    bigint,
    code          varchar(40),
    packaging     varchar(20),
    base_units    integer,
    gtin          varchar(14),
    weight_grams  integer,
    length_mm     integer,
    width_mm      integer,
    height_mm     integer,
    active        boolean,
    created_at    timestamptz,
    updated_at    timestamptz,
    primary key (rev, id)
);
create index on product_format_aud (id);

create table supplier_aud (
    id            bigint   not null,
    rev           integer  not null references revinfo (rev),
    revtype       smallint,
    code          varchar(40),
    name          varchar(200),
    country       varchar(2),
    email         varchar(200),
    active        boolean,
    created_at    timestamptz,
    updated_at    timestamptz,
    primary key (rev, id)
);
create index on supplier_aud (id);

create table site_aud (
    id            bigint   not null,
    rev           integer  not null references revinfo (rev),
    revtype       smallint,
    code          varchar(40),
    name          varchar(200),
    type          varchar(30),
    city          varchar(120),
    country       varchar(2),
    timezone      varchar(60),
    active        boolean,
    created_at    timestamptz,
    updated_at    timestamptz,
    primary key (rev, id)
);
create index on site_aud (id);
