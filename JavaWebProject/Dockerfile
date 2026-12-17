# Recipe a hosting site (such as Render) uses to build and run the project.
FROM eclipse-temurin:21-jdk
WORKDIR /app
COPY src ./src
COPY public ./public
# Compile every .java file into the out folder
RUN javac -d out $(find src -name "*.java")
EXPOSE 8080
CMD ["java", "-cp", "out", "Main"]
