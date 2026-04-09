# Documento de Diseño: Sistema de Gestión para Barberías

## Resumen General

Sistema web completo para la gestión integral de barberías que incluye administración de citas, clientes, servicios, empleados y reportes. La aplicación está diseñada como una solución SaaS multi-tenant que puede ser vendida a diferentes barberías, donde cada barbería opera de forma independiente con sus propios datos. Desarrollado con JavaScript (frontend), Java (backend), Bootstrap (UI), y base de datos integrada.

El sistema permite a las barberías gestionar sus operaciones diarias de forma eficiente: agendar citas, registrar clientes, administrar servicios ofrecidos, controlar horarios de empleados, y generar reportes de ventas e ingresos.

## Arquitectura

```mermaid
graph TD
    A[Cliente Web Browser] --> B[Frontend - JavaScript/Bootstrap]
    B --> C[API REST - Java Backend]
    C --> D[Capa de Servicios]
    D --> E[Capa de Acceso a Datos]
    E --> F[Base de Datos H2/SQLite]
    
    D --> G[Servicio de Autenticación]
    D --> H[Servicio de Citas]
    D --> I[Servicio de Clientes]
    D --> J[Servicio de Empleados]
    D --> K[Servicio de Reportes]
    
    G --> E
    H --> E
    I --> E
    J --> E
    K --> E
```

## Diagramas de Secuencia

### Flujo Principal: Agendar una Cita

```mermaid
sequenceDiagram
    participant C as Cliente Web
    participant F as Frontend
    participant A as API Backend
    participant S as Servicio Citas
    participant D as Base de Datos
    
    C->>F: Selecciona fecha/hora/servicio
    F->>A: POST /api/appointments
    A->>S: createAppointment(data)
    S->>D: Verificar disponibilidad
    D-->>S: Horario disponible
    S->>D: Guardar cita
    D-->>S: Cita creada
    S-->>A: AppointmentDTO
    A-->>F: 201 Created + datos cita
    F-->>C: Confirmación visual
```


### Flujo de Autenticación

```mermaid
sequenceDiagram
    participant U as Usuario
    participant F as Frontend
    participant A as API Backend
    participant Auth as Servicio Auth
    participant D as Base de Datos
    
    U->>F: Ingresa credenciales
    F->>A: POST /api/auth/login
    A->>Auth: authenticate(username, password)
    Auth->>D: Buscar usuario
    D-->>Auth: Usuario encontrado
    Auth->>Auth: Verificar password hash
    Auth->>Auth: Generar JWT token
    Auth-->>A: Token + UserDTO
    A-->>F: 200 OK + token
    F->>F: Guardar token en localStorage
    F-->>U: Redirigir a dashboard
```

## Componentes e Interfaces

### Componente 1: Gestor de Autenticación

**Propósito**: Manejar autenticación y autorización de usuarios del sistema

**Interface**:
```javascript
interface AuthService {
  login(username, password): Promise<AuthResult>
  logout(): Promise<void>
  validateToken(token): Promise<boolean>
  refreshToken(token): Promise<string>
  getCurrentUser(): Promise<User>
}

interface AuthResult {
  success: boolean
  token?: string
  user?: User
  error?: string
}
```

**Responsabilidades**:
- Validar credenciales de usuario
- Generar y validar tokens JWT
- Gestionar sesiones de usuario
- Controlar permisos por rol (Admin, Empleado, Cliente)


### Componente 2: Gestor de Citas

**Propósito**: Administrar el ciclo completo de citas desde creación hasta finalización

**Interface**:
```javascript
interface AppointmentService {
  createAppointment(data): Promise<Appointment>
  updateAppointment(id, data): Promise<Appointment>
  cancelAppointment(id, reason): Promise<void>
  getAppointmentsByDate(date, barberId): Promise<Appointment[]>
  getAvailableSlots(date, barberId, serviceId): Promise<TimeSlot[]>
  markAsCompleted(id): Promise<Appointment>
  markAsNoShow(id): Promise<Appointment>
}

interface Appointment {
  id: number
  clientId: number
  barberId: number
  serviceId: number
  date: Date
  startTime: string
  endTime: string
  status: AppointmentStatus
  notes?: string
  createdAt: Date
}

enum AppointmentStatus {
  SCHEDULED = 'SCHEDULED',
  CONFIRMED = 'CONFIRMED',
  IN_PROGRESS = 'IN_PROGRESS',
  COMPLETED = 'COMPLETED',
  CANCELLED = 'CANCELLED',
  NO_SHOW = 'NO_SHOW'
}
```

**Responsabilidades**:
- Crear y modificar citas
- Validar disponibilidad de horarios
- Prevenir doble reserva
- Gestionar estados de citas
- Calcular duración según servicio


### Componente 3: Gestor de Clientes

**Propósito**: Administrar información de clientes y su historial

**Interface**:
```javascript
interface ClientService {
  createClient(data): Promise<Client>
  updateClient(id, data): Promise<Client>
  deleteClient(id): Promise<void>
  getClientById(id): Promise<Client>
  searchClients(query): Promise<Client[]>
  getClientHistory(id): Promise<Appointment[]>
  getClientStats(id): Promise<ClientStats>
}

interface Client {
  id: number
  firstName: string
  lastName: string
  phone: string
  email?: string
  birthDate?: Date
  notes?: string
  createdAt: Date
  lastVisit?: Date
}

interface ClientStats {
  totalVisits: number
  totalSpent: number
  favoriteService?: string
  averageFrequency: number
}
```

**Responsabilidades**:
- CRUD de clientes
- Búsqueda y filtrado
- Historial de visitas
- Estadísticas de cliente


### Componente 4: Gestor de Empleados/Barberos

**Propósito**: Administrar empleados, horarios y disponibilidad

**Interface**:
```javascript
interface EmployeeService {
  createEmployee(data): Promise<Employee>
  updateEmployee(id, data): Promise<Employee>
  deleteEmployee(id): Promise<void>
  getEmployeeById(id): Promise<Employee>
  getAllEmployees(): Promise<Employee[]>
  setSchedule(employeeId, schedule): Promise<void>
  getAvailability(employeeId, date): Promise<TimeSlot[]>
  getEmployeeStats(id, dateRange): Promise<EmployeeStats>
}

interface Employee {
  id: number
  firstName: string
  lastName: string
  phone: string
  email: string
  role: EmployeeRole
  hireDate: Date
  schedule: WeeklySchedule
  isActive: boolean
}

enum EmployeeRole {
  ADMIN = 'ADMIN',
  BARBER = 'BARBER',
  RECEPTIONIST = 'RECEPTIONIST'
}

interface WeeklySchedule {
  monday?: DaySchedule
  tuesday?: DaySchedule
  wednesday?: DaySchedule
  thursday?: DaySchedule
  friday?: DaySchedule
  saturday?: DaySchedule
  sunday?: DaySchedule
}

interface DaySchedule {
  startTime: string
  endTime: string
  breakStart?: string
  breakEnd?: string
}
```

**Responsabilidades**:
- CRUD de empleados
- Gestión de horarios laborales
- Control de disponibilidad
- Estadísticas de desempeño


### Componente 5: Gestor de Servicios

**Propósito**: Administrar catálogo de servicios ofrecidos

**Interface**:
```javascript
interface ServiceManager {
  createService(data): Promise<Service>
  updateService(id, data): Promise<Service>
  deleteService(id): Promise<void>
  getServiceById(id): Promise<Service>
  getAllServices(): Promise<Service[]>
  getActiveServices(): Promise<Service[]>
}

interface Service {
  id: number
  name: string
  description: string
  duration: number // minutos
  price: number
  isActive: boolean
  category: ServiceCategory
}

enum ServiceCategory {
  HAIRCUT = 'HAIRCUT',
  BEARD = 'BEARD',
  SHAVE = 'SHAVE',
  COLORING = 'COLORING',
  TREATMENT = 'TREATMENT',
  COMBO = 'COMBO'
}
```

**Responsabilidades**:
- CRUD de servicios
- Gestión de precios
- Categorización de servicios
- Control de servicios activos/inactivos


### Componente 6: Gestor de Reportes

**Propósito**: Generar reportes y estadísticas del negocio

**Interface**:
```javascript
interface ReportService {
  getDailySummary(date): Promise<DailySummary>
  getMonthlyReport(year, month): Promise<MonthlyReport>
  getRevenueReport(startDate, endDate): Promise<RevenueReport>
  getEmployeePerformance(employeeId, dateRange): Promise<PerformanceReport>
  getPopularServices(dateRange): Promise<ServiceStats[]>
  getClientRetention(dateRange): Promise<RetentionReport>
}

interface DailySummary {
  date: Date
  totalAppointments: number
  completedAppointments: number
  cancelledAppointments: number
  noShows: number
  totalRevenue: number
  topBarber: string
  topService: string
}

interface MonthlyReport {
  year: number
  month: number
  totalRevenue: number
  totalAppointments: number
  newClients: number
  returningClients: number
  averageTicket: number
  revenueByDay: DailyRevenue[]
}
```

**Responsabilidades**:
- Generar reportes diarios, semanales y mensuales
- Calcular métricas de negocio
- Análisis de desempeño
- Estadísticas de servicios populares


## Modelos de Datos

### Modelo 1: Usuario (User)

```javascript
interface User {
  id: number
  username: string
  passwordHash: string
  email: string
  role: UserRole
  employeeId?: number
  barbershopId: number
  isActive: boolean
  createdAt: Date
  lastLogin?: Date
}

enum UserRole {
  SUPER_ADMIN = 'SUPER_ADMIN',
  BARBERSHOP_ADMIN = 'BARBERSHOP_ADMIN',
  BARBER = 'BARBER',
  RECEPTIONIST = 'RECEPTIONIST'
}
```

**Reglas de Validación**:
- username debe ser único por barbería
- email debe ser válido y único
- passwordHash debe cumplir requisitos de seguridad (min 8 caracteres, mayúsculas, números)
- role debe ser uno de los valores del enum
- barbershopId es obligatorio (multi-tenant)

### Modelo 2: Barbería (Barbershop)

