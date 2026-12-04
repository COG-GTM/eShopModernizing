-- One-time upgrade for catalog databases created before IX_Catalog_Name was added to CatalogDbContext.
-- EnsureCreated() only builds the index for new databases. Safe to re-run.
IF NOT EXISTS (SELECT 1 FROM sys.indexes WHERE name = N'IX_Catalog_Name' AND object_id = OBJECT_ID(N'dbo.Catalog'))
    CREATE INDEX IX_Catalog_Name ON dbo.Catalog (Name);
