# Java projects with Maven: create, compile, build and run

December 10, 2026

## What you need

You need a JDK (version 21 or later) and Apache Maven, both reachable from the command line. Check them in a new terminal:

```
java -version
javac -version
mvn -v
```

Each command must print a version. `mvn -v` also shows the Java it uses; if it fails or shows an old Java, set the `JAVA_HOME` environment variable to the JDK folder (for example `C:\Program Files\Java\jdk-21`) and add Maven's `bin` folder to `PATH`. Open a new terminal after changing either.

## Create a project

Maven creates a ready-to-run project from a template (an *archetype*). Run this in the folder where the project should go, on one line:

```
mvn archetype:generate -DgroupId=com.example -DartifactId=hello-app -DarchetypeArtifactId=maven-archetype-quickstart -DarchetypeVersion=1.5 -DinteractiveMode=false
```

In PowerShell, put each `-D` argument in single quotes (`'-DgroupId=com.example'`), or PowerShell splits it at the dot.

- `groupId`: your organization in reverse-DNS form; it becomes the package (`com.example`).
- `artifactId`: the project's name; it becomes the folder (`hello-app`).

The result:

```
hello-app/
    pom.xml                              the project description
    src/main/java/com/example/App.java   your code (a Hello World to start)
    src/test/java/com/example/AppTest.java   tests (JUnit)
```

The folders follow the package: `package com.example;` lives in `com/example/`. The first run downloads Maven's plugins, so it needs internet and takes a minute.

## The pom.xml

The `pom.xml` tells Maven what the project is and how to build it. The generated one is long; these are the parts you edit:

```xml
<groupId>com.example</groupId>
<artifactId>hello-app</artifactId>
<version>1.0-SNAPSHOT</version>

<properties>
    <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    <maven.compiler.release>21</maven.compiler.release>
    <exec.mainClass>com.example.App</exec.mainClass>
</properties>
```

- The archetype sets `maven.compiler.release` to 17: change it to the Java version you use (21).
- `exec.mainClass` is not generated: add it so `mvn exec:java` knows which class to run.
- `UTF-8` keeps accented letters in the code (Rubén, Teléfono) correct.

## Compile and run

Run every command from the project folder, where `pom.xml` is.

```
cd hello-app
mvn compile
```

The compiled classes go to `target/classes`. Then run the program in either of two ways:

```
mvn exec:java                       # uses exec.mainClass from the pom
java -cp target/classes com.example.App
```

`-cp` (classpath) tells Java where the classes are; the class is named with its package. `mvn -q compile exec:java` compiles and runs in one step, without Maven's log lines.

To pass arguments to `main`:

```
java -cp target/classes com.example.App --memory
mvn exec:java -Dexec.args="--memory"        # cmd, bash
mvn exec:java '-Dexec.args=--memory'        # PowerShell
```

## Build a runnable jar

`mvn package` compiles, runs the tests and packs the classes into one file, `target/hello-app-1.0-SNAPSHOT.jar`. You can run it right away by naming the class:

```
mvn package
java -cp target/hello-app-1.0-SNAPSHOT.jar com.example.App
```

To run it with just `java -jar`, the jar must say which class has `main`. Add this inside `<build>` in the `pom.xml` (after `</pluginManagement>`):

```xml
<plugins>
  <plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-jar-plugin</artifactId>
    <configuration>
      <archive>
        <manifest>
          <mainClass>com.example.App</mainClass>
        </manifest>
      </archive>
    </configuration>
  </plugin>
</plugins>
```

Then:

```
mvn package
java -jar target/hello-app-1.0-SNAPSHOT.jar
```

This jar holds only your classes. A project that uses libraries (for example a database driver) needs them on the classpath too, or a plugin that packs them into the jar.

## Test, clean and the commands at a glance

Each Maven phase also runs the phases before it: `mvn package` compiles and tests first. `mvn clean` deletes `target/`, so the next build starts from zero; combine them as `mvn clean package`.

| Command | What it does | Result |
| --- | --- | --- |
| `mvn compile` | Compiles `src/main/java` | `target/classes` |
| `mvn test` | Compiles and runs the tests in `src/test/java` | test report in the console |
| `mvn package` | Compiles, tests and builds the jar | `target/<artifactId>-<version>.jar` |
| `mvn clean` | Deletes the build output | no `target/` |
| `mvn exec:java` | Runs `exec.mainClass` | the program's output |
| `mvn -q ...` | Any of the above, without Maven's log lines | |

## Common errors

| Message | Cause | Fix |
| --- | --- | --- |
| `'mvn' is not recognized` / `command not found` | Maven's `bin` is not on `PATH` | Add it, open a new terminal |
| `Unknown lifecycle phase ".args=..."` (or another odd word) | PowerShell split a `-D` argument at the dot, or extra words were typed | Quote it: `'-Dexec.args=--memory'` |
| `release version 21 not supported` | Maven runs with an older JDK | Point `JAVA_HOME` to JDK 21+ (`mvn -v` shows which one) |
| `there is no POM in this directory` | Command run outside the project | `cd` to the folder with `pom.xml` |
| `no main manifest attribute, in ...jar` | The jar does not name its main class | Add `mainClass` to the jar plugin, or use `java -cp ... com.example.App` |
| `Could not find or load main class` | Wrong class name or classpath | Use the full name with package: `com.example.App` |
| Accents print wrong, as in `Opci�n` | Windows console code page | Run `chcp 65001` once in that terminal |
