package com.aern.customerservice.repository;

import com.aern.customerservice.model.graph.QueryResult;
import com.aern.customerservice.model.graph.TransactionStats;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
public class GraphRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final static String YEAR_QUERY =
            "SELECT\n" +
                    "  YEAR(t_date) AS year,\n" +
                    "  MONTHNAME(t_date) AS month,\n" +
                    "  SUM(amount) AS totalAmount\n" +
                    "FROM\n" +
                    "  exp_txn et \n" +
                    "WHERE\n" +
                    "  t_date >= DATE_SUB(NOW(), INTERVAL 5 YEAR)\n" +
                    "  AND phone_number = ?\n" +
                    "  AND trans_type = ?\n" +
                    "GROUP BY\n" +
                    "  YEAR(t_date),\n" +
                    "  MONTH(t_date)\n" +
                    "ORDER BY\n" +
                    "  year,\n" +
                    "  month\n";

    private final static String MONTHS_QUERY =
            "SELECT YEAR(t_date) AS year, MONTHNAME(t_date) AS month, SUM(amount) AS totalAmount \n" +
                    "FROM exp_txn et \n" +
                    "WHERE t_date BETWEEN DATE_SUB(NOW(), INTERVAL 12 MONTH) AND NOW() \n" +
                    "  AND trans_type = ? \n" +
                    "  AND phone_number = ? \n" +
                    "GROUP BY YEAR(t_date), MONTH(t_date)";

    private final static String DAYS_7_QUERY =
            "SELECT YEAR(t_date) AS year, " +
                    "MONTHNAME(t_date) AS month, " +
                    "DATE(t_date) AS date, " +
                    "SUM(amount) AS total_amount " +
                    "FROM exp_txn " +
                    "WHERE t_date >= DATE_SUB(NOW(), INTERVAL 7 DAY) " +
                    "AND trans_type = ? " +
                    "AND phone_number = ? " +
                    "GROUP BY YEAR(t_date), MONTH(t_date), DATE(t_date) " +
                    "ORDER BY year, month, date";;

    private final static String DAYS_60_QUERY =
            "SELECT YEAR(t_date) AS year, " +
                    "MONTHNAME(t_date) AS month, " +
                    "DATE(t_date) AS date, " +
                    "SUM(amount) AS total_amount " +
                    "FROM exp_txn " +
                    "WHERE t_date >= DATE_SUB(NOW(), INTERVAL 180 DAY) " +
                    "AND trans_type = ? " +
                    "AND phone_number = ? " +
                    "GROUP BY YEAR(t_date), MONTH(t_date), DATE(t_date) " +
                    "ORDER BY year, month, date";


    public List<QueryResult> queryByMonths(String transactionMode, String phoneNumber) {

        return jdbcTemplate.query(MONTHS_QUERY, new Object[]{transactionMode, phoneNumber},
                (rs, rowNum) -> QueryResult.builder()
                        .year(rs.getString("year"))
                        .month(rs.getString("month"))
                        .totalAmount(rs.getDouble("totalAmount")).build());
    }

    public List<QueryResult> queryByYears(String transactionMode, String phoneNumber) {
        return jdbcTemplate.query(YEAR_QUERY, new Object[]{phoneNumber, transactionMode},
                (rs, rowNum) -> QueryResult.builder()
                        .year(rs.getString("year"))
                        .month(rs.getString("month"))
                        .totalAmount(rs.getDouble("totalAmount")).build());
    }

    public List<Map<String, Object>> queryByDays(String phoneNumber, String transactionMode) {
        return  jdbcTemplate.queryForList(DAYS_7_QUERY, transactionMode, phoneNumber);
    }

    public List<Map<String, Object>> queryBy60Days(String phoneNumber , String transactionMode) {
        return jdbcTemplate.queryForList(DAYS_60_QUERY, transactionMode, phoneNumber);
    }

    public Double queryByTransType(String transactionType, String phoneNumber) {
            String sql = "SELECT SUM(amount) AS totalAmount FROM exp_txn WHERE trans_type = ? AND phone_number = ?";
            return jdbcTemplate.queryForObject(sql, Double.class,transactionType, phoneNumber);
    }

    public List<Map<String, Object>> queryByCategory(String phoneNumber, String transactionMode) {
        String sql = "SELECT category as category , SUM(amount) as totalAmount , icon_link as icon from exp_txn WHERE trans_type =? " +
                "AND phone_number =? GROUP By category";
        return jdbcTemplate.queryForList(sql,transactionMode,phoneNumber);
    }

    public TransactionStats getExpTxnStats(String phoneNumber,String transactionMode) {
        String sql = "SELECT MIN(amount) AS minAmount, MAX(amount) AS maxAmount, AVG(amount) AS avgAmount FROM exp_txn " +
                "WHERE phone_number = ? AND trans_type= ?";
        return jdbcTemplate.queryForObject(sql, new Object[]{phoneNumber,transactionMode}, (resultSet, i) -> {
            TransactionStats expTxnDto = new TransactionStats();
            expTxnDto.setMinAmount(resultSet.getDouble("minAmount"));
            expTxnDto.setMaxAmount(resultSet.getDouble("maxAmount"));
            expTxnDto.setAvgAmount(resultSet.getDouble("avgAmount"));
            return expTxnDto;
        });
    }
}