```javascript
interface Barbershop {
  id: number
  name: string
  address: string
  phone: string
  email: string
  logo?: string
  openingHours: WeeklySchedule
  timezone: string
  currency: string
  isActive: boolean
  subscriptionPlan: SubscriptionPlan
  createdAt: Date
}

enum SubscriptionPlan {
  TRIAL = 'TRIAL',
  BASIC = 'BASIC',
  PREMIUM = 'PREMIUM',
  ENTERPRISE = 'ENTERPRISE'
}
```

**Reglas de Validación**:
- name es obligatorio, mínimo 3 caracteres
- phone debe ser formato válido
- email debe ser válido y único
- timezone debe ser válido (ej: 'America/Mexico_City')
- currency debe ser código ISO (ej: 'MXN', 'USD')


### Modelo 3: Cita (Appointment)

```javascript
interface Appointment {
  id: number
  barbershopId: number
  clientId: number
  barberId: number
  serviceId: number
  date: Date
  startTime: string // formato HH:mm
  endTime: string // formato HH:mm
  status: AppointmentStatus
  price: number
  paymentStatus: PaymentStatus
  notes?: string
  cancellationReason?: string
  createdAt: Date
  updatedAt: Date
}

enum PaymentStatus {
  PENDING = 'PENDING',
  PAID = 'PAID',
  REFUNDED = 'REFUNDED'
}
```

**Reglas de Validación**:
- date no puede ser en el pasado
- startTime debe ser anterior a endTime
- barberId debe existir y estar activo
- serviceId debe existir y estar activo
- clientId debe existir
- No puede haber solapamiento de citas para el mismo barbero
- price debe ser mayor a 0

### Modelo 4: Cliente (Client)

```javascript
interface Client {
  id: number
  barbershopId: number
  firstName: string
  lastName: string
  phone: string
  email?: string
  birthDate?: Date
  gender?: Gender
  notes?: string
  preferences?: string
  createdAt: Date
  updatedAt: Date
  lastVisit?: Date
  totalVisits: number
  totalSpent: number
}

enum Gender {
  MALE = 'MALE',
  FEMALE = 'FEMALE',
  OTHER = 'OTHER'
}
```

**Reglas de Validación**:
- firstName y lastName son obligatorios
- phone es obligatorio y debe ser único por barbería
- email debe ser formato válido si se proporciona
- birthDate no puede ser futura
- totalVisits y totalSpent se calculan automáticamente


### Modelo 5: Empleado (Employee)

```javascript
interface Employee {
  id: number
  barbershopId: number
  userId?: number
  firstName: string
  lastName: string
  phone: string
  email: string
  role: EmployeeRole
  specialties: string[]
  hireDate: Date
  schedule: WeeklySchedule
  hourlyRate?: number
  commissionRate?: number
  isActive: boolean
  createdAt: Date
}
```

**Reglas de Validación**:
- firstName y lastName obligatorios
- email debe ser único por barbería
- hireDate no puede ser futura
- commissionRate debe estar entre 0 y 100 si se proporciona
- schedule debe tener al menos un día configurado

### Modelo 6: Servicio (Service)

```javascript
interface Service {
  id: number
  barbershopId: number
  name: string
  description: string
  duration: number // minutos
  price: number
  category: ServiceCategory
  isActive: boolean
  createdAt: Date
  updatedAt: Date
}
```

**Reglas de Validación**:
- name es obligatorio, mínimo 3 caracteres
- duration debe ser múltiplo de 15 minutos
- duration debe estar entre 15 y 240 minutos
- price debe ser mayor a 0


## Algoritmos en Pseudocódigo

### Algoritmo Principal: Crear Cita

```javascript
async function createAppointment(appointmentData) {
  // Precondiciones:
  // - appointmentData contiene clientId, barberId, serviceId, date, startTime válidos
  // - date no es en el pasado
  // - barberId corresponde a un empleado activo
  // - serviceId corresponde a un servicio activo
  
  // Paso 1: Validar datos de entrada
  if (!validateAppointmentData(appointmentData)) {
    throw new ValidationError("Datos de cita inválidos")
  }
  
  // Paso 2: Obtener información del servicio para calcular duración
  const service = await getServiceById(appointmentData.serviceId)
  const endTime = calculateEndTime(appointmentData.startTime, service.duration)
  
  // Paso 3: Verificar disponibilidad del barbero
  const isAvailable = await checkBarberAvailability(
    appointmentData.barberId,
    appointmentData.date,
    appointmentData.startTime,
    endTime
  )
  
  if (!isAvailable) {
    throw new ConflictError("El barbero no está disponible en ese horario")
  }
  
  // Paso 4: Verificar que está dentro del horario laboral
  const isWithinSchedule = await checkBarberSchedule(
    appointmentData.barberId,
    appointmentData.date,
    appointmentData.startTime,
    endTime
  )
  
  if (!isWithinSchedule) {
    throw new ValidationError("Horario fuera del horario laboral del barbero")
  }
  
  // Paso 5: Crear la cita en la base de datos
  const appointment = {
    ...appointmentData,
    endTime: endTime,
    status: AppointmentStatus.SCHEDULED,
    price: service.price,
    paymentStatus: PaymentStatus.PENDING,
    createdAt: new Date()
  }
  
  const savedAppointment = await database.appointments.insert(appointment)
  
  // Paso 6: Actualizar estadísticas del cliente
  await updateClientStats(appointmentData.clientId)
  
  // Postcondiciones:
  // - Cita creada con status SCHEDULED
  // - No hay conflictos de horario
  // - Cliente actualizado con nueva cita
  
  return savedAppointment
}
```

**Precondiciones**:
- appointmentData es un objeto válido con todos los campos requeridos
- clientId, barberId, serviceId existen en la base de datos
- date es una fecha válida no anterior a hoy
- startTime es un string en formato HH:mm válido

**Postcondiciones**:
- Se retorna un objeto Appointment con id asignado
- appointment.status === AppointmentStatus.SCHEDULED
- No existe otra cita que se solape con el mismo barbero
- Las estadísticas del cliente se actualizaron

**Invariantes de Bucle**: N/A (no hay bucles en este algoritmo)


### Algoritmo: Verificar Disponibilidad de Barbero

```javascript
async function checkBarberAvailability(barberId, date, startTime, endTime) {
  // Precondiciones:
  // - barberId es un ID válido de empleado activo
  // - date es una fecha válida
  // - startTime y endTime son strings en formato HH:mm
  // - startTime < endTime
  
  // Paso 1: Obtener todas las citas del barbero para esa fecha
  const existingAppointments = await database.appointments.findAll({
    barberId: barberId,
    date: date,
    status: { $in: [AppointmentStatus.SCHEDULED, AppointmentStatus.CONFIRMED, AppointmentStatus.IN_PROGRESS] }
  })
  
  // Paso 2: Convertir tiempos a minutos para facilitar comparación
  const newStart = timeToMinutes(startTime)
  const newEnd = timeToMinutes(endTime)
  
  // Paso 3: Verificar solapamiento con cada cita existente
  for (const appointment of existingAppointments) {
    const existingStart = timeToMinutes(appointment.startTime)
    const existingEnd = timeToMinutes(appointment.endTime)
    
    // Verificar si hay solapamiento
    const hasOverlap = (newStart < existingEnd) && (newEnd > existingStart)
    
    if (hasOverlap) {
      return false // Hay conflicto
    }
  }
  
  // Paso 4: No se encontraron conflictos
  return true
  
  // Postcondiciones:
  // - Retorna true si no hay solapamiento con ninguna cita existente
  // - Retorna false si existe al menos un solapamiento
}

function timeToMinutes(timeString) {
  // Convierte "HH:mm" a minutos desde medianoche
  const [hours, minutes] = timeString.split(':').map(Number)
  return hours * 60 + minutes
}
```

**Precondiciones**:
- barberId existe en la base de datos
- date es un objeto Date válido
- startTime y endTime son strings en formato "HH:mm"
- startTime representa un tiempo anterior a endTime

**Postcondiciones**:
- Retorna boolean indicando disponibilidad
- true si y solo si no hay solapamiento con citas existentes activas
- No se modifican datos en la base de datos

**Invariantes de Bucle**:
- Para cada iteración, todas las citas previamente verificadas no tenían solapamiento
- existingStart < existingEnd para cada cita verificada


### Algoritmo: Obtener Horarios Disponibles

```javascript
async function getAvailableSlots(barberId, date, serviceId) {
  // Precondiciones:
  // - barberId es un ID válido de empleado activo
  // - date es una fecha válida no anterior a hoy
  // - serviceId es un ID válido de servicio activo
  
  // Paso 1: Obtener información del servicio para conocer duración
  const service = await database.services.findById(serviceId)
  const serviceDuration = service.duration // en minutos
  
  // Paso 2: Obtener horario laboral del barbero para ese día
  const dayOfWeek = getDayOfWeek(date) // 'monday', 'tuesday', etc.
  const employee = await database.employees.findById(barberId)
  const daySchedule = employee.schedule[dayOfWeek]
  
  if (!daySchedule) {
    return [] // El barbero no trabaja ese día
  }
  
  // Paso 3: Generar todos los slots posibles en intervalos de 15 minutos
  const allSlots = []
  let currentTime = timeToMinutes(daySchedule.startTime)
  const endTime = timeToMinutes(daySchedule.endTime)
  
  while (currentTime + serviceDuration <= endTime) {
    // Verificar si está en horario de descanso
    const isBreakTime = daySchedule.breakStart && daySchedule.breakEnd &&
      currentTime >= timeToMinutes(daySchedule.breakStart) &&
      currentTime < timeToMinutes(daySchedule.breakEnd)
    
    if (!isBreakTime) {
      allSlots.push({
        startTime: minutesToTime(currentTime),
        endTime: minutesToTime(currentTime + serviceDuration)
      })
    }
    
    currentTime += 15 // Incrementar en intervalos de 15 minutos
  }
  
  // Paso 4: Filtrar slots que ya están ocupados
  const availableSlots = []
  
  for (const slot of allSlots) {
    const isAvailable = await checkBarberAvailability(
      barberId,
      date,
      slot.startTime,
      slot.endTime
    )
    
    if (isAvailable) {
      availableSlots.push(slot)
    }
  }
  
  // Paso 5: Si la fecha es hoy, filtrar slots que ya pasaron
  if (isToday(date)) {
    const now = new Date()
    const currentMinutes = now.getHours() * 60 + now.getMinutes()
    
    return availableSlots.filter(slot => 
      timeToMinutes(slot.startTime) > currentMinutes
    )
  }
  
  // Postcondiciones:
  // - Retorna array de slots disponibles
  // - Cada slot tiene duración suficiente para el servicio
  // - Ningún slot se solapa con citas existentes
  // - Todos los slots están dentro del horario laboral
  
  return availableSlots
}

function minutesToTime(minutes) {
  const hours = Math.floor(minutes / 60)
  const mins = minutes % 60
  return `${String(hours).padStart(2, '0')}:${String(mins).padStart(2, '0')}`
}
```

