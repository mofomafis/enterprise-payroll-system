package enterprise.workers;

import enterprise.exceptions.InvalidTaxBracketException;
import enterprise.exceptions.PayrollCalculationException;
import enterprise.payroll.Payable;

public abstract class Employee implements Payable, Runnable {
    public static final String COMPANY_PREFIX = "ENT-";
    private static int employeeCount = 0;

    protected String empId;
    protected String name;
    protected String taxId;
    protected Double baseSalary;
    protected double taxRate;
    protected boolean isExecutive;

    protected static StringBuffer payrollLog = new StringBuffer();

    public Employee(String idNumber, String name, String taxId, Double baseSalary, double taxRate, boolean isExecutive)
            throws InvalidTaxBracketException {
        if (!validateTaxId(taxId)) {
            throw new InvalidTaxBracketException("Invalid Tax ID format for " + name + ": " + taxId);
        }
        if (taxRate < 0 || taxRate > 50) {
            throw new InvalidTaxBracketException("Tax rate out of valid bracket (0-50%) for " + name);
        }

        employeeCount++;
        this.empId = COMPANY_PREFIX + idNumber;
        this.name = name;
        this.taxId = taxId;
        this.baseSalary = baseSalary;
        this.taxRate = taxRate;
        this.isExecutive = isExecutive;
    }

    public boolean validateTaxId(String taxId) {
        if (taxId == null || !taxId.startsWith("TAX-")) {
            return false;
        }
        String[] parts = taxId.split("-");
        if (parts.length != 2) {
            return false;
        }
        try {
            int code = Integer.parseInt(parts[1]);
            return code > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public double calculateBonus(double percentage) {
        return baseSalary * (percentage / 100.0);
    }

    public double calculateBonus(double percentage, double fixedAllowance) {
        return (baseSalary * (percentage / 100.0)) + fixedAllowance;
    }

    public static int getEmployeeCount() {
        return employeeCount;
    }

    public static String getPayrollLog() {
        return payrollLog.toString();
    }

    public boolean isExecutive() {
        return isExecutive;
    }

    public String getEmpId() {
        return empId;
    }

    public abstract double computePay() throws PayrollCalculationException;

    @Override
    public void run() {
        try {
            Double grossPay = computePay();
            Double taxDeduction = grossPay * (taxRate / 100.0);
            Double netPay = grossPay - taxDeduction;

            synchronized (payrollLog) {
                payrollLog.append("[Thread: ").append(Thread.currentThread().getName())
                          .append(" | Priority: ").append(Thread.currentThread().getPriority()).append("] ")
                          .append(empId).append(" (").append(name).append(") -> ")
                          .append("Gross: ").append(String.format("%.2f", grossPay))
                          .append(", Tax (").append(taxRate).append("%): ").append(String.format("%.2f", taxDeduction))
                          .append(", Net Pay: ").append(String.format("%.2f", netPay))
                          .append("\n");
            }
        } catch (PayrollCalculationException e) {
            synchronized (payrollLog) {
                payrollLog.append("[ERROR] ").append(empId).append(" (").append(name).append("): ")
                          .append(e.getMessage()).append("\n");
            }
        }
    }
}
