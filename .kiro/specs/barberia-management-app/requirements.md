# Documento de Requisitos: Sistema de Gestión para Barberías

## Introducción

Este documento especifica los requisitos funcionales y no funcionales para el Sistema de Gestión para Barberías, derivados del diseño técnico aprobado. El sistema es una solución SaaS multi-tenant que permite a las barberías gestionar citas, clientes, empleados, servicios y generar reportes de negocio.

El sistema está diseñado para barberías pequeñas y medianas en América Latina, con énfasis en facilidad de uso, confiabilidad y precio accesible.

## Glosario

- **Sistema**: El Sistema de Gestión para Barberías completo (backend + frontend + base de datos)
- **Barbería**: Una instancia tenant del sistema, representa un negocio de barbería
- **Usuario**: Persona autenticada que usa el sistema (admin, barbero, recepcionista)
- **Cliente**: Persona que recibe servicios de la barbería (no necesariamente usuario del sistema)
- **Cita**: Reserva de un servicio con un barbero en fecha y hora específicas
- **Barbero**: Empleado que realiza servicios de barbería
- **Servicio**: Tipo de servicio ofrecido (corte, barba, afeitado, etc.)
- **Horario_Laboral**: Horario de trabajo configurado para un empleado
- **Slot_Disponible**: Intervalo de tiempo en el que un barbero puede atender una cita
- **Multi_Tenant**: Arquitectura donde múltiples barberías comparten la misma aplicación pero con datos aislados

## Requisitos

### Requisito 1: Autenticación de Usuarios

**User Story:** Como usuario del sistema, quiero autenticarme de forma segura, para que pueda acceder a las funcionalidades según mi rol.

#### Acceptance Criteria

1. WHEN un usuario proporciona credenciales válidas (username y password), THE Sistema SHALL generar un token JWT válido con expiración de 8 horas
2. WHEN un usuario proporciona credenciales inválidas, THE Sistema SHALL rechazar el acceso y registrar el intento fallido
3. WHEN un usuario intenta acceder con un token expirado, THE Sistema SHALL rechazar la solicitud con código HTTP 401
4. WHEN un usuario se autentica exitosamente, THE Sistema SHALL actualizar la fecha de último login
5. WHEN un usuario pertenece a una barbería inactiva, THE Sistema SHALL rechazar el acceso aunque las credenciales sean correctas
6. THE Sistema SHALL almacenar contraseñas usando bcrypt con factor de costo 12
7. WHEN un usuario falla 5 intentos de login consecutivos, THE Sistema SHALL bloquear la cuenta temporalmente

### Requisito 2: Gestión de Citas

**User Story:** Como recepcionista o barbero, quiero crear y gestionar citas, para que los clientes puedan reservar servicios.

#### Acceptance Criteria

1. WHEN se crea una cita con datos válidos, THE Sistema SHALL verificar disponibilidad del barbero antes de confirmar
2. WHEN se intenta crear una cita en un horario ya ocupado, THE Sistema SHALL rechazar la solicitud con código HTTP 409
3. WHEN se crea una cita, THE Sistema SHALL calcular automáticamente la hora de fin basándose en la duración del servicio
4. WHEN se crea una cita, THE Sistema SHALL asignar el precio del servicio a la cita
5. WHEN se crea una cita, THE Sistema SHALL establecer el estado inicial como SCHEDULED
6. WHEN se actualiza una cita, THE Sistema SHALL re-verificar disponibilidad si cambia fecha, hora o barbero
7. WHEN se cancela una cita, THE Sistema SHALL cambiar el estado a CANCELLED y liberar el horario
8. WHEN se marca una cita como completada, THE Sistema SHALL actualizar las estadísticas del cliente
9. WHEN se consultan citas, THE Sistema SHALL filtrar solo las citas de la barbería del usuario autenticado

### Requisito 3: Verificación de Disponibilidad

**User Story:** Como usuario del sistema, quiero consultar horarios disponibles, para que pueda agendar citas sin conflictos.

#### Acceptance Criteria

