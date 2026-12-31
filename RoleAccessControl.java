import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;


enum Role { ADMIN, MANAGER, EMPLOYEE }

enum Permission { READ, WRITE, DELETE }


class InvalidAccessRequestException extends Exception {
    InvalidAccessRequestException(String message) {
        super(message);
    }
}

interface AccessControl {
    boolean hasPermission(User user, Permission permission);
}

class User {
    private int userId;
    private String name;
    private Role role;

    User(int userId, String name, Role role) {
        this.userId = userId;
        this.name = name;
        this.role = role;
    }

    int getUserId() { return userId; }
    String getName() { return name; }
    Role getRole() { return role; }
}

class AuthorizationService implements AccessControl {
    private Map<Role, Set<Permission>> rolePermissions = new HashMap<>();

    AuthorizationService() {
        Set<Permission> admin = new HashSet<>();
        admin.add(Permission.READ);
        admin.add(Permission.WRITE);
        admin.add(Permission.DELETE);

        Set<Permission> manager = new HashSet<>();
        manager.add(Permission.READ);
        manager.add(Permission.WRITE);

        Set<Permission> employee = new HashSet<>();
        employee.add(Permission.READ);

        rolePermissions.put(Role.ADMIN, admin);
        rolePermissions.put(Role.MANAGER, manager);
        rolePermissions.put(Role.EMPLOYEE, employee);
    }

    public boolean hasPermission(User user, Permission permission) {
        return rolePermissions.get(user.getRole()).contains(permission);
    }
}

public class RoleAccessControl {

    static Role checkRole(String text) throws InvalidAccessRequestException {
        try {
            return Role.valueOf(text);
        } catch (IllegalArgumentException e) {
            throw new InvalidAccessRequestException("Unsupported user role.");
        }
    }

    static Permission checkPermission(String text) throws InvalidAccessRequestException {
        try {
            return Permission.valueOf(text);
        } catch (IllegalArgumentException e) {
            throw new InvalidAccessRequestException("Unsupported permission.");
        }
    }

    public static void main(String args[]) {
        try {
            int id = Integer.parseInt(args[0]);
            if (id <= 0) {
                throw new InvalidAccessRequestException("User ID must be positive.");
            }

            String name = args[1];
            Role role = checkRole(args[2]);
            Permission permission = checkPermission(args[3]);

            User user = new User(id, name, role);
            AccessControl access = new AuthorizationService();

            System.out.println("User: " + user.getName());
            System.out.println("Requested Permission: " + permission);

            if (access.hasPermission(user, permission)) {
                System.out.println("Access Status: ACCESS_GRANTED");
            } else {
                System.out.println("Access Status: ACCESS_DENIED");
            }
        } catch (InvalidAccessRequestException e) {
            System.out.println("InvalidAccessRequestException: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("User ID must be a number.");
        } catch (ArrayIndexOutOfBoundsException e) {
            System.out.println("Enter: userId name role permission");
        }
    }
}