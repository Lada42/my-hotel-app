# Используем официальный образ Eclipse Temurin JDK 17
FROM eclipse-temurin:17-jdk-alpine

WORKDIR /app

# Копируем файлы проекта
COPY mvnw .
COPY .mvn .mvn
COPY pom.xml .
COPY src src

RUN chmod +x mvnw
# Пропускаем тесты полностью (и компиляцию, и выполнение)
RUN ./mvnw clean package -Dmaven.test.skip=true

# Копируем собранный jar-файл
RUN cp target/*.jar app.jar

EXPOSE 8080

ENTRYPOINT ["java", "-jar", "app.jar"]