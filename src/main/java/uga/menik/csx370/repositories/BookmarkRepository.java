package uga.menik.csx370.repositories;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

@Repository
public class BookmarkRepository {

    private final DataSource dataSource;

    @Autowired
    public BookmarkRepository(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public List<String> findBookmarkedPostIdsByUserId(String userId) throws SQLException {
        String sql = "SELECT postId FROM bookmark WHERE userId = ? ORDER BY created_at DESC";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, userId);
            List<String> postIds = new ArrayList<>();
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    postIds.add(rs.getString("postId"));
                }
            }
            return postIds;
        }
    }
}

