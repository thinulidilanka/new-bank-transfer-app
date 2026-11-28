# Bank Transfer System (Assignment 01)

Spring Boot + Thymeleaf + Spring Data JPA + H2 (default) or MySQL + Lombok.

Demonstrates:
* `@Transactional` - a money transfer between two customers either fully succeeds or is fully rolled back
* `@Query` - JPQL, native SQL and UPDATE queries written in the repository interfaces

## Run
1. On Windows, run `mvnw.cmd spring-boot:run` from the project directory. This uses the checked-in wrapper and does not require Maven to be installed globally.
2. Open http://localhost:8080. H2 runs in-memory by default, and sample customers are created on first start.

To use MySQL instead of the default H2 database, set `DB_URL`, `DB_USERNAME`,
`DB_PASSWORD`, and `DB_DRIVER` in the environment. The default MySQL driver is
`com.mysql.cj.jdbc.Driver`.
"# Assignment_Grading" 
"# Bank_Tranfer_App" 
