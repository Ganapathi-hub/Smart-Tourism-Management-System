
package Main;

import java.sql.Connection;
import Service.DBConnection;

public class DBTest {

    public static void main(String[] args) {

        Connection con = DBConnection.getConnection();

        if (con != null) {
            System.out.println("JDBC Connection Working!");
        }
    }
}
