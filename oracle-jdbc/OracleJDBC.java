import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class OracleJDBC {
  // Ερώτημα 2
  public void getEmployeDep(Connection connection) throws SQLException {
    String sql = "select fname, lname, dname from employee join department on dnumber = dno";
    try (Statement stmt = connection.createStatement();
        ResultSet rs = stmt.executeQuery(sql)) {
      while (rs.next()) {
        String fname = rs.getString("fname");
        String lname = rs.getString("lname");
        String dname = rs.getString("dname");
        System.out.println(fname + " | " + lname + " | " + dname);
      }
    }
  }

  // Ερώτημα 3
  public void explainPlan(Connection connection) throws SQLException {
    String explainPlanSql = "EXPLAIN PLAN FOR select fname, lname, dname from employee join department on dnumber = dno";
    String fetchPlanSql = "SELECT PLAN_TABLE_OUTPUT FROM TABLE(DBMS_XPLAN.DISPLAY())";

    try (Statement stmnt = connection.createStatement()) {
        stmnt.execute(explainPlanSql);

      try (ResultSet rs = stmnt.executeQuery(fetchPlanSql)) {
        while (rs.next()) {
          System.out.println(rs.getString(1));
        }
      }
    }
  }

  // Ερώτημα 4
  public void createIndex(Connection connection, String tableName, String columnName, String indexName) throws SQLException {
    String crIndexQ = "CREATE INDEX " + indexName + " ON " + tableName + "(" + columnName + ")";
    try (Statement stmt = connection.createStatement()) {
      stmt.executeUpdate(crIndexQ);
      System.out.println("Index created successfully on " + columnName);
    } catch (SQLException e) {
      if (e.getErrorCode() != 955) { // ORA-00955: the index is already there from an earlier run
        throw e;
      }
      System.out.println("The index " + indexName + " already exists");
    }
  }

  public static void main(String[] args) {
    // The connection details come from the environment, so no password is in the code
    String url = System.getenv().getOrDefault("DB_URL", "jdbc:oracle:thin:@localhost:1521:orcl");
    String user = System.getenv("DB_USER");
    String password = System.getenv("DB_PASSWORD");
    if (user == null || password == null) {
      System.out.println("Set DB_USER and DB_PASSWORD first.");
      System.exit(1);
    }

    try (Connection connection = DriverManager.getConnection(url, user, password)) {
      System.out.println("Connected to Oracle DB!");
      OracleJDBC app = new OracleJDBC();
      app.createIndex(connection, "EMPLOYEE", "DNO", "IDX_EMPLOYEE_DNO");
      app.getEmployeDep(connection);
      app.explainPlan(connection);
    } catch (SQLException e) {
      e.printStackTrace();
    }
  }
}
