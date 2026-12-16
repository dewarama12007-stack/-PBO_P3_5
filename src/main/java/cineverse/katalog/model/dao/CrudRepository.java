package cineverse.katalog.model.dao;

import java.sql.SQLException;
import java.util.List;

public interface CrudRepository<T> {

    List<T> findAll() throws SQLException;

    T findById(int id) throws SQLException;

    boolean insert(T entity) throws SQLException;

    boolean update(T entity) throws SQLException;

    boolean delete(int id) throws SQLException;
}
