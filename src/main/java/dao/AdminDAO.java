package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AdminDAO {


    // ALLOWED TABLES


    private static final List<String> ALLOWED_TABLES =
            Arrays.asList(
                    "Users",
                    "Roles",
                    "Items",
                    "Categories",
                    "Locations",
                    "LostReports",
                    "FoundReports",
                    "Attachments",
                    "Claims",
                    "ClaimEvidence",
                    "Notifications",
                    "ItemStatusHistory"
            );



    // GET ALLOWED TABLES

    public List<String> getAllowedTables() {

        return new ArrayList<>(ALLOWED_TABLES);
    }



    // GET DASHBOARD STATISTICS

    public Map<String, Integer> getStatistics(
            Connection connection
    ) throws SQLException {

        Map<String, Integer> statistics =
                new LinkedHashMap<>();

        statistics.put(
                "Total Users",
                getCount(connection,
                        "SELECT COUNT(*) FROM Users")
        );

        statistics.put(
                "Total Items",
                getCount(connection,
                        "SELECT COUNT(*) FROM Items")
        );

        statistics.put(
                "Total Lost Reports",
                getCount(connection,
                        "SELECT COUNT(*) FROM LostReports")
        );

        statistics.put(
                "Total Found Reports",
                getCount(connection,
                        "SELECT COUNT(*) FROM FoundReports")
        );

        statistics.put(
                "Pending Claims",
                getCount(connection,
                        "SELECT COUNT(*) FROM Claims WHERE ClaimStatus = 'Pending'")
        );

        statistics.put(
                "Returned Items",
                getCount(connection,
                        "SELECT COUNT(*) FROM Items WHERE CurrentStatus = 'Returned'")
        );

        return statistics;
    }



    // COUNT HELPER


    private int getCount(
            Connection connection,
            String sql
    ) throws SQLException {

        try (
                PreparedStatement statement =
                        connection.prepareStatement(sql);

                ResultSet resultSet =
                        statement.executeQuery()
        ) {

            if (resultSet.next()) {
                return resultSet.getInt(1);
            }

            return 0;
        }
    }



    // GET TABLE DATA

    public TableData getTableData(
            Connection connection,
            String tableName
    ) throws SQLException {

        if (tableName == null ||
                !ALLOWED_TABLES.contains(tableName)) {

            throw new IllegalArgumentException(
                    "Table is not allowed."
            );
        }

        String sql;


        if ("Users".equals(tableName)) {

            sql = """
                    SELECT
                        UserID,
                        RoleID,
                        FullName,
                        Email,
                        Phone,
                        IsActive,
                        CreatedAt
                    FROM Users
                    """;

        } else {

            sql = "SELECT * FROM " + tableName;
        }

        try (
                PreparedStatement statement =
                        connection.prepareStatement(sql);

                ResultSet resultSet =
                        statement.executeQuery()
        ) {

            ResultSetMetaData metadata =
                    resultSet.getMetaData();

            int columnCount =
                    metadata.getColumnCount();

            List<String> columns =
                    new ArrayList<>();

            for (int i = 1; i <= columnCount; i++) {

                columns.add(
                        metadata.getColumnLabel(i)
                );
            }

            List<Map<String, Object>> rows =
                    new ArrayList<>();

            while (resultSet.next()) {

                Map<String, Object> row =
                        new LinkedHashMap<>();

                for (int i = 1; i <= columnCount; i++) {

                    String columnName =
                            metadata.getColumnLabel(i);

                    Object value =
                            resultSet.getObject(i);

                    row.put(
                            columnName,
                            value
                    );
                }

                rows.add(row);
            }

            return new TableData(
                    tableName,
                    columns,
                    rows
            );
        }
    }



    // TABLE DATA MODEL

    public static class TableData {

        private final String tableName;

        private final List<String> columns;

        private final List<Map<String, Object>> rows;


        public TableData(
                String tableName,
                List<String> columns,
                List<Map<String, Object>> rows
        ) {

            this.tableName = tableName;
            this.columns = columns;
            this.rows = rows;
        }


        public String getTableName() {

            return tableName;
        }


        public List<String> getColumns() {

            return columns;
        }


        public List<Map<String, Object>> getRows() {

            return rows;
        }
    }
}