# =============================================
# Dockerfile — LeoBanks Ledger Service
# Build: docker build -t leobanks/ledger-service .
# =============================================

# Stage 1: Build
FROM maven:3.9.9-eclipse-temurin-21-jammy AS builder
WORKDIR /app
COPY pom.xml .
# Baixa dependências antecipadamente (melhora cache de layers)
RUN mvn dependency:go-offline -q
COPY src ./src
RUN mvn clean package -DskipTests -q

# Stage 2: Runtime
FROM eclipse-temurin:21-jre-jammy
WORKDIR /app

# Usuário não-root por segurança
RUN groupadd -r ledger && useradd -r -g ledger ledger
USER ledger

COPY --from=builder /app/target/*.jar ledger-service.jar

EXPOSE 8081

ENTRYPOINT ["java", \
  "-XX:+UseContainerSupport", \
  "-XX:MaxRAMPercentage=75.0", \
  "-jar", "ledger-service.jar"]
