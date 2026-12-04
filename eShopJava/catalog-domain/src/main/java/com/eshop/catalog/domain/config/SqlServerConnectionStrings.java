package com.eshop.catalog.domain.config;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Accepts either a JDBC URL or the ADO.NET connection string used by the .NET apps
 * (e.g. {@code Server=tcp:sql.data,1433;Database=Microsoft.eShopOnContainers.Services.CatalogDb;User Id=sa;Password=...})
 * so both stacks can be configured from the same {@code ConnectionStrings__CatalogDBContext} value.
 */
public final class SqlServerConnectionStrings {

    private SqlServerConnectionStrings() {
    }

    public record Parsed(String jdbcUrl, String username, String password, String database) {

        public Parsed withDatabase(String newDatabase) {
            String url = jdbcUrl.replaceAll("(?i);databaseName=[^;]*", "") + ";databaseName=" + newDatabase;
            return new Parsed(url, username, password, newDatabase);
        }
    }

    public static Parsed parse(String connectionString, boolean useManagedIdentity) {
        if (connectionString == null || connectionString.isBlank()) {
            throw new IllegalArgumentException("A CatalogDBContext connection string is required when mock data is disabled");
        }
        String value = connectionString.trim();
        if (value.regionMatches(true, 0, "jdbc:", 0, 5)) {
            return fromJdbc(value, useManagedIdentity);
        }
        return fromAdoNet(value, useManagedIdentity);
    }

    private static Parsed fromJdbc(String url, boolean useManagedIdentity) {
        Map<String, String> props = properties(url.substring(url.indexOf(';') < 0 ? url.length() : url.indexOf(';')));
        String result = url;
        if (useManagedIdentity && !props.containsKey("authentication")) {
            result += ";authentication=ActiveDirectoryDefault";
        }
        return new Parsed(result, props.get("user"), props.get("password"), props.get("databasename"));
    }

    private static Parsed fromAdoNet(String value, boolean useManagedIdentity) {
        Map<String, String> props = properties(value);
        String server = first(props, "server", "data source", "address", "addr", "network address");
        if (server == null) {
            throw new IllegalArgumentException("Connection string does not specify a Server/Data Source");
        }
        server = server.replaceFirst("(?i)^tcp:", "");
        String host = server;
        String port = null;
        int comma = server.indexOf(',');
        if (comma >= 0) {
            host = server.substring(0, comma).trim();
            port = server.substring(comma + 1).trim();
        }
        String instance = null;
        int slash = host.indexOf('\\');
        if (slash >= 0) {
            instance = host.substring(slash + 1);
            host = host.substring(0, slash);
        }
        if (host.equals(".") || host.equalsIgnoreCase("(local)")) {
            host = "localhost";
        }

        StringBuilder url = new StringBuilder("jdbc:sqlserver://").append(host);
        if (instance != null) {
            url.append('\\').append(instance);
        }
        if (port != null && !port.isEmpty()) {
            url.append(':').append(port);
        }
        String database = first(props, "database", "initial catalog");
        if (database != null) {
            url.append(";databaseName=").append(database);
        }
        url.append(";encrypt=").append(bool(first(props, "encrypt"), true));
        url.append(";trustServerCertificate=").append(bool(first(props, "trustservercertificate", "trust server certificate"), false));
        String timeout = first(props, "connect timeout", "connection timeout", "timeout");
        if (timeout != null) {
            url.append(";loginTimeout=").append(timeout);
        }

        String user = first(props, "user id", "uid", "user", "username");
        String password = first(props, "password", "pwd");
        String authentication = first(props, "authentication");
        boolean integrated = bool(first(props, "integrated security", "trusted_connection"), false);
        if (authentication != null) {
            url.append(";authentication=").append(authentication.replace(" ", ""));
        } else if (useManagedIdentity && user == null) {
            url.append(";authentication=ActiveDirectoryDefault");
        } else if (integrated) {
            url.append(";integratedSecurity=true");
        }
        return new Parsed(url.toString(), user, password, database);
    }

    private static Map<String, String> properties(String value) {
        Map<String, String> map = new LinkedHashMap<>();
        for (String part : value.split(";")) {
            int eq = part.indexOf('=');
            if (eq <= 0) {
                continue;
            }
            map.put(part.substring(0, eq).trim().toLowerCase(Locale.ROOT), part.substring(eq + 1).trim());
        }
        return map;
    }

    private static String first(Map<String, String> props, String... keys) {
        for (String key : keys) {
            String v = props.get(key);
            if (v != null && !v.isEmpty()) {
                return v;
            }
        }
        return null;
    }

    private static boolean bool(String value, boolean defaultValue) {
        if (value == null) {
            return defaultValue;
        }
        String v = value.toLowerCase(Locale.ROOT);
        return v.equals("true") || v.equals("yes") || v.equals("sspi") || v.equals("mandatory") || v.equals("strict");
    }
}
