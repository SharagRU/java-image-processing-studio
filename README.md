# Java Image Processing Studio

A small full-stack image-processing project: HTML/CSS/JavaScript frontend, Java 17 + Spring Boot backend, and a reusable Java image-processing engine. The optional command-line program uses the same engine.

## Requirements
- JDK 17 or newer
- Maven 3.8+ (or use the Maven wrapper if you add one)

## Run the web app
From this folder:
```bash
mvn spring-boot:run
```
Open http://localhost:8080

Health check: http://localhost:8080/api/health

## Operations
Grayscale, 90° clockwise and anticlockwise rotation, brightness, horizontal/vertical flip, blur, crop, boundary/edge detection, invert, custom 3×3 convolution filter, save, and restore.

The browser keeps both the original upload and the current edited image. Operations can be chained; Restore returns to the original. Save downloads the currently displayed result as PNG.

## Optional command-line interface
Compile the project:
```bash
mvn -q -DskipTests package
```
Run the CLI with Maven:
```bash
mvn -q -Dexec.mainClass=edu.studio.CommandLine -Dexec.classpathScope=runtime org.codehaus.mojo:exec-maven-plugin:3.5.0:java
```
The CLI is an optional learning/demo entry point; the web app is the easiest way to run the project.

## Notes
- Custom filter expects nine values (a 3×3 convolution kernel).
- Crop uses pixel coordinates from the top-left.
- Boundary detection uses a simple 3×3 Laplacian-style edge kernel.
- For a production deployment, add upload-size limits, stronger validation, and user-friendly exception handling.
- You can access my website in https://java-image-processing-studio-1.onrender.com/ deployed one
