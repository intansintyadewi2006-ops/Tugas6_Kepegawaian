package model;

public class UserSession {
    private static int id;
    private static String nama, username, role;

    public static void set(Pengguna p) {
        id = p.getId(); nama = p.getNama();
        username = p.getUsername(); role = p.getRole();
    }
    public static void clear() { id = 0; nama = username = role = null; }

    public static int getId() { return id; }
    public static String getNama() { return nama; }
    public static String getUsername() { return username; }
    public static String getRole() { return role; }
    public static boolean isAdministrator() { return "administrator".equalsIgnoreCase(role); }
}