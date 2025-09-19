# Run the application
This is a Java 21 application.

To run the application execute: 
`mvn spring-boot:run`

### First step is to obtain an access token using this endpoint (enter any username):

`curl -X 'GET' \
'http://localhost:8080/api/weather/token/hernan' \
-H 'accept: */*'`

You can then call the main endpoint using that token from swagger/curl or any API Client tool of your choice:

`curl -X 'GET' \
'http://localhost:8080/api/weather/v1/Tokyo' \
-H 'accept: application/json' \
-H 'Authorization: Bearer eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJoZXJjaHUiLCJpYXQiOjE3NTgyMjk0NTEsImV4cCI6MTc1ODMxNTg1MX0.L0e_8cBsEHyCduapSBLPm5ybnfkUbikoERnvVUqDHCc'`


# Swagger documentation
Check swagger documentation at:
http://localhost:8080/swagger-ui/index.html

# Health check
http://localhost:8080/actuator/health

# Run the tests
If you want to run the tests, execute:
`mvn test`

---
# Weather Back-End Developer Challenge 

In this single-endpoint app you can retrieve the weather conditions of several Japan cities.

---
#### Run the app from inside docker container:

1. Build locally:

`docker build -t interview-weather .`

2. Run:

`docker run -p 8081:8080 interview-weather`

3. Check swagger in the browser:
   http://localhost:8081/swagger-ui/index.html

---
## Dependencies used by this project:

| Dependency                                        | Version   | Scope   | Purpose                                           |
|---------------------------------------------------|-----------|---------|---------------------------------------------------|
| spring-boot-starter-actuator                      | (managed) | main    | Production-ready features (health, metrics, etc.) |
| spring-boot-starter-web                           | (managed) | main    | REST API with Spring MVC and embedded Tomcat      |
| spring-boot-starter-security                      | (managed) | main    | Security and authentication                       |
| lombok                                            | 1.18.30   | main    | Reduces boilerplate code with annotations         |
| spring-boot-starter-test                          | (managed) | test    | Testing utilities (JUnit, AssertJ, Mockito, etc.) |
| jjwt-api                                          | 0.11.5    | main    | JWT API                                           |
| jjwt-impl                                         | 0.11.5    | runtime | JWT implementation                                |
| jjwt-jackson                                      | 0.11.5    | runtime | JWT JSON serialization/deserialization with Jackson |
| springdoc-openapi-starter-webmvc-ui               | 2.3.0     | main    | API documentation and Swagger UI                  |