**Precondiciones**:
- barberId corresponde a un empleado activo
- date es una fecha válida (hoy o futura)
- serviceId corresponde a un servicio activo con duración válida

**Postcondiciones**:
- Retorna array de objetos TimeSlot
- Cada slot tiene startTime y endTime válidos
- Todos los slots están disponibles (sin conflictos)
- Slots están ordenados cronológicamente
- Si es hoy, solo incluye slots futuros

**Invariantes de Bucle**:
- En el primer bucle: currentTime siempre es menor o igual a endTime
- En el segundo bucle: todos los slots previamente verificados están dentro del horario laboral
- Cada slot generado tiene duración exacta del servicio


### Algoritmo: Autenticación de Usuario

```javascript
async function authenticate(username, password) {
  // Precondiciones:
  // - username es un string no vacío
  // - password es un string no vacío
  
  // Paso 1: Buscar usuario en la base de datos
  const user = await database.users.findOne({
    username: username,
    isActive: true
  })
  
  if (!user) {
    throw new AuthenticationError("Usuario no encontrado o inactivo")
  }
  
  // Paso 2: Verificar contraseña
  const passwordMatch = await verifyPassword(password, user.passwordHash)
  
  if (!passwordMatch) {
    // Registrar intento fallido
    await logFailedLoginAttempt(user.id)
    throw new AuthenticationError("Contraseña incorrecta")
  }
  
  // Paso 3: Verificar que la barbería esté activa
  const barbershop = await database.barbershops.findById(user.barbershopId)
  
  if (!barbershop || !barbershop.isActive) {
    throw new AuthenticationError("Barbería inactiva")
  }
  
  // Paso 4: Generar token JWT
  const payload = {
    userId: user.id,
    username: user.username,
    role: user.role,
    barbershopId: user.barbershopId,
    exp: Math.floor(Date.now() / 1000) + (60 * 60 * 8) // 8 horas
  }
  
  const token = generateJWT(payload, SECRET_KEY)
  
  // Paso 5: Actualizar último login
  await database.users.update(user.id, {
    lastLogin: new Date()
  })
  
  // Paso 6: Preparar respuesta
  const userDTO = {
    id: user.id,
    username: user.username,
    email: user.email,
    role: user.role,
    barbershopId: user.barbershopId
  }
  
  // Postcondiciones:
  // - Token JWT válido generado
  // - lastLogin actualizado
  // - No se expone información sensible (passwordHash)
  
  return {
    success: true,
    token: token,
    user: userDTO
  }
}

async function verifyPassword(plainPassword, hashedPassword) {
  // Usa bcrypt o similar para verificar
  return await bcrypt.compare(plainPassword, hashedPassword)
}
```

**Precondiciones**:
- username es un string no vacío
- password es un string no vacío
- Base de datos está disponible y accesible

**Postcondiciones**:
- Si exitoso: retorna objeto con token JWT válido y datos de usuario
- Si falla: lanza AuthenticationError con mensaje descriptivo
- lastLogin se actualiza solo si autenticación es exitosa
- passwordHash nunca se incluye en la respuesta

**Invariantes de Bucle**: N/A (no hay bucles)


### Algoritmo: Generar Reporte Mensual

```javascript
async function generateMonthlyReport(barbershopId, year, month) {
  // Precondiciones:
  // - barbershopId es un ID válido de barbería activa
  // - year es un número válido (ej: 2024)
  // - month es un número entre 1 y 12
  
  // Paso 1: Calcular rango de fechas
  const startDate = new Date(year, month - 1, 1)
  const endDate = new Date(year, month, 0, 23, 59, 59)
  
  // Paso 2: Obtener todas las citas completadas del mes
  const appointments = await database.appointments.findAll({
    barbershopId: barbershopId,
    date: { $gte: startDate, $lte: endDate },
    status: AppointmentStatus.COMPLETED
  })
  
  // Paso 3: Calcular métricas principales
  let totalRevenue = 0
  let totalAppointments = appointments.length
  const revenueByDay = {}
  const serviceCount = {}
  const barberRevenue = {}
  
  for (const appointment of appointments) {
    // Acumular ingresos totales
    totalRevenue += appointment.price
    
    // Ingresos por día
    const dayKey = appointment.date.toISOString().split('T')[0]
    revenueByDay[dayKey] = (revenueByDay[dayKey] || 0) + appointment.price
    
    // Contar servicios
    serviceCount[appointment.serviceId] = (serviceCount[appointment.serviceId] || 0) + 1
    
    // Ingresos por barbero
    barberRevenue[appointment.barberId] = (barberRevenue[appointment.barberId] || 0) + appointment.price
  }
  
  // Paso 4: Calcular clientes nuevos vs recurrentes
  const clientIds = [...new Set(appointments.map(a => a.clientId))]
  let newClients = 0
  let returningClients = 0
  
  for (const clientId of clientIds) {
    const firstAppointment = await database.appointments.findOne({
      clientId: clientId,
      status: AppointmentStatus.COMPLETED
    }, { sort: { date: 1 } })
    
    if (firstAppointment.date >= startDate && firstAppointment.date <= endDate) {
      newClients++
    } else {
      returningClients++
    }
  }
  
  // Paso 5: Calcular ticket promedio
  const averageTicket = totalAppointments > 0 ? totalRevenue / totalAppointments : 0
  
  // Paso 6: Formatear ingresos por día
  const revenueByDayArray = Object.entries(revenueByDay).map(([date, revenue]) => ({
    date: date,
    revenue: revenue
  })).sort((a, b) => a.date.localeCompare(b.date))
  
  // Postcondiciones:
  // - totalRevenue es la suma de todos los precios de citas completadas
  // - newClients + returningClients <= totalAppointments
  // - averageTicket >= 0
  
  return {
    year: year,
    month: month,
    totalRevenue: totalRevenue,
    totalAppointments: totalAppointments,
    newClients: newClients,
    returningClients: returningClients,
    averageTicket: averageTicket,
    revenueByDay: revenueByDayArray,
    topServices: getTopServices(serviceCount, 5),
    topBarbers: getTopBarbers(barberRevenue, 5)
  }
}
```

**Precondiciones**:
- barbershopId existe y corresponde a una barbería activa
- year es un año válido (número de 4 dígitos)
- month está entre 1 y 12 inclusive
- Base de datos contiene datos históricos

**Postcondiciones**:
- Retorna objeto MonthlyReport con todas las métricas calculadas
- totalRevenue es la suma exacta de precios de citas completadas
- newClients + returningClients es menor o igual a clientIds únicos
- averageTicket es mayor o igual a 0
- revenueByDay está ordenado cronológicamente

**Invariantes de Bucle**:
- Primer bucle: totalRevenue siempre aumenta o se mantiene igual
- Segundo bucle: newClients + returningClients <= clientIds.length


## Funciones Clave con Especificaciones Formales

### Función 1: validateAppointmentData()

```javascript
function validateAppointmentData(data) {
  // Validar estructura y tipos de datos
}
```

**Precondiciones**:
- data es un objeto (no null, no undefined)

**Postcondiciones**:
- Retorna true si y solo si:
  - data.clientId es un número positivo
  - data.barberId es un número positivo
  - data.serviceId es un número positivo
  - data.date es un objeto Date válido no anterior a hoy
  - data.startTime es un string en formato "HH:mm" válido
- Retorna false en cualquier otro caso
- No modifica el objeto data

**Invariantes de Bucle**: N/A

### Función 2: calculateEndTime()

```javascript
function calculateEndTime(startTime, durationMinutes) {
  // Calcula hora de fin sumando duración a hora de inicio
}
```

**Precondiciones**:
- startTime es un string en formato "HH:mm" válido
- durationMinutes es un número positivo múltiplo de 15
- startTime + durationMinutes no excede las 23:59

**Postcondiciones**:
- Retorna string en formato "HH:mm"
- El tiempo retornado es exactamente durationMinutes después de startTime
- Si el resultado excede 23:59, lanza error

**Invariantes de Bucle**: N/A

### Función 3: updateClientStats()

```javascript
async function updateClientStats(clientId) {
  // Actualiza totalVisits y totalSpent del cliente
}
```

**Precondiciones**:
- clientId existe en la base de datos
- Base de datos está disponible

**Postcondiciones**:
- client.totalVisits se incrementa en 1
- client.totalSpent se incrementa por el precio de la última cita
- client.lastVisit se actualiza a la fecha de la última cita
- Cambios se persisten en la base de datos

**Invariantes de Bucle**: N/A


## Ejemplos de Uso

### Ejemplo 1: Flujo Completo de Creación de Cita

```javascript
// 1. Usuario se autentica
const authResult = await authenticate('admin@barberia.com', 'password123')
const token = authResult.token

// 2. Obtener servicios disponibles
const services = await getActiveServices()
const corteService = services.find(s => s.name === 'Corte de Cabello')

// 3. Obtener barberos disponibles
const barbers = await getAllEmployees()
const barber = barbers.find(b => b.role === EmployeeRole.BARBER && b.isActive)

// 4. Consultar horarios disponibles
const tomorrow = new Date()
tomorrow.setDate(tomorrow.getDate() + 1)

const availableSlots = await getAvailableSlots(
  barber.id,
  tomorrow,
  corteService.id
)

// 5. Seleccionar primer slot disponible
const selectedSlot = availableSlots[0]

// 6. Crear la cita
const appointmentData = {
  clientId: 123,
  barberId: barber.id,
  serviceId: corteService.id,
  date: tomorrow,
  startTime: selectedSlot.startTime
}

const newAppointment = await createAppointment(appointmentData)

console.log('Cita creada:', newAppointment)
// Output: { id: 456, status: 'SCHEDULED', startTime: '10:00', endTime: '10:30', ... }
```

