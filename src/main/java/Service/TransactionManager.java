package Service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.function.Consumer;
import java.util.function.Function;

public class TransactionManager {

    private final ConnectionProvider provider;

    public TransactionManager(ConnectionProvider provider) {

        if (provider == null) {
            throw new IllegalArgumentException(
                    "Connection provider cannot be null."
            );
        }

        this.provider = provider;
    }

    public <T> T execute(Function<Connection, T> work) {

        if (work == null) {
            throw new IllegalArgumentException(
                    "Transaction work cannot be null."
            );
        }

        try (Connection con = provider.get()) {

            if (con == null) {
                throw new SQLException(
                        "Database connection returned null."
                );
            }

            con.setAutoCommit(false);

            try {

                T result = work.apply(con);

                con.commit();

                return result;

            } catch (RuntimeException | Error e) {

                rollback(con, e);

                throw e;
            }

        } catch (SQLException e) {

            e.printStackTrace();

            throw new ServiceException(
                    "Database connection or transaction failed: "
                            + e.getMessage(),
                    e
            );
        }
    }

    public void run(Consumer<Connection> work) {

        if (work == null) {
            throw new IllegalArgumentException(
                    "Transaction work cannot be null."
            );
        }

        execute(con -> {

            work.accept(con);

            return null;
        });
    }

    private void rollback(Connection con, Throwable originalError) {

        try {

            con.rollback();

        } catch (SQLException rollbackError) {

            originalError.addSuppressed(rollbackError);

            rollbackError.printStackTrace();
        }
    }
}