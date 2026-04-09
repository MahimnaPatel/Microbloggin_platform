# Micro Blogging Platform

## Team Members & Contributions

Mahimna

* Hashtag Search
* Bookmark-related functionality

Pavan

* Like feature
* Bookmark toggle
* Bookmarks page

Mo

* Comments system
* Input validation
* User profile

Cole

* People page
* Follow functionality

Aidan (Database)

* Database design
* Hashtag support
* Home feed queries

## How to Run the Project

Prerequisites:

* Java (JDK 17 or higher)
* Maven
* MySQL (or configured database)

Steps:

1. Clone the repository:
   git clone https://github.com/MahimnaPatel/P2_micro_blogging_project.git
   cd P2_micro_blogging_project

2. Set up the database:

   * Create a database (example: microblog_db)
   * Run SQL scripts provided in the project

3. Configure application properties:

   * Update database URL
   * Enter username and password

4. Run the application:
   mvn spring-boot:run -Dspring-boot.run.jvmArguments='-Dserver.port=8081'

5. Open in browser:
   http://localhost:8081

## Code Structure

UI:

* Location: /templates or frontend components
* Handles like button, bookmark toggle, bookmarks page display

Controller:

* Location: /controller/PostController.java
* Handles API requests for likes and bookmarks

Service:

* Location: /service/PostService.java
* Contains business logic for like and bookmark features

SQL / Schema Additions:

* Tables:
  BOOKMARKS(user_id, post_id)
  LIKES(user_id, post_id)
* Defines relationships between users and posts

## Other Features
Feature: Like + Bookmark Toggle + Bookmarks Page

Description:
Bookmarks + likes + Bookmarks page(Pavan)

* Users can like/unlike posts, bookmark/unbookmark posts, and view all bookmarked posts on a separate page.

Hashtag Search (Mahimna)

* Search posts using hashtags

Comments + Validation (Mo)

* Add comments with input validation

People + Follow (Cole)

* View users and follow/unfollow them

Database + Feed (Aidan)

* Designed database schema
* Implemented optimized home feed queries

## External Resources

* Spring Boot Documentation
* MySQL Documentation
* Stack Overflow
* GeeksforGeeks
* YouTube tutorials (Spring Boot, REST APIs)

## Notes

* Ensure database is running before starting backend
* Default port: 8081
* Update configurations if needed
