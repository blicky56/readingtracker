# Readshelf

Readshelf is a personal book tracking web application built with Spring Boot. Search for books, add them to your library, and track your reading progress — all in one place.

Book data is fetched and parsed from [StoryGraph](https://app.thestorygraph.com) using Jsoup, and cached locally in an embedded H2 database to avoid redundant requests.

## How it works

1. Open the **Search** page and type a book title or author name.
2. Readshelf parses live results from StoryGraph and displays them with cover, author, page count, and genres.
3. Choose a reading status — *To Read*, *Currently Reading*, or *Read* — and add the book to your library.
4. In the **Library** page, track your progress (pages read), set a rating (1–5 stars), add personal notes, and update the reading status at any time.
5. Search results are cached for 6 hours so repeated queries don't hit the external site.

## Tech stack

| Layer      | Technology                              |
|------------|-----------------------------------------|
| Language   | Java 17                                 |
| Framework  | Spring Boot 3.x, Spring Web, Spring MVC |
| Database   | H2 (embedded, file-based)               |
| ORM        | Spring Data JPA / Hibernate             |
| Templating | Thymeleaf                               |
| Parser     | Jsoup                                   |
| Utils      | Lombok, Jackson                         |

## Running the project

```bash
./mvnw spring-boot:run
```

The app starts at `http://localhost:8080`.  
H2 console is available at `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:file:./data/readingtracker`).