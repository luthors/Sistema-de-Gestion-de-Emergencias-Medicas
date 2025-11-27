package com.emergency.system;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Clase principal de la aplicación Emergency Management System.
 * 
 * <p>
 * Esta es la clase de arranque de Spring Boot que inicializa el sistema
 * de gestión de emergencias médicas. Habilita las siguientes funcionalidades:
 * </p>
 * 
 * <ul>
 * <li><b>@SpringBootApplication</b>: Configuración automática de Spring
 * Boot</li>
 * <li><b>@EnableCaching</b>: Soporte para caché con Redis</li>
 * <li><b>@EnableJpaAuditing</b>: Auditoría automática de entidades JPA</li>
 * <li><b>@EnableAsync</b>: Procesamiento asíncrono para notificaciones</li>
 * <li><b>@EnableScheduling</b>: Tareas programadas (ej: actualización de
 * ubicaciones)</li>
 * </ul>
 * 
 * <p>
 * <b>Arquitectura:</b>
 * </p>
 * 
 * <pre>
 * ┌─────────────────────────────┐
 * │   Presentation Layer        │  Controllers, WebSocket
 * ├─────────────────────────────┤
 * │   Business Logic Layer      │  Services
 * ├─────────────────────────────┤
 * │   Data Access Layer         │  Repositories
 * ├─────────────────────────────┤
 * │   Infrastructure Layer      │  MySQL, Redis, RabbitMQ
 * └─────────────────────────────┘
 * </pre>
 * 
 * <p>
 * <b>Variables de Entorno Requeridas:</b>
 * </p>
 * <ul>
 * <li>{@code DB_HOST}: Host de MySQL (default: mysql)</li>
 * <li>{@code DB_PORT}: Puerto de MySQL (default: 3306)</li>
 * <li>{@code DB_NAME}: Nombre de la base de datos (default:
 * emergency_system)</li>
 * <li>{@code DB_USER}: Usuario de MySQL (default: emergency_user)</li>
 * <li>{@code DB_PASSWORD}: Contraseña de MySQL (default: emergency_pass)</li>
 * <li>{@code REDIS_HOST}: Host de Redis (default: redis)</li>
 * <li>{@code JWT_SECRET}: Secreto para JWT (REQUERIDO en producción)</li>
 * </ul>
 * 
 * <p>
 * <b>Ejemplo de ejecución:</b>
 * </p>
 * 
 * <pre>
 * # Desarrollo (con Docker Compose)
 * docker-compose up -d
 * 
 * # Desarrollo (local)
 * mvn spring-boot:run -Dspring-boot.run.profiles=dev
 * 
 * # Producción
 * java -jar emergency-system.jar --spring.profiles.active=prod
 * </pre>
 * 
 * @author Emergency System Team
 * @version 1.0
 * @since 2024
 */
@SpringBootApplication
@EnableCaching
@EnableJpaAuditing
@EnableAsync
@EnableScheduling
public class EmergencySystemApplication {

    /**
     * Punto de entrada principal de la aplicación.
     * 
     * <p>
     * Inicializa el contexto de Spring Boot y arranca el servidor embebido
     * (Tomcat por defecto) en el puerto configurado (8080 por defecto).
     * </p>
     * 
     * @param args Argumentos de línea de comandos
     */
    public static void main(String[] args) {
        SpringApplication.run(EmergencySystemApplication.class, args);
    }
}
