# Scratch notes

## 1. UUIDs (why we switched off Long ids)

Two problems with auto-increment `Long` ids:

- **Counters don't shard.** Two databases would collide on auto-increment. A token/counter generator to coordinate them adds complexity.
- **Ids are guessable.** `/products/1`, `/products/2`, `/orders/1`, ... is easy to scrape.

`UUID` — universally unique identifier:

- 16 bytes, written as 32 hex characters, format `[8-4-4-4-12]`.
- Example: `25452506-e9fe-4c72-bd33-d219942a5d6b`
- `BaseModel.id` is now a `UUID` (Hibernate `@UuidGenerator(style = VERSION_7)`), so product/category ids are UUIDs end to end. DummyJson's own product id stays a `Long`.

**Before converting, take a dump:**

```bash
mysqldump -u root -p productcatalogserviceevening > backup-before-uuid.sql
```

Reading UUID ids back out of MySQL:

```sql
SELECT BIN_TO_UUID(p.id) AS id, p.name, c.name AS category
FROM product p JOIN category c ON c.id = p.category_id
LIMIT 3;
```

## 2. Flyway migrations

- SQL migrations live in `src/main/resources/db/migration`.
- **File name pattern: `V<version>__<name>.sql`** — e.g. `V1__baseline.sql`, `V2__ids_to_uuids.sql` (two underscores after the version).
- Baseline the existing schema instead of letting Flyway try to recreate it:

```bash
mysqldump -u root -p --no-data --compact --skip-add-drop-table \
  productcatalogserviceevening > src/main/resources/db/migration/V1__baseline.sql
```

- `V2__ids_to_uuids.sql` was the first real migration (converting ids to UUID).
- Check what has run:

```sql
SELECT installed_rank, version, description, type, success FROM flyway_schema_history;
```

## 3. Database pages (MySQL / InnoDB)

- InnoDB is a **B-tree of pages**; the page (16 KB) is the unit of disk I/O.
- A page holds: file/page header, user records, free space, page directory, trailer.
- Leaf pages are linked in key order, so a PK range is a few page hops:

```
Page 1 -  1,  5,  7,  8
Page 2 - 13, 18, 20, 30
Page 3 - 32, 36, 40
```

- Consequence: one row read/write still touches a whole page — keep rows narrow and PKs monotonic.