1. WHEN se consultan horarios disponibles, THE Sistema SHALL generar slots en intervalos de 15 minutos
2. WHEN se consultan horarios disponibles, THE Sistema SHALL excluir slots que se solapan con citas existentes activas
3. WHEN se consultan horarios disponibles, THE Sistema SHALL excluir slots fuera del horario laboral del barbero
4. WHEN se consultan horarios disponibles, THE Sistema SHALL excluir slots durante el horario de descanso del barbero
5. WHEN se consultan horarios disponibles para el día actual, THE Sistema SHALL excluir slots que ya pasaron
6. WHEN un barbero no trabaja en el día consultado, THE Sistema SHALL retornar una lista vacía
7. WHEN se consultan horarios disponibles, THE Sistema SHALL asegurar que cada slot tiene duración suficiente para el servicio solicitado

### Requisito 4: Gestión de Clientes

**User Story:** Como recepcionista, quiero gestionar información de clientes, para que pueda mantener un registro actualizado y consultar su historial.

#### Acceptance Criteria

1. WHEN se crea un cliente, THE Sistema SHALL validar que el teléfono sea único dentro de la barbería
2. WHEN se crea un cliente, THE Sistema SHALL inicializar totalVisits en 0 y totalSpent en 0
3. WHEN se actualiza un cliente, THE Sistema SHALL actualizar el campo updatedAt automáticamente
4. WHEN se buscan clientes, THE Sistema SHALL permitir búsqueda por nombre, apellido o teléfono
5. WHEN se consulta el historial de un cliente, THE Sistema SHALL retornar solo citas completadas ordenadas por fecha descendente
6. WHEN se consultan estadísticas de un cliente, THE Sistema SHALL calcular totalVisits como el conteo de citas completadas
7. WHEN se consultan estadísticas de un cliente, THE Sistema SHALL calcular totalSpent como la suma de precios de citas completadas
8. WHEN se elimina un cliente, THE Sistema SHALL verificar que no tenga citas futuras activas

### Requisito 5: Gestión de Empleados

**User Story:** Como administrador de barbería, quiero gestionar empleados y sus horarios, para que pueda controlar la disponibilidad del personal.

#### Acceptance Criteria

1. WHEN se crea un empleado, THE Sistema SHALL validar que el email sea único dentro de la barbería
2. WHEN se crea un empleado, THE Sistema SHALL requerir al menos un día configurado en el horario laboral
3. WHEN se actualiza el horario de un empleado, THE Sistema SHALL validar que startTime sea anterior a endTime
4. WHEN se actualiza el horario de un empleado, THE Sistema SHALL validar que breakStart y breakEnd estén dentro del horario laboral
5. WHEN se desactiva un empleado, THE Sistema SHALL cambiar isActive a false sin eliminar el registro
6. WHEN se consultan empleados activos, THE Sistema SHALL filtrar solo aquellos con isActive igual a true
7. WHEN se consulta disponibilidad de un empleado, THE Sistema SHALL considerar su horario laboral y citas existentes

### Requisito 6: Gestión de Servicios

**User Story:** Como administrador de barbería, quiero gestionar el catálogo de servicios, para que pueda definir qué servicios ofrecemos y sus precios.

#### Acceptance Criteria

1. WHEN se crea un servicio, THE Sistema SHALL validar que la duración sea múltiplo de 15 minutos
2. WHEN se crea un servicio, THE Sistema SHALL validar que la duración esté entre 15 y 240 minutos
3. WHEN se crea un servicio, THE Sistema SHALL validar que el precio sea mayor a 0
4. WHEN se desactiva un servicio, THE Sistema SHALL cambiar isActive a false sin eliminar el registro
5. WHEN se consultan servicios activos, THE Sistema SHALL filtrar solo aquellos con isActive igual a true
6. WHEN se intenta eliminar un servicio con citas futuras, THE Sistema SHALL rechazar la operación

### Requisito 7: Generación de Reportes

**User Story:** Como administrador de barbería, quiero generar reportes de negocio, para que pueda analizar el desempeño y tomar decisiones informadas.

#### Acceptance Criteria

1. WHEN se genera un reporte diario, THE Sistema SHALL incluir total de citas, citas completadas, canceladas y no-shows
2. WHEN se genera un reporte diario, THE Sistema SHALL calcular ingresos totales sumando precios de citas completadas
3. WHEN se genera un reporte mensual, THE Sistema SHALL calcular ticket promedio dividiendo ingresos totales entre número de citas
4. WHEN se genera un reporte mensual, THE Sistema SHALL identificar clientes nuevos como aquellos cuya primera cita fue en ese mes
5. WHEN se genera un reporte mensual, THE Sistema SHALL incluir ingresos por día ordenados cronológicamente
6. WHEN se genera un reporte de servicios populares, THE Sistema SHALL ordenar servicios por frecuencia de uso descendente
7. WHEN se genera cualquier reporte, THE Sistema SHALL filtrar solo datos de la barbería del usuario autenticado

