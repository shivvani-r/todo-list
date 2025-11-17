package org.project;

import java.sql.DriverManager;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.util.ArrayList;
import java.util.List;

public class ToDoDAO {
    private String databasePath;
    private String user;
    private String password;

    public ToDoDAO(String databasePath, String user, String password) {
        this.databasePath = databasePath;
        this.user = user;
        this.password = password;
    }

    public Connection createConnectionAndEnsureDatabase() throws SQLException {
        Connection connection = DriverManager.getConnection(this.databasePath, this.user, this.password);
        try {
            connection.prepareStatement("CREATE TABLE IF NOT EXISTS todolist (id INT AUTO_INCREMENT PRIMARY KEY, name VARCHAR (255), description VARCHAR(1000), done BOOLEAN)").execute();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return connection;
    }

    public List <ToDo> list() throws SQLException {
        List<ToDo> todos = new ArrayList<>();
        try (Connection connection = createConnectionAndEnsureDatabase();
        ResultSet results = connection.prepareStatement("SELECT * FROM todolist").executeQuery()) {
            while(results.next()) {
                todos.add(new ToDo(results.getInt("id"), results.getString("name"), results.getString("description"), results.getBoolean("done")));
            }
        }
        return todos;
    }

    public void add(ToDo todo) throws SQLException {
        try (Connection connection = createConnectionAndEnsureDatabase()) {
            PreparedStatement stmt = connection.prepareStatement("INSERT INTO todolist (name, description, done) VALUES (?,?,?)");
            stmt.setString(1, todo.getName());
            stmt.setString(2, todo.getDescription());
            stmt.setBoolean(3, todo.getDone());
            stmt.executeUpdate();
        }
    }

    public void updateStatus (int id, boolean newStatus) throws SQLException {
        try (Connection connection = createConnectionAndEnsureDatabase()) {
            PreparedStatement stmt = connection.prepareStatement("UPDATE todolist SET done = ? WHERE id = ?");
            stmt.setBoolean(1, newStatus);
            stmt.setInt(2, id);
            stmt.executeUpdate();
        }
    }

    public void remove(int id) throws SQLException {
        try (Connection connection = createConnectionAndEnsureDatabase()) {
            PreparedStatement stmt = connection.prepareStatement("DELETE FROM todolist WHERE id = ?");
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }
}
