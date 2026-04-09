package com.barberia.config;

import com.barberia.entity.Barbershop;
import com.barberia.entity.Client;
import com.barberia.entity.Employee;
import com.barberia.entity.Service;
import com.barberia.entity.User;
import com.barberia.repository.BarbershopRepository;
import com.barberia.repository.ClientRepository;
import com.barberia.repository.EmployeeRepository;
import com.barberia.repository.ServiceRepository;
import com.barberia.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Inicializa datos de demostración al arrancar la aplicación.
 * Usa PasswordEncoder real para garantizar hash correcto.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final BarbershopRepository barbershopRepo;
    private final UserRepository userRepo;
    private final EmployeeRepository employeeRepo;
    private final ServiceRepository serviceRepo;
    private final ClientRepository clientRepo;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(BarbershopRepository barbershopRepo,
                           UserRepository userRepo,
                           EmployeeRepository employeeRepo,
                           ServiceRepository serviceRepo,
                           ClientRepository clientRepo,
                           PasswordEncoder passwordEncoder) {
        this.barbershopRepo = barbershopRepo;
        this.userRepo = userRepo;
        this.employeeRepo = employeeRepo;
        this.serviceRepo = serviceRepo;
        this.clientRepo = clientRepo;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        // Barbería demo
        Barbershop shop;
        if (barbershopRepo.count() == 0) {
            shop = new Barbershop();
            shop.setName("Barbería Demo");
            shop.setAddress("Av. Principal 123, Ciudad de México");
            shop.setPhone("+52-55-1234-5678");
            shop.setEmail("demo@barberia.com");
            shop.setTimezone("America/Mexico_City");
            shop.setCurrency("MXN");
            shop.setIsActive(true);
            shop.setSubscriptionPlan(Barbershop.SubscriptionPlan.PREMIUM);
            shop = barbershopRepo.save(shop);
            log.info("Barbería demo creada con ID: {}", shop.getId());
        } else {
            shop = barbershopRepo.findAll().get(0);
        }

        final Long shopId = shop.getId();

        // Usuario admin
        if (userRepo.findByUsernameAndBarbershopId("admin", shopId).isEmpty()) {
            User admin = User.builder()
                    .barbershopId(shopId)
                    .username("admin")
                    .passwordHash(passwordEncoder.encode("admin123"))
                    .email("admin@barberia.com")
                    .role(User.UserRole.BARBERSHOP_ADMIN)
                    .isActive(true)
                    .build();
            userRepo.save(admin);
            log.info("Usuario admin creado. Contraseña: admin123");
        }

        // Empleado barbero demo
        if (employeeRepo.findByBarbershopId(shopId).isEmpty()) {
            Employee emp = new Employee();
            emp.setBarbershopId(shopId);
            emp.setFirstName("Carlos");
            emp.setLastName("García");
            emp.setPhone("+52-55-9876-5432");
            emp.setEmail("carlos@barberia.com");
            emp.setRole(Employee.EmployeeRole.BARBER);
            emp.setHireDate(LocalDate.of(2023, 1, 15));
            emp.setSchedule("{\"monday\":{\"startTime\":\"09:00\",\"endTime\":\"18:00\",\"breakStart\":\"13:00\",\"breakEnd\":\"14:00\"},\"tuesday\":{\"startTime\":\"09:00\",\"endTime\":\"18:00\",\"breakStart\":\"13:00\",\"breakEnd\":\"14:00\"},\"wednesday\":{\"startTime\":\"09:00\",\"endTime\":\"18:00\",\"breakStart\":\"13:00\",\"breakEnd\":\"14:00\"},\"thursday\":{\"startTime\":\"09:00\",\"endTime\":\"18:00\",\"breakStart\":\"13:00\",\"breakEnd\":\"14:00\"},\"friday\":{\"startTime\":\"09:00\",\"endTime\":\"20:00\",\"breakStart\":\"13:00\",\"breakEnd\":\"14:00\"},\"saturday\":{\"startTime\":\"09:00\",\"endTime\":\"15:00\"}}");
            emp.setIsActive(true);
            employeeRepo.save(emp);
            log.info("Empleado demo creado: Carlos García");
        }

        // Servicios básicos
        if (serviceRepo.findByBarbershopId(shopId).isEmpty()) {
            String[][] services = {
                {"Corte de Cabello", "Corte clásico con tijera o máquina", "30", "150.00", "HAIRCUT"},
                {"Arreglo de Barba", "Perfilado y arreglo de barba", "30", "100.00", "BEARD"},
                {"Corte + Barba", "Corte de cabello y arreglo de barba", "60", "220.00", "COMBO"},
                {"Rasurado Clásico", "Rasurado con navaja y toalla caliente", "45", "180.00", "SHAVE"},
            };
            for (String[] s : services) {
                Service svc = new Service();
                svc.setBarbershopId(shopId);
                svc.setName(s[0]);
                svc.setDescription(s[1]);
                svc.setDuration(Integer.parseInt(s[2]));
                svc.setPrice(new BigDecimal(s[3]));
                svc.setCategory(Service.ServiceCategory.valueOf(s[4]));
                svc.setIsActive(true);
                serviceRepo.save(svc);
            }
            log.info("Servicios demo creados");
        }

        // Cliente demo
        if (clientRepo.findByBarbershopId(shopId).isEmpty()) {
            Client client = new Client();
            client.setBarbershopId(shopId);
            client.setFirstName("Juan");
            client.setLastName("Pérez");
            client.setPhone("+52-55-1111-2222");
            client.setEmail("juan@email.com");
            client.setTotalVisits(0);
            client.setTotalSpent(BigDecimal.ZERO);
            clientRepo.save(client);
            log.info("Cliente demo creado: Juan Pérez");
        }
    }
}