### Requisito 8: Aislamiento Multi-Tenant

**User Story:** Como administrador del sistema, quiero asegurar aislamiento de datos entre barberías, para que cada barbería solo acceda a su propia información.

#### Acceptance Criteria

1. WHEN se ejecuta cualquier consulta de datos, THE Sistema SHALL incluir filtro por barbershopId automáticamente
2. WHEN un usuario intenta acceder a datos de otra barbería, THE Sistema SHALL rechazar la solicitud con código HTTP 403
3. WHEN se crea cualquier entidad, THE Sistema SHALL asignar automáticamente el barbershopId del usuario autenticado
4. WHEN se autentica un usuario, THE Sistema SHALL incluir barbershopId en el token JWT
5. THE Sistema SHALL validar que el barbershopId del token coincida con el barbershopId de los recursos accedidos

### Requisito 9: Validación de Integridad de Datos

**User Story:** Como desarrollador del sistema, quiero asegurar integridad referencial, para que no existan referencias a entidades inexistentes o inactivas.

#### Acceptance Criteria

1. WHEN se crea una cita, THE Sistema SHALL validar que el clientId corresponda a un cliente existente
2. WHEN se crea una cita, THE Sistema SHALL validar que el barberId corresponda a un empleado activo
3. WHEN se crea una cita, THE Sistema SHALL validar que el serviceId corresponda a un servicio activo
4. WHEN se crea una cita, THE Sistema SHALL validar que la fecha no sea anterior al día actual
5. WHEN se crea una cita, THE Sistema SHALL validar que startTime tenga formato HH:mm válido
6. WHEN se actualiza cualquier entidad, THE Sistema SHALL actualizar el campo updatedAt automáticamente
7. THE Sistema SHALL asegurar que updatedAt sea siempre mayor o igual a createdAt

### Requisito 10: Prevención de Conflictos de Horario

**User Story:** Como usuario del sistema, quiero que se prevenga la doble reserva, para que no haya conflictos de horario entre citas.

#### Acceptance Criteria

1. WHEN se verifica disponibilidad, THE Sistema SHALL considerar solo citas en estados SCHEDULED, CONFIRMED o IN_PROGRESS
2. WHEN se verifica disponibilidad, THE Sistema SHALL detectar solapamiento si el nuevo startTime es menor que el endTime de una cita existente Y el nuevo endTime es mayor que el startTime de la cita existente
3. WHEN se detecta un conflicto de horario, THE Sistema SHALL retornar false en la verificación de disponibilidad
4. WHEN se intenta crear una cita con conflicto, THE Sistema SHALL sugerir horarios alternativos disponibles
5. WHEN múltiples usuarios intentan crear citas simultáneamente para el mismo horario, THE Sistema SHALL usar locks de base de datos para prevenir race conditions

### Requisito 11: Cálculo de Duración de Citas

**User Story:** Como usuario del sistema, quiero que la duración de las citas se calcule automáticamente, para que coincida con la duración del servicio.

#### Acceptance Criteria

1. WHEN se crea una cita, THE Sistema SHALL calcular endTime sumando la duración del servicio al startTime
2. WHEN se calcula endTime, THE Sistema SHALL expresar el resultado en formato HH:mm
3. WHEN el cálculo de endTime excede las 23:59, THE Sistema SHALL rechazar la cita con error de validación
4. WHEN se actualiza el servicio de una cita, THE Sistema SHALL recalcular el endTime automáticamente
5. THE Sistema SHALL asegurar que para toda cita, la diferencia entre endTime y startTime sea exactamente igual a la duración del servicio

### Requisito 12: Actualización de Estadísticas de Cliente

**User Story:** Como usuario del sistema, quiero que las estadísticas de clientes se actualicen automáticamente, para que reflejen el historial real de visitas.

#### Acceptance Criteria

