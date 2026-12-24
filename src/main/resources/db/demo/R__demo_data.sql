-- Fictional companies and places. GTINs use the GS1 prefix reserved for examples (952).
insert into product (sku, name, category, active, created_at, updated_at) values
    ('WINE-RED-75',   'Red wine 75 cl',      'Wine',   true, now(), now()),
    ('WINE-WHITE-75', 'White wine 75 cl',    'Wine',   true, now(), now()),
    ('OIL-OLIVE-1L',  'Olive oil 1 l',       'Pantry', true, now(), now()),
    ('PASTA-500',     'Pasta 500 g',         'Pantry', true, now(), now()),
    ('WATER-150',     'Mineral water 1.5 l', 'Drinks', true, now(), now())
on conflict do nothing;

insert into product_format (product_id, code, packaging, base_units, gtin,
                            weight_grams, length_mm, width_mm, height_mm, active, created_at, updated_at)
select p.id, f.code, f.packaging, f.base_units, f.gtin,
       f.weight_grams, f.length_mm, f.width_mm, f.height_mm, true, now(), now()
from (values
    ('WINE-RED-75', 'BOTTLE', 'UNIT', 1, '09520000000011', 1250, 75, 75, 300),
    ('WINE-RED-75', 'BOX6', 'BOX', 6, '19520000000018', 7800, 240, 160, 310),
    ('WINE-RED-75', 'BOX12', 'BOX', 12, '29520000000015', 15500, 320, 240, 310),
    ('WINE-RED-75', 'PALLET', 'PALLET', 600, '39520000000012', 805000, 1200, 800, 1700),
    ('WINE-WHITE-75', 'BOX6', 'BOX', 6, '19520000000025', 7700, 240, 160, 310),
    ('WINE-WHITE-75', 'PALLET', 'PALLET', 600, '39520000000029', 795000, 1200, 800, 1700),
    ('OIL-OLIVE-1L', 'BOX15', 'BOX', 15, '19520000000032', 14500, 400, 240, 280),
    ('OIL-OLIVE-1L', 'PALLET', 'PALLET', 720, '39520000000036', 720000, 1200, 800, 1550),
    ('PASTA-500', 'BOX20', 'BOX', 20, '19520000000049', 10500, 400, 300, 250),
    ('PASTA-500', 'PALLET', 'PALLET', 1440, '39520000000043', 780000, 1200, 800, 1650),
    ('WATER-150', 'PACK6', 'BOX', 6, '19520000000056', 9300, 270, 180, 320),
    ('WATER-150', 'PALLET', 'PALLET', 504, '39520000000050', 810000, 1200, 800, 1450)
) as f (sku, code, packaging, base_units, gtin, weight_grams, length_mm, width_mm, height_mm)
join product p on p.sku = f.sku
on conflict do nothing;

insert into supplier (code, name, country, email, active, created_at, updated_at) values
    ('SUP-VINEYARD', 'Ribera Vineyards',  'ES', 'orders@vineyards.example', true, now(), now()),
    ('SUP-CELLARS',  'Garonne Cellars',   'FR', 'orders@cellars.example',   true, now(), now()),
    ('SUP-PANTRY',   'Tavola Foods',      'IT', 'orders@foods.example',     true, now(), now()),
    ('SUP-SPRING',   'Serra Spring Water', 'PT', 'orders@water.example',    true, now(), now())
on conflict do nothing;

insert into site (code, name, type, city, country, timezone, active, created_at, updated_at) values
    ('CW-ZAZ',    'Zaragoza central warehouse', 'CENTRAL_WAREHOUSE',  'Zaragoza',   'ES', 'Europe/Madrid',   true, now(), now()),
    ('RW-MAD',    'Madrid regional warehouse',  'REGIONAL_WAREHOUSE', 'Madrid',     'ES', 'Europe/Madrid',   true, now(), now()),
    ('RW-LIS',    'Lisbon regional warehouse',  'REGIONAL_WAREHOUSE', 'Lisbon',     'PT', 'Europe/Lisbon',   true, now(), now()),
    ('ST-MAD-01', 'Madrid Centre store',        'STORE',              'Madrid',     'ES', 'Europe/Madrid',   true, now(), now()),
    ('ST-MAD-02', 'Madrid North store',         'STORE',              'Madrid',     'ES', 'Europe/Madrid',   true, now(), now()),
    ('ST-LIS-01', 'Lisbon Riverside store',     'STORE',              'Lisbon',     'PT', 'Europe/Lisbon',   true, now(), now()),
    ('ST-LPA-01', 'Las Palmas store',           'STORE',              'Las Palmas', 'ES', 'Atlantic/Canary', true, now(), now())
on conflict do nothing;
