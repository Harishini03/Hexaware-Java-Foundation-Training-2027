import java.sql.*;

public class TransferDao {
    private final String url;
    private final String user;
    private final String password;

    public TransferDao() {
        this.url = requiredEnv("DB_URL");
        this.user = requiredEnv("DB_USER");
        this.password = requiredEnv("DB_PASSWORD");
    }

    private static String requiredEnv(String key) {
        String value = System.getenv(key);
        if (value == null || value.isBlank()) throw new IllegalStateException("Set environment variable " + key);
        return value;
    }

    public void transfer(long fromAccount, long toAccount, long amount) throws SQLException {
        if (amount <= 0) throw new IllegalArgumentException("Transfer amount must be positive");
        String debit = "UPDATE accounts SET balance = balance - ? WHERE account_id = ? AND balance >= ?";
        String credit = "UPDATE accounts SET balance = balance + ? WHERE account_id = ?";
        try (Connection connection = DriverManager.getConnection(url, user, password)) {
            connection.setAutoCommit(false);
            try (PreparedStatement debitStatement = connection.prepareStatement(debit);
                 PreparedStatement creditStatement = connection.prepareStatement(credit)) {
                debitStatement.setLong(1, amount);
                debitStatement.setLong(2, fromAccount);
                debitStatement.setLong(3, amount);
                if (debitStatement.executeUpdate() != 1) throw new SQLException("Insufficient funds or source account missing");

                creditStatement.setLong(1, amount);
                creditStatement.setLong(2, toAccount);
                if (creditStatement.executeUpdate() != 1) throw new SQLException("Destination account missing");
                connection.commit();
            } catch (SQLException | RuntimeException ex) {
                connection.rollback();
                throw ex;
            }
        }
    }
}
