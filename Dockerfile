############################
# Build
############################
FROM eclipse-temurin:21.0.13_9-jdk-alpine-3.24 AS builder
WORKDIR /build

COPY framework/mvnw ./mvnw
COPY framework/.mvn ./.mvn
COPY pom.xml ./
COPY core/pom.xml core/
COPY framework/pom.xml framework/
COPY core/src/main core/src/main
COPY framework/src/main framework/src/main

RUN chmod +x mvnw \
    && ./mvnw -B -q clean package -DskipTests \
    && cp framework/target/framework-*.jar /build/app.jar

############################
# Runtime
############################
# Só fornece o Java e a libc (musl): a imagem final não leva nada do Alpine além disso
FROM eclipse-temurin:21.0.13_9-jre-alpine-3.24 AS jre

# Usuário de sistema sem shell e sem home, com UID/GID fixos (compatível com runAsNonRoot), e um /tmp
# gravável para o Tomcat. A imagem final não tem adduser nem mkdir, então tudo é preparado aqui.
RUN mkdir -p /rootfs/etc /rootfs/tmp /rootfs/lib \
    && chmod 1777 /rootfs/tmp \
    && echo "appuser:x:10001:10001:appuser:/nonexistent:/sbin/nologin" > /rootfs/etc/passwd \
    && echo "appuser:x:10001:" > /rootfs/etc/group \
    && cp /lib/ld-musl-*.so.1 /rootfs/lib/ \
    && cp -P /lib/libc.musl-*.so.1 /rootfs/lib/

# Sem shell, BusyBox, OpenSSL ou apk: o Java usa o próprio TLS e os certificados da JDK, então nada disso
# é necessário em runtime e as CVEs desses pacotes não entram na imagem
FROM scratch AS runner

COPY --from=jre /rootfs/ /
COPY --from=jre /opt/java/openjdk /opt/java/openjdk

ENV JAVA_HOME=/opt/java/openjdk \
    LANG=C.UTF-8

WORKDIR /app

# O jar pertence ao root (0644): o processo da aplicação só consegue lê-lo.
COPY --from=builder /build/app.jar /app/app.jar

USER 10001:10001

# TieredStopAtLevel=1: só o compilador rápido da JVM. A API sobe ~40% mais rápido (o Vercel desiste se ela
# não abrir a porta em ~29s), em troca de um pouco menos de desempenho em uso contínuo
ENTRYPOINT ["/opt/java/openjdk/bin/java", "-XX:MaxRAMPercentage=75", "-XX:TieredStopAtLevel=1", "-XX:+ExitOnOutOfMemoryError", "-jar", "/app/app.jar"]
