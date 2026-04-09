package uga.menik.csx370.services;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import uga.menik.csx370.models.Comment;
import uga.menik.csx370.models.ExpandedPost;
import uga.menik.csx370.models.Post;
import uga.menik.csx370.models.User;

// handles all post/comment related db queries
@Service
public class PostService {

    private final DataSource dataSource;

    @Autowired
    public PostService(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    // gets all posts by a specific user, newest first — used by profile page
    public List<Post> getPostsByUser(String userId, String loggedInUserId) throws SQLException {
        final String sql =
            "SELECT p.postId, p.content, " +
            "DATE_FORMAT(p.created_at, '%b %d, %Y, %h:%i %p') AS postDate, " +
            "u.userId, u.firstName, u.lastName, " +
            "(SELECT COUNT(*) FROM likes l WHERE l.postId = p.postId) AS heartsCount, " +
            "(SELECT COUNT(*) FROM post c WHERE c.parent_id = p.postId AND c.is_comment = TRUE) AS commentsCount, " +
            "(SELECT COUNT(*) FROM likes l WHERE l.postId = p.postId AND l.userId = ?) AS isHearted, " +
            "(SELECT COUNT(*) FROM bookmark b WHERE b.postId = p.postId AND b.userId = ?) AS isBookmarked " +
            "FROM post p " +
            "JOIN user u ON p.userId = u.userId " +
            "WHERE p.userId = ? AND p.is_comment = FALSE " +
            "ORDER BY p.created_at DESC";

        List<Post> posts = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, loggedInUserId);
            pstmt.setString(2, loggedInUserId);
            pstmt.setString(3, userId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    User user = new User(
                        rs.getString("userId"),
                        rs.getString("firstName"),
                        rs.getString("lastName")
                    );
                    posts.add(new Post(
                        rs.getString("postId"),
                        rs.getString("content"),
                        rs.getString("postDate"),
                        user,
                        rs.getInt("heartsCount"),
                        rs.getInt("commentsCount"),
                        rs.getInt("isHearted") == 1,
                        rs.getInt("isBookmarked") == 1
                    ));
                }
            }
        }
        return posts;
    }

    // gets home timeline posts for a user — used by home page
    public List<Post> getHomeFeed(String loggedInUserId) throws SQLException {
        final String sql =
            "SELECT p.postId, p.content, " +
            "DATE_FORMAT(p.created_at, '%b %d, %Y, %h:%i %p') AS postDate, " +
            "u.userId, u.firstName, u.lastName, " +
            "(SELECT COUNT(*) FROM likes l WHERE l.postId = p.postId) AS heartsCount, " +
            "(SELECT COUNT(*) FROM post c WHERE c.parent_id = p.postId AND c.is_comment = TRUE) AS commentsCount, " +
            "(SELECT COUNT(*) FROM likes l WHERE l.postId = p.postId AND l.userId = ?) AS isHearted, " +
            "(SELECT COUNT(*) FROM bookmark b WHERE b.postId = p.postId AND b.userId = ?) AS isBookmarked " +
            "FROM post p " +
            "JOIN user u ON p.userId = u.userId " +
            "WHERE p.is_comment = FALSE AND (p.userId = ? OR p.userId IN " +
            "(SELECT f.followingId FROM follows f WHERE f.followerId = ?)) " +
            "ORDER BY p.created_at DESC";

        List<Post> posts = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, loggedInUserId);
            pstmt.setString(2, loggedInUserId);
            pstmt.setString(3, loggedInUserId);
            pstmt.setString(4, loggedInUserId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    User user = new User(
                        rs.getString("userId"),
                        rs.getString("firstName"),
                        rs.getString("lastName")
                    );
                    posts.add(new Post(
                        rs.getString("postId"),
                        rs.getString("content"),
                        rs.getString("postDate"),
                        user,
                        rs.getInt("heartsCount"),
                        rs.getInt("commentsCount"),
                        rs.getInt("isHearted") == 1,
                        rs.getInt("isBookmarked") == 1
                    ));
                }
            }
        }
        return posts;
    }

    // gets one post with all its comments — used by /post/{postId}
    // comments are ordered oldest to newest per requirements
    public List<ExpandedPost> getExpandedPost(String postId, String loggedInUserId) throws SQLException {
        final String postSql =
            "SELECT p.postId, p.content, " +
            "DATE_FORMAT(p.created_at, '%b %d, %Y, %h:%i %p') AS postDate, " +
            "u.userId, u.firstName, u.lastName, " +
            "(SELECT COUNT(*) FROM likes l WHERE l.postId = p.postId) AS heartsCount, " +
            "(SELECT COUNT(*) FROM post c WHERE c.parent_id = p.postId AND c.is_comment = TRUE) AS commentsCount, " +
            "(SELECT COUNT(*) FROM likes l WHERE l.postId = p.postId AND l.userId = ?) AS isHearted, " +
            "(SELECT COUNT(*) FROM bookmark b WHERE b.postId = p.postId AND b.userId = ?) AS isBookmarked " +
            "FROM post p " +
            "JOIN user u ON p.userId = u.userId " +
            "WHERE p.postId = ? AND p.is_comment = FALSE";

        final String commentSql =
            "SELECT c.postId AS commentId, c.content, " +
            "DATE_FORMAT(c.created_at, '%b %d, %Y, %h:%i %p') AS postDate, " +
            "u.userId, u.firstName, u.lastName " +
            "FROM post c " +
            "JOIN user u ON c.userId = u.userId " +
            "WHERE c.parent_id = ? AND c.is_comment = TRUE " +
            "ORDER BY c.created_at ASC";

        List<ExpandedPost> result = new ArrayList<>();
        try (Connection conn = dataSource.getConnection()) {
            String pId = null, content = null, postDate = null;
            User postUser = null;
            int heartsCount = 0, commentsCount = 0;
            boolean isHearted = false, isBookmarked = false;

            try (PreparedStatement pstmt = conn.prepareStatement(postSql)) {
                pstmt.setString(1, loggedInUserId);
                pstmt.setString(2, loggedInUserId);
                pstmt.setString(3, postId);

                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        pId = rs.getString("postId");
                        content = rs.getString("content");
                        postDate = rs.getString("postDate");
                        postUser = new User(
                            rs.getString("userId"),
                            rs.getString("firstName"),
                            rs.getString("lastName")
                        );
                        heartsCount = rs.getInt("heartsCount");
                        commentsCount = rs.getInt("commentsCount");
                        isHearted = rs.getInt("isHearted") == 1;
                        isBookmarked = rs.getInt("isBookmarked") == 1;
                    }
                }
            }

            if (pId == null) {
                return result;
            }

            List<Comment> comments = new ArrayList<>();
            try (PreparedStatement cstmt = conn.prepareStatement(commentSql)) {
                cstmt.setString(1, postId);
                try (ResultSet rs = cstmt.executeQuery()) {
                    while (rs.next()) {
                        User commentUser = new User(
                            rs.getString("userId"),
                            rs.getString("firstName"),
                            rs.getString("lastName")
                        );
                        comments.add(new Comment(
                            rs.getString("commentId"),
                            rs.getString("content"),
                            rs.getString("postDate"),
                            commentUser
                        ));
                    }
                }
            }

            result.add(new ExpandedPost(pId, content, postDate, postUser,
                heartsCount, commentsCount, isHearted, isBookmarked, comments));
        }
        return result;
    }

    public boolean addComment(String postId, String userId, String content) throws SQLException {
        final String sql =
            "INSERT INTO post (userId, content, is_comment, parent_id) VALUES (?, ?, TRUE, ?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, userId);
            pstmt.setString(2, content);
            pstmt.setString(3, postId);
            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean toggleLike(String postId, String userId) throws SQLException {
        try (Connection conn = dataSource.getConnection()) {
            final String checkSql = "SELECT COUNT(*) FROM likes WHERE postId = ? AND userId = ?";
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setString(1, postId);
                checkStmt.setString(2, userId);
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        final String deleteSql = "DELETE FROM likes WHERE postId = ? AND userId = ?";
                        try (PreparedStatement deleteStmt = conn.prepareStatement(deleteSql)) {
                            deleteStmt.setString(1, postId);
                            deleteStmt.setString(2, userId);
                            return deleteStmt.executeUpdate() > 0;
                        }
                    } else {
                        final String insertSql = "INSERT INTO likes (postId, userId) VALUES (?, ?)";
                        try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                            insertStmt.setString(1, postId);
                            insertStmt.setString(2, userId);
                            return insertStmt.executeUpdate() > 0;
                        }
                    }
                }
            }
        }
    }

    public boolean toggleBookmark(String postId, String userId) throws SQLException {
        try (Connection conn = dataSource.getConnection()) {
            final String checkSql = "SELECT COUNT(*) FROM bookmark WHERE postId = ? AND userId = ?";
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setString(1, postId);
                checkStmt.setString(2, userId);
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        final String deleteSql = "DELETE FROM bookmark WHERE postId = ? AND userId = ?";
                        try (PreparedStatement deleteStmt = conn.prepareStatement(deleteSql)) {
                            deleteStmt.setString(1, postId);
                            deleteStmt.setString(2, userId);
                            return deleteStmt.executeUpdate() > 0;
                        }
                    } else {
                        final String insertSql = "INSERT INTO bookmark (postId, userId) VALUES (?, ?)";
                        try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                            insertStmt.setString(1, postId);
                            insertStmt.setString(2, userId);
                            return insertStmt.executeUpdate() > 0;
                        }
                    }
                }
            }
        }
    }

    public List<Post> getBookmarkedPosts(String loggedInUserId) throws SQLException {
        final String sql =
            "SELECT p.postId, p.content, " +
            "DATE_FORMAT(p.created_at, '%b %d, %Y, %h:%i %p') AS postDate, " +
            "u.userId, u.firstName, u.lastName, " +
            "(SELECT COUNT(*) FROM likes l WHERE l.postId = p.postId) AS heartsCount, " +
            "(SELECT COUNT(*) FROM post c WHERE c.parent_id = p.postId AND c.is_comment = TRUE) AS commentsCount, " +
            "(SELECT COUNT(*) FROM likes l WHERE l.postId = p.postId AND l.userId = ?) AS isHearted, " +
            "(SELECT COUNT(*) FROM bookmark b2 WHERE b2.postId = p.postId AND b2.userId = ?) AS isBookmarked " +
            "FROM post p " +
            "JOIN user u ON p.userId = u.userId " +
            "JOIN bookmark b ON b.postId = p.postId " +
            "WHERE b.userId = ? AND p.is_comment = FALSE " +
            "ORDER BY p.created_at DESC";

        List<Post> posts = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, loggedInUserId);
            pstmt.setString(2, loggedInUserId);
            pstmt.setString(3, loggedInUserId);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    User user = new User(
                        rs.getString("userId"),
                        rs.getString("firstName"),
                        rs.getString("lastName")
                    );
                    posts.add(new Post(
                        rs.getString("postId"),
                        rs.getString("content"),
                        rs.getString("postDate"),
                        user,
                        rs.getInt("heartsCount"),
                        rs.getInt("commentsCount"),
                        rs.getInt("isHearted") == 1,
                        rs.getInt("isBookmarked") == 1
                    ));
                }
            }
        }
        return posts;
    }

    public List<Post> getPostsByHashtags(String hashtags, String loggedInUserId) throws SQLException {
        List<Post> posts = new ArrayList<>();

        if (hashtags == null || hashtags.isBlank()) {
            return posts;
        }

        String[] tags = hashtags.trim().split("\\s+");

        List<String> cleanTags = new ArrayList<>();
        for (String tag : tags) {
            if (tag.startsWith("#") && tag.length() > 1) {
                cleanTags.add(tag.substring(1).toLowerCase());
            } else if (!tag.isBlank()) {
                cleanTags.add(tag.toLowerCase());
        }
    }

        if (cleanTags.isEmpty()) {
            return posts;
        }

        StringBuilder sql = new StringBuilder(
            "SELECT p.postId, p.content, " +
            "DATE_FORMAT(p.created_at, '%b %d, %Y, %h:%i %p') AS postDate, " +
            "u.userId, u.firstName, u.lastName, " +
            "(SELECT COUNT(*) FROM likes l WHERE l.postId = p.postId) AS heartsCount, " +
            "(SELECT COUNT(*) FROM post c WHERE c.parent_id = p.postId AND c.is_comment = TRUE) AS commentsCount, " +
            "(SELECT COUNT(*) FROM likes l WHERE l.postId = p.postId AND l.userId = ?) AS isHearted, " +
            "(SELECT COUNT(*) FROM bookmark b WHERE b.postId = p.postId AND b.userId = ?) AS isBookmarked " +
            "FROM post p " +
            "JOIN user u ON p.userId = u.userId " +
            "JOIN post_hashtag ph ON ph.postId = p.postId " +
            "JOIN hashtag h ON h.id = ph.hashtag_id " +
            "WHERE p.is_comment = FALSE AND h.name IN ("
        );

        for (int i = 0; i < cleanTags.size(); i++) {
            sql.append("?");
            if (i < cleanTags.size() - 1) {
                sql.append(", ");
            }
        }

        sql.append(") GROUP BY p.postId, p.content, p.created_at, u.userId, u.firstName, u.lastName ");
        sql.append("HAVING COUNT(DISTINCT h.name) = ? ");
        sql.append("ORDER BY p.created_at DESC");

        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {

            int index = 1;
            pstmt.setString(index++, loggedInUserId);
            pstmt.setString(index++, loggedInUserId);

            for (String tag : cleanTags) {
                pstmt.setString(index++, tag);
            }

            pstmt.setInt(index, cleanTags.size());

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    User user = new User(
                        rs.getString("userId"),
                        rs.getString("firstName"),
                        rs.getString("lastName")
                    );
                    posts.add(new Post(
                        rs.getString("postId"),
                        rs.getString("content"),
                        rs.getString("postDate"),
                        user,
                        rs.getInt("heartsCount"),
                        rs.getInt("commentsCount"),
                        rs.getInt("isHearted") == 1,
                        rs.getInt("isBookmarked") == 1
                    ));
                }
            }
        }

        return posts;
    }

    public boolean createPost(String userId, String content) throws SQLException {
        final String insertPostSql = "INSERT INTO post (userId, content) VALUES (?, ?)";
        final String findHashtagSql = "SELECT id FROM hashtag WHERE name = ?";
        final String insertHashtagSql = "INSERT INTO hashtag (name) VALUES (?)";
        final String insertPostHashtagSql = "INSERT INTO post_hashtag (postId, hashtag_id) VALUES (?, ?)";

        Pattern hashtagPattern = Pattern.compile("#(\\w+)");
        Matcher matcher = hashtagPattern.matcher(content);
        Set<String> hashtags = new LinkedHashSet<>();

        while (matcher.find()) {
            hashtags.add(matcher.group(1).toLowerCase());
        }

        try (Connection conn = dataSource.getConnection()) {
            conn.setAutoCommit(false);

            try {
                int postId;

                try (PreparedStatement pstmt = conn.prepareStatement(insertPostSql, Statement.RETURN_GENERATED_KEYS)) {
                    pstmt.setString(1, userId);
                    pstmt.setString(2, content);

                    if (pstmt.executeUpdate() <= 0) {
                        conn.rollback();
                        return false;
                    }

                    try (ResultSet rs = pstmt.getGeneratedKeys()) {
                        if (!rs.next()) {
                            conn.rollback();
                            return false;
                        }
                        postId = rs.getInt(1);
                    }
                }

                for (String hashtag : hashtags) {
                    int hashtagId;

                    try (PreparedStatement findStmt = conn.prepareStatement(findHashtagSql)) {
                        findStmt.setString(1, hashtag);

                        try (ResultSet rs = findStmt.executeQuery()) {
                            if (rs.next()) {
                                hashtagId = rs.getInt("id");
                            } else {
                                try (PreparedStatement insertStmt = conn.prepareStatement(insertHashtagSql, Statement.RETURN_GENERATED_KEYS)) {
                                    insertStmt.setString(1, hashtag);
                                    insertStmt.executeUpdate();

                                    try (ResultSet generated = insertStmt.getGeneratedKeys()) {
                                        if (!generated.next()) {
                                            conn.rollback();
                                            return false;
                                        }
                                        hashtagId = generated.getInt(1);
                                    }
                                }
                            }
                        }
                    }

                    try (PreparedStatement linkStmt = conn.prepareStatement(insertPostHashtagSql)) {
                        linkStmt.setInt(1, postId);
                        linkStmt.setInt(2, hashtagId);
                        linkStmt.executeUpdate();
                    }
                }

                conn.commit();
                return true;
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public List<String> getTrendingHashtags() {
        List<String> trending = new ArrayList<>();
        String sql = "SELECT h.name FROM hashtag h JOIN post_hashtag ph ON h.id = ph.hashtag_id " +
                     "GROUP BY h.id ORDER BY COUNT(ph.postId) DESC LIMIT 5";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                trending.add(rs.getString("name"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return trending;
    }

}