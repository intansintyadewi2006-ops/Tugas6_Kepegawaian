package interfaces;

import java.sql.SQLException;
import model.Pengguna;

public interface AuthInterface {
    Pengguna login(String username, String password) throws SQLException;
    boolean ubahPassword(int id, String passLama, String passBaru) throws SQLException;
}