-- ==========================================================
-- PROJECT 2: MICROBLOGGING PLATFORM - DML QUERIES
-- Role: Database Lead
-- ==========================================================

-- 1. HOME FEED RETRIEVAL
-- Purpose: Fetches posts from the logged-in user and everyone they follow.
-- Requirement: Sorted by most recent, formatted date: "Mar 07, 2025, 10:54 PM"
-- URL: http://localhost:8081/
SELECT p.*, u.firstName, u.lastName, 
       DATE_FORMAT(p.created_at, '%b %d, %Y, %h:%i %p') as formattedDate,
       (SELECT COUNT(*) FROM likes WHERE postId = p.postId) as heartCount,
       (SELECT COUNT(*) FROM post WHERE parent_id = p.postId) as commentCount,
       EXISTS(SELECT 1 FROM likes WHERE postId = p.postId AND userId = 1) as isHearted
FROM post p 
JOIN user u ON p.userId = u.userId 
WHERE p.parent_id IS NULL 
AND (p.userId = 1 OR p.userId IN (SELECT followingId FROM follows WHERE followerId = 1)) 
ORDER BY p.created_at DESC;


-- 2. CREATE NEW POST
-- Purpose: Inserts a new post into the database.
-- URL: http://localhost:8081/createpost
INSERT INTO post (userId, content, created_at) VALUES (1, 'Hello #UGA #Databases', NOW());


-- 3. HASHTAG PROCESSING (Many-to-Many)
-- Purpose: Ensures hashtags exist and links them to the new post.
-- These are used inside the processHashtags transaction.
INSERT IGNORE INTO hashtag (name) VALUES ('uga');

INSERT INTO post_hashtag (postId, hashtag_id) 
SELECT 501, id FROM hashtag WHERE name = 'uga';


-- 4. HASHTAG SEARCH (AND Logic)
-- Purpose: Finds posts that contain specific hashtags.
-- URL: http://localhost:8081/hashtagsearch?hashtags=uga
SELECT p.*, u.firstName, u.lastName, 
       DATE_FORMAT(p.created_at, '%b %d, %Y, %h:%i %p') as formattedDate 
FROM post p 
JOIN user u ON p.userId = u.userId 
WHERE p.postId IN (
    SELECT ph.postId FROM post_hashtag ph 
    JOIN hashtag h ON ph.hashtag_id = h.id 
    WHERE h.name IN ('uga') 
    GROUP BY ph.postId 
    HAVING COUNT(DISTINCT h.name) = 1
) 
ORDER BY p.created_at DESC;


-- 5. NEW NON-TRIVIAL FEATURE: TRENDING HASHTAGS
-- Purpose: Ranks hashtags by usage frequency in the last 7 days.
-- URL: http://localhost:8081/ (Displayed in Sidebar)
SELECT h.name 
FROM hashtag h 
JOIN post_hashtag ph ON h.id = ph.hashtag_id 
JOIN post p ON ph.postId = p.postId 
WHERE p.created_at >= DATE_SUB(NOW(), INTERVAL 7 DAY) 
GROUP BY h.id 
ORDER BY COUNT(ph.postId) DESC 
LIMIT 5;