1. WHEN una cita se marca como completada, THE Sistema SHALL incrementar totalVisits del cliente en 1
2. WHEN una cita se marca como completada, THE Sistema SHALL incrementar totalSpent del cliente por el precio de la cita
3. WHEN una cita se marca como completada, THE Sistema SHALL actualizar lastVisit del cliente con la fecha de la cita
4. WHEN se consultan estadísticas de un cliente, THE Sistema SHALL asegurar que totalVisits coincida con el conteo de citas completadas
5. WHEN se consultan estadísticas de un cliente, THE Sistema SHALL asegurar que totalSpent coincida con la suma de precios de citas completadas

### Requisito 13: Gestión de Estados de Citas

**User Story:** Como barbero o recepcionista, quiero gestionar el ciclo de vida de las citas, para que pueda reflejar el estado actual de cada reserva.

#### Acceptance Criteria

1. WHEN se crea una cita, THE Sistema SHALL asignar estado SCHEDULED por defecto
2. WHEN se marca una cita como completada, THE Sistema SHALL cambiar el estado a COMPLETED
3. WHEN se marca una cita como no-show, THE Sistema SHALL cambiar el estado a NO_SHOW
4. WHEN se cancela una cita, THE Sistema SHALL cambiar el estado a CANCELLED y permitir registrar razón de cancelación
5. WHEN una cita está en estado CANCELLED o NO_SHOW, THE Sistema SHALL excluirla de las verificaciones de disponibilidad
6. WHEN se intenta modificar una cita en estado COMPLETED, THE Sistema SHALL rechazar la operación

### Requisito 14: Conversión de Tiempo

**User Story:** Como desarrollador del sistema, quiero funciones de conversión de tiempo confiables, para que los cálculos de horarios sean precisos.

#### Acceptance Criteria

1. WHEN se convierte un tiempo en formato HH:mm a minutos, THE Sistema SHALL calcular (horas × 60) + minutos
2. WHEN se convierte minutos a formato HH:mm, THE Sistema SHALL usar padding de ceros para mantener formato de 2 dígitos
3. WHEN se convierte tiempo a minutos y de vuelta a HH:mm, THE Sistema SHALL retornar el mismo valor original
4. WHEN se valida un formato HH:mm, THE Sistema SHALL rechazar valores donde horas > 23 o minutos > 59
5. WHEN se valida un formato HH:mm, THE Sistema SHALL rechazar strings que no coincidan con el patrón exacto

### Requisito 15: Seguridad de Contraseñas

**User Story:** Como administrador del sistema, quiero que las contraseñas se almacenen de forma segura, para que proteja las cuentas de usuarios.

#### Acceptance Criteria

1. WHEN se crea un usuario, THE Sistema SHALL hashear la contraseña usando bcrypt con factor de costo 12
2. WHEN se autentica un usuario, THE Sistema SHALL comparar la contraseña proporcionada con el hash almacenado
3. THE Sistema SHALL nunca almacenar contraseñas en texto plano
4. THE Sistema SHALL nunca retornar el passwordHash en respuestas de API
5. WHEN se valida una contraseña nueva, THE Sistema SHALL requerir mínimo 8 caracteres, al menos una mayúscula y un número

### Requisito 16: Auditoría de Acciones

**User Story:** Como administrador de barbería, quiero un registro de auditoría, para que pueda rastrear acciones importantes en el sistema.

#### Acceptance Criteria

1. WHEN un usuario intenta autenticarse, THE Sistema SHALL registrar el intento con resultado (éxito o fallo)
2. WHEN se crea, modifica o elimina una cita, THE Sistema SHALL registrar la acción con userId, timestamp y detalles
3. WHEN se accede a reportes financieros, THE Sistema SHALL registrar el acceso con userId y timestamp
4. WHEN se modifican permisos de usuarios, THE Sistema SHALL registrar el cambio con detalles de antes y después
5. WHEN se registra una acción de auditoría, THE Sistema SHALL incluir dirección IP y user agent
6. THE Sistema SHALL retener logs de auditoría por al menos 1 año

### Requisito 17: Validación de Horarios Laborales

**User Story:** Como administrador de barbería, quiero validar horarios laborales, para que las configuraciones sean consistentes.

#### Acceptance Criteria

