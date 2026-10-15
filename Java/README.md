# Java Programming Note

This project is a structured, executable Java learning note. Instead of using only textual explanations, each chapter is organized as a package containing runnable Java source files. Each file demonstrates one or more Java concepts through code, detailed inline comments, execution instructions, and console output.

The project focuses on Java core syntax, JVM compilation and execution mechanics, primitive types and memory scopes, control flow and modern switch expressions, arrays and string immutability, object-oriented programming (OOP) principles, inheritance, polymorphism, abstract classes and interfaces, robust exception handling, Java Collections Framework, Generics, inner classes and enums, functional programming with Lambdas and the Stream API, File I/O and object serialization, and multithreading and concurrency.

## Project Goal

The goal of this note is to help beginners and aspiring backend engineers master Core Java from the ground up by reading, compiling, and running real-world code examples. Every `.java` file is designed to be self-contained and runnable, preparing the learner with a solid foundation for enterprise development (such as Spring and Spring Boot).

This project is suitable for learning:

- Java program anatomy, `main` method structure, JVM bytecode execution, and the `src`/`bin` project layout
- Primitive data types (8 primitives), memory sizes, literal notation, and wrapper classes
- Variable scopes (local, instance, static), lifetime, and default initialization
- Arithmetic, relational, logical, unary operators, precedence, and implicit/explicit type casting
- Decision-making with `if-else`, nested conditions, and modern Java switch expressions (`->`)
- Iteration with traditional `for`, enhanced `for-each`, `while`, `do-while`, and jump statements (`break`, `continue`, labeled loops)
- Single-dimensional, multi-dimensional, and jagged arrays with bounds safety
- String immutability, String Constant Pool, reference (`==`) vs content (`.equals()`) equality, and mutable string builders (`StringBuilder`, `StringBuffer`)
- OOP foundations: class blueprints, object instantiation on the heap, constructors, constructor overloading, and constructor chaining with `this(...)`
- Encapsulation, data hiding, getter/setter validation, and access modifiers (`public`, `protected`, default/package-private, `private`)
- The `static` keyword: class variables, static methods, static initialization blocks, and memory sharing
- Single and multi-tier inheritance (`extends`), constructor chaining with `super()`, method overriding (`@Override`), and field shadowing
- Runtime polymorphism, dynamic method dispatch, upcasting, safe downcasting with `instanceof`, abstract classes, and interface contracts
- Robust error handling: `try-catch-finally`, multi-catch blocks, exception propagation (`throws`), and custom checked/unchecked business exceptions
- Generics and type safety: generic classes, generic methods, bounded type parameters (`extends`), and wildcards
- Java Collections Framework: `List` (`ArrayList`), `Set` (`HashSet`, `TreeSet`), and `Map` (`HashMap`, `TreeMap`) with iterators
- Advanced OOP: static nested classes, inner classes, local inner classes, anonymous inner classes, and type-safe `enum` classes
- Modern Functional Java: Lambda expressions, core functional interfaces (`Predicate`, `Function`, `Consumer`, `Supplier`), and the Stream API (`filter`, `map`, `collect`, `groupingBy`)
- File I/O and serialization: text file reading and writing with `BufferedReader`/`BufferedWriter`, `try-with-resources` (`AutoCloseable`), and object serialization via `Serializable`
- Multithreading and concurrency: creating threads with `Thread` and `Runnable`, thread lifecycles, `ExecutorService` thread pools, asynchronous tasks with `Callable`, and result handling with `Future`

## Recommended Environment

To run this project smoothly, use:

- **JDK (Java Development Kit)**: JDK 17, JDK 21 LTS, or above (e.g., Eclipse Temurin, OpenJDK, or Oracle JDK)
- **Code Editor / IDE**: Visual Studio Code or IntelliJ IDEA (Community or Ultimate)
- **VS Code Recommended Extensions**:
  - `Extension Pack for Java` (by Microsoft)
  - `Code Runner` (by Jun Han)
- **Terminal**: Windows PowerShell, Command Prompt, or any Unix-compatible terminal

## How to Run the Java Files

There are three convenient ways to run any Java file in this project. Always make sure your terminal or workspace is set to the `Java` project root directory so that package declarations, relative file paths, and output directories resolve properly.

### Option 1: One-Click Run in VS Code (Code Runner)

The workspace includes a custom runner script in `.vscode/run-java.bat` configured inside `.vscode/settings.json`.

1. Open any `.java` file in VS Code.
2. Click the **Run Code** play button in the top-right corner, or press `Ctrl + Alt + N`.
3. The script will automatically compile the file into the `bin/` directory and execute it using the proper package classpath.

