# Plan de Implementación: Sistema de Gestión para Barberías

## Descripción General

Implementación incremental del sistema usando Java/Spring Boot (backend), JavaScript/Bootstrap (frontend) y H2 Database (embebida). Cada tarea construye sobre la anterior, terminando con la integración completa de todos los módulos.

## Tareas

- [x] 1. Configurar estructura del proyecto y capa base
  - Crear proyecto Spring Boot con dependencias: Spring Web, Spring Security, Spring Data JPA, H2, jjwt, Lombok, Hibernate Validator
  - Definir estructura de paquetes: `controller`, `service`, `repository`, `entity`, `dto`, `exception`, `config`
  - Crear entidades JPA: `Barbershop`, `User`, `Employee`, `Client`, `Service`, `Appointment`, `AuditLog`
  - Configurar `application.properties` con H2 embebida, JPA y logging
  - Crear esquema SQL inicial con índices definidos en el diseño
  - Crear clases de excepción: `ValidationException`, `ConflictException`, `NotFoundException`, `AuthenticationException`, `ForbiddenException`
  - _Requisitos: 9.6, 9.7, NF-4, NF-5_

- [x] 2. Implementar autenticación y seguridad JWT
  - [x] 2.1 Implementar entidad `User` con roles y hash de contraseña
    - Crear `UserEntity` con campos del modelo de datos del diseño
    - Implementar `UserRepository` con método `findByUsernameAndBarbershopId`
    - _Requisitos: 1.1, 1.6, 15.1, 15.3_

  - [x] 2.2 Implementar `AuthService` con lógica de autenticación
    - Implementar método `authenticate(username, password)` según algoritmo del diseño
    - Integrar BCrypt con factor de costo 12 para verificación de contraseñas
    - Generar token JWT con payload: userId, username, role, barbershopId, exp (8h)
    - Registrar intentos fallidos y actualizar `lastLogin` en éxito
    - _Requisitos: 1.1, 1.2, 1.4, 1.5, 1.6, 15.2, 15.4_

  - [ ]* 2.3 Escribir pruebas unitarias para `AuthService`
    - Credenciales correctas → retorna token JWT válido
    - Contraseña incorrecta → lanza `AuthenticationException`
    - Usuario inactivo → lanza `AuthenticationException`
    - Barbería inactiva → lanza `AuthenticationException`
    - _Requisitos: 1.1, 1.2, 1.5_

  - [x] 2.4 Implementar filtro JWT y configuración de Spring Security
    - Crear `JwtFilter` que valida token en cada request
    - Configurar `SecurityConfig` con rutas públicas (`/api/auth/**`) y protegidas
    - Implementar extracción de `barbershopId` del token para aislamiento multi-tenant
    - _Requisitos: 1.3, 8.4, 8.5_

  - [x] 2.5 Implementar `AuthController` con endpoints de autenticación
    - `POST /api/auth/login` → retorna token y datos de usuario (sin passwordHash)
    - `POST /api/auth/logout`
    - `GET /api/auth/me`
    - _Requisitos: 1.1, 1.2, 15.4_

- [x] 3. Checkpoint — Verificar que autenticación funciona correctamente
  - Asegurar que todos los tests pasan, consultar al usuario si hay dudas.

- [x] 4. Implementar módulo de Servicios
  - [x] 4.1 Implementar entidad, repositorio y `ServiceService`
    - Crear `ServiceEntity` con validaciones: duración múltiplo de 15, entre 15-240 min, precio > 0
    - Implementar `ServiceRepository` con `findByBarbershopIdAndIsActive`
    - Implementar `ServiceService`: CRUD, activar/desactivar, validar citas futuras antes de eliminar
    - _Requisitos: 6.1, 6.2, 6.3, 6.4, 6.5, 6.6_

  - [x] 4.2 Implementar `ServiceController` con endpoints REST
    - `GET /api/services`, `GET /api/services/active`, `GET /api/services/:id`
    - `POST /api/services`, `PUT /api/services/:id`, `DELETE /api/services/:id`
    - Aplicar filtro por `barbershopId` del token en todas las consultas
    - _Requisitos: 6.1, 6.2, 6.3, 8.1, 8.3_

  - [ ]* 4.3 Escribir pruebas unitarias para validaciones de `ServiceService`
    - Duración no múltiplo de 15 → error de validación
    - Duración fuera de rango → error de validación
    - Precio <= 0 → error de validación
    - _Requisitos: 6.1, 6.2, 6.3_

