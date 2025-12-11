package java.sql;

public interface Connection extends AutoCloseable {
    PreparedStatement prepareStatement(String sql);
    void close();
    void commit();
    void rollback();
    boolean isClosed();
}
