# Spring PetClinic Sample Application 

This project is copied from the original [Spring PetClinic](https://github.com/spring-projects/spring-petclinic) and 
customized to the way I like to build my spring boot projects.

This as a template for my new startup projects using Spring Boot.

## Layered architecture

```
          +----------------------------------------------------+
          | Endpoint - deals with http/REST, error handling    |
          |                         etc                        |
          +----------------------------------------------------+
                               |
                               v
          +----------------------------------------------------+
          | Controller - deals with non-business concerns      |
          | like model to DTO translation, security, session   |
          |                     management                     |
          +----------------------------------------------------+
                               |
                               v
          +----------------------------------------------------+
          | Model - contains business logic - deals with       |
          |             domain level objects                   |
          +----------------------------------------------------+
                               |
                               v
          +----------------------------------------------------+
          | Repository - Repositories that fire SQL against    |
          |         database - serves Entity Objects           |
          +----------------------------------------------------+
                               |
                               v
          +----------------------------------------------------+
          |                Database                            |
          +----------------------------------------------------+
```

## Demo data

Run with the `demo` profile to seed sample owners, pets, vets and visits:

```bash
mvn clean install -DskipTests
mvn -pl petclinic-ui spring-boot:run -Dspring-boot.run.profiles=demo
```

Data is added only when the database has no owners or vets.

## Stylesheet

`petclinic.css` is not committed. The build compiles it from `petclinic-ui/src/main/scss/`, which imports Bootstrap from its webjar.
The first build downloads the Dart Sass compiler from GitHub and caches it. After editing SCSS, run `mvn -pl petclinic-ui process-resources`.

## License

The Spring PetClinic sample application is released under version 2.0 of the [Apache License](https://www.apache.org/licenses/LICENSE-2.0).

The changes in this project is also licensed under [Apache License](LICENSE).
