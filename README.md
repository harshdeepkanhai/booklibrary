# Book Library API

A REST API for managing a book collection, built with **Spring Boot 3.5** and **Java 21**.

This is Week 2 of a self-directed Java/Spring Boot curriculum, following [inventory-cli-java](https://github.com/harshdeepkanhai/inventory-cli-java) (Week 1, pure Java). The goal here was to take the same three-layer structure from the CLI project and rebuild it as a real HTTP service — learning dependency injection, REST controllers, and Spring's component model along the way.

---

## What it does

A simple in-memory library. Books have an id, title, and author. The API supports full CRUD over HTTP, returns proper status codes, and serializes everything to JSON automatically.

No database yet — storage is a `HashMap` inside the service layer. That's deliberate: this week was about understanding _Spring_, not persistence. The database arrives in the next iteration.

---

## Tech stack

| Layer     | Choice              | Why                                        |
| --------- | ------------------- | ------------------------------------------ |
| Language  | Java 21             | Current LTS                                |
| Framework | Spring Boot 3.5.x   | Stable, well-documented                    |
| Build     | Maven               | Broader tutorial coverage than Gradle      |
| Server    | Embedded Tomcat     | Ships inside the jar — no separate install |
| Storage   | In-memory `HashMap` | Intentional for this stage                 |

---

## Project structure

```
src/main/java/com/harshdeepkanhai/booklibrary/
├── BooklibraryApplication.java   # entry point — @SpringBootApplication
├── Book.java                     # the model
├── BookService.java              # business logic — @Service
├── BookController.java           # HTTP endpoints — @RestController
└── AdminController.java          # second controller (used to demonstrate bean sharing)
```

The layering mirrors the Week 1 CLI project exactly:

```
Item   →  Inventory     →  Main             (Week 1, CLI)
Book   →  BookService   →  BookController   (Week 2, REST)
```

Knowledge flows one direction only. `Book` knows nothing above it, which is why it could be dropped into a different project unchanged.

---

## Running it

**Requirements:** JDK 21+

```bash
git clone https://github.com/harshdeepkanhai/booklibrary.git
cd booklibrary
./mvnw spring-boot:run
```

On Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

The app starts on **http://localhost:8080**. Three books are pre-loaded at startup.

---

## Endpoints

| Method   | Path           | Description                        | Success | Not found |
| -------- | -------------- | ---------------------------------- | ------- | --------- |
| `GET`    | `/books`       | List all books                     | `200`   | —         |
| `GET`    | `/books/{id}`  | Get one book                       | `200`   | `404`     |
| `POST`   | `/books`       | Add a book                         | `200`   | —         |
| `DELETE` | `/books/{id}`  | Remove a book                      | `200`   | `404`     |
| `GET`    | `/admin/books` | List all books (second controller) | `200`   | —         |

### Examples

Get all books:

```bash
curl.exe http://localhost:8080/books
```

Get one book:

```bash
curl.exe -i http://localhost:8080/books/1
```

Add a book:

```bash
curl.exe -X POST http://localhost:8080/books \
  -H "Content-Type: application/json" \
  -d "{\"title\":\"Dune\",\"author\":\"Frank Herbert\"}"
```

Delete a book:

```bash
curl.exe -X DELETE http://localhost:8080/books/1
```

> **PowerShell note:** use `curl.exe`, not `curl`. PowerShell aliases `curl` to `Invoke-WebRequest`, which doesn't understand `-X`, `-d`, or `@file` and will return `400 Bad Request`. Check with `Get-Alias curl`.

---

## Notes from building this

### Dependency injection — what it actually buys you

The controller doesn't create its own service. Spring creates one and passes it in:

```java
@RestController
@RequestMapping("/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {   // Spring injects this
        this.bookService = bookService;
    }
}
```

To understand _why_ this matters, I deliberately broke it — replaced the injection with `private BookService bookService = new BookService();` and added a second controller that was still properly injected. Then I POSTed a book through the broken controller and looked for it through the other one.

It wasn't there.

The POST returned `200 OK` with `{"id": 5, ...}` — but the shared service still held only ids 1, 2, 3. Two `BookService` objects existed, each with its own `HashMap` and its own `nextId` counter. The mismatched id was the giveaway.

**That's the lesson:** Spring creates _one_ instance per type (a singleton bean) and gives that same instance to everyone who asks. Calling `new` yourself creates a private, isolated object that nobody else can see. The failure is silent — no crash, no warning, just data quietly going nowhere.

### Component scanning is directional

Spring scans starting at the package containing `@SpringBootApplication` and walks **downward only**.

- `com.harshdeepkanhai.booklibrary.service.BookService` → found (nested underneath)
- `com.harshdeepkanhai.inventory.SomeService` → invisible (sibling package, outside the tree)

A misplaced class doesn't fail at compile time. It boots fine, then throws _"No qualifying bean of type X available"_ at runtime — a confusing error for what's really just a folder in the wrong place.

### Status codes carry meaning

`GET /books/99` for a nonexistent book returns `404` with an empty body, not `200` with `null`. A `200` would be a lie — it claims the request succeeded. The empty body on a 404 is correct: the status code has already said everything there is to say.

Implemented with `ResponseEntity`, which lets a controller method control the status code rather than always returning `200`.

### Coming from Python

| Flask                      | Spring Boot                                         |
| -------------------------- | --------------------------------------------------- |
| `@app.route("/books")`     | `@GetMapping("/books")`                             |
| `jsonify(data)`            | automatic — return the object, Spring serializes it |
| `.env`                     | `application.properties`                            |
| `pip` + `requirements.txt` | Maven + `pom.xml`                                   |
| Gunicorn (separate)        | embedded Tomcat (built in)                          |
| passing objects manually   | dependency injection                                |

The biggest adjustment was dependency injection. In Python you construct what you need and pass it around. In Spring you declare what you need in the constructor and the framework supplies it — inverted control, and it takes a moment to stop reaching for `new`.

---

## What's next

- Replace the `HashMap` with a real database (JPA + H2, then PostgreSQL)
- Add an `Author` entity and a many-to-many relationship
- Bean validation on incoming requests
- Automated tests (JUnit + MockMvc) — currently everything is verified manually with curl
- OpenAPI/Swagger docs

---

## Related

- [inventory-cli-java](https://github.com/harshdeepkanhai/inventory-cli-java) — Week 1, the same architecture as a pure-Java CLI
