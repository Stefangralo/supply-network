# Supply Network

Backend that keeps the master data of a supply network: products and how they are packed, suppliers, and the warehouses and stores of the network. Other systems, such as order management, are its clients.

Supply lanes between suppliers and sites, calendars and conversion between formats are not modelled yet.

## API

The contract is [`api/openapi.yaml`](api/openapi.yaml). The build generates the controller interfaces and the DTOs from it, so changes to the API start there.

| Resource | Path | Notes |
|---|---|---|
| Products | `/api/products` | Identified by SKU, the company's own code |
| Product formats | `/api/products/{id}/formats` | Unit, box or pallet, how many single units it holds, and its GTIN (barcode) |
| Suppliers | `/api/suppliers` | |
| Sites | `/api/sites` | Central warehouses, regional warehouses and stores, each with its time zone |

Every resource has list, get, `POST`, `PUT` (replaces everything) and `DELETE`. Lists, except formats, take `q` (text), `active`, `page` and `size`; sites also take `type`.

- Codes and SKUs are stored in upper case.
- GTIN-8, 12 and 13 are accepted and stored with 14 digits, padded with zeros.
- Errors are `application/problem+json` with a stable `code`, such as `DUPLICATE_CODE`.
- There is no authentication.

## Running it

Requires Java 21, Maven and PostgreSQL.

```bash
sudo -u postgres psql -c "create role supplynet login password 'supplynet'"
sudo -u postgres createdb -O supplynet supplynet

mvn spring-boot:run                                      # empty
mvn spring-boot:run -Dspring-boot.run.profiles=demo      # with sample data

curl 'localhost:8080/api/sites?type=STORE'
```

`DB_URL`, `DB_USER`, `DB_PASSWORD` and `PORT` override the defaults.

## Tests

The API tests run against PostgreSQL and **empty its tables**, so they use their own database. `TEST_DB_URL` overrides it.

```bash
sudo -u postgres createdb -O supplynet supplynet_test
mvn test
```

## Architecture

Hexagonal, with one module per package (`product`, `supplier`, `site`) and common pieces in `shared`:

```
domain                        business objects and rules, plain Java
application                   use cases
  port/driving                what the module offers
  port/driven                 what it needs from outside
adapter/driving/web           REST controllers
adapter/driven/persistence    JPA
mapping                       conversions that both adapters share
```

MapStruct converts between DTOs, domain objects and entities. `ArchitectureTest` fails if a dependency points outwards. Flyway owns the schema (`src/main/resources/db/migration`); Hibernate only validates it.

## License

[MIT](LICENSE)
