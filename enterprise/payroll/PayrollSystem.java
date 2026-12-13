package enterprise.payroll;

import enterprise.exceptions.InvalidTaxBracketException;
import enterprise.workers.Contractor;
import enterprise.workers.Employee;
import enterprise.workers.PermanentEmployee;
import java.util.Scanner;

public class PayrollSystem {

    public static Employee createEmployeeFromInput(Scanner sc) throws InvalidTaxBracketException {
        System.out.print("Enter Employee Type (1 = Permanent, 2 = Contractor): ");
        int type = sc.nextInt();
        sc.nextLine();

        System.out.print("Enter Employee ID Number (e.g. 101): ");
        String idNumber = sc.nextLine();

        System.out.print("Enter Name: ");
        String name = sc.nextLine();

        System.out.print("Enter Tax ID (e.g. TAX-4501): ");
        String taxId = sc.nextLine();

        System.out.print("Enter Tax Rate % (0-50): ");
        double taxRate = sc.nextDouble();

        if (type == 1) {
            System.out.print("Enter Base Salary: ");
            Double baseSalary = sc.nextDouble();

            System.out.print("Is Executive? (true/false): ");
            boolean isExecutive = sc.nextBoolean();

            System.out.print("Enter Bonus Percentage: ");
            double bonusPct = sc.nextDouble();

            System.out.print("Enter Fixed Allowance: ");
            double allowance = sc.nextDouble();

            return new PermanentEmployee(idNumber, name, taxId, baseSalary, taxRate, isExecutive, bonusPct, allowance);
        } else {
            System.out.print("Enter Hours Worked: ");
            int hoursWorked = sc.nextInt();

            System.out.print("Enter Hourly Rate: ");
            double hourlyRate = sc.nextDouble();

            return new Contractor(idNumber, name, taxId, hoursWorked, hourlyRate, taxRate);
        }
    }

    public static void main(String[] args) {
        System.out.println("=== Enterprise Employee Payroll & Task Execution System ===");
        Scanner sc = new Scanner(System.in);

        try {
            System.out.print("Enter number of employees: ");
            int n = sc.nextInt();

            Employee[] staff = new Employee[n];
            int count = 0;

            for (int i = 0; i < n; i++) {
                System.out.println("\n--- Enter Details for Employee " + (i + 1) + " ---");
                try {
                    staff[count] = createEmployeeFromInput(sc);
                    count++;
                } catch (InvalidTaxBracketException e) {
                    System.out.println("Setup Error: " + e.getMessage());
                }
            }

            System.out.println("\nTotal Valid Employees Created: " + Employee.getEmployeeCount());

            Thread[] threads = new Thread[count];
            for (int i = 0; i < count; i++) {
                threads[i] = new Thread(staff[i], "Worker-" + (i + 1));
                if (staff[i].isExecutive()) {
                    threads[i].setPriority(Thread.MAX_PRIORITY);
                } else {
                    threads[i].setPriority(Thread.NORM_PRIORITY);
                }
                threads[i].start();
            }

            for (int i = 0; i < count; i++) {
                try {
                    threads[i].join();
                } catch (InterruptedException e) {
                    System.out.println("Thread interrupted: " + e.getMessage());
                }
            }

            System.out.println("\n--- Payroll Execution Log ---");
            System.out.print(Employee.getPayrollLog());
        } catch (Exception e) {
            System.out.println("Input/System Error: " + e.getMessage());
        } finally {
            sc.close();
            System.out.println("\n=== Payroll Batch Processing Completed ===");
        }
    }
}
