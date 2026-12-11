package enterprise.payroll;

import enterprise.exceptions.InvalidTaxBracketException;
import enterprise.workers.Contractor;
import enterprise.workers.Employee;
import enterprise.workers.PermanentEmployee;

public class PayrollSystem {
    public static void main(String[] args) {
        System.out.println("=== Enterprise Employee Payroll & Task Execution System ===");

        Employee[] staff = new Employee[4];
        int count = 0;

        try {
            try {
                staff[count++] = new PermanentEmployee("101", "Aarav Sharma", "TAX-4501", 120000.0, 30.0, true, 15.0, 5000.0);
                staff[count++] = new PermanentEmployee("102", "Priya Nair", "TAX-4502", 75000.0, 20.0, false, 10.0, 0.0);
                staff[count++] = new Contractor("201", "Rohan Verma", "TAX-8801", 160, 500.0, 10.0);
                staff[count++] = new Contractor("202", "Sneha Iyer", "TAX-8802", -10, 400.0, 10.0);
            } catch (InvalidTaxBracketException e) {
                System.out.println("Setup Error: " + e.getMessage());
            }

            try {
                new PermanentEmployee("103", "Test User", "INVALID-99", 50000.0, 15.0, false, 5.0, 0.0);
            } catch (InvalidTaxBracketException e) {
                System.out.println("Caught Expected Exception: " + e.getMessage());
            }

            System.out.println("Total Valid Employees Created: " + Employee.getEmployeeCount());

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
            System.out.println("Unexpected System Error: " + e.getMessage());
        } finally {
            System.out.println("\n=== Payroll Batch Processing Completed ===");
        }
    }
}