### Option 2: Using VS Code Java Extension Pack (Run / Debug CodeLens)

1. Open any `.java` file that contains a `main` method.
2. Locate the **Run | Debug** CodeLens button that appears directly above `public static void main(String[] args)`.
3. Click **Run** to execute the program. Output will appear in the integrated terminal or debug console.

### Option 3: Command Line / Terminal (`javac` and `java`)

You can compile and run files manually using standard JDK terminal commands.

#### Step 1: Open Terminal at Project Root

Open your terminal in the `Java` directory:

```powershell
cd c:\Users\Owner\Documents\GitHub\Programming-Learning-Journey\Java
```

#### Step 2: Compile to `bin/`

Use `javac` with the `-d bin` option so that the compiled `.class` bytecode files are placed inside the `bin/` directory, mirroring the package structure:

```powershell
javac -d bin -cp "src;lib/*" src/CH01_Java_Basics_and_Environment/L01_Hello_World_and_Syntax/F01_HelloWorld.java
```

#### Step 3: Run with Classpath

Execute the compiled class using `java`, specifying `bin` as the classpath (`-cp`) along with the **Fully Qualified Class Name (FQCN)**:

```powershell
java -cp "bin;lib/*" CH01_Java_Basics_and_Environment.L01_Hello_World_and_Syntax.F01_HelloWorld
```

> [!NOTE]
> On Windows, classpath elements are separated by semicolons (`;`). In bash/Linux/macOS, use colons (`:`).

## Main Folder Structure

```text
Java/
├── .vscode/
│   ├── run-java.bat
│   └── settings.json
├── bin/
│   └── (compiled .class bytecode files organized by package)
├── lib/
│   └── README.md (place third-party .jar dependencies here)
└── src/
    ├── CH01_Java_Basics_and_Environment/
    ├── CH02_Control_Flow_Statements/
    ├── CH03_Arrays_and_Strings/
    ├── CH04_Object_Oriented_Programming_Fundamentals/
    ├── CH05_Inheritance_and_Polymorphism/
    ├── CH06_Exceptions_and_Error_Handling/
    ├── CH07_Collections_Framework_and_Generics/
    ├── CH08_Advanced_OOP_and_Functional_Java/
    ├── CH09_File_IO_and_Serialization/
    └── CH10_Multithreading_and_Concurrency/
```

## File and Package Naming Pattern

Each chapter folder uses this naming pattern:

```text
CH01_Chapter_Topic_Name
```

Each subfolder represents a focused lesson:

```text
L01_Lesson_Topic_Name
```

Each executable source file uses this naming pattern:

```text
F01_ClassName.java
```

### Package Declarations

In Java, the package statement at the top of each file mirrors its directory location relative to `src/`:

```java
package CH01_Java_Basics_and_Environment.L01_Hello_World_and_Syntax;
```

Because of this package hierarchy:
- The public class name must match the `.java` file name (e.g. `public class F01_HelloWorld` in `F01_HelloWorld.java`).
- When running with `java`, you must specify the fully qualified package name rather than just the class name.

## Chapter Summary

| Chapter | Topic | Main Purpose |
|---|---|---|
| CH01 | Java Basics and Environment | Introduces Java syntax, JVM bytecode model, `main` method signature, 8 primitive types, variable scopes (local, instance, static), operators, and type casting. |
| CH02 | Control Flow Statements | Teaches branching with `if-else`, modern switch expressions (`->` arrow syntax), traditional `for`, enhanced `for-each`, `while`, `do-while`, and jump statements (`break`, `continue`, labeled loops). |
| CH03 | Arrays and Strings | Demonstrates single and multi-dimensional arrays, jagged arrays, String immutability, String Constant Pool, reference equality (`==`) vs value equality (`.equals()`), and `StringBuilder`/`StringBuffer`. |
| CH04 | Object-Oriented Programming Fundamentals | Covers class blueprints, object creation on the heap, parameterized constructors, constructor chaining via `this(...)`, encapsulation, access modifiers (`public`, `protected`, default, `private`), and `static` members/blocks. |
| CH05 | Inheritance and Polymorphism | Teaches single and multi-tier inheritance (`extends`), `super()` constructor delegation, method overriding (`@Override`), runtime polymorphism, dynamic method dispatch, `instanceof`, abstract classes, and interfaces. |
| CH06 | Exceptions and Error Handling | Explains error handling with `try-catch-finally`, multi-catch blocks, checked vs unchecked exceptions, method propagation using `throws`, and creating custom business exceptions. |
| CH07 | Collections Framework and Generics | Teaches compile-time type safety with Generics, generic methods, bounded wildcards, `List` (`ArrayList`), `Set` (`HashSet`, `TreeSet`), `Map` (`HashMap`, `TreeMap`), and key-value traversal patterns. |
| CH08 | Advanced OOP and Functional Java | Explains static nested classes, inner classes, anonymous classes, type-safe `enum` classes, Lambda expressions, functional interfaces (`Predicate`, `Function`, `Consumer`, `Supplier`), and Stream API data pipelines (`filter`, `map`, `collect`). |
| CH09 | File I/O and Serialization | Teaches text file reading and writing with `BufferedReader`/`BufferedWriter`, safe resource handling via `try-with-resources` (`AutoCloseable`), and object serialization/deserialization with `Serializable` and `transient` fields. |
| CH10 | Multithreading and Concurrency | Demonstrates thread creation via `Thread` and `Runnable`, thread lifecycles and `.join()`, `ExecutorService` thread pools, asynchronous tasks with `Callable<V>`, and result retrieval with `Future<V>`. |

