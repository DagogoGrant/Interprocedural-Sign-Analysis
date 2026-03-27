# Interprocedural Sign Analysis

This project implements an **Interprocedural Sign Analysis** tool for Java bytecode. It uses abstract interpretation to detect potential runtime issues such as division by zero and negative array index access.

## Features

- **Bytecode Analysis**: Analyzes compiled Java class files using the [ASM](https://asm.ow2.io/) library.
- **Abstract Interpretation**: Tracks variable values through a sign lattice (Negative, Zero, Positive, etc.).
- **Interprocedural Analysis**: Capable of analyzing method calls and tracking signs across procedure boundaries.
- **Issue Detection**:
    - **Division by Zero**: Detects instructions that may perform an integer division with a zero divisor.
    - **Negative Array Index**: Identifies potential array accesses using a negative index.
- **Rich CLI**: Built with [picocli](https://picocli.info/) for an intuitive command-line interface.
- **Comprehensive Testing**: Includes unit tests (JUnit 5), property-based testing (jqwik), and mutation testing (PITest).

## Project Structure

The project follows a standard Maven structure:

- `src/de.uni_passau.fim.se2.sa.sign`: Core analysis implementation.
    - `lattice`: Defines the abstract sign lattice and its operations (join, meet, etc.).
    - `interpretation`: Contains the abstract interpreter and transfer relations.
- `test`: Comprehensive test suite including manual and automated test cases.
- `expected-results`: Reference results for validation.

## Prerequisites

- **Java 21** or higher.
- **Maven 3.8+**.

## Getting Started

### Build the Project

To build the project and generate the executable JAR file, run:

```bash
mvn clean package
```

This will create a shaded JAR file named `sign-analysis.jar` in the `target` directory.

### Run the Analysis

You can run the analysis on any compiled Java class. Use the following command:

```bash
java -jar target/sign-analysis.jar -c <FullyQualifiedClassName> -m <MethodName>
```

**Example:**

```bash
java -jar target/sign-analysis.jar -c de.uni_passau.fim.se2.sa.examples.PublicFunctional -m main
```

### Options

| Short | Long | Description |
| :--- | :--- | :--- |
| `-c` | `--class` | **Required.** The fully qualified name of the class to analyze. |
| `-m` | `--method` | **Required.** The name of the method to start the analysis with. |

## Testing and Quality Assurance

### Run Unit Tests

Execute the following command to run all tests:

```bash
mvn test
```

### Coverage Report

Generate a JaCoCo coverage report:

```bash
mvn jacoco:report
```

The report will be available at `target/site/jacoco/index.html`.

### Mutation Testing

Run PITest to assess test suite effectiveness:

```bash
mvn pitest:mutationCoverage
```

Reports are generated in `target/pit-reports`.

---
Developed as part of the Software Analysis course at the University of Passau.
