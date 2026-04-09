package com.barberia.config;

/**
 * Almacena el contexto del tenant (barbershopId) por hilo.
 * Requisitos: 8.1, 8.3, 8.4
 */
public class TenantContext {

    private static final ThreadLocal<Long> BARBERSHOP_ID = new ThreadLocal<>();
    private static final ThreadLocal<Long> USER_ID = new ThreadLocal<>();
    private static final ThreadLocal<String> USER_ROLE = new ThreadLocal<>();
    private static final ThreadLocal<String> USERNAME = new ThreadLocal<>();

    public static void setBarbershopId(Long id) { BARBERSHOP_ID.set(id); }
    public static Long getBarbershopId() { return BARBERSHOP_ID.get(); }

    public static void setUserId(Long id) { USER_ID.set(id); }
    public static Long getUserId() { return USER_ID.get(); }

    public static void setUserRole(String role) { USER_ROLE.set(role); }
    public static String getUserRole() { return USER_ROLE.get(); }

    public static void setUsername(String username) { USERNAME.set(username); }
    public static String getUsername() { return USERNAME.get(); }

    public static void clear() {
        BARBERSHOP_ID.remove();
        USER_ID.remove();
        USER_ROLE.remove();
        USERNAME.remove();
    }
}