1. WHEN se configura un horario laboral, THE Sistema SHALL validar que startTime sea anterior a endTime
2. WHEN se configura un horario de descanso, THE Sistema SHALL validar que breakStart esté entre startTime y endTime
3. WHEN se configura un horario de descanso, THE Sistema SHALL validar que breakEnd esté entre startTime y endTime
4. WHEN se configura un horario de descanso, THE Sistema SHALL validar que breakStart sea anterior a breakEnd
5. WHEN se crea una cita, THE Sistema SHALL validar que esté completamente dentro del horario laboral del barbero
6. WHEN se crea una cita, THE Sistema SHALL validar que no se solape con el horario de descanso del barbero

### Requisito 18: Búsqueda y Filtrado

**User Story:** Como usuario del sistema, quiero buscar y filtrar información, para que pueda encontrar datos rápidamente.

#### Acceptance Criteria

1. WHEN se buscan clientes, THE Sistema SHALL permitir búsqueda parcial por firstName, lastName o phone
2. WHEN se buscan clientes, THE Sistema SHALL retornar resultados ordenados alfabéticamente por apellido
3. WHEN se consultan citas, THE Sistema SHALL permitir filtrar por fecha, barbero, cliente o estado
4. WHEN se consultan citas, THE Sistema SHALL retornar máximo 100 registros por solicitud
5. WHEN se consultan listas largas, THE Sistema SHALL implementar paginación con tamaño de página configurable
6. WHEN se realizan búsquedas, THE Sistema SHALL ser case-insensitive para mejorar usabilidad

### Requisito 19: Manejo de Errores

**User Story:** Como usuario del sistema, quiero mensajes de error claros, para que pueda entender qué salió mal y cómo corregirlo.

#### Acceptance Criteria

1. WHEN ocurre un error de validación, THE Sistema SHALL retornar código HTTP 400 con detalles específicos del campo inválido
2. WHEN ocurre un conflicto de horario, THE Sistema SHALL retornar código HTTP 409 con horarios alternativos sugeridos
3. WHEN no se encuentra un recurso, THE Sistema SHALL retornar código HTTP 404 con identificador del recurso
4. WHEN falla la autenticación, THE Sistema SHALL retornar código HTTP 401 sin revelar si el usuario existe
5. WHEN faltan permisos, THE Sistema SHALL retornar código HTTP 403 con mensaje descriptivo
6. WHEN ocurre un error interno, THE Sistema SHALL retornar código HTTP 500 con mensaje genérico al usuario y log detallado para administradores

### Requisito 20: Rendimiento y Optimización

**User Story:** Como usuario del sistema, quiero que la aplicación responda rápidamente, para que pueda trabajar eficientemente.

#### Acceptance Criteria

1. WHEN se consultan horarios disponibles, THE Sistema SHALL responder en menos de 500ms para un día completo
2. WHEN se crea una cita, THE Sistema SHALL completar la operación en menos de 1 segundo
3. WHEN se genera un reporte mensual, THE Sistema SHALL completar el cálculo en menos de 5 segundos
4. WHEN se consultan servicios activos, THE Sistema SHALL usar caché con TTL de 1 hora
5. WHEN se consultan horarios de empleados, THE Sistema SHALL usar caché con TTL de 30 minutos
6. THE Sistema SHALL implementar índices de base de datos en campos frecuentemente consultados (barberId, date, clientId)

## Requisitos No Funcionales

### Requisito NF-1: Disponibilidad

**User Story:** Como dueño de barbería, quiero que el sistema esté disponible durante horario laboral, para que no pierda citas por fallas técnicas.

#### Acceptance Criteria

1. THE Sistema SHALL tener disponibilidad mínima de 99% durante horario laboral (9:00-20:00)
2. WHEN ocurre una falla, THE Sistema SHALL recuperarse automáticamente en menos de 5 minutos
3. THE Sistema SHALL implementar health checks para monitorear estado de servicios críticos

### Requisito NF-2: Escalabilidad

**User Story:** Como proveedor del sistema, quiero que la arquitectura escale, para que pueda soportar crecimiento de clientes.

#### Acceptance Criteria

1. THE Sistema SHALL soportar al menos 10,000 barberías simultáneas sin degradación de rendimiento
2. THE Sistema SHALL soportar al menos 100 usuarios concurrentes por barbería
3. WHEN el número de barberías excede 10,000, THE Sistema SHALL permitir sharding por región geográfica