### Ejemplo 2: Gestión de Cliente y su Historial

```javascript
// 1. Crear nuevo cliente
const clientData = {
  firstName: 'Juan',
  lastName: 'Pérez',
  phone: '+52-555-1234567',
  email: 'juan.perez@email.com'
}

const newClient = await createClient(clientData)

// 2. Buscar cliente existente
const clients = await searchClients('Juan Pérez')
const client = clients[0]

// 3. Obtener historial de visitas
const history = await getClientHistory(client.id)
console.log(`Total de visitas: ${history.length}`)

// 4. Obtener estadísticas del cliente
const stats = await getClientStats(client.id)
console.log('Estadísticas:', stats)
// Output: { totalVisits: 5, totalSpent: 750, favoriteService: 'Corte de Cabello', ... }
```


### Ejemplo 3: Generación de Reportes

```javascript
// 1. Reporte diario
const today = new Date()
const dailySummary = await getDailySummary(today)

console.log('Resumen del día:')
console.log(`Total de citas: ${dailySummary.totalAppointments}`)
console.log(`Ingresos: $${dailySummary.totalRevenue}`)
console.log(`Barbero destacado: ${dailySummary.topBarber}`)

// 2. Reporte mensual
const monthlyReport = await getMonthlyReport(2024, 3)

console.log('Reporte de Marzo 2024:')
console.log(`Ingresos totales: $${monthlyReport.totalRevenue}`)
console.log(`Clientes nuevos: ${monthlyReport.newClients}`)
console.log(`Ticket promedio: $${monthlyReport.averageTicket}`)

// 3. Análisis de servicios populares
const dateRange = {
  startDate: new Date('2024-01-01'),
  endDate: new Date('2024-03-31')
}

const popularServices = await getPopularServices(dateRange)
popularServices.forEach((service, index) => {
  console.log(`${index + 1}. ${service.name}: ${service.count} veces`)
})
```

### Ejemplo 4: Configuración de Horario de Empleado

```javascript
// Definir horario semanal para un barbero
const schedule = {
  monday: {
    startTime: '09:00',
    endTime: '18:00',
    breakStart: '13:00',
    breakEnd: '14:00'
  },
  tuesday: {
    startTime: '09:00',
    endTime: '18:00',
    breakStart: '13:00',
    breakEnd: '14:00'
  },
  wednesday: {
    startTime: '09:00',
    endTime: '18:00',
    breakStart: '13:00',
    breakEnd: '14:00'
  },
  thursday: {
    startTime: '09:00',
    endTime: '18:00',
    breakStart: '13:00',
    breakEnd: '14:00'
  },
  friday: {
    startTime: '09:00',
    endTime: '20:00',
    breakStart: '13:00',
    breakEnd: '14:00'
  },
  saturday: {
    startTime: '09:00',
    endTime: '15:00'
  }
  // Domingo: no trabaja (no se incluye)
}

await setSchedule(employeeId, schedule)

// Verificar disponibilidad para un día específico
const saturday = new Date('2024-03-16')
const availability = await getAvailability(employeeId, saturday)

console.log('Horarios disponibles el sábado:', availability)
```


## Propiedades de Corrección

### Propiedad 1: Integridad de Citas

**Enunciado**: Para toda cita en estado SCHEDULED, CONFIRMED o IN_PROGRESS, no debe existir otra cita del mismo barbero que se solape en tiempo.

**Formalización**:
```
∀ appointment1, appointment2 ∈ Appointments:
  (appointment1.barberId = appointment2.barberId) ∧
  (appointment1.id ≠ appointment2.id) ∧
  (appointment1.status ∈ {SCHEDULED, CONFIRMED, IN_PROGRESS}) ∧
  (appointment2.status ∈ {SCHEDULED, CONFIRMED, IN_PROGRESS}) ∧
  (appointment1.date = appointment2.date)
  ⟹
  (appointment1.endTime ≤ appointment2.startTime) ∨
  (appointment2.endTime ≤ appointment1.startTime)
```

**Valida: Requisitos 2.2, 10.1, 10.2, 10.3**

### Propiedad 2: Consistencia de Horarios

**Enunciado**: Toda cita debe estar dentro del horario laboral del barbero asignado.

**Formalización**:
```
∀ appointment ∈ Appointments:
  ∃ schedule ∈ employee.schedule[getDayOfWeek(appointment.date)]:
    (appointment.startTime ≥ schedule.startTime) ∧
    (appointment.endTime ≤ schedule.endTime) ∧
    ¬(appointment.startTime < schedule.breakEnd ∧ appointment.endTime > schedule.breakStart)
```

**Valida: Requisitos 3.3, 3.4, 17.5, 17.6**

### Propiedad 3: Validez de Duración

**Enunciado**: La duración de toda cita debe coincidir con la duración del servicio asociado.

**Formalización**:
```
∀ appointment ∈ Appointments:
  ∃ service ∈ Services:
    (appointment.serviceId = service.id) ⟹
    (timeToMinutes(appointment.endTime) - timeToMinutes(appointment.startTime) = service.duration)
```

**Valida: Requisitos 2.3, 11.1, 11.4, 11.5**

### Propiedad 4: Integridad Referencial

**Enunciado**: Toda cita debe referenciar entidades existentes y activas.

**Formalización**:
```
∀ appointment ∈ Appointments:
  (∃ client ∈ Clients: appointment.clientId = client.id) ∧
  (∃ barber ∈ Employees: appointment.barberId = barber.id ∧ barber.isActive = true) ∧
  (∃ service ∈ Services: appointment.serviceId = service.id ∧ service.isActive = true)
```

**Valida: Requisitos 9.1, 9.2, 9.3**

### Propiedad 5: Consistencia de Estadísticas de Cliente

**Enunciado**: Las estadísticas de un cliente deben reflejar exactamente su historial de citas completadas.

**Formalización**:
```
∀ client ∈ Clients:
  client.totalVisits = COUNT(appointments WHERE clientId = client.id AND status = COMPLETED) ∧
  client.totalSpent = SUM(appointment.price WHERE clientId = client.id AND status = COMPLETED)
```

**Valida: Requisitos 4.6, 4.7, 12.1, 12.2, 12.4, 12.5**

### Propiedad 6: Monotonía Temporal

**Enunciado**: Las fechas de creación y actualización deben ser coherentes temporalmente.

**Formalización**:
```
∀ entity ∈ {Appointments, Clients, Employees, Services}:
  entity.updatedAt ≥ entity.createdAt
```

**Valida: Requisitos 9.6, 9.7**

### Propiedad 7: Reversibilidad de Conversión de Tiempo

**Enunciado**: Para cualquier tiempo válido, convertir a minutos y de vuelta a formato HH:mm debe producir el mismo valor.

**Formalización**:
```
∀ timeStr ∈ ValidTimeStrings:
  minutesToTime(timeToMinutes(timeStr)) = timeStr
```

**Valida: Requisitos 14.3**

### Propiedad 8: Aislamiento Multi-Tenant

**Enunciado**: Para cualquier consulta de datos, solo se deben retornar entidades que pertenecen a la barbería del usuario autenticado.

**Formalización**:
```
∀ query ∈ Queries, user ∈ AuthenticatedUsers:
  ∀ result ∈ query.results:
    result.barbershopId = user.barbershopId
```

**Valida: Requisitos 8.1, 8.2, 8.3, 8.4, 8.5**

### Propiedad 9: Validez de Horarios Laborales

**Enunciado**: Para todo horario laboral configurado, el tiempo de inicio debe ser anterior al tiempo de fin, y el descanso debe estar dentro del horario laboral.

**Formalización**:
```
∀ schedule ∈ DaySchedules:
  (timeToMinutes(schedule.startTime) < timeToMinutes(schedule.endTime)) ∧
  (schedule.breakStart ≠ null ⟹ 
    (timeToMinutes(schedule.startTime) ≤ timeToMinutes(schedule.breakStart)) ∧
    (timeToMinutes(schedule.breakEnd) ≤ timeToMinutes(schedule.endTime)) ∧
    (timeToMinutes(schedule.breakStart) < timeToMinutes(schedule.breakEnd)))
```

**Valida: Requisitos 17.1, 17.2, 17.3, 17.4**

### Propiedad 10: Consistencia de Estados de Citas

**Enunciado**: Para toda cita, las transiciones de estado deben seguir el flujo válido del ciclo de vida.

**Formalización**:
```
∀ appointment ∈ Appointments:
  (appointment.status = COMPLETED ∨ appointment.status = CANCELLED ∨ appointment.status = NO_SHOW) ⟹
  appointment.isImmutable = true
```

**Valida: Requisitos 13.1, 13.2, 13.3, 13.4, 13.5, 13.6**

### Propiedad 11: Generación de Slots Disponibles

**Enunciado**: Para cualquier día y barbero, todos los slots generados deben estar en intervalos de 15 minutos, dentro del horario laboral, y sin conflictos.

**Formalización**:
```
∀ barberId ∈ Employees, date ∈ Dates, serviceId ∈ Services:
  ∀ slot ∈ getAvailableSlots(barberId, date, serviceId):
    (slot.startTime mod 15 = 0) ∧
    (isWithinWorkingHours(barberId, date, slot)) ∧
    (¬hasConflict(barberId, date, slot))
```

**Valida: Requisitos 3.1, 3.2, 3.3, 3.4, 3.5, 3.7**

### Propiedad 12: Unicidad de Identificadores por Tenant

**Enunciado**: Para toda barbería, ciertos campos deben ser únicos dentro de ese tenant (teléfono de cliente, email de empleado, username de usuario).

**Formalización**:
```
∀ barbershop ∈ Barbershops:
  (∀ c1, c2 ∈ Clients WHERE c1.barbershopId = c2.barbershopId:
    c1.id ≠ c2.id ⟹ c1.phone ≠ c2.phone) ∧
  (∀ e1, e2 ∈ Employees WHERE e1.barbershopId = e2.barbershopId:
    e1.id ≠ e2.id ⟹ e1.email ≠ e2.email) ∧
  (∀ u1, u2 ∈ Users WHERE u1.barbershopId = u2.barbershopId:
    u1.id ≠ u2.id ⟹ u1.username ≠ u2.username)
```

