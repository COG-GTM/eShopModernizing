# eShopJava — Java 21 / Spring Boot 3 port of the modernized eShop apps

| Module | Ports | Replaces |
|---|---|---|
| `catalog-domain` | — | `Models/` of both apps: JPA entities for `Catalog`, `CatalogBrand`, `CatalogType`, HiLo ids, SQL Server schema bootstrap |
| `catalog-web` | 5003 | `eShopModernized/src/eShopCoreModernized` (ASP.NET Core MVC): Spring MVC + Thymeleaf, Spring Security |
| `catalog-api` | 5117 | `eShopModernizedNTier/src/eShopCoreAPI`: Spring Boot REST, OpenAPI UI at `/swagger` |

## Run locally

```bash
cd eShopJava
mvn verify                                    # unit tests + Testcontainers ITs (needs Docker)
mvn -pl catalog-web -am spring-boot:run       # http://localhost:8080 (mock data, local login)
PORT=5117 mvn -pl catalog-api -am spring-boot:run
```

Full side-by-side stack (SQL Server, .NET 8 app, Java web + API, nginx canary):

```bash
docker compose -f eShopJava/docker-compose.yml up -d --build
NGINX_RELOAD_CMD="docker compose -f eShopJava/docker-compose.yml exec -T nginx nginx -s reload" ./migrate-traffic.sh 25
```

## Configuration

The services read the same settings as the .NET apps, so existing compose/Kubernetes environments work unchanged.

| .NET setting (env var) | Java property | Default |
|---|---|---|
| `AppSettings__UseMockData` / `UseMockData` (API: `FeatureFlags__UseMockData`) | `eshop.use-mock-data` | `true` |
| `AppSettings__UseAzureStorage` / `UseAzureStorage` | `eshop.use-azure-storage` | `false` |
| `AppSettings__UseAzureManagedIdentity` / `UseAzureManagedIdentity` | `eshop.use-azure-managed-identity` | `false` |
| `AppSettings__UseAzureActiveDirectory` / `UseAzureActiveDirectory` | `eshop.use-azure-active-directory` | `false` |
| `ConnectionStrings__CatalogDBContext` / `CatalogDBContext` (ADO.NET or JDBC format) | `eshop.connection-string` | — |
| `Azure__StorageConnectionString` / `StorageConnectionString` | `eshop.storage-connection-string` | — |
| `Azure__ActiveDirectory__{Instance,TenantId,ClientId,ClientSecret}` | `eshop.azure-ad.*` | — |

## Compatibility notes

- **Shared database**: entities map the EF Core tables and columns 1:1 (`ddl-auto=none`). On start-up the services run an idempotent script (`catalog-schema-sqlserver.sql`) that creates the database, tables, `*_hilo` sequences (INCREMENT BY 10) and seed rows only if missing. Disable it with `eshop.database.initialize=false`.
- **HiLo ids**: `CatalogItem` uses `@SequenceGenerator(catalog_hilo, allocationSize = 10)` with Hibernate's `pooled-lo` optimizer: one `NEXT VALUE FOR catalog_hilo` reserves `[value, value + 9]`, the same scheme as `CatalogItemHiLoGenerator`, so .NET and Java instances can insert concurrently without id clashes.
- **Images**: the mock storage keeps the .NET URL shape (`/pics/{id}/{file}`, `/pics/default.png`). Azure Blob storage uses the same container layout (`pics/{id}/{file}`, `pics/temp/...`) and images are streamed through the app, so the container can stay private. `POST /uploadimage` is implemented for the unchanged `wwwroot/js/site.js`.
- **Authentication**: `UseAzureActiveDirectory=false` gives the same local cookie login as the .NET app (any non-empty user/password). `true` signs in with Microsoft Entra ID via Spring Security's OpenID Connect client (redirect URI `/signin-oidc`). Catalog Create/Edit/Delete require a signed-in user.
- **Routes** are case-insensitive like ASP.NET Core (`/catalog`, `/Catalog/Details/1`, ...). Static files are served as-is from `wwwroot`, so file names are case-sensitive on Linux (`/css/Site.css`).