## Detailed Lesson Breakdown

Below is the complete list of files and lessons included across the 10 chapters:

### CH01: Java Basics and Environment
- `L01_Hello_World_and_Syntax/`
  - `F01_HelloWorld.java`: Java application structure, console printing, command-line arguments, compiler execution flow.
  - `F02_MainMethodStructure.java`: Detailed breakdown of `public static void main(String[] args)` tokens, method overloading with `main`, JVM entry points.
- `L02_Primitive_Data_Types_and_Variables/`
  - `F01_PrimitiveTypes.java`: 8 primitive data types, memory sizes, numeric literals, and wrapper classes.
  - `F02_VariableScope.java`: Local variables, instance variables, static variables, memory lifetimes, and default initialization values.
- `L03_Operators_and_Type_Casting/`
  - `F01_ArithmeticOperators.java`: Arithmetic, unary, relational, logical, short-circuit evaluation, and operator precedence.
  - `F02_TypeCasting.java`: Implicit widening conversion, explicit narrowing casting, truncation risks, and type promotion rules.

### CH02: Control Flow Statements
- `L01_Conditional_Logic_If_Switch/`
  - `F01_IfElseStatements.java`: Conditional decision making, `if`, `else if`, `else`, ternary operator, and traditional switch-case.
  - `F02_SwitchExpressions.java`: Modern Java switch expressions (`->` arrow syntax), multi-label matching, and yielding expression values.
- `L02_Loops_For_While_DoWhile/`
  - `F01_ForAndEnhancedForLoops.java`: Traditional index-based `for` loops, nested loops, and enhanced `for-each` loop traversal.
  - `F02_WhileDoWhileAndJumpStatements.java`: `while` loop, `do-while` loop (guaranteed one execution), `break`, `continue`, and labeled break statements.

### CH03: Arrays and Strings
- `L01_Single_and_Multi_Dimensional_Arrays/`
  - `F01_SingleDimensionalArrays.java`: Array declaration, memory allocation on the heap, index bounds safety, and array cloning.
  - `F02_MultiDimensionalArrays.java`: Multi-dimensional matrices, 2D traversal, and jagged (ragged) array structures.
- `L02_String_Handling_and_Immutability/`
  - `F01_StringImmutabilityAndPool.java`: String immutability, String Constant Pool (SCP), reference equality (`==`) vs value equality (`.equals()`), and `.intern()`.
  - `F02_StringBuilderAndBuffer.java`: Mutable string manipulation, performance advantages over string concatenation (`+`), and `StringBuilder` vs `StringBuffer` thread safety.

### CH04: Object-Oriented Programming Fundamentals
- `L01_Classes_Objects_and_Constructors/`
  - `F01_Car.java`: Class blueprints, heap object creation with `new`, instance fields, behaviors, and parameterized constructors.
  - `F02_ConstructorOverloading.java`: Constructor overloading, default values, and constructor chaining with `this(...)`.
- `L02_Encapsulation_and_Access_Modifiers/`
  - `F01_AccountEncapsulation.java`: Encapsulation with `private` fields, public getter/setter methods, and business invariant validation.
  - `F02_AccessModifiersDemo.java`: Visibility rules for `public`, `protected`, default (package-private), and `private`.