**Valida: Requisitos 4.1, 5.1**


## Manejo de Errores

### Escenario 1: Conflicto de Horario

**Condición**: Se intenta crear una cita en un horario ya ocupado por el barbero

**Respuesta**: 
- Lanzar `ConflictError` con código HTTP 409
- Mensaje: "El barbero no está disponible en ese horario"
- Incluir horarios alternativos disponibles en la respuesta

**Recuperación**:
- Frontend muestra mensaje al usuario
- Ofrece horarios alternativos cercanos
- Usuario puede seleccionar otro horario

### Escenario 2: Datos Inválidos

**Condición**: Los datos de entrada no cumplen con las reglas de validación

**Respuesta**:
- Lanzar `ValidationError` con código HTTP 400
- Mensaje detallado indicando qué campo es inválido y por qué
- Ejemplo: "El campo 'phone' debe tener formato válido: +52-XXX-XXXXXXX"

**Recuperación**:
- Frontend resalta campos con errores
- Muestra mensajes de validación específicos
- Usuario corrige los datos y reintenta

### Escenario 3: Entidad No Encontrada

**Condición**: Se intenta acceder a un recurso que no existe

**Respuesta**:
- Lanzar `NotFoundError` con código HTTP 404
- Mensaje: "Recurso no encontrado: [tipo] con id [id]"

**Recuperación**:
- Frontend muestra mensaje de error
- Redirige a lista principal del recurso
- Registra el error para análisis

### Escenario 4: Autenticación Fallida

**Condición**: Credenciales incorrectas o token inválido

**Respuesta**:
- Lanzar `AuthenticationError` con código HTTP 401
- Mensaje: "Credenciales inválidas" o "Token expirado"
- No revelar si el usuario existe o no (seguridad)

**Recuperación**:
- Frontend redirige a página de login
- Limpia token almacenado
- Usuario debe autenticarse nuevamente

### Escenario 5: Permisos Insuficientes

**Condición**: Usuario intenta realizar acción sin permisos adecuados

**Respuesta**:
- Lanzar `ForbiddenError` con código HTTP 403
- Mensaje: "No tiene permisos para realizar esta acción"

**Recuperación**:
- Frontend muestra mensaje de error
- Oculta opciones no permitidas según rol
- Registra intento para auditoría

### Escenario 6: Error de Base de Datos

**Condición**: Fallo en conexión o consulta a base de datos

**Respuesta**:
- Lanzar `DatabaseError` con código HTTP 500
- Mensaje genérico al usuario: "Error interno del servidor"
- Log detallado del error para administradores

**Recuperación**:
- Frontend muestra mensaje de error temporal
- Implementar retry automático (máximo 3 intentos)
- Si persiste, sugerir contactar soporte


## Estrategia de Pruebas

### Enfoque de Pruebas Unitarias

**Componentes a Probar**:
- Funciones de validación (validateAppointmentData, validateClientData, etc.)
- Algoritmos de cálculo (calculateEndTime, timeToMinutes, etc.)
- Lógica de negocio (checkBarberAvailability, getAvailableSlots, etc.)
- Servicios de autenticación (authenticate, validateToken, etc.)

**Casos de Prueba Clave**:

1. **Validación de Citas**:
   - Datos válidos → retorna true
   - Fecha en el pasado → retorna false
   - Campos faltantes → retorna false
   - Tipos incorrectos → retorna false

2. **Verificación de Disponibilidad**:
   - Sin citas existentes → retorna true
   - Cita exactamente antes → retorna true
   - Cita exactamente después → retorna true
   - Solapamiento parcial → retorna false
   - Solapamiento total → retorna false

3. **Cálculo de Horarios**:
   - Horario normal → calcula correctamente
   - Cruce de medianoche → maneja error
   - Duración de 15 min → funciona
   - Duración de 120 min → funciona

4. **Autenticación**:
   - Credenciales correctas → retorna token
   - Contraseña incorrecta → lanza error
   - Usuario inactivo → lanza error
   - Token válido → valida correctamente
   - Token expirado → rechaza

**Cobertura Objetivo**: Mínimo 80% de cobertura de código


### Enfoque de Pruebas Basadas en Propiedades

**Librería de PBT**: fast-check (para JavaScript/TypeScript)

**Propiedades a Probar**:

1. **Propiedad: No Solapamiento de Citas**
```javascript
// Para cualquier conjunto de citas del mismo barbero en el mismo día,
// ninguna debe solaparse con otra
fc.assert(
  fc.property(
    fc.array(appointmentGenerator),
    (appointments) => {
      const conflicts = findConflicts(appointments)
      return conflicts.length === 0
    }
  )
)
```

2. **Propiedad: Duración Consistente**
```javascript
// Para cualquier cita, la diferencia entre endTime y startTime
// debe ser igual a la duración del servicio
fc.assert(
  fc.property(
    appointmentWithServiceGenerator,
    (appointment, service) => {
      const duration = timeToMinutes(appointment.endTime) - 
                      timeToMinutes(appointment.startTime)
      return duration === service.duration
    }
  )
)
```

3. **Propiedad: Idempotencia de Consultas**
```javascript
// Llamar getAvailableSlots múltiples veces con los mismos parámetros
// debe retornar el mismo resultado
fc.assert(
  fc.property(
    fc.integer(), fc.date(), fc.integer(),
    async (barberId, date, serviceId) => {
      const result1 = await getAvailableSlots(barberId, date, serviceId)
      const result2 = await getAvailableSlots(barberId, date, serviceId)
      return deepEqual(result1, result2)
    }
  )
)
```

4. **Propiedad: Monotonía de Estadísticas**
```javascript
// Las estadísticas de cliente nunca deben decrecer
fc.assert(
  fc.property(
    clientStatsGenerator,
    async (clientId) => {
      const statsBefore = await getClientStats(clientId)
      await createCompletedAppointment(clientId)
      const statsAfter = await getClientStats(clientId)
      
      return statsAfter.totalVisits >= statsBefore.totalVisits &&
             statsAfter.totalSpent >= statsBefore.totalSpent
    }
  )
)
```

5. **Propiedad: Reversibilidad de Conversión de Tiempo**
```javascript
// Convertir tiempo a minutos y de vuelta debe dar el mismo resultado
fc.assert(
  fc.property(
    fc.integer({ min: 0, max: 23 }),
    fc.integer({ min: 0, max: 59 }),
    (hours, minutes) => {
      const timeStr = `${String(hours).padStart(2, '0')}:${String(minutes).padStart(2, '0')}`
      const mins = timeToMinutes(timeStr)
      const result = minutesToTime(mins)
      return result === timeStr
    }
  )
)
```


### Enfoque de Pruebas de Integración

**Escenarios de Integración**:

1. **Flujo Completo de Cita**:
   - Crear cliente → Crear cita → Verificar en base de datos
   - Completar cita → Verificar actualización de estadísticas
   - Cancelar cita → Verificar liberación de horario

2. **Autenticación y Autorización**:
   - Login → Obtener token → Acceder a recursos protegidos
   - Token expirado → Renovar token → Continuar operación
   - Diferentes roles → Verificar permisos correctos

3. **Gestión de Horarios**:
   - Configurar horario de empleado → Consultar disponibilidad
   - Crear múltiples citas → Verificar slots ocupados
   - Modificar horario → Verificar impacto en citas existentes

4. **Reportes y Estadísticas**:
   - Crear múltiples citas → Generar reporte mensual
   - Verificar cálculos de ingresos, promedios y conteos
   - Comparar con consultas directas a base de datos

**Herramientas**:
- Jest o Mocha para framework de pruebas
- Supertest para pruebas de API REST
- Base de datos en memoria (H2) para pruebas

**Datos de Prueba**:
- Usar fixtures con datos realistas
- Implementar factory pattern para generar datos de prueba
- Limpiar base de datos entre pruebas


## Consideraciones de Rendimiento

### Optimizaciones de Base de Datos

**Índices Requeridos**:
- `appointments(barberId, date, status)` - Para consultas de disponibilidad
- `appointments(clientId, status)` - Para historial de cliente
- `appointments(barbershopId, date)` - Para reportes diarios
- `clients(barbershopId, phone)` - Para búsqueda rápida de clientes
- `users(username, barbershopId)` - Para autenticación
- `employees(barbershopId, isActive)` - Para listar empleados activos

**Consultas Optimizadas**:
- Usar paginación para listas largas (clientes, citas históricas)
- Limitar resultados de búsqueda a 50 registros por defecto
- Implementar caché para servicios y horarios de empleados (cambian poco)
- Usar consultas agregadas en lugar de múltiples consultas individuales

### Caché

**Estrategia de Caché**:
- Servicios activos: TTL de 1 hora
- Horarios de empleados: TTL de 30 minutos
- Configuración de barbería: TTL de 1 hora
- Invalidar caché al actualizar datos

**Implementación**:
- Usar Redis o caché en memoria según escala
- Caché de segundo nivel para consultas frecuentes

### Límites y Cuotas

**Por Barbería**:
- Máximo 10 empleados en plan Basic
- Máximo 50 empleados en plan Premium
- Máximo 1000 citas por mes en plan Basic
- Ilimitado en plan Enterprise

**Por Solicitud**:
- Máximo 100 registros por consulta de lista
- Timeout de 30 segundos para reportes complejos
- Rate limiting: 100 requests por minuto por usuario

### Escalabilidad

**Arquitectura Multi-Tenant**:
- Aislamiento de datos por barbershopId
- Cada consulta debe filtrar por barbershopId
- Prevenir acceso cruzado entre barberías

**Estrategia de Crecimiento**:
- Base de datos puede escalar verticalmente hasta 10,000 barberías
- Para mayor escala, considerar sharding por región geográfica
- Separar base de datos de reportes (read replica) para consultas pesadas


## Consideraciones de Seguridad

### Autenticación y Autorización

**Mecanismo de Autenticación**:
- JWT (JSON Web Tokens) con expiración de 8 horas
- Refresh tokens con expiración de 30 días
- Almacenamiento seguro de tokens en httpOnly cookies o localStorage con precauciones

**Hash de Contraseñas**:
- Usar bcrypt con factor de costo 12
- Nunca almacenar contraseñas en texto plano
- Implementar política de contraseñas fuertes (mínimo 8 caracteres, mayúsculas, números)