- [x] 5. Implementar módulo de Empleados
  - [x] 5.1 Implementar entidad, repositorio y `EmployeeService`
    - Crear `EmployeeEntity` con campo `schedule` como JSON
    - Implementar `EmployeeRepository` con `findByBarbershopIdAndIsActive`
    - Implementar `EmployeeService`: CRUD, gestión de horarios, desactivación lógica
    - Validar unicidad de email por barbería, al menos un día en horario
    - _Requisitos: 5.1, 5.2, 5.5, 5.6_

  - [x] 5.2 Implementar validación de horarios laborales
    - Validar que `startTime < endTime` en cada `DaySchedule`
    - Validar que `breakStart` y `breakEnd` estén dentro del horario laboral
    - Validar que `breakStart < breakEnd`
    - _Requisitos: 5.3, 5.4, 17.1, 17.2, 17.3, 17.4_

  - [ ]* 5.3 Escribir prueba de propiedad para validez de horarios laborales
    - **Propiedad 9: Validez de Horarios Laborales**
    - **Valida: Requisitos 17.1, 17.2, 17.3, 17.4**

  - [x] 5.4 Implementar `EmployeeController` con endpoints REST
    - `GET /api/employees`, `GET /api/employees/:id`, `POST /api/employees`
    - `PUT /api/employees/:id`, `DELETE /api/employees/:id`
    - `PUT /api/employees/:id/schedule`, `GET /api/employees/:id/availability`
    - _Requisitos: 5.1, 5.2, 5.5, 5.6, 5.7, 8.1_

- [x] 6. Implementar módulo de Clientes
  - [x] 6.1 Implementar entidad, repositorio y `ClientService`
    - Crear `ClientEntity` con campos del modelo de datos
    - Implementar `ClientRepository` con búsqueda por nombre/apellido/teléfono (case-insensitive)
    - Implementar `ClientService`: CRUD, validar unicidad de teléfono por barbería
    - Inicializar `totalVisits=0` y `totalSpent=0` al crear cliente
    - Validar que no tenga citas futuras activas antes de eliminar
    - _Requisitos: 4.1, 4.2, 4.3, 4.4, 4.8_

  - [x] 6.2 Implementar `ClientController` con endpoints REST
    - `GET /api/clients`, `GET /api/clients/:id`, `POST /api/clients`
    - `PUT /api/clients/:id`, `DELETE /api/clients/:id`
    - `GET /api/clients/search?q=:query`, `GET /api/clients/:id/history`
    - `GET /api/clients/:id/stats`
    - _Requisitos: 4.4, 4.5, 4.6, 4.7, 8.1_

  - [ ]* 6.3 Escribir pruebas unitarias para `ClientService`
    - Teléfono duplicado en misma barbería → error de validación
    - Búsqueda case-insensitive → retorna resultados correctos
    - Eliminar cliente con citas futuras → error
    - _Requisitos: 4.1, 4.4, 4.8_

- [x] 7. Implementar funciones de conversión de tiempo
  - [x] 7.1 Implementar `TimeUtils` con `timeToMinutes` y `minutesToTime`
    - `timeToMinutes(String time)`: convierte "HH:mm" a minutos desde medianoche
    - `minutesToTime(int minutes)`: convierte minutos a "HH:mm" con padding de ceros
    - `calculateEndTime(String startTime, int durationMinutes)`: suma duración al inicio
    - Validar formato HH:mm (horas 0-23, minutos 0-59)
    - _Requisitos: 14.1, 14.2, 14.4, 14.5, 11.2, 11.3_

  - [ ]* 7.2 Escribir prueba de propiedad para reversibilidad de conversión de tiempo
    - **Propiedad 7: Reversibilidad de Conversión de Tiempo**
    - **Valida: Requisitos 14.3**

  - [ ]* 7.3 Escribir pruebas unitarias para `TimeUtils`
    - Conversión de "09:05" → 545 minutos
    - Conversión de 545 → "09:05"
    - `calculateEndTime("10:00", 30)` → "10:30"
    - `calculateEndTime("23:45", 30)` → lanza error
    - Formato inválido "25:00" → lanza error
    - _Requisitos: 14.1, 14.2, 14.4, 14.5_

