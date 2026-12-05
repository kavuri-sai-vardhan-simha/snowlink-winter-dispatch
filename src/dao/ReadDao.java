package dao;

import java.sql.SQLException;
import java.util.List;

/**
 * Read access to one table.
 *
 * @param <T> the model class stored in the table
 * @author Sai Vardhan Simha Kavuri
 */
public interface ReadDao<T> {

    /**
     * @param id primary key
     * @return the row, or null if it does not exist
     * @throws SQLException on a database error
     */
    T findById(int id) throws SQLException;

    /**
     * @return every row
     * @throws SQLException on a database error
     */
    List<T> findAll() throws SQLException;
}