**Control de Acceso Basado en Roles (RBAC)**:

| Rol | Permisos |
|-----|----------|
| SUPER_ADMIN | Gestión de barberías, planes de suscripción |
| BARBERSHOP_ADMIN | Gestión completa de su barbería |
| BARBER | Ver y gestionar sus propias citas, ver clientes |
| RECEPTIONIST | Gestionar citas de todos los barberos, gestionar clientes |

### Protección de Datos

**Aislamiento Multi-Tenant**:
- Todas las consultas deben incluir filtro por barbershopId
- Validar que el usuario autenticado pertenece a la barbería solicitada
- Prevenir inyección de barbershopId en requests

**Validación de Entrada**:
- Sanitizar todos los inputs del usuario
- Validar tipos de datos en backend (no confiar solo en frontend)
- Prevenir inyección SQL usando prepared statements o ORM
- Validar longitud máxima de strings

**Protección contra Ataques Comunes**:
- CSRF: Usar tokens CSRF en formularios
- XSS: Escapar output HTML, usar Content Security Policy
- SQL Injection: Usar ORM o prepared statements
- Rate Limiting: Limitar intentos de login (5 por minuto)
- Brute Force: Bloquear cuenta después de 5 intentos fallidos

### Privacidad y GDPR

**Datos Personales**:
- Obtener consentimiento para almacenar datos de clientes
- Permitir a clientes solicitar eliminación de sus datos
- Encriptar datos sensibles en reposo (opcional pero recomendado)
- Logs de auditoría para acceso a datos personales

**Retención de Datos**:
- Citas completadas: retener 2 años
- Clientes inactivos: retener 3 años, luego anonimizar
- Logs de auditoría: retener 1 año

### Auditoría

**Eventos a Registrar**:
- Intentos de login (exitosos y fallidos)
- Creación, modificación y eliminación de citas
- Cambios en configuración de barbería
- Acceso a reportes financieros
- Cambios en permisos de usuarios

**Formato de Log**:
```javascript
{
  timestamp: "2024-03-15T10:30:00Z",
  userId: 123,
  barbershopId: 456,
  action: "CREATE_APPOINTMENT",
  resourceId: 789,
  ipAddress: "192.168.1.1",
  userAgent: "Mozilla/5.0...",
  success: true
}
```


## Dependencias

### Backend (Java)

**Framework Principal**:
- Spring Boot 3.x - Framework principal para backend
- Spring Security - Autenticación y autorización
- Spring Data JPA - Acceso a datos

**Base de Datos**:
- H2 Database (embebida) - Para desarrollo y despliegue simple
- Alternativa: PostgreSQL o MySQL para producción escalable
- Flyway o Liquibase - Migraciones de base de datos

**Seguridad**:
- jjwt (Java JWT) - Generación y validación de tokens JWT
- BCrypt - Hash de contraseñas

**Utilidades**:
- Lombok - Reducir boilerplate code
- MapStruct - Mapeo entre entidades y DTOs
- Apache Commons Lang - Utilidades generales

**Validación**:
- Hibernate Validator - Validación de beans

**Testing**:
- JUnit 5 - Framework de pruebas
- Mockito - Mocking para pruebas unitarias
- TestContainers - Pruebas de integración con base de datos

### Frontend (JavaScript)

**Framework UI**:
- Bootstrap 5.x - Framework CSS para diseño responsive
- jQuery (opcional) - Manipulación DOM y AJAX
- Alternativa moderna: React o Vue.js para SPA

**Gestión de Estado**:
- LocalStorage API - Almacenamiento de token y preferencias
- Session Storage - Datos temporales de sesión

**Comunicación HTTP**:
- Fetch API o Axios - Llamadas a API REST

**Validación Frontend**:
- Bootstrap Validation - Validación de formularios
- Custom validators - Validaciones específicas del negocio

**Gráficos y Reportes**:
- Chart.js - Gráficos para dashboard y reportes
- DataTables - Tablas interactivas con paginación y búsqueda

**Calendario**:
- FullCalendar - Visualización de citas en calendario
- Flatpickr - Date/time picker

### Infraestructura

**Servidor de Aplicaciones**:
- Tomcat embebido (incluido en Spring Boot)
- Alternativa: Jetty o Undertow

**Build Tools**:
- Maven o Gradle - Gestión de dependencias y build
- npm o yarn - Gestión de dependencias frontend

**Despliegue**:
- JAR ejecutable - Aplicación autocontenida
- Docker (opcional) - Containerización para despliegue
- Nginx (opcional) - Proxy reverso y servir archivos estáticos

### Servicios Externos (Opcionales)

**Email**:
- JavaMail API - Envío de confirmaciones de citas
- SendGrid o Amazon SES - Servicio de email transaccional

**SMS** (opcional):
- Twilio - Recordatorios de citas por SMS

**Pagos** (opcional):
- Stripe o PayPal - Procesamiento de pagos online

**Almacenamiento**:
- Sistema de archivos local - Para logos y archivos
- Amazon S3 (opcional) - Almacenamiento en la nube


## Arquitectura de Frontend

### Estructura de Páginas

**Páginas Públicas**:
- `/login` - Página de inicio de sesión
- `/register` - Registro de nueva barbería (opcional)

**Páginas Privadas** (requieren autenticación):
- `/dashboard` - Panel principal con resumen del día
- `/appointments` - Gestión de citas (calendario y lista)
- `/appointments/new` - Crear nueva cita
- `/clients` - Lista y búsqueda de clientes
- `/clients/:id` - Detalle y historial de cliente
- `/employees` - Gestión de empleados
- `/services` - Catálogo de servicios
- `/reports` - Reportes y estadísticas
- `/settings` - Configuración de barbería

### Componentes Reutilizables

**Componentes de UI**:
- `AppointmentCard` - Tarjeta de cita con información resumida
- `ClientCard` - Tarjeta de cliente
- `Calendar` - Calendario interactivo para visualizar citas
- `TimeSlotPicker` - Selector de horarios disponibles
- `StatCard` - Tarjeta de estadística para dashboard
- `DataTable` - Tabla con paginación, búsqueda y ordenamiento
- `Modal` - Modal reutilizable para formularios y confirmaciones
- `Navbar` - Barra de navegación con menú según rol

**Componentes de Formulario**:
- `AppointmentForm` - Formulario de cita
- `ClientForm` - Formulario de cliente
- `EmployeeForm` - Formulario de empleado
- `ServiceForm` - Formulario de servicio

### Flujo de Datos

```mermaid
graph LR
    A[Usuario] --> B[Vista/Componente]
    B --> C[Event Handler]
    C --> D[API Service]
    D --> E[Backend REST API]
    E --> F[Base de Datos]
    F --> E
    E --> D
    D --> G[Estado Local]
    G --> B
```

### Gestión de Estado

**Estado Global**:
- Usuario autenticado (token, datos de usuario)
- Configuración de barbería
- Preferencias de UI (tema, idioma)

**Estado Local por Página**:
- Lista de citas del día/semana
- Lista de clientes
- Datos de formularios
- Filtros y búsquedas activas

**Persistencia**:
- Token JWT en localStorage
- Preferencias en localStorage
- Datos temporales en sessionStorage


## Esquema de Base de Datos

### Tablas Principales

```sql
-- Tabla de Barberías (Multi-tenant)
CREATE TABLE barbershops (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(255) NOT NULL,
  address VARCHAR(500),
  phone VARCHAR(20),
  email VARCHAR(255) UNIQUE,
  logo VARCHAR(500),
  timezone VARCHAR(50) DEFAULT 'America/Mexico_City',
  currency VARCHAR(3) DEFAULT 'MXN',
  is_active BOOLEAN DEFAULT true,
  subscription_plan VARCHAR(50) DEFAULT 'TRIAL',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Tabla de Usuarios
CREATE TABLE users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  barbershop_id BIGINT NOT NULL,
  username VARCHAR(100) NOT NULL,
  password_hash VARCHAR(255) NOT NULL,
  email VARCHAR(255) NOT NULL,
  role VARCHAR(50) NOT NULL,
  employee_id BIGINT,
  is_active BOOLEAN DEFAULT true,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  last_login TIMESTAMP,
  FOREIGN KEY (barbershop_id) REFERENCES barbershops(id),
  UNIQUE KEY unique_username_per_shop (barbershop_id, username)
);

-- Tabla de Empleados
CREATE TABLE employees (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  barbershop_id BIGINT NOT NULL,
  user_id BIGINT,
  first_name VARCHAR(100) NOT NULL,
  last_name VARCHAR(100) NOT NULL,
  phone VARCHAR(20),
  email VARCHAR(255),
  role VARCHAR(50) NOT NULL,
  hire_date DATE NOT NULL,
  schedule JSON,
  hourly_rate DECIMAL(10,2),
  commission_rate DECIMAL(5,2),
  is_active BOOLEAN DEFAULT true,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (barbershop_id) REFERENCES barbershops(id),
  FOREIGN KEY (user_id) REFERENCES users(id)
);

-- Tabla de Clientes
CREATE TABLE clients (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  barbershop_id BIGINT NOT NULL,
  first_name VARCHAR(100) NOT NULL,
  last_name VARCHAR(100) NOT NULL,
  phone VARCHAR(20) NOT NULL,
  email VARCHAR(255),
  birth_date DATE,
  gender VARCHAR(20),
  notes TEXT,
  preferences TEXT,
  total_visits INT DEFAULT 0,
  total_spent DECIMAL(10,2) DEFAULT 0,
  last_visit TIMESTAMP,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (barbershop_id) REFERENCES barbershops(id),
  UNIQUE KEY unique_phone_per_shop (barbershop_id, phone)
);

-- Tabla de Servicios
CREATE TABLE services (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  barbershop_id BIGINT NOT NULL,
  name VARCHAR(255) NOT NULL,
  description TEXT,
  duration INT NOT NULL,
  price DECIMAL(10,2) NOT NULL,
  category VARCHAR(50),
  is_active BOOLEAN DEFAULT true,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (barbershop_id) REFERENCES barbershops(id)
);

-- Tabla de Citas
CREATE TABLE appointments (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  barbershop_id BIGINT NOT NULL,
  client_id BIGINT NOT NULL,
  barber_id BIGINT NOT NULL,
  service_id BIGINT NOT NULL,
  date DATE NOT NULL,
  start_time TIME NOT NULL,
  end_time TIME NOT NULL,
  status VARCHAR(50) NOT NULL DEFAULT 'SCHEDULED',
  price DECIMAL(10,2) NOT NULL,
  payment_status VARCHAR(50) DEFAULT 'PENDING',
  notes TEXT,
  cancellation_reason TEXT,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (barbershop_id) REFERENCES barbershops(id),
  FOREIGN KEY (client_id) REFERENCES clients(id),
  FOREIGN KEY (barber_id) REFERENCES employees(id),
  FOREIGN KEY (service_id) REFERENCES services(id),
  INDEX idx_barber_date (barber_id, date, status),
  INDEX idx_client (client_id, status),
  INDEX idx_barbershop_date (barbershop_id, date)
);

-- Tabla de Logs de Auditoría
CREATE TABLE audit_logs (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  barbershop_id BIGINT NOT NULL,
  user_id BIGINT,
  action VARCHAR(100) NOT NULL,
  resource_type VARCHAR(50),
  resource_id BIGINT,
  ip_address VARCHAR(45),
  user_agent TEXT,
  success BOOLEAN DEFAULT true,
  error_message TEXT,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (barbershop_id) REFERENCES barbershops(id),
  FOREIGN KEY (user_id) REFERENCES users(id),
  INDEX idx_barbershop_date (barbershop_id, created_at)
);
```

