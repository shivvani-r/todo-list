# todo-list

This is a desktop task manager built with Java/JavaFX, utilizing MySQL database.

I used Java 21 and Javafx 21. To run it on Intellij use Maven build (reload using the tool window on the right or view > tool windows > maven) and then run it under Maven tool window > plugins > javafx > javafx:run

> If IntelliJ does not create a new runconfig after the build, create a new run config with the command javafx:run

### DATABASE CONFIGURATION:
To establish a database connection, you must create a file named `config.properties` in the **root directory** of the project (next to `pom.xml`). 
Add the following content to the file, replacing the values with your local MySQL credentials:

```properties
db.url = jdbc:mysql://localhost:3306/YOUR_DB
db.user = YOUR_USERNAME
db.password = YOUR_PASSWORD
