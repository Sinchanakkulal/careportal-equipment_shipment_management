package repositories;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import models.User;
import java.sql.SQLException;
import java.util.Optional;

import javax.inject.Singleton;

@Singleton
public class UserRepository {

    /** Finds one user by username. Optional.empty() means "no such user". */
    public Optional<User> findByUsername(Connection connect, String username) throws SQLException {
        String sql = "SELECT user_id, username, password_hash, full_name,is_active " +
                     "FROM user WHERE username = ?";

        try (PreparedStatement statement = connect.prepareStatement(sql)) {
            statement.setString(1, username);

            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                User user = new User();
                user.setUserId(rs.getLong("user_id"));
                user.setUsername(rs.getString("username"));
                user.setPasswordHash(rs.getString("password_hash"));
                user.setFullName(rs.getString("full_name"));
                user.setActive(rs.getBoolean("is_active"));
                return Optional.of(user);
         
         
            }
        }
    }

    
    public void insert(Connection connect,User user) throws SQLException{
        String sql = "insert into user(username,password_hash,full_name) values (?,?,?)" ;

        try(PreparedStatement statement = connect.prepareStatement(sql)){
            statement.setString(1, user.getUsername());
            statement.setString(2, user.getPasswordHash());
            statement.setString(3,  user.getFullName());

            statement.executeUpdate();
        }

    }
}