### Relaciones

```mermaid
erDiagram
    BARBERSHOPS ||--o{ USERS : has
    BARBERSHOPS ||--o{ EMPLOYEES : has
    BARBERSHOPS ||--o{ CLIENTS : has
    BARBERSHOPS ||--o{ SERVICES : has
    BARBERSHOPS ||--o{ APPOINTMENTS : has
    USERS ||--o| EMPLOYEES : linked_to
    CLIENTS ||--o{ APPOINTMENTS : books
    EMPLOYEES ||--o{ APPOINTMENTS : attends
    SERVICES ||--o{ APPOINTMENTS : includes
```


## API REST Endpoints

### Autenticación

```
POST   /api/auth/login
POST   /api/auth/logout
POST   /api/auth/refresh
GET    /api/auth/me
```

### Citas (Appointments)

```
GET    /api/appointments                    # Lista de citas (con filtros)
GET    /api/appointments/:id                # Detalle de cita
POST   /api/appointments                    # Crear cita
PUT    /api/appointments/:id                # Actualizar cita
DELETE /api/appointments/:id                # Cancelar cita
PATCH  /api/appointments/:id/complete       # Marcar como completada
PATCH  /api/appointments/:id/no-show        # Marcar como no show
GET    /api/appointments/available-slots    # Obtener horarios disponibles
```

### Clientes (Clients)

```
GET    /api/clients                         # Lista de clientes
GET    /api/clients/:id                     # Detalle de cliente
POST   /api/clients                         # Crear cliente
PUT    /api/clients/:id                     # Actualizar cliente
DELETE /api/clients/:id                     # Eliminar cliente
GET    /api/clients/:id/history             # Historial de citas
GET    /api/clients/:id/stats               # Estadísticas del cliente
GET    /api/clients/search?q=:query         # Buscar clientes
```

### Empleados (Employees)

```
GET    /api/employees                       # Lista de empleados
GET    /api/employees/:id                   # Detalle de empleado
POST   /api/employees                       # Crear empleado
PUT    /api/employees/:id                   # Actualizar empleado
DELETE /api/employees/:id                   # Desactivar empleado
PUT    /api/employees/:id/schedule          # Actualizar horario
GET    /api/employees/:id/availability      # Consultar disponibilidad
GET    /api/employees/:id/stats             # Estadísticas del empleado
```

### Servicios (Services)

```
GET    /api/services                        # Lista de servicios
GET    /api/services/:id                    # Detalle de servicio
POST   /api/services                        # Crear servicio
PUT    /api/services/:id                    # Actualizar servicio
DELETE /api/services/:id                    # Desactivar servicio
GET    /api/services/active                 # Solo servicios activos
```

### Reportes (Reports)

```
GET    /api/reports/daily?date=:date        # Resumen diario
GET    /api/reports/monthly?year=:y&month=:m # Reporte mensual
GET    /api/reports/revenue?start=:s&end=:e # Reporte de ingresos
GET    /api/reports/popular-services        # Servicios populares
GET    /api/reports/client-retention        # Retención de clientes
```

### Barbería (Barbershop)

```
GET    /api/barbershop                      # Información de la barbería
PUT    /api/barbershop                      # Actualizar configuración
```

### Ejemplo de Request/Response

**POST /api/appointments**

Request:
```json
{
  "clientId": 123,
  "barberId": 45,
  "serviceId": 7,
  "date": "2024-03-20",
  "startTime": "10:00"
}
```

Response (201 Created):
```json
{
  "id": 456,
  "clientId": 123,
  "barberId": 45,
  "serviceId": 7,
  "date": "2024-03-20",
  "startTime": "10:00",
  "endTime": "10:30",
  "status": "SCHEDULED",
  "price": 250.00,
  "paymentStatus": "PENDING",
  "createdAt": "2024-03-15T14:30:00Z"
}
```

**GET /api/appointments/available-slots**

Request:
```
GET /api/appointments/available-slots?barberId=45&date=2024-03-20&serviceId=7
```

Response (200 OK):
```json
{
  "date": "2024-03-20",
  "barberId": 45,
  "serviceId": 7,
  "slots": [
    { "startTime": "09:00", "endTime": "09:30" },
    { "startTime": "09:15", "endTime": "09:45" },
    { "startTime": "10:00", "endTime": "10:30" },
    { "startTime": "11:30", "endTime": "12:00" }
  ]
}
```


## Consideraciones de Despliegue

### Empaquetado de la Aplicación

**Opción 1: JAR Ejecutable (Recomendado para simplicidad)**
```bash
# Build con Maven
mvn clean package

# Ejecutar
java -jar barberia-app.jar

# La aplicación incluye:
# - Backend Java (Spring Boot)
# - Frontend (archivos estáticos)
# - Base de datos H2 embebida
# - Servidor Tomcat embebido
```

**Ventajas**:
- Un solo archivo para distribuir
- No requiere instalación de servidor externo
- Base de datos incluida (H2)
- Fácil de vender e instalar para clientes

**Opción 2: Docker Container**
```dockerfile
FROM openjdk:17-jdk-slim
COPY target/barberia-app.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

### Configuración de Producción

**Variables de Entorno**:
```properties
# Base de datos
DB_URL=jdbc:h2:file:./data/barberia
DB_USERNAME=admin
DB_PASSWORD=secure_password

# Seguridad
JWT_SECRET=your_secret_key_here
JWT_EXPIRATION=28800000

# Servidor
SERVER_PORT=8080
SERVER_ADDRESS=0.0.0.0

# Email (opcional)
SMTP_HOST=smtp.gmail.com
SMTP_PORT=587
SMTP_USERNAME=your_email@gmail.com
SMTP_PASSWORD=your_password
```

**Archivo de Configuración** (`application.properties`):
```properties
spring.application.name=Barberia Management System
spring.datasource.url=${DB_URL}
spring.datasource.username=${DB_USERNAME}
spring.datasource.password=${DB_PASSWORD}
spring.jpa.hibernate.ddl-auto=update
server.port=${SERVER_PORT}
```

### Requisitos del Sistema

**Mínimos**:
- Java 17 o superior
- 512 MB RAM
- 500 MB espacio en disco
- Sistema operativo: Windows 10+, macOS 10.14+, Linux (Ubuntu 20.04+)

**Recomendados**:
- Java 17 o superior
- 2 GB RAM
- 2 GB espacio en disco
- Procesador dual-core

### Instalación para Cliente

**Pasos de Instalación**:

1. **Instalar Java** (si no está instalado)
   - Descargar JRE 17 desde adoptium.net
   - Instalar siguiendo el asistente

2. **Copiar archivo JAR**
   - Colocar `barberia-app.jar` en carpeta deseada
   - Ejemplo: `C:\BarberiaSoftware\` o `/opt/barberia/`

3. **Crear script de inicio**

   Windows (`start.bat`):
   ```batch
   @echo off
   java -jar barberia-app.jar
   pause
   ```

   Linux/Mac (`start.sh`):
   ```bash
   #!/bin/bash
   java -jar barberia-app.jar
   ```

4. **Ejecutar aplicación**
   - Doble clic en script de inicio
   - Esperar mensaje: "Application started on port 8080"

5. **Acceder a la aplicación**
   - Abrir navegador
   - Ir a: `http://localhost:8080`
   - Login inicial: admin / admin123 (cambiar después)

### Backup y Restauración

**Backup Automático**:
- Base de datos H2 crea archivos `.mv.db` en carpeta `data/`
- Implementar backup diario automático
- Copiar archivo de base de datos a ubicación segura

**Backup Manual**:
```bash
# Copiar archivo de base de datos
cp data/barberia.mv.db backups/barberia-2024-03-15.mv.db
```

**Restauración**:
```bash
# Detener aplicación
# Reemplazar archivo de base de datos
cp backups/barberia-2024-03-15.mv.db data/barberia.mv.db
# Reiniciar aplicación
```

### Actualización de Versión

**Proceso de Actualización**:

1. **Backup de datos**
   ```bash
   cp data/barberia.mv.db backups/barberia-pre-update.mv.db
   ```

2. **Detener aplicación actual**

3. **Reemplazar JAR**
   ```bash
   cp barberia-app-v2.0.jar barberia-app.jar
   ```

4. **Iniciar nueva versión**
   - Las migraciones de base de datos se ejecutan automáticamente
   - Flyway o Liquibase gestionan cambios de esquema

5. **Verificar funcionamiento**
   - Probar login
   - Verificar que datos existentes están intactos

### Monitoreo y Logs

**Ubicación de Logs**:
- `logs/application.log` - Log principal
- `logs/error.log` - Solo errores
- `logs/audit.log` - Log de auditoría

**Configuración de Logging**:
```properties
logging.level.root=INFO
logging.level.com.barberia=DEBUG
logging.file.name=logs/application.log
logging.file.max-size=10MB
logging.file.max-history=30
```