- `L03_Static_Keyword_and_Blocks/`
  - `F01_StaticVariablesAndMethods.java`: Class-level variables, static utility methods, shared state across instances, and static-to-instance restrictions.
  - `F02_StaticBlocksAndInitialization.java`: Execution order of static initialization blocks, instance initialization blocks, and constructors.

### CH05: Inheritance and Polymorphism
- `L01_Inheritance_Basics_and_Super/`
  - `F01_InheritanceBasics.java`: Single inheritance with `extends`, code reuse, and method overriding (`@Override`).
  - `F02_SuperKeywordAndConstructorChaining.java`: Multi-tier constructor chaining via `super()`, calling superclass methods, and field shadowing.
- `L02_Method_Overriding_and_Polymorphism/`
  - `F01_PolymorphismDemo.java`: Runtime polymorphism, dynamic method dispatch, upcasting, safe downcasting with `instanceof`.
  - `F02_AbstractClassesAndInterfaces.java`: Abstract classes with partial implementations, pure contracts with interfaces, default methods, and multiple interface implementation.

### CH06: Exceptions and Error Handling
- `L01_Try_Catch_Finally_and_Throws/`
  - `F01_TryCatchFinally.java`: Exception handling blocks, multi-catch syntax, stack trace inspection, and guaranteed cleanup in `finally`.
  - `F02_ThrowsAndCustomExceptions.java`: Exception propagation with `throws`, checked vs unchecked exceptions, and custom business exceptions.

### CH07: Collections Framework and Generics
- `L01_Generics_and_Type_Safety/`
  - `F01_GenericClassDemo.java`: Parameterized classes (`Box<T>`), compile-time type safety, and eliminating manual casting.
  - `F02_GenericMethodsAndBounds.java`: Generic methods, bounded type parameters (`<T extends Number>`), and wildcard collections (`? extends T`, `? super T`).
- `L02_Lists_Sets_and_Maps/`
  - `F01_ListAndSetCollections.java`: Ordered duplicates with `List` (`ArrayList`), unique element contracts with `Set` (`HashSet` vs sorted `TreeSet`).
  - `F02_MapCollectionsAndIterators.java`: Key-value pairs with `Map` (`HashMap` vs sorted `TreeMap`), entry set traversal, and iterators.

### CH08: Advanced OOP and Functional Java
- `L01_Inner_Classes_and_Enums/`
  - `F01_NestedAndInnerClasses.java`: Static nested classes, non-static inner classes, local inner classes, and anonymous inner classes.
  - `F02_EnumClassDemo.java`: Java `enum` types with custom attributes, constructors, methods, and switch-case integration.
- `L02_Lambda_Expressions_and_Streams/`
  - `F01_LambdaExpressions.java`: Functional interfaces (`@FunctionalInterface`), lambda syntax (`() -> {}`), and built-in interfaces (`Predicate`, `Function`, `Consumer`, `Supplier`).
  - `F02_StreamAPIAndCollectors.java`: Stream processing pipelines, intermediate operations (`filter`, `map`), and terminal operations (`collect`, `groupingBy`).

### CH09: File I/O and Serialization
- `L01_File_Handling_and_Streams/`
  - `config_sample.txt`: Sample configuration file used for file reading and writing.
  - `F01_TextFileReadWrite.java`: Writing and reading text files using `BufferedWriter` and `BufferedReader` with `try-with-resources`.
  - `F02_SerializationDemo.java`: Object persistence using `ObjectOutputStream`/`ObjectInputStream`, `Serializable` interface, and `transient` fields.
  - `session.ser`: Serialized binary output generated during execution.

### CH10: Multithreading and Concurrency
- `L01_Threads_and_Executors/`
  - `F01_RunnableAndThreadCreation.java`: Multithreading using `Thread` and `Runnable`, thread states, `Thread.sleep()`, and `.join()`.
  - `F02_ExecutorServiceAndCallables.java`: Thread pools with `ExecutorService`, asynchronous tasks returning values with `Callable<V>`, and result retrieval with `Future<V>`.

## Learning Path

The recommended learning path is to study the chapters in sequential order:

```text
CH01 to CH03: Core Java syntax, data types, memory model, and string handling
CH04 to CH05: Object-Oriented Programming (OOP) foundation, inheritance, and polymorphism
CH06: Robust exception handling, runtime error recovery, and custom exceptions
CH07: Generics and Java Collections Framework (Lists, Sets, Maps)
CH08: Advanced OOP, Enums, Lambdas, and Stream API
CH09 to CH10: File persistence, serialization, multithreading, and concurrency
```

