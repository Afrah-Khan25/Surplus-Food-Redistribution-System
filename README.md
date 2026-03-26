# LOF – Leftover Food

Backend + simple web UI for managing donors and food donations (create, reserve, pickup, cancel).

## Run the app

```bash
.\mvnw.cmd spring-boot:run
```

- **Web UI:** http://localhost:8082/ (or the port in `application.properties`)
- **H2 console:** http://localhost:8082/h2-console (JDBC URL: `jdbc:h2:mem:lofdb`, user: `sa`, password: empty)
- **API:** http://localhost:8082/api

## Web UI

Open the app URL in a browser. You can:

1. **Add donor** – name, email, phone
2. **Add donation** – pick a donor, title, description, quantity
3. **View donors & donations** – tables with Refresh
4. **Reserve** – for AVAILABLE donations (receiver name/contact)
5. **Mark picked up** – for RESERVED donations
6. **Cancel** – for AVAILABLE or RESERVED donations

## API (examples)

- `POST /api/donors` – create donor
- `GET /api/donors?page=0&size=20` – list donors (paginated)
- `POST /api/donations` – create donation (body: `title`, `donorId`, optional `description`, `quantity`)
- `GET /api/donations?page=0&size=20&status=AVAILABLE` – list donations
- `PATCH /api/donations/{id}/reserve` – reserve (body: `receiverName`, `receiverContact`)
- `PATCH /api/donations/{id}/pickup` – mark picked up
- `PATCH /api/donations/{id}/cancel` – cancel donation

See `api-test.http` for ready-to-run requests.