### Requisito NF-3: Usabilidad

**User Story:** Como usuario no técnico, quiero una interfaz intuitiva, para que pueda usar el sistema sin capacitación extensa.

#### Acceptance Criteria

1. THE Sistema SHALL tener interfaz responsive que funcione en desktop, tablet y móvil
2. THE Sistema SHALL usar lenguaje claro en español sin jerga técnica innecesaria
3. THE Sistema SHALL proporcionar mensajes de ayuda contextual en formularios complejos
4. THE Sistema SHALL completar tareas comunes (crear cita, buscar cliente) en máximo 3 clics

### Requisito NF-4: Mantenibilidad

**User Story:** Como desarrollador, quiero código mantenible, para que pueda agregar funcionalidades y corregir bugs eficientemente.

#### Acceptance Criteria

1. THE Sistema SHALL tener cobertura de pruebas mínima de 80% en código crítico
2. THE Sistema SHALL seguir principios SOLID y patrones de diseño establecidos
3. THE Sistema SHALL tener documentación técnica actualizada de arquitectura y APIs
4. THE Sistema SHALL usar nombres descriptivos y comentarios en código complejo

### Requisito NF-5: Portabilidad

**User Story:** Como cliente, quiero instalar el sistema fácilmente, para que pueda empezar a usarlo rápidamente.

#### Acceptance Criteria

1. THE Sistema SHALL empaquetarse como JAR ejecutable autocontenido
2. THE Sistema SHALL funcionar en Windows 10+, macOS 10.14+ y Linux (Ubuntu 20.04+)
3. THE Sistema SHALL requerir solo Java 17+ como dependencia externa
4. THE Sistema SHALL incluir base de datos embebida H2 sin configuración adicional

### Requisito NF-6: Compatibilidad

**User Story:** Como usuario, quiero usar navegadores modernos, para que pueda acceder desde mi navegador preferido.

#### Acceptance Criteria

1. THE Sistema SHALL funcionar correctamente en Chrome 90+, Firefox 88+, Safari 14+ y Edge 90+
2. THE Sistema SHALL degradar gracefully en navegadores más antiguos con mensaje informativo
3. THE Sistema SHALL usar APIs web estándar sin dependencias de plugins

### Requisito NF-7: Recuperación ante Desastres

**User Story:** Como dueño de barbería, quiero respaldos automáticos, para que no pierda datos en caso de falla.

#### Acceptance Criteria

1. THE Sistema SHALL crear backup automático de la base de datos diariamente
2. THE Sistema SHALL retener backups por al menos 30 días
3. THE Sistema SHALL permitir restauración de backup en menos de 10 minutos
4. THE Sistema SHALL validar integridad de backups semanalmente

### Requisito NF-8: Privacidad de Datos

**User Story:** Como cliente de la barbería, quiero que mis datos estén protegidos, para que mi privacidad esté garantizada.

#### Acceptance Criteria

1. THE Sistema SHALL encriptar datos sensibles en tránsito usando HTTPS/TLS 1.2+
2. THE Sistema SHALL permitir a clientes solicitar eliminación de sus datos personales
3. THE Sistema SHALL anonimizar datos de clientes inactivos después de 3 años
4. THE Sistema SHALL cumplir con principios de minimización de datos (solo recopilar lo necesario)

### Requisito NF-9: Internacionalización

**User Story:** Como proveedor del sistema, quiero soporte multi-idioma, para que pueda expandir a diferentes mercados.

#### Acceptance Criteria

1. THE Sistema SHALL soportar español como idioma principal
2. THE Sistema SHALL permitir agregar traducciones para otros idiomas sin cambios de código
3. THE Sistema SHALL formatear fechas, horas y moneda según configuración regional de la barbería
4. THE Sistema SHALL soportar múltiples zonas horarias configurables por barbería

### Requisito NF-10: Documentación

**User Story:** Como usuario nuevo, quiero documentación clara, para que pueda aprender a usar el sistema rápidamente.

#### Acceptance Criteria

1. THE Sistema SHALL incluir manual de usuario en español con capturas de pantalla
2. THE Sistema SHALL incluir videos tutoriales para tareas comunes
3. THE Sistema SHALL incluir guía de instalación paso a paso
4. THE Sistema SHALL incluir documentación de API REST para integraciones