**Métricas a Monitorear**:
- Uso de memoria (JVM heap)
- Número de citas por día
- Tiempo de respuesta de API
- Errores y excepciones
- Intentos de login fallidos


## Modelo de Negocio y Licenciamiento

### Planes de Suscripción

**Plan Trial** (30 días gratis):
- 1 barbería
- Hasta 3 empleados
- Hasta 100 citas por mes
- Funcionalidades básicas
- Sin soporte técnico

**Plan Basic** ($29/mes):
- 1 barbería
- Hasta 10 empleados
- Hasta 1000 citas por mes
- Todas las funcionalidades
- Soporte por email

**Plan Premium** ($79/mes):
- 1 barbería
- Hasta 50 empleados
- Citas ilimitadas
- Todas las funcionalidades
- Reportes avanzados
- Soporte prioritario
- Backup automático en la nube

**Plan Enterprise** (Precio personalizado):
- Múltiples barberías
- Empleados ilimitados
- Citas ilimitadas
- Personalización
- API access
- Soporte 24/7
- Gestor de cuenta dedicado

### Modelo de Venta

**Opción 1: Licencia Perpetua**
- Pago único por barbería
- Incluye 1 año de actualizaciones
- Renovación anual opcional para actualizaciones
- Cliente instala en su propio servidor/computadora

**Opción 2: SaaS (Software as a Service)**
- Pago mensual/anual
- Aplicación hospedada en la nube
- Actualizaciones automáticas
- Backup incluido
- Acceso desde cualquier lugar

**Opción 3: Híbrido**
- Licencia perpetua + suscripción opcional
- Base: instalación local
- Premium: funcionalidades cloud (backup, sincronización)

### Estrategia de Comercialización

**Mercado Objetivo**:
- Barberías pequeñas y medianas (1-10 empleados)
- Cadenas de barberías (10+ locales)
- Salones de belleza que ofrecen servicios de barbería
- Geografía: América Latina (México, Colombia, Argentina, Chile)

**Canales de Venta**:
- Venta directa (equipo de ventas)
- Sitio web con demo y prueba gratuita
- Marketplace de software (Capterra, G2)
- Partnerships con distribuidores de equipamiento para barberías
- Referidos (programa de afiliados)

**Propuesta de Valor**:
- Reduce tiempo de gestión en 70%
- Elimina doble reserva de citas
- Aumenta retención de clientes con historial
- Reportes para tomar mejores decisiones
- Fácil de usar, sin capacitación extensa
- Precio accesible vs competencia

### Competencia

**Competidores Principales**:
- Booksy
- Square Appointments
- Vagaro
- Fresha
- Planity

**Diferenciadores**:
- Precio más accesible para mercado latinoamericano
- Instalación local (no requiere internet constante)
- Interfaz en español optimizada para el mercado
- Soporte en español
- Sin comisiones por transacción
- Base de datos propia (privacidad de datos)


## Roadmap de Desarrollo

### Fase 1: MVP (Mínimo Producto Viable) - 8 semanas

**Semanas 1-2: Configuración e Infraestructura**
- Setup del proyecto (Spring Boot + frontend)
- Configuración de base de datos H2
- Estructura de carpetas y arquitectura base
- Sistema de autenticación básico

**Semanas 3-4: Módulo de Citas**
- CRUD de citas
- Verificación de disponibilidad
- Calendario básico
- Validaciones de horario

**Semanas 5-6: Módulos de Clientes y Empleados**
- CRUD de clientes
- CRUD de empleados
- Gestión de horarios de empleados
- Búsqueda de clientes

**Semanas 7-8: Servicios y Dashboard**
- CRUD de servicios
- Dashboard con resumen del día
- Reportes básicos
- Testing y corrección de bugs

**Entregables MVP**:
- Aplicación funcional con funcionalidades core
- Gestión de citas, clientes, empleados y servicios
- Dashboard básico
- Documentación de usuario

### Fase 2: Mejoras y Funcionalidades Avanzadas - 6 semanas

**Semanas 9-10: Reportes Avanzados**
- Reportes mensuales detallados
- Gráficos y visualizaciones
- Exportación a PDF/Excel
- Análisis de tendencias

**Semanas 11-12: Notificaciones**
- Recordatorios de citas por email
- Notificaciones en la aplicación
- Confirmación automática de citas

**Semanas 13-14: Mejoras de UX**
- Interfaz responsive mejorada
- Drag & drop en calendario
- Búsqueda avanzada
- Filtros y ordenamiento

### Fase 3: Funcionalidades Premium - 4 semanas

**Semanas 15-16: Multi-tenant y Seguridad**
- Sistema multi-tenant completo
- Roles y permisos avanzados
- Auditoría completa
- Encriptación de datos sensibles

**Semanas 17-18: Integraciones**
- Integración con pasarelas de pago
- API pública para integraciones
- Webhooks para eventos
- Sincronización con calendarios externos

### Fase 4: Optimización y Lanzamiento - 2 semanas

**Semanas 19-20: Preparación para Producción**
- Optimización de rendimiento
- Testing exhaustivo (unitario, integración, E2E)
- Documentación completa
- Empaquetado y scripts de instalación
- Material de marketing y ventas

**Entregables Finales**:
- Aplicación completa y probada
- Documentación técnica y de usuario
- Scripts de instalación
- Material de ventas (demos, videos, presentaciones)
- Sitio web de producto

## Estimación de Esfuerzo

**Equipo Recomendado**:
- 1 Desarrollador Backend (Java/Spring Boot)
- 1 Desarrollador Frontend (JavaScript/Bootstrap)
- 1 Diseñador UI/UX (part-time)
- 1 QA Tester (part-time)
- 1 Product Manager (part-time)

**Horas Estimadas**:
- Backend: 400 horas
- Frontend: 350 horas
- Diseño UI/UX: 80 horas
- Testing: 120 horas
- Documentación: 50 horas
- **Total: ~1000 horas** (6 meses con equipo de 2-3 personas)

**Costo Estimado de Desarrollo** (freelance rates):
- Desarrolladores: $30-50/hora × 750 horas = $22,500 - $37,500
- Diseñador: $40/hora × 80 horas = $3,200
- QA: $25/hora × 120 horas = $3,000
- PM: $50/hora × 50 horas = $2,500
- **Total: $31,200 - $46,200 USD**


## Riesgos y Mitigaciones

### Riesgo 1: Complejidad de Gestión de Horarios

**Descripción**: La lógica de verificación de disponibilidad y prevención de conflictos puede ser compleja y propensa a errores.

**Impacto**: Alto - Doble reserva de citas afectaría gravemente la confianza del usuario

**Probabilidad**: Media

**Mitigación**:
- Implementar pruebas exhaustivas (unitarias y de integración)
- Usar property-based testing para verificar invariantes
- Implementar locks a nivel de base de datos para prevenir race conditions
- Revisión de código rigurosa en esta área crítica

### Riesgo 2: Rendimiento con Múltiples Barberías

**Descripción**: El modelo multi-tenant puede tener problemas de rendimiento con muchas barberías simultáneas.

**Impacto**: Medio - Afectaría experiencia de usuario

**Probabilidad**: Baja (en fase inicial)

**Mitigación**:
- Implementar índices de base de datos apropiados
- Usar caché para datos frecuentemente accedidos
- Monitorear rendimiento desde el inicio
- Diseñar arquitectura escalable desde el principio

### Riesgo 3: Seguridad y Privacidad de Datos

**Descripción**: Manejo inadecuado de datos sensibles de clientes podría resultar en brechas de seguridad.

**Impacto**: Crítico - Pérdida de confianza, problemas legales

**Probabilidad**: Baja (con buenas prácticas)

**Mitigación**:
- Seguir mejores prácticas de seguridad (OWASP Top 10)
- Auditorías de seguridad regulares
- Encriptación de datos sensibles
- Cumplimiento con regulaciones de privacidad
- Penetration testing antes del lanzamiento

### Riesgo 4: Adopción por Usuarios No Técnicos

**Descripción**: Dueños de barberías pueden no ser técnicamente expertos y tener dificultad con la instalación/uso.

**Impacto**: Alto - Afecta ventas y satisfacción

**Probabilidad**: Media

**Mitigación**:
- Diseñar interfaz extremadamente intuitiva
- Crear instalador automático
- Proveer videos tutoriales
- Ofrecer servicio de instalación asistida
- Soporte técnico en español

### Riesgo 5: Competencia de Soluciones Establecidas

**Descripción**: Competidores con mayor presencia de mercado pueden dificultar la adopción.

**Impacto**: Alto - Afecta ventas

**Probabilidad**: Alta

**Mitigación**:
- Diferenciarse con precio competitivo
- Enfocarse en mercado latinoamericano específicamente
- Ofrecer instalación local (ventaja vs SaaS)
- Programa de referidos agresivo
- Excelente soporte en español

### Riesgo 6: Cambios en Requisitos Durante Desarrollo

**Descripción**: Cliente/stakeholders pueden solicitar cambios significativos durante el desarrollo.

**Impacto**: Medio - Retrasos y costos adicionales

**Probabilidad**: Media

**Mitigación**:
- Definir alcance claro desde el inicio
- Usar metodología ágil con sprints cortos
- Demos frecuentes para validar dirección
- Proceso formal de gestión de cambios
- Buffer de tiempo en estimaciones

## Conclusión

Este documento de diseño presenta una solución completa y robusta para la gestión de barberías. El sistema está diseñado para ser:

- **Funcional**: Cubre todas las necesidades operativas de una barbería
- **Escalable**: Arquitectura multi-tenant que soporta crecimiento
- **Seguro**: Implementa mejores prácticas de seguridad y privacidad
- **Fácil de usar**: Interfaz intuitiva para usuarios no técnicos
- **Comercializable**: Modelo de negocio viable con múltiples opciones de monetización

El enfoque de desarrollo por fases permite entregar valor temprano con el MVP mientras se construyen funcionalidades avanzadas progresivamente. La combinación de Java/Spring Boot en el backend con JavaScript/Bootstrap en el frontend proporciona una base tecnológica sólida y ampliamente soportada.

Con una inversión estimada de 6 meses y un equipo pequeño, este producto tiene potencial para capturar una porción significativa del mercado de software para barberías en América Latina.
