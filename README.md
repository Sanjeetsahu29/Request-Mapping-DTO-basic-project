# 🚀 Spring Boot: Request Mapping & DTO Deep Dive

> A hands-on guide to understanding **@RequestMapping**, its variants, and the power of **DTOs** in Spring Boot — illustrated with real code examples.

---

## 📋 Table of Contents

- [What is Request Mapping?](#-what-is-request-mapping)
- [The Annotations Explained](#-the-annotations-explained)
- [Path Variable](#-pathvariable)
- [Request Param](#-requestparam)
- [What is a DTO?](#-what-is-a-dto-data-transfer-object)
- [DTO Deep Dive](#-dto-deep-dive--userDto)
- [How It All Connects](#-how-it-all-connects)
- [API Endpoint Reference](#-api-endpoint-reference)
- [Best Practices](#-best-practices)

---

## 🗺️ What is Request Mapping?

**Request Mapping** is how Spring Boot connects an incoming HTTP request (a URL + HTTP method) to a specific Java method in your controller.

Think of it like a **traffic director** 🚦 — when a request comes in, Spring looks at the URL path and HTTP method, then routes it to the right method in your code.

```
Client sends: GET /users/Sanjeet
                    ↓
Spring Boot reads the URL + method
                    ↓
Finds matching @GetMapping("/{name}") method
                    ↓
Executes getUserName("Sanjeet")
                    ↓
Returns: "Your name is Sanjeet"
```

---

## 🏷️ The Annotations Explained

### `@RestController`
Marks this class as a REST API controller. Every method returns data directly (JSON, String, etc.) — not a view/template.

```java
@RestController  // = @Controller + @ResponseBody
public class userController { ... }
```

---

### `@RequestMapping`
Sets the **base URL path** for all routes in a controller. Every endpoint inside this class will be prefixed with `/users`.

```java
@RequestMapping(path = "/users")
public class userController { ... }
```

| Without `@RequestMapping` | With `@RequestMapping(path="/users")` |
|--------------------------|---------------------------------------|
| GET `/message`           | GET `/users`                          |
| GET `/name`              | GET `/users/{name}`                   |
| GET `/info`              | GET `/users/defaultUser`              |

---

### `@GetMapping`
A shortcut for `@RequestMapping(method = RequestMethod.GET)`. Maps **HTTP GET** requests to a method.

```java
// Maps to: GET /users
@GetMapping
public String message() {
    return "Hello, It's me Sanjeet, the default user";
}
```

> 💡 Similarly, there's `@PostMapping`, `@PutMapping`, `@DeleteMapping`, and `@PatchMapping` for other HTTP methods.

---

## 🔗 `@PathVariable`

Used to extract a value **directly from the URL path**. The variable in the URL is marked with `{}`.

```java
// Maps to: GET /users/{name}  →  e.g., GET /users/Sanjeet
@GetMapping("/{name}")
public String getUserName(@PathVariable String name) {
    return "Your name is " + name;
}
```

**How it works:**

```
Request URL:   GET /users/Sanjeet
                         ↑
                   @PathVariable extracts "Sanjeet"
                   and injects it into String name
```

| URL Called           | `name` value | Response                  |
|----------------------|--------------|---------------------------|
| `GET /users/Sanjeet` | `"Sanjeet"`  | `"Your name is Sanjeet"`  |
| `GET /users/Ravi`    | `"Ravi"`     | `"Your name is Ravi"`     |
| `GET /users/123`     | `"123"`      | `"Your name is 123"`      |

---

## 🔍 `@RequestParam`

Used to extract values from the **query string** of the URL (the part after `?`).

```java
// Maps to: GET /users/customUserInfo?name=...&batch=...
@GetMapping(path = "/customUserInfo")
public String getCustomUserInfo(
    @RequestParam(required = false) String name,
    @RequestParam(required = false) String batch) {

    if (name != null && batch != null) {
        return "Your name is " + name + "\nYour branch is " + batch;
    } else if (name != null) {
        return "Your name is " + name;
    } else if (batch != null) {
        return "Your branch is " + batch;
    }
    return "Nothing";
}
```

**`required = false`** means the parameter is optional — the request won't fail if it's missing.

| URL Called                                         | Response                                     |
|----------------------------------------------------|----------------------------------------------|
| `/users/customUserInfo?name=Sanjeet&batch=ECE`     | `"Your name is Sanjeet\nYour branch is ECE"` |
| `/users/customUserInfo?name=Sanjeet`               | `"Your name is Sanjeet"`                     |
| `/users/customUserInfo?batch=CSE`                  | `"Your branch is CSE"`                       |
| `/users/customUserInfo`                            | `"Nothing"`                                  |

### `@PathVariable` vs `@RequestParam` — Key Difference

| Feature          | `@PathVariable`              | `@RequestParam`                   |
|------------------|------------------------------|-----------------------------------|
| Location in URL  | `/users/Sanjeet`             | `/users?name=Sanjeet`             |
| Syntax           | `/{name}`                    | `?name=value`                     |
| Required by def. | ✅ Yes (unless optional)     | ✅ Yes (unless `required=false`)  |
| Best for         | Identifying a resource       | Filtering / optional inputs       |

---

## 📦 What is a DTO (Data Transfer Object)?

A **DTO** is a plain Java class whose **only job is to carry data** between layers of your application or between client and server.

It is NOT a database entity. It has:
- Private fields (the data)
- A constructor (to create it with values)
- Getters and Setters (to read/write those values)
- No business logic

### Why use a DTO?

```
Without DTO:                      With DTO:
─────────────────                 ─────────────────────────────────
Return raw entity  →  Exposes     Return userDTO  →  You control
with ALL fields       passwords,      exactly WHAT data the
including sensitive   internal        client sees. Clean & safe! ✅
data 😬              fields 😬
```

---

## 🔬 DTO Deep Dive — `userDTO`

```java
public class userDTO {
    private Integer id;       // Unique identifier
    private String name;      // Full name
    private String Batch;     // Department/Branch
    private Integer rollNo;   // Roll number
    private boolean isActive; // Account status
    
    // No-arg constructor (required by Spring/Jackson for JSON deserialization)
    public userDTO() {}

    // All-args constructor (used to build the object)
    public userDTO(Integer id, String name, String Batch, Integer rollNo, boolean isActive) {
        this.id = id;
        this.name = name;
        this.Batch = Batch;
        this.rollNo = rollNo;
        this.isActive = isActive;
    }

    // Getters & Setters for each field...
}
```

### Anatomy of `userDTO`

| Component               | Purpose                                                               |
|-------------------------|-----------------------------------------------------------------------|
| `private` fields        | Encapsulation — fields can't be accessed directly from outside       |
| No-arg constructor      | Required by Jackson (JSON library) to deserialize incoming JSON      |
| All-args constructor    | Convenient way to create a fully populated DTO                       |
| `getId()`, `getName()`  | Getters expose data in a controlled way                              |
| `setId()`, `setName()`  | Setters allow controlled modification                                |

---

### How Spring Converts `userDTO` → JSON Automatically 🔄

When you return a `userDTO` from a `@GetMapping`, Spring Boot uses **Jackson** (a JSON library) to automatically convert it.

```java
@GetMapping(path = "/defaultUser")
public userDTO userInfo() {
    return new userDTO(1, "Sanjeet Sahu", "ECE", 60, true);
}
```

**What happens behind the scenes:**

```
new userDTO(1, "Sanjeet Sahu", "ECE", 60, true)
                    ↓
         Jackson calls getters:
         getId()      → 1
         getName()    → "Sanjeet Sahu"
         getBatch()   → "ECE"
         getRollNo()  → 60
         isActive()   → true
                    ↓
         Converts to JSON automatically:
         {
           "id": 1,
           "name": "Sanjeet Sahu",
           "batch": "ECE",
           "rollNo": 60,
           "active": true
         }
```

> ✅ The client receives clean JSON. The server stays in control of exactly what's shared.

---

## 🔌 How It All Connects

Here's the full picture of the `userController` with all its routes:

```
BASE PATH: /users
│
├── GET /users
│       └── @GetMapping
│           → Returns: "Hello, It's me Sanjeet, the default user"
│
├── GET /users/{name}
│       └── @GetMapping("/{name}")  +  @PathVariable
│           → Returns: "Your name is <name>"
│
├── GET /users/defaultUser
│       └── @GetMapping(path="/defaultUser")
│           → Returns: userDTO as JSON
│           {
│             "id": 1,
│             "name": "Sanjeet Sahu",
│             "batch": "ECE",
│             "rollNo": 60,
│             "active": true
│           }
│
└── GET /users/customUserInfo?name=...&batch=...
        └── @GetMapping(path="/customUserInfo")  +  @RequestParam
            → Returns: Dynamic string based on provided params
```

---

## 📡 API Endpoint Reference

| Method | URL                                  | Annotation          | Returns       |
|--------|--------------------------------------|---------------------|---------------|
| GET    | `/users`                             | `@GetMapping`       | `String`      |
| GET    | `/users/{name}`                      | `@GetMapping`       | `String`      |
| GET    | `/users/defaultUser`                 | `@GetMapping`       | `userDTO` (JSON) |
| GET    | `/users/customUserInfo?name=&batch=` | `@GetMapping`       | `String`      |

---

## ✅ Best Practices

### Naming Conventions
```java
// ❌ Avoid — class names should be PascalCase
public class userDTO { ... }
public class userController { ... }

// ✅ Prefer — follows Java conventions
public class UserDTO { ... }
public class UserController { ... }
```

### DTO Guidelines
- Keep DTOs **flat and simple** — no nested business logic
- Use separate DTOs for **request** (incoming data) and **response** (outgoing data)
- Use `@JsonProperty` if your JSON key names should differ from Java field names
- Consider using **Lombok** (`@Data`, `@AllArgsConstructor`) to auto-generate boilerplate

### Controller Guidelines
- Always define a base `@RequestMapping` path on the controller class
- Use specific HTTP method annotations (`@GetMapping`, `@PostMapping`, etc.) instead of generic `@RequestMapping` on methods
- Use `required = false` on `@RequestParam` when the param is truly optional, and always handle the `null` case

---

## 🛠️ Project Structure

```
src/
└── main/
    └── java/
        └── org/example/dtoproject/
            ├── controller/
            │   └── userController.java   ← Handles HTTP routes
            └── DTO/
                └── userDTO.java          ← Data Transfer Object
```

---

> 💡 **Summary:** `@RequestMapping` and its variants tell Spring *where* to route requests. DTOs tell Spring *what* data to send back. Together, they form the foundation of clean, maintainable REST APIs in Spring Boot.
