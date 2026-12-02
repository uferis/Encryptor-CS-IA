# IA Base Application

Šis projektas yra **pavyzdinė** JavaFX + MySQL bazė IB Computer Science IA darbui. Ji skirta taupyti laiką: gavai veikiančią UI struktūrą, DB jungtį, DAO ir langų valdymą, kuriuos IB mokinys gali pritaikyti savo pasirinktai temai (pvz. bibliotekos, sporto klubo, sandėlio ar kito domeno sistema).

## Kaip naudoti kaip IA pagrindą
- **Pasikeisk domeną:** pritaikyk modelius (`models/`), DAO (`database/dao/`) ir scenas (`views/`) savo temai.
- **UI pervadinimas:** atnaujink FXML failus ir kontrolerius, kad atitiktų tavo funkcionalumus; meniu punktus gali keisti `MainController`.
- **DB schema:** koreguok `database_setup.sql` ir atitinkamai atnaujink `BaseDAO` palikuonis, kad laukų pavadinimai sutaptų.
- **Konfigūracija:** `AppConfig.useDatabase` – greitam UI prototipavimui gali būti `false`; pilnai versijai nustatyk `true` ir suvesk prisijungimus `DatabaseConnection`.
- **Pateikimas IA:** aiškiai aprašyk, ką perėmei iš šio šablono, ką kūrei pats, ir kaip tai sprendžia tavo pasirinktą problemą.

## Structure

### Main Classes

- **MainApplication.java** - Main application class, starts JavaFX application
- **DatabaseConnection.java** - Singleton class for database connection management
- **BaseDAO.java** - Base DAO class, simplifies database operations
- **BaseController.java** - Base Controller class, simplifies creating new windows
- **WindowManager.java** - Class for window management

### How to Create a New Window

1. **Create FXML file** `src/main/resources/com/ia/ia_base/views/YourView.fxml`
2. **Create Controller class** `src/main/java/com/ia/ia_base/controllers/YourController.java` that extends `BaseController`
3. **Add menu item** or use `WindowManager.openWindow()` method

#### Example:

**YourView.fxml:**
```xml
<?xml version="1.0" encoding="UTF-8"?>
<VBox xmlns="http://javafx.com/javafx"
      xmlns:fx="http://javafx.com/fxml"
      fx:controller="com.ia.ia_base.controllers.YourController">
    <Label text="Your Window"/>
</VBox>
```

**YourController.java:**
```java
package com.ia.ia_base.controllers;

public class YourController extends BaseController {
    @Override
    public void initialize(URL location, ResourceBundle resources) {
        // Your initialization
    }
}
```

**Open window:**
```java
openNewWindow("views/YourView.fxml", "Your Window Title");
```

### How to Work with Database

1. **Create Entity class** (e.g., `UserEntity.java`)
2. **Create DAO class** that extends `BaseDAO<YourEntity>`
3. **Implement `mapResultSetToEntity()` method**

#### Example:

**UserEntity.java:**
```java
public class UserEntity {
    private int id;
    private String name;
    // getters, setters
}
```

**UserDAO.java:**
```java
public class UserDAO extends BaseDAO<UserEntity> {
    public List<UserEntity> findAll() throws SQLException {
        return executeQuery("SELECT * FROM users");
    }
    
    @Override
    protected UserEntity mapResultSetToEntity(ResultSet rs) throws SQLException {
        UserEntity user = new UserEntity();
        user.setId(rs.getInt("id"));
        user.setName(rs.getString("name"));
        return user;
    }
}
```

### Database Settings

**By default, database is NOT USED.** Application starts without DB.

**Enable database:**
Edit `AppConfig.java` file and change:
```java
private static boolean useDatabase = true;
```

Or programmatically:
```java
AppConfig.setUseDatabase(true);
```

**Database connection settings:**
Edit `DatabaseConnection.java` class:
- `DB_URL` - database server address
- `DB_NAME` - database name
- `DB_USER` - username
- `DB_PASSWORD` - password

### Running

**Without database (default):**
```bash
mvn clean javafx:run
```
Application will start without DB - perfect for UI development!

**With database:**
1. Enable DB usage in `AppConfig.java` file: `useDatabase = true`
2. Make sure MySQL server is running
3. **Create database and tables** by running SQL script:
   ```bash
   mysql -u root -p < database_setup.sql
   ```
   Or use MySQL Workbench/phpMyAdmin to run `database_setup.sql`
4. Run application:
   ```bash
   mvn clean javafx:run
   ```
   
   **Note:** Application will automatically create default roles and admin user on first run.

### Add New Menu Item

**MainController.java** file:
```java
addMenuItem("Windows", "New Window", () -> {
    openNewWindow("views/NewView.fxml", "New Window");
});
```

## Examples

Project includes example classes:
- `ExampleController` - example controller
- `ExampleDAO` - example DAO class
- `ExampleEntity` - example Entity class

## Model Creation

Detailed information about model creation, inheritance and composition:
- **[MODELS.md](MODELS.md)** - Full guide with examples

## Requirements

- Java 24
- Maven
- MySQL Server
- JavaFX 24
