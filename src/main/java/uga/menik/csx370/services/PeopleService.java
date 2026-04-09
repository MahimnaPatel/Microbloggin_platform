package uga.menik.csx370.services;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import uga.menik.csx370.models.FollowableUser;

@Service
public class PeopleService {

    private final DataSource dataSource;

    @Autowired
    public PeopleService(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public List<FollowableUser> getFollowableUsers(String currentUserId) {
        List<FollowableUser> users = new ArrayList<>();
        
        String sql = "SELECT u.userId, u.firstName, u.lastName, " +
                     "EXISTS(SELECT 1 FROM follows f WHERE f.followerId = ? AND f.followingId = u.userId) AS isFollowed, " +
                     "DATE_FORMAT(MAX(p.created_at), '%b %d, %Y, %h:%i %p') AS lastActiveDate " +
                     "FROM user u " +
                     "LEFT JOIN post p ON u.userId = p.userId " +
                     "WHERE u.userId != ? " +
                     "GROUP BY u.userId, u.firstName, u.lastName";

        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setString(1, currentUserId);
            ps.setString(2, currentUserId);
            
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String uId = rs.getString("userId");
                    String fName = rs.getString("firstName");
                    String lName = rs.getString("lastName");
                    boolean isFollowed = rs.getBoolean("isFollowed");
                    String lastDate = rs.getString("lastActiveDate");
                    
                    if (lastDate == null) {
                        lastDate = "Unknown";
                    }
                    
                    // FIXED ORDER: matches your FollowableUser constructor
                    // (String, String, String, boolean, String)
                    users.add(new FollowableUser(uId, fName, lName, isFollowed, lastDate));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return users;
    }

    public boolean followUser(String followerId, String followingId) {
        String sql = "INSERT IGNORE INTO follows (followerId, followingId) VALUES (?, ?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, followerId);
            ps.setString(2, followingId);
            return ps.executeUpdate() >= 0;
        } catch (SQLException e) {
            return false;
        }
    }

    public boolean unfollowUser(String followerId, String followingId) {
        String sql = "DELETE FROM follows WHERE followerId = ? AND followingId = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, followerId);
            ps.setString(2, followingId);
            return ps.executeUpdate() >= 0;
        } catch (SQLException e) {
            return false;
        }
    }
}