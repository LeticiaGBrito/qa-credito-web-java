# Compila e empacota a aplicação com Java 17.
FROM eclipse-temurin:17-jdk-jammy AS build

WORKDIR /projeto

COPY . .

RUN chmod +x gradlew \
    && ./gradlew --no-daemon --console=plain installDist


# Executa somente a aplicação e suas dependências.
FROM eclipse-temurin:17-jre-jammy

WORKDIR /app

COPY --from=build /projeto/build/install/ /opt/aplicacoes/

# Padroniza o diretório, independentemente do nome da distribuição.
RUN mkdir -p /app/distribuicao \
    && cp -a /opt/aplicacoes/*/. /app/distribuicao/

# Cria um usuário e grupo sem privilégios administrativos.
RUN groupadd --gid 10001 qaapp \
    && useradd --uid 10001 \
        --gid 10001 \
        --create-home \
        --shell /usr/sbin/nologin \
        qaapp

ENV HOST=0.0.0.0
ENV PORT=8080

EXPOSE 8080

# Executa a aplicação com um usuário não root.
USER 10001:10001

CMD ["java", "-cp", "/app/distribuicao/lib/*", "credito.CreditoWebApplication"]