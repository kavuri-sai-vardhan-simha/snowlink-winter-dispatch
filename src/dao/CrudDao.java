package dao;

import java.sql.SQLException;

/**
 * Full Create / Read / Update / Delete access to one table.
 *
 * @param <T> the model class stored in the table
 * @author Sai Vardhan Simha Kavuri
 */
public interface CrudDao<T> extends ReadDao<T> {

    /**
     * Inserts a row.
     *
     * @param item the object to insert
     * @return the generated id
     * @throws SQLException on a database error
     */
    int create(T item) throws SQLException;

    /**
     * Updates a row.
     *
     * @param item the object with its new values
     * @throws SQLException on a database error
     */
    void update(T item) throws SQLException;

    /**
     * Deletes a row.
     *
     * @param id primary key
     * @throws SQLException on a database error
     */
    void delete(int id) throws SQLException;
}
