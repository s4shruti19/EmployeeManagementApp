import java.util.Scanner;
//
// 1. Interface defining the payroll contract
interface Payable {
    double calculateMonthlyPay();
}

// 2. Custom Exception for business-rule violations
class InvalidEmployeeDataException extends Exception {
    public InvalidEmployeeDataException(String message) {
        super(message);
    }
}

// 3. Abstract Parent Class
abstract class Employee implements Payable {
    private int employeeId;
    private String name;
    private String department;

    // Default constructor for constructor chaining
    public Employee() {
        this.employeeId = 0;
        this.name = "Unknown";
        this.department = "General";
    }

    // Parameterized constructor with validation
    public Employee(int employeeId, String name, String department) throws InvalidEmployeeDataException {
        this(); // Constructor chaining
        if (employeeId <= 0) {
            throw new InvalidEmployeeDataException("Employee ID must be a positive integer.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new InvalidEmployeeDataException("Employee name cannot be blank.");
        }
        if (department == null || department.trim().isEmpty()) {
            throw new InvalidEmployeeDataException("Department cannot be blank.");
        }

        this.employeeId = employeeId;
        this.name = name.trim();
        this.department = department.trim();
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public String getName() {
        return name;
    }

    public String getDepartment() {
        return department;
    }

    public abstract String getEmployeeType();

    // Common display logic reused by subclasses
    public void displayCommonDetails() {
        System.out.println("ID         : " + employeeId);
        System.out.println("Name       : " + name);
        System.out.println("Department : " + department);
        System.out.println("Category   : " + getEmployeeType());
    }

    public abstract void displayFullDetails();
}

// 4. Child Class 1: Full-Time Employee
class FullTimeEmployee extends Employee {
    private double basicSalary;
    private double hraPercentage;
    private double otherAllowance;

    public FullTimeEmployee(int employeeId, String name, String department,
                            double basicSalary, double hraPercentage, double otherAllowance)
            throws InvalidEmployeeDataException {
        super(employeeId, name, department); // Constructor chaining to superclass

        if (basicSalary < 0) {
            throw new InvalidEmployeeDataException("Basic salary cannot be negative.");
        }
        if (hraPercentage < 0 || hraPercentage > 100) {
            throw new InvalidEmployeeDataException("HRA percentage must be between 0 and 100.");
        }
        if (otherAllowance < 0) {
            throw new InvalidEmployeeDataException("Other allowance cannot be negative.");
        }

        this.basicSalary = basicSalary;
        this.hraPercentage = hraPercentage;
        this.otherAllowance = otherAllowance;
    }

    public double getBasicSalary() {
        return basicSalary;
    }

    public double getHraPercentage() {
        return hraPercentage;
    }

    public double getOtherAllowance() {
        return otherAllowance;
    }

    @Override
    public String getEmployeeType() {
        return "Full-Time Employee";
    }

    @Override
    public double calculateMonthlyPay() {
        double hraAmount = (basicSalary * hraPercentage) / 100.0;
        return basicSalary + hraAmount + otherAllowance;
    }

    @Override
    public void displayFullDetails() {
        displayCommonDetails();
        System.out.printf("Basic Pay  : %.2f%n", basicSalary);
        System.out.printf("HRA (%%)    : %.2f%%%n", hraPercentage);
        System.out.printf("Allowance  : %.2f%n", otherAllowance);
        System.out.printf("Net Pay    : %.2f%n", calculateMonthlyPay());
    }
}

// 5. Child Class 2: Contract Employee
class ContractEmployee extends Employee {
    private double dailyRate;
    private int payableDays;

    public ContractEmployee(int employeeId, String name, String department,
                            double dailyRate, int payableDays)
            throws InvalidEmployeeDataException {
        super(employeeId, name, department); // Constructor chaining to superclass

        if (dailyRate < 0) {
            throw new InvalidEmployeeDataException("Daily rate cannot be negative.");
        }
        if (payableDays < 0 || payableDays > 31) {
            throw new InvalidEmployeeDataException("Payable days must be between 0 and 31.");
        }

        this.dailyRate = dailyRate;
        this.payableDays = payableDays;
    }

    public double getDailyRate() {
        return dailyRate;
    }

    public int getPayableDays() {
        return payableDays;
    }

    @Override
    public String getEmployeeType() {
        return "Contract Employee";
    }

    @Override
    public double calculateMonthlyPay() {
        return dailyRate * payableDays;
    }

    @Override
    public void displayFullDetails() {
        displayCommonDetails();
        System.out.printf("Daily Rate : %.2f%n", dailyRate);
        System.out.println("Days Worked: " + payableDays);
        System.out.printf("Net Pay    : %.2f%n", calculateMonthlyPay());
    }
}

// 6. Main Public Runner Class (File must be named EmployeeManagementApp.java)
public class EmployeeManagementApp {
    private static final int MAX_EMPLOYEES = 50;
    private static Employee[] employees = new Employee[MAX_EMPLOYEES];
    private static int employeeCount = 0;
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        boolean isRunning = true;

        while (isRunning) {
            printMenu();
            int choice = readIntInput("Enter your choice: ");

            switch (choice) {
                case 1:
                    addFullTimeEmployee();
                    break;
                case 2:
                    addContractEmployee();
                    break;
                case 3:
                    viewAllEmployees();
                    break;
                case 4:
                    searchEmployeeById();
                    break;
                case 5:
                    calculateEmployeeMonthlyPay();
                    break;
                case 6:
                    displayTotalEmployeeCount();
                    break;
                case 7:
                    System.out.println("Exiting Employee Management System. Goodbye!");
                    isRunning = false;
                    break;
                default:
                    System.out.println("Invalid choice! Please enter a number between 1 and 7.");
            }
            System.out.println();
        }
        scanner.close();
    }

    private static void printMenu() {
        System.out.println("========== EMPLOYEE MANAGEMENT SYSTEM ==========");
        System.out.println("1. Add Full-Time Employee");
        System.out.println("2. Add Contract Employee");
        System.out.println("3. View All Employees");
        System.out.println("4. Search Employee by ID");
        System.out.println("5. Calculate Employee Monthly Pay");
        System.out.println("6. Display Total Employee Count");
        System.out.println("7. Exit");
    }

    // FR-01: Add Full-Time Employee
    private static void addFullTimeEmployee() {
        if (isCapacityFull()) {
            return;
        }

        try {
            int id = readValidatedUniqueId();
            String name = readStringInput("Enter Employee Name: ");
            String department = readStringInput("Enter Department: ");
            double basicSalary = readDoubleInput("Enter Monthly Basic Salary: ");
            double hraPercentage = readDoubleInput("Enter HRA Percentage (0-100): ");
            double otherAllowance = readDoubleInput("Enter Other Allowance: ");

            Employee emp = new FullTimeEmployee(id, name, department, basicSalary, hraPercentage, otherAllowance);
            employees[employeeCount] = emp;
            employeeCount++;
            System.out.println("Full-Time Employee added successfully!");

        } catch (InvalidEmployeeDataException e) {
            System.out.println("Validation Error: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("Input Error: Please enter valid numeric values.");
        }
    }

    // FR-01: Add Contract Employee
    private static void addContractEmployee() {
        if (isCapacityFull()) {
            return;
        }

        try {
            int id = readValidatedUniqueId();
            String name = readStringInput("Enter Employee Name: ");
            String department = readStringInput("Enter Department: ");
            double dailyRate = readDoubleInput("Enter Daily Rate: ");
            int payableDays = readIntInputStrict("Enter Payable Days (0-31): ");

            Employee emp = new ContractEmployee(id, name, department, dailyRate, payableDays);
            employees[employeeCount] = emp;
            employeeCount++;
            System.out.println("Contract Employee added successfully!");

        } catch (InvalidEmployeeDataException e) {
            System.out.println("Validation Error: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("Input Error: Please enter valid numeric values.");
        }
    }

    // FR-02: View All Employees
    private static void viewAllEmployees() {
        if (employeeCount == 0) {
            System.out.println("No employee records found.");
            return;
        }

        System.out.println("---------- ALL EMPLOYEE RECORDS ----------");
        for (int i = 0; i < employeeCount; i++) {
            employees[i].displayFullDetails(); // Runtime polymorphism
            System.out.println("------------------------------------------");
        }
    }

    // FR-03: Search Employee by ID
    private static void searchEmployeeById() {
        if (employeeCount == 0) {
            System.out.println("No employee records available to search.");
            return;
        }

        try {
            int searchId = readIntInputStrict("Enter Employee ID to search: ");
            Employee found = findEmployeeById(searchId);

            if (found != null) {
                System.out.println("---------- EMPLOYEE FOUND ----------");
                found.displayFullDetails();
                System.out.println("------------------------------------");
            } else {
                System.out.println("Employee with ID " + searchId + " not found.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Input Error: Employee ID must be a valid integer.");
        }
    }

    // FR-04: Calculate Employee Monthly Pay
    private static void calculateEmployeeMonthlyPay() {
        if (employeeCount == 0) {
            System.out.println("No employee records available.");
            return;
        }

        try {
            int searchId = readIntInputStrict("Enter Employee ID to calculate pay: ");
            Employee found = findEmployeeById(searchId);

            if (found != null) {
                double monthlyPay = found.calculateMonthlyPay();
                System.out.println("Employee Name : " + found.getName());
                System.out.println("Category      : " + found.getEmployeeType());
                System.out.printf("Monthly Pay   : %.2f%n", monthlyPay);
            } else {
                System.out.println("Employee with ID " + searchId + " not found.");
            }
        } catch (NumberFormatException e) {
            System.out.println("Input Error: Employee ID must be a valid integer.");
        }
    }

    // FR-05: Display Total Employee Count
    private static void displayTotalEmployeeCount() {
        System.out.println("Total Registered Employees: " + employeeCount + " / " + MAX_EMPLOYEES);
    }

    // Helper Methods
    private static boolean isCapacityFull() {
        if (employeeCount >= MAX_EMPLOYEES) {
            System.out.println("Capacity Full: Cannot add more than " + MAX_EMPLOYEES + " employees.");
            return true;
        }
        return false;
    }

    private static Employee findEmployeeById(int id) {
        for (int i = 0; i < employeeCount; i++) {
            if (employees[i].getEmployeeId() == id) {
                return employees[i];
            }
        }
        return null;
    }

    private static int readValidatedUniqueId() throws InvalidEmployeeDataException {
        int id = readIntInputStrict("Enter Unique Employee ID: ");
        if (id <= 0) {
            throw new InvalidEmployeeDataException("Employee ID must be a positive integer.");
        }
        if (findEmployeeById(id) != null) {
            throw new InvalidEmployeeDataException("Employee ID " + id + " already exists. Duplicate IDs are not allowed.");
        }
        return id;
    }

    private static String readStringInput(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine();
    }

    private static int readIntInput(String prompt) {
        System.out.print(prompt);
        String input = scanner.nextLine();
        try {
            return Integer.parseInt(input.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static int readIntInputStrict(String prompt) {
        System.out.print(prompt);
        return Integer.parseInt(scanner.nextLine().trim());
    }

    private static double readDoubleInput(String prompt) {
        System.out.print(prompt);
        return Double.parseDouble(scanner.nextLine().trim());
    }
}
