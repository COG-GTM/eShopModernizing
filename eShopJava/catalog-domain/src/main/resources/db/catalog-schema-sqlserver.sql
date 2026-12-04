-- Idempotent bootstrap for the Catalog database shared with eShopCoreModernized / eShopCoreAPI.
-- Matches the EF Core model (tables Catalog, CatalogBrand, CatalogType and the *_hilo sequences, INCREMENT BY 10).
-- Existing objects and data are never altered.
IF OBJECT_ID(N'dbo.catalog_brand_hilo', N'SO') IS NULL
    CREATE SEQUENCE dbo.catalog_brand_hilo AS BIGINT START WITH 1 INCREMENT BY 10;
GO
IF OBJECT_ID(N'dbo.catalog_type_hilo', N'SO') IS NULL
    CREATE SEQUENCE dbo.catalog_type_hilo AS BIGINT START WITH 1 INCREMENT BY 10;
GO
IF OBJECT_ID(N'dbo.catalog_hilo', N'SO') IS NULL
    CREATE SEQUENCE dbo.catalog_hilo AS BIGINT START WITH 1 INCREMENT BY 10;
GO
IF OBJECT_ID(N'dbo.CatalogBrand', N'U') IS NULL
    CREATE TABLE dbo.CatalogBrand (
        Id INT NOT NULL CONSTRAINT PK_CatalogBrand PRIMARY KEY,
        Brand NVARCHAR(100) NOT NULL
    );
GO
IF OBJECT_ID(N'dbo.CatalogType', N'U') IS NULL
    CREATE TABLE dbo.CatalogType (
        Id INT NOT NULL CONSTRAINT PK_CatalogType PRIMARY KEY,
        Type NVARCHAR(100) NOT NULL
    );
GO
IF OBJECT_ID(N'dbo.Catalog', N'U') IS NULL
    CREATE TABLE dbo.Catalog (
        Id INT NOT NULL CONSTRAINT PK_Catalog PRIMARY KEY,
        Name NVARCHAR(50) NOT NULL,
        Description NVARCHAR(MAX) NULL,
        Price DECIMAL(18, 2) NOT NULL,
        PictureFileName NVARCHAR(MAX) NOT NULL,
        TempImageName NVARCHAR(MAX) NULL,
        CatalogTypeId INT NOT NULL CONSTRAINT FK_Catalog_CatalogType_CatalogTypeId REFERENCES dbo.CatalogType (Id) ON DELETE CASCADE,
        CatalogBrandId INT NOT NULL CONSTRAINT FK_Catalog_CatalogBrand_CatalogBrandId REFERENCES dbo.CatalogBrand (Id) ON DELETE CASCADE,
        AvailableStock INT NOT NULL,
        RestockThreshold INT NOT NULL,
        MaxStockThreshold INT NOT NULL,
        OnReorder BIT NOT NULL
    );
GO
IF NOT EXISTS (SELECT 1 FROM dbo.CatalogBrand)
BEGIN
    INSERT INTO dbo.CatalogBrand (Id, Brand) VALUES
        (1, N'Azure'), (2, N'.NET'), (3, N'Visual Studio'), (4, N'SQL Server'), (5, N'Other');
    ALTER SEQUENCE dbo.catalog_brand_hilo RESTART WITH 11;
END
GO
IF NOT EXISTS (SELECT 1 FROM dbo.CatalogType)
BEGIN
    INSERT INTO dbo.CatalogType (Id, Type) VALUES
        (1, N'Mug'), (2, N'T-Shirt'), (3, N'Sheet'), (4, N'USB Memory Stick');
    ALTER SEQUENCE dbo.catalog_type_hilo RESTART WITH 11;
END
GO
IF NOT EXISTS (SELECT 1 FROM dbo.Catalog)
BEGIN
    INSERT INTO dbo.Catalog (Id, Name, Description, Price, PictureFileName, CatalogTypeId, CatalogBrandId, AvailableStock, RestockThreshold, MaxStockThreshold, OnReorder) VALUES
        (1, N'.NET Bot Black Hoodie', N'.NET Bot Black Hoodie', 19.50, N'2.png', 2, 2, 100, 0, 200, 0),
        (2, N'.NET Black & White Mug', N'.NET Black & White Mug', 8.50, N'11.png', 1, 2, 100, 0, 200, 0),
        (3, N'Prism White T-Shirt', N'Prism White T-Shirt', 12.00, N'7.png', 2, 5, 100, 0, 200, 0),
        (4, N'.NET Foundation T-shirt', N'.NET Foundation T-shirt', 12.00, N'5.png', 2, 2, 100, 0, 200, 0),
        (5, N'Roslyn Red Sheet', N'Roslyn Red Sheet', 8.50, N'9.png', 3, 5, 100, 0, 200, 0),
        (6, N'.NET Blue Hoodie', N'.NET Blue Hoodie', 12.00, N'1.png', 2, 2, 100, 0, 200, 0),
        (7, N'Roslyn Red T-Shirt', N'Roslyn Red T-Shirt', 12.00, N'6.png', 2, 5, 100, 0, 200, 0),
        (8, N'Kudu Purple Hoodie', N'Kudu Purple Hoodie', 8.50, N'3.png', 2, 5, 100, 0, 200, 0),
        (9, N'Cup<T> White Mug', N'Cup<T> White Mug', 12.00, N'12.png', 1, 5, 100, 0, 200, 0),
        (10, N'.NET Foundation Sheet', N'.NET Foundation Sheet', 12.00, N'8.png', 3, 2, 100, 0, 200, 0),
        (11, N'Cup<T> Sheet', N'Cup<T> Sheet', 8.50, N'10.png', 3, 2, 100, 0, 200, 0),
        (12, N'Cup<T> TShirt', N'Cup<T> TShirt', 12.00, N'4.png', 2, 5, 100, 0, 200, 0);
    ALTER SEQUENCE dbo.catalog_hilo RESTART WITH 21;
END
GO
