-- Optimistic locking.
alter table product        add column version bigint not null default 0;
alter table product_format add column version bigint not null default 0;
alter table supplier       add column version bigint not null default 0;
alter table site           add column version bigint not null default 0;

-- Gross weight and outer measurements of one packed format.
alter table product_format
    add column weight_grams integer check (weight_grams > 0),
    add column length_mm    integer check (length_mm > 0),
    add column width_mm     integer check (width_mm > 0),
    add column height_mm    integer check (height_mm > 0),
    add constraint product_format_dimensions_complete
        check (num_nulls(length_mm, width_mm, height_mm) in (0, 3));

-- The application deletes the formats itself, so that their history records it.
alter table product_format
    drop constraint product_format_product_id_fkey,
    add constraint product_format_product_id_fkey foreign key (product_id) references product (id);
