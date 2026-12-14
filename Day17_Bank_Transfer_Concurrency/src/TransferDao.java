import java.sql.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

public class TransferDao {
    private final String url;
    private final String user;
    private final String password;
    private final Map<Long, String> accountNameCache = new ConcurrentHashMap<>();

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

    public String transferUsingProcedure(long fromAccount, long toAccount, long amount) throws TransferFailedException {
        String call = "{CALL sp_transfer(?,?,?,?)}";
        try (Connection connection = DriverManager.getConnection(url, user, password);
             CallableStatement statement = connection.prepareCall(call)) {
            statement.setLong(1, fromAccount);
            statement.setLong(2, toAccount);
            statement.setLong(3, amount);
            statement.registerOutParameter(4, Types.VARCHAR);
            statement.execute();
            String status = statement.getString(4);
            if (status == null || !status.equals("SUCCESS")) {
                throw new TransferFailedException("Stored procedure transfer failed: " + status);
            }
            return status;
        } catch (SQLException ex) {
            throw new TransferFailedException("Database transfer failed", ex);
        }
    }

    public String findAccountName(long accountId) throws SQLException {
        String cached = accountNameCache.get(accountId);
        if (cached != null) return cached;
        try (Connection connection = DriverManager.getConnection(url, user, password);
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT account_holder FROM accounts WHERE account_id = ?")) {
            statement.setLong(1, accountId);
            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) return null;
                String name = rs.getString(1);
                accountNameCache.put(accountId, name);
                return name;
            }
        }
    }

    static class TransferFailedException extends Exception {
        TransferFailedException(String message) { super(message); }
        TransferFailedException(String message, Throwable cause) { super(message, cause); }
    }
}