- [x] 8. Implementar verificación de disponibilidad de barbero
  - [x] 8.1 Implementar `AvailabilityService` con lógica de solapamiento
    - Implementar `checkBarberAvailability(barberId, date, startTime, endTime)` según algoritmo del diseño
    - Considerar solo citas en estados SCHEDULED, CONFIRMED, IN_PROGRESS
    - Detectar solapamiento: `newStart < existingEnd && newEnd > existingStart`
    - _Requisitos: 10.1, 10.2, 10.3, 2.1, 2.2_

  - [ ]* 8.2 Escribir prueba de propiedad para integridad de citas (no solapamiento)
    - **Propiedad 1: Integridad de Citas**
    - **Valida: Requisitos 2.2, 10.1, 10.2, 10.3**

  - [x] 8.3 Implementar `getAvailableSlots(barberId, date, serviceId)` según algoritmo del diseño
    - Generar slots en intervalos de 15 minutos dentro del horario laboral
    - Excluir slots durante horario de descanso
    - Filtrar slots ocupados usando `checkBarberAvailability`
    - Si es hoy, excluir slots pasados
    - Retornar lista vacía si el barbero no trabaja ese día
    - _Requisitos: 3.1, 3.2, 3.3, 3.4, 3.5, 3.6, 3.7_

  - [ ]* 8.4 Escribir prueba de propiedad para generación de slots disponibles
    - **Propiedad 11: Generación de Slots Disponibles**
    - **Valida: Requisitos 3.1, 3.2, 3.3, 3.4, 3.5, 3.7**

- [x] 9. Checkpoint — Verificar que la lógica de disponibilidad funciona correctamente
  - Asegurar que todos los tests pasan, consultar al usuario si hay dudas.

- [x] 10. Implementar módulo de Citas
  - [x] 10.1 Implementar entidad, repositorio y `AppointmentService`
    - Crear `AppointmentEntity` con todos los campos del modelo de datos
    - Implementar `AppointmentRepository` con consultas por barbero/fecha/estado y cliente/estado
    - Implementar `createAppointment(data)` según algoritmo del diseño:
      - Validar datos de entrada (clientId, barberId, serviceId, date, startTime)
      - Calcular `endTime` usando `TimeUtils.calculateEndTime`
      - Verificar disponibilidad con `AvailabilityService`
      - Verificar que está dentro del horario laboral del barbero
      - Asignar precio del servicio, estado SCHEDULED, paymentStatus PENDING
    - _Requisitos: 2.1, 2.3, 2.4, 2.5, 9.1, 9.2, 9.3, 9.4, 9.5_

  - [ ]* 10.2 Escribir prueba de propiedad para validez de duración de citas
    - **Propiedad 3: Validez de Duración**
    - **Valida: Requisitos 2.3, 11.1, 11.4, 11.5**

  - [ ]* 10.3 Escribir prueba de propiedad para integridad referencial de citas
    - **Propiedad 4: Integridad Referencial**
    - **Valida: Requisitos 9.1, 9.2, 9.3**

  - [x] 10.4 Implementar gestión de estados de citas
    - `markAsCompleted(id)`: cambiar estado a COMPLETED, llamar `updateClientStats`
    - `markAsNoShow(id)`: cambiar estado a NO_SHOW
    - `cancelAppointment(id, reason)`: cambiar estado a CANCELLED, guardar razón
    - Rechazar modificaciones a citas en estado COMPLETED, CANCELLED o NO_SHOW
    - _Requisitos: 13.1, 13.2, 13.3, 13.4, 13.5, 13.6_

  - [ ]* 10.5 Escribir prueba de propiedad para consistencia de estados de citas
    - **Propiedad 10: Consistencia de Estados de Citas**
    - **Valida: Requisitos 13.1, 13.2, 13.3, 13.4, 13.5, 13.6**

  - [x] 10.6 Implementar `updateClientStats(clientId)` según especificación del diseño
    - Incrementar `totalVisits` en 1
    - Incrementar `totalSpent` por el precio de la cita completada
    - Actualizar `lastVisit` con la fecha de la cita
    - _Requisitos: 2.8, 12.1, 12.2, 12.3_

  - [ ]* 10.7 Escribir prueba de propiedad para consistencia de estadísticas de cliente
    - **Propiedad 5: Consistencia de Estadísticas de Cliente**
    - **Valida: Requisitos 4.6, 4.7, 12.1, 12.2, 12.4, 12.5**

  - [x] 10.8 Implementar `AppointmentController` con endpoints REST
    - `GET /api/appointments` (con filtros: fecha, barbero, cliente, estado)
    - `GET /api/appointments/:id`, `POST /api/appointments`, `PUT /api/appointments/:id`
    - `DELETE /api/appointments/:id` (cancelar)
    - `PATCH /api/appointments/:id/complete`, `PATCH /api/appointments/:id/no-show`
    - `GET /api/appointments/available-slots?barberId=&date=&serviceId=`
    - Retornar HTTP 409 con horarios alternativos en caso de conflicto
    - _Requisitos: 2.1, 2.2, 2.6, 2.7, 2.9, 10.4, 19.2_

