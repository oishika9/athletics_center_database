import java.sql.* ;
import java.util.Scanner;


class AthleticsSportsCenter
{
    public static void main ( String [ ] args ) throws SQLException
    {
        // Unique table names.  Either the user supplies a unique identifier as a command line argument, or the program makes one up.
        String tableName = "";
        int sqlCode=0;      // Variable to hold SQLCODE
        String sqlState="00000";  // Variable to hold SQLSTATE

        if ( args.length > 0 )
            tableName += args [ 0 ] ;
        else
            tableName += "exampletbl";

        // Register the driver.  You must register the driver before you can use it.
        try { DriverManager.registerDriver ( new com.ibm.db2.jcc.DB2Driver() ) ; }
        catch (Exception cnfe){ System.out.println("Class not found"); }

        //Note: This url may not valid now ! Check for the correct year and semester and server name.
        String url = "jdbc url";

        String your_userid = "userid";
        String your_password = "pass";
        //AS AN ALTERNATIVE, you can just set your password in the shell environment in the Unix (as shown below) and read it from there.
        //$  export SOCSPASSWD=yoursocspasswd
        if(your_userid == null && (your_userid = System.getenv("SOCSUSER")) == null)
        {
            System.err.println("Error!! do not have a password to connect to the database!");
            System.exit(1);
        }
        if(your_password == null && (your_password = System.getenv("SOCSPASSWD")) == null)
        {
            System.err.println("Error!! do not have a password to connect to the database!");
            System.exit(1);
        }


        Connection con = DriverManager.getConnection (url,your_userid,your_password) ;
        Methods connect = new Methods(con);
        Statement statement = con.createStatement ( ) ;

        Scanner scanner = new Scanner(System.in);
        boolean exit = false;

        while (!exit){
            System.out.println("\n-----* Athletics Sports Center Menu *-----");
            System.out.println("1. Add a Member"); //will have to add to persons AND members -> so 2 sql statements
            System.out.println("2. List the classes a member is subscribed to"); //changed from count the no. of classes to list the no. of classes proj2 query2
            System.out.println("3. List of trainers with more than the average number of trainee"); //Changed more than to less than query5
            System.out.println("4. List all active members"); //VIEW1 from proj2
            System.out.println("5. Class details sub-menu");
            System.out.println("6. Quit");
            System.out.print("Select an option: ");

            String input = scanner.nextLine();
            int choice = 0;
            try {
                choice = Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
                continue;
            }
            switch (choice) {
                case 1:
                    // Gather input for adding a member
                    // Gather input for adding a member.
                    System.out.print("Enter Member ID: ");
                    String id = scanner.nextLine();

                    // Loop until a valid membership plan is entered.
                    String plan;
                    while (true) {
                        System.out.print("Enter Membership Plan (Annual or Monthly): ");
                        plan = scanner.nextLine();
                        if (plan.equalsIgnoreCase("Annual") || plan.equalsIgnoreCase("Monthly")) {
                            break;
                        } else {
                            System.out.println("Invalid membership plan. Please enter 'Annual' or 'Monthly'.");
                        }
                    }

                    System.out.print("Enter Email: ");
                    String email = scanner.nextLine();
                    System.out.print("Enter Date Joined (YYYY-MM-DD): ");
                    String date = scanner.nextLine();

                    // Loop until a valid member status is entered.
                    String status;
                    while (true) {
                        // CHECKING PENDING CONSTRAINTS
                        System.out.print("Enter Status (Active, Cancelled, or Paused): ");
                        status = scanner.nextLine();
                        if (status.equalsIgnoreCase("Active") ||
                                status.equalsIgnoreCase("Cancelled") ||
                                status.equalsIgnoreCase("Paused")) {
                            break;
                        } else {
                            System.out.println("Invalid member status. Please enter 'Active', 'Cancelled', or 'Paused'.");
                        }
                    }

                    System.out.print("Enter Phone: ");
                    String phone = scanner.nextLine();
                    System.out.print("Enter First Name: ");
                    String fname = scanner.nextLine();
                    System.out.print("Enter Last Name: ");
                    String lname = scanner.nextLine();
                    System.out.print("Enter Age: ");
                    int age = 0;
                    try {
                        age = Integer.parseInt(scanner.nextLine());
                    } catch (NumberFormatException e) {
                        System.out.println("Invalid age input.");
                        break;
                    }
                    try {
                        connect.addMember(id, plan, email, date, status, phone, fname, lname, age);
                        System.out.println("Member added successfully.");
                    } catch (SQLException e) {
                        System.out.println("Error adding member: " + e.getMessage());
                    }

                    break;

                case 2:
                    // List the classes a member is subscribed to
                    System.out.print("Enter member email to list subscribed classes: ");
                    String memberEmail = scanner.nextLine();
                    try {
                        connect.classesSubscribed(memberEmail);
                    } catch (SQLException e) {
                        System.out.println("Error listing classes: " + e.getMessage());
                    }
                    break;

                    //formatting ??
                case 3:
                    // List trainers with more than the average number of trainees
                    try {
                        connect.listTrainers();
                    } catch (SQLException e) {
                        System.out.println("Error listing trainers: " + e.getMessage());
                    }
                    break;


                case 4:
                    // List all active members
                    try {
                        connect.listMembers();
                    } catch (SQLException e) {
                        System.out.println("Error listing active members: " + e.getMessage());
                    }
                    break;

                case 5:
                    boolean back = false;
                    while (!back) {
                        System.out.println("\n-----* Class Details Sub-Menu *-----");
                        System.out.println("1. Class Informations"); //VIEW 2 from proj 2
                        System.out.println("2. Delete Class with no members"); //MOD2 from proj 2
                        System.out.println("3. Back to main menu");
                        System.out.print("Select an option: ");
                        String subInput = scanner.nextLine();
                        int subChoice = 0;
                        try {
                            subChoice = Integer.parseInt(subInput);
                        } catch (NumberFormatException e) {
                            System.out.println("Invalid input. Please enter a number.");
                            continue;
                        }
                        switch (subChoice) {
                            // formatting??
                            case 1:
                                try {
                                    connect.classInfo();
                                } catch (SQLException e) {
                                    System.out.println("Error retrieving class information: " + e.getMessage());
                                }
                                break;
                            case 2:
                                try {
                                    connect.deleteClass();
                                    System.out.println("Classes deleted (if they met the criteria).");
                                } catch (SQLException e) {
                                    System.out.println("Error deleting classes: " + e.getMessage());
                                }
                                break;
                            case 3:
                                back = true;
                                break;
                            default:
                                System.out.println("Invalid option. Please try again.");
                        }
                    }
                    break;
                case 6:
                    exit = true;
                    System.out.println("Exiting the application. Goodbye!");
                    break;
                default:
                    System.out.println("Invalid option. Please try again.");
            }

        }


        // close the statement and connection
        statement.close ( ) ;
        con.close ( ) ;
        scanner.close();
    }
}
