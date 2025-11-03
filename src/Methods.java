import java.sql.* ;
public class Methods {
    private Connection con;

    public Methods(Connection con) {
        this.con = con;
    }
    /*
    System.out.println("1. Add a Member"); //will have to add to persons AND members -> so 2 sql statements
    System.out.println("2. List the classes a member is subscribed to"); //changed from count the no. of classes to list the no. of classes proj2 query2
    System.out.println("3. List of trainers with more than the average number of trainee"); //Changed more than to less than query5
    System.out.println("4. List all active members"); //VIEW1 from proj2
    System.out.println("5. Class details sub-menu");
    System.out.println("6. Quit");ho
     */
    public void addMember(String id, String plan, String email, String date, String status, String phone, String fname, String lname, int age ) throws SQLException {
        String sql1 = "INSERT INTO Person (Email, Phone_Number, FName, LNAME, Age) VALUES(?,?,?,?,?)";
        String sql2 = "INSERT INTO Member (Member_ID, Membership_Plan, Email, Date_Joined, Status) VALUES(?,?,?,?,?)";
        String removePerson = "DELETE FROM Person WHERE email = ?";
        try (PreparedStatement stmt1 = con.prepareStatement(sql1)) {
            stmt1.setString(1, email);
            stmt1.setString(2, phone);
            stmt1.setString(3, fname);
            stmt1.setString(4, lname);
            stmt1.setInt(5, age);
            stmt1.executeUpdate();
        } catch (SQLException e) {
            // Check SQLSTATE to distinguish between unique and check constraint violations.
            if (e.getSQLState() != null) {
                if (e.getSQLState().equals("23505")) { // Unique constraint violation for email.
                    throw new SQLException("Email Already Exists");
                } else if (e.getSQLState().equals("23513")) { // Check constraint violation (e.g., invalid age).
                    throw new SQLException("Invalid age: must be at least 18");
                }
            }
            // If SQLSTATE didn't match one of the above, print an error and rethrow the exception.
            System.out.println("Unknown SQL error code: " + e.getSQLState() + ". Message: " + e.getMessage());
            throw e;
        }


        try (PreparedStatement stmt2 = con.prepareStatement(sql2)) {
            stmt2.setString(1, id);
            stmt2.setString(2, plan);
            stmt2.setString(3, email);
            stmt2.setString(4, date);
            stmt2.setString(5, status);
            stmt2.executeUpdate();
            //stmt2.close();
        } catch (SQLException e) {
            //System.out.println("Error inserting into the table Member: " + e.getMessage());
            try (PreparedStatement delete = con.prepareStatement(removePerson)) {
                delete.setString(1, email);
                delete.executeUpdate();
                //delete.close();
                }
            catch (SQLException ex) {
                System.out.println("Error deleting person: " + ex.getMessage());
                }
            throw new SQLException("Member ID Already Exists");
            }
    }
    public void classesSubscribed(String email) throws SQLException {
        String sql = """
                SELECT S.Class_ID FROM Person P
                JOIN Member M ON P.Email = M.Email
                JOIN Subscribes S ON M.Member_ID = S.Member_ID
                WHERE P.Email = ?
                """;

        try(PreparedStatement stmt = con.prepareStatement(sql)) {
            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                boolean found = false;
                System.out.println("Class ID");
                System.out.println("----------------------");

                while (rs.next()) {
                    found = true;
                    String class_id = rs.getString("Class_ID");
                    // String class_name = rs.getString("Type");
                    System.out.println(class_id);
                }
                if (!found) {
                    System.out.println("No classes associated with this email address");
                }
                //rs.close();
            }
        }
    }

    public void listTrainers() throws SQLException {
        String sql = """
                WITH TrainerCounts AS (
                SELECT T.Staff_ID, COUNT(T.Member_ID) AS NumTrainees
                FROM Trains T
                GROUP BY T.Staff_ID
                )
                SELECT P.FName, P.LName, TC.Staff_ID, TC.NumTrainees
                FROM TrainerCounts TC
                JOIN Staff S ON TC.Staff_ID = S.Staff_ID
                JOIN Person P ON S.Email = P.Email
                WHERE TC.NumTrainees > (SELECT AVG(NumTrainees) FROM TrainerCounts);
                """;

        try (Statement stmt = con.createStatement();
            ResultSet rs = stmt.executeQuery(sql)) {
            System.out.printf("%-15s %-15s %-10s %-10s\n", "First Name", "Last Name", "Staff ID", "No. of Trainees");
            System.out.println("-----------------------------------------------------------");
            while (rs.next()) {
                String fname = rs.getString("FNAME");
                String lname = rs.getString("LNAME");
                String staff_id = rs.getString("STAFF_ID");
                String num_trainees = rs.getString("NUMTRAINEES");
                //System.out.println(fname + lname + staff_id + num_trainees);
                System.out.printf("%-15s %-15s %-10s %-10s\n", fname, lname, staff_id, num_trainees);
            }
            // rs.close();

        }
    }
    public void listMembers() throws SQLException {
        String sql = """
                SELECT MEMBER_ID, EMAIL
                FROM Member
                WHERE Status = 'Active';
                """;
        //ResultSet rs;
        try (Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.printf("%-10s %-40s\n", "Member_ID", "Email");
            System.out.println("-----------------------------------------------------------");

            while (rs.next()) {
                String id = rs.getString("Member_ID");
                String email = rs.getString("Email");

                //System.out.println(id + email);
                System.out.printf("%-10s %-10s\n", id, email);

            }
        }

        //rs.close();
    }
    public void classInfo() throws SQLException {
        String sql = """
                SELECT C.CLASS_ID, C.TYPE AS CLASS_TYPE, C.CAPACITY,
                COUNT(S.Member_ID) AS SUBSCRIBES
                FROM Classes C
                LEFT JOIN Subscribes S ON C.Class_ID = S.Class_ID
                GROUP BY C.Class_ID, C.TYPE, C.CAPACITY;    
                """;

        try (Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            // Print header
            System.out.printf("%-10s %-15s %-10s\n", "Class ID", "Class Type", "Capacity");
            System.out.println("----------------------------------------------------------");

            while (rs.next()) {
                String class_id = rs.getString("Class_ID");
                String class_type = rs.getString("Class_Type");
                String capacity = rs.getString("CAPACITY");
                System.out.printf("%-10s %-15s %-10s\n", class_id, class_type, capacity);
            }
            //rs.close();
        }
    }

    public void deleteClass() throws SQLException {
        String sql = """
                DELETE FROM Creates
                WHERE SCHEDULE_ID IN (
                SELECT S.SCHEDULE_ID
                FROM Schedule S
                LEFT JOIN Subscribes Sub ON S.CLASS_ID = Sub.CLASS_ID
                WHERE S.START_DATE < CURRENT_DATE - INTERVAL '5 months'
                GROUP BY S.SCHEDULE_ID
                HAVING COUNT(Sub.MEMBER_ID) = 0
                );
                """;
        try (Statement stmt = con.createStatement()) {
            stmt.executeUpdate(sql);
            //stmt.close();
        }
    }

}