- [x] 11. Implementar aislamiento multi-tenant
  - [x] 11.1 Crear `TenantContext` y aplicar filtro por `barbershopId` en todos los servicios
    - Extraer `barbershopId` del JWT en cada request y almacenar en `ThreadLocal`
    - Asegurar que todos los métodos de repositorio filtran por `barbershopId`
    - Asignar `barbershopId` automáticamente al crear cualquier entidad
    - _Requisitos: 8.1, 8.3, 8.4_

  - [ ]* 11.2 Escribir prueba de propiedad para aislamiento multi-tenant
    - **Propiedad 8: Aislamiento Multi-Tenant**
    - **Valida: Requisitos 8.1, 8.2, 8.3, 8.4, 8.5**

  - [x] 11.3 Implementar validación de acceso cross-tenant
    - Verificar que el `barbershopId` del recurso coincide con el del token antes de retornar datos
    - Retornar HTTP 403 si hay intento de acceso a datos de otra barbería
    - _Requisitos: 8.2, 8.5_

- [ ] 12. Implementar módulo de Reportes
  - [x] 12.1 Implementar `ReportService` con resumen diario y reporte mensual
    - `getDailySummary(date)`: total citas, completadas, canceladas, no-shows, ingresos totales
    - `generateMonthlyReport(barbershopId, year, month)` según algoritmo del diseño:
      - Calcular ingresos totales, ticket promedio, clientes nuevos vs recurrentes
      - Ingresos por día ordenados cronológicamente
    - Filtrar siempre por `barbershopId` del usuario autenticado
    - _Requisitos: 7.1, 7.2, 7.3, 7.4, 7.5, 7.7_

  - [x] 12.2 Implementar reportes de servicios populares y retención de clientes
    - `getPopularServices(dateRange)`: ordenar por frecuencia de uso descendente
    - `getClientRetention(dateRange)`: calcular clientes nuevos vs recurrentes
    - _Requisitos: 7.6, 7.7_

  - [x] 12.3 Implementar `ReportController` con endpoints REST
    - `GET /api/reports/daily?date=`
    - `GET /api/reports/monthly?year=&month=`
    - `GET /api/reports/revenue?start=&end=`
    - `GET /api/reports/popular-services`
    - `GET /api/reports/client-retention`
    - _Requisitos: 7.1, 7.2, 7.3, 7.4, 7.5, 7.6, 7.7_

- [x] 13. Implementar manejo global de errores y validaciones
  - Crear `GlobalExceptionHandler` con `@ControllerAdvice`
  - HTTP 400 para `ValidationException` con detalles del campo inválido
  - HTTP 401 para `AuthenticationException` sin revelar si el usuario existe
  - HTTP 403 para `ForbiddenException`
  - HTTP 404 para `NotFoundException` con identificador del recurso
  - HTTP 409 para `ConflictException` con horarios alternativos
  - HTTP 500 para errores internos con log detallado y mensaje genérico al usuario
  - _Requisitos: 19.1, 19.2, 19.3, 19.4, 19.5, 19.6_

- [x] 14. Implementar monotonía temporal y auditoría
  - [x] 14.1 Asegurar que `updatedAt >= createdAt` en todas las entidades
    - Usar `@PrePersist` y `@PreUpdate` en entidades JPA para gestionar timestamps
    - _Requisitos: 9.6, 9.7_

  - [ ]* 14.2 Escribir prueba de propiedad para monotonía temporal
    - **Propiedad 6: Monotonía Temporal**
    - **Valida: Requisitos 9.6, 9.7**

  - [x] 14.3 Implementar `AuditService` y registro de acciones clave
    - Registrar intentos de login (éxito y fallo) con IP y user agent
    - Registrar creación, modificación y cancelación de citas
    - Registrar acceso a reportes financieros
    - _Requisitos: 16.1, 16.2, 16.3, 16.5_

- [x] 15. Checkpoint — Verificar que el backend completo funciona correctamente
  - Asegurar que todos los tests pasan, consultar al usuario si hay dudas.

- [x] 16. Implementar frontend — Estructura base y autenticación
  - Crear estructura de archivos estáticos en `src/main/resources/static/`
  - Crear layout base HTML con Bootstrap 5, navbar y sidebar según rol
  - Implementar página de login (`/login`) con formulario y validación frontend
  - Implementar `api.js` con función base para llamadas fetch con token JWT en headers
  - Implementar `auth.js`: login, logout, guardar/leer token de localStorage, redirección
  - _Requisitos: NF-1, NF-3, NF-6_

- [x] 17. Implementar frontend — Dashboard y módulo de Citas
  - [x] 17.1 Implementar dashboard (`/dashboard`)
    - Mostrar resumen del día: total citas, completadas, canceladas, ingresos
    - Integrar con `GET /api/reports/daily`
    - _Requisitos: 7.1, 7.2_

  - [x] 17.2 Implementar vista de citas con calendario (`/appointments`)
    - Integrar FullCalendar para visualización de citas del día/semana
    - Implementar formulario de nueva cita con selector de barbero, servicio, fecha y slots disponibles
    - Llamar `GET /api/appointments/available-slots` al seleccionar barbero/servicio/fecha
    - Implementar acciones: completar, cancelar, marcar no-show
    - _Requisitos: 2.1, 2.7, 2.8, 13.2, 13.3, 13.4_

- [x] 18. Implementar frontend — Módulos de Clientes, Empleados y Servicios
  - Implementar lista de clientes con búsqueda en tiempo real (`/clients`)
  - Implementar formulario de cliente con validación de teléfono
  - Implementar vista de historial de cliente (`/clients/:id`)
  - Implementar lista y formulario de empleados con gestión de horarios (`/employees`)
  - Implementar catálogo de servicios con activar/desactivar (`/services`)
  - _Requisitos: 4.4, 5.2, 6.4, 6.5, NF-3_

- [x] 19. Implementar frontend — Reportes
  - Implementar página de reportes (`/reports`) con Chart.js
  - Gráfico de ingresos por día (reporte mensual)
  - Tabla de servicios populares
  - Selector de mes/año para reporte mensual
  - _Requisitos: 7.3, 7.4, 7.5, 7.6_

- [x] 20. Integración final y configuración de producción
  - Configurar Spring Boot para servir archivos estáticos del frontend
  - Configurar CORS para desarrollo local
  - Agregar índices de base de datos definidos en el diseño
  - Crear datos iniciales (seed): barbería demo, usuario admin, servicios básicos
  - Verificar que el JAR ejecutable incluye frontend y backend
  - _Requisitos: NF-4, NF-5_

- [x] 21. Checkpoint final — Verificar integración completa
  - Asegurar que todos los tests pasan, consultar al usuario si hay dudas.

## Notas

- Las tareas marcadas con `*` son opcionales y pueden omitirse para un MVP más rápido
- Cada tarea referencia requisitos específicos para trazabilidad
- Los checkpoints aseguran validación incremental antes de continuar
- Las pruebas de propiedad usan JUnit 5 con una librería PBT como jqwik (Java)
- Las pruebas unitarias usan JUnit 5 + Mockito
