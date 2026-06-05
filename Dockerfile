# ════════════════════════════════════════════════════════════════════
# ETAPA 1 — Compilar la biblioteca dinámica C
# ════════════════════════════════════════════════════════════════════
# Usamos la imagen oficial de GCC para evitar descargar paquetes por apt-get
# lo cual soluciona problemas de bloqueos de red con repositorios de Ubuntu.
FROM gcc:13 AS native-builder

WORKDIR /native

# Copiar los fuentes C de la carpeta native/
COPY native/Calculocostos.h .
COPY native/Calculocostos.c .

# Compilar la biblioteca dinámica
# -shared : produce un .so (shared object)
# -fPIC   : Position Independent Code (obligatorio para .so)
# -O2     : optimización nivel 2
# -DBUILD_DLL : excluye la interfaz CLI e interactiva en la compilación
RUN gcc -shared -fPIC -O2 -o libCalculocostos.so Calculocostos.c -DBUILD_DLL

# Verificar la tabla de símbolos para ver si las funciones se exportan
RUN echo "=== Tabla de símbolos de libCalculocostos.so ===" && \
    nm -D libCalculocostos.so | grep " T "


# ════════════════════════════════════════════════════════════════════
# ETAPA 2 — Compilar el microservicio Spring Boot
# ════════════════════════════════════════════════════════════════════
FROM maven:3.9-eclipse-temurin-21 AS java-builder

WORKDIR /app

# Descargar dependencias primero para cacheo
COPY pom.xml .
RUN mvn dependency:go-offline -q

# Compilar el microservicio empaquetándolo en un JAR ejecutable
COPY src ./src
RUN mvn clean package -DskipTests -q


# ════════════════════════════════════════════════════════════════════
# ETAPA 3 — Imagen de producción (solo JRE + biblioteca + JAR)
# ════════════════════════════════════════════════════════════════════
FROM eclipse-temurin:21-jre

# Copiar la biblioteca nativa compilada en la etapa 1
COPY --from=native-builder /native/libCalculocostos.so /usr/local/lib/libCalculocostos.so

# Actualizar el caché de enlazado del sistema operativo contenedor
RUN ldconfig

# Copiar el JAR compilado en la etapa 2
COPY --from=java-builder /app/target/calculocostos-service-*.jar /app/app.jar

EXPOSE 8080

# Configurar JNA para buscar en /usr/local/lib y ejecutar el JAR
ENTRYPOINT ["java", \
    "-Djna.library.path=/usr/local/lib", \
    "-jar", "/app/app.jar"]
