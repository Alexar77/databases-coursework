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
    }
  }

  public static void main(String[] args) {
    try {
      Class.forName("oracle.jdbc.driver.OracleDriver");
      Connection connection = DriverManager.getConnection(
          "jdbc:oracle:thin:@localhost:1521:orcl",
          "user",
          System.getenv("DB_PASSWORD"));
      if (connection != null) {
        System.out.println("Connected to Oracle DB!");
        new OracleJDBC().createIndex(connection, "EMPLOYEE", "DNO", "IDX_EMPLOYEE_DNO");
        new OracleJDBC().getEmployeDep(connection);
        new OracleJDBC().explainPlan(connection);
      } else {
        System.out.println("Failed to connect to Oracle DB!");
      }
      connection.close();
    } catch (ClassNotFoundException | SQLException e) {
      e.printStackTrace();
    }
  }
}