Do not skip the early chapters if you are new to Java. Later chapters rely heavily on foundational concepts from earlier chapters—for instance, Streams (CH08) process Collections (CH07), and Collections utilize Generics (CH07) and OOP principles (CH04 & CH05).

## Important Java Concepts Used in This Project

### 1. The Compilation and Execution Model

Unlike interpreted languages, Java is compiled to bytecode before execution:

1. **Source Code (`.java`)**: Human-readable source code stored inside the `src/` directory.
2. **Bytecode (`.class`)**: Platform-independent bytecode generated by `javac` and stored in `bin/`.
3. **Java Virtual Machine (JVM)**: Executes the bytecode on the target operating system (`Write Once, Run Anywhere`).

### 2. Package Structure & Fully Qualified Class Names (FQCN)

Every file specifies its package corresponding to its directory:

```java
package CH01_Java_Basics_and_Environment.L01_Hello_World_and_Syntax;
```

When executing from terminal, the JVM requires the package path separated by dots:

```text
CH01_Java_Basics_and_Environment.L01_Hello_World_and_Syntax.F01_HelloWorld
```

### 3. String Immutability and Reference Comparison

Strings in Java are immutable and managed in the **String Constant Pool (SCP)** to save memory.

- `==` checks whether two references point to the exact same memory address.
- `.equals()` checks whether two strings contain the same character sequence.

```java
String s1 = "Java";
String s2 = new String("Java");

System.out.println(s1 == s2);      // false (different heap references)
System.out.println(s1.equals(s2));  // true (identical content)
```

### 4. Safe Resource Handling (`try-with-resources`)

Any object that implements `java.lang.AutoCloseable` can be managed automatically:

```java
try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
    String line = reader.readLine();
} catch (IOException e) {
    e.printStackTrace();
}
// reader is automatically closed here, even if an exception occurs
```

This prevents file locks and memory leaks.

### 5. Polymorphism and Dynamic Method Dispatch

Java allows superclass or interface references to refer to subclass objects:

```java
List<String> list = new ArrayList<>();
```

At runtime, the JVM calls the overridden method belonging to the actual object instance on the heap, enabling decoupled, flexible architecture.

### 6. Modern Switch Expressions

Java supports concise switch expressions using arrow syntax (`->`), eliminating the risk of accidental fall-through bugs:

```java
String dayType = switch (day) {
    case 1, 7 -> "Weekend";
    case 2, 3, 4, 5, 6 -> "Weekday";
    default -> "Invalid Day";
};
```

## Notes About In-File Theory and Notes

Each `.java` file in this repository is designed as an interactive lesson:

- **Header Docstring**: Outlines the file name, main class name, and primary learning objectives.
- **Runnable Code**: Fully working examples with descriptive variable names and `System.out.println()` outputs.
- **IMPORTANT THEORY & SYNTAX NOTES**: Found at the bottom of every file within a multi-line comment block. This section provides in-depth theoretical explanations, execution rules, common pitfalls, and memory layout summaries.

## Notes About External Libraries (`lib/`)

The `lib/` directory is reserved for third-party `.jar` dependencies.

- The `.vscode/settings.json` file automatically registers `lib/**/*.jar` into the project classpath.
- The compile and run commands include `-cp "src;lib/*"` and `-cp "bin;lib/*"`, ensuring any added library works without manual configuration.

## What This Project Prepares You For

This project prepares you with a rock-solid Core Java foundation required for:

- **Spring & Spring Boot**: Dependency injection, Spring MVC, REST APIs, and Spring Data JPA.
- **Enterprise Java**: Microservices, Hibernate ORM, and cloud backend engineering.
- **Object-Oriented Design**: SOLID design principles, clean architecture, and design patterns.
- **Technical Interviews**: Data structures, algorithmic thinking, and JVM internals.

## What This Project Does Not Cover

This project focuses on Core Java fundamentals and backend mechanics. It does not deeply cover:

- Desktop GUI libraries (Swing, AWT, JavaFX)
- Build automation tools like Maven (`pom.xml`) or Gradle (`build.gradle`)
- Enterprise web frameworks (Spring Boot, Jakarta EE)
- Database connectivity with JDBC or JPA (covered in dedicated backend modules)

These advanced frameworks and tools can be studied seamlessly once this Core Java foundation is mastered.

## Final Reminder

Java is a strongly typed, object-oriented compiled language. Always ensure your code compiles without errors into `bin/` and remember to run commands from the `Java/` project root directory.

The most effective way to learn is to run the files, inspect console outputs, modify values, experiment with edge cases, and read the theory notes embedded in each lesson.
