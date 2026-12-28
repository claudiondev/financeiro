FROM maven:3.9.6-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

FROM eclipse-temurin:17-jre-alpine
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
WORKDIR /app
COPY --from=build /app/target/financeiro-0.0.1-SNAPSHOT.jar financeiro.jar

# Jar extraído: a JVM lê as classes sem descompactar um jar dentro de outro, e o cache abaixo só funciona assim
RUN java -Djarmode=tools -jar financeiro.jar extract --destination app && rm financeiro.jar

# Ensaio de inicialização no build para gravar o cache de classes (CDS). Os valores abaixo são
# falsos e valem só para este comando: nenhum banco é acessado e nada fica no ambiente da imagem.
RUN cd app && \
    SPRING_DATASOURCE_URL=jdbc:mysql://localhost:3306/ensaio \
    SPRING_DATASOURCE_USERNAME=ensaio \
    SPRING_DATASOURCE_PASSWORD=ensaio \
    JWT_SECRET=valor-falso-usado-somente-no-ensaio-do-build \
    java -XX:ArchiveClassesAtExit=classes.jsa -Dspring.context.exit=onRefresh -jar financeiro.jar \
        --spring.flyway.enabled=false \
        --spring.jpa.hibernate.ddl-auto=none \
        --spring.jpa.properties.hibernate.boot.allow_jdbc_metadata_access=false \
    && test -s classes.jsa

WORKDIR /app/app
USER appuser
EXPOSE 8080
# Ajustes para pouca CPU e memória: coletor simples e compilação só de primeiro nível
ENTRYPOINT ["java", "-XX:SharedArchiveFile=classes.jsa", "-XX:TieredStopAtLevel=1", "-XX:+UseSerialGC", "-XX:MaxRAMPercentage=70", "-jar", "financeiro.jar"]
