package enterprise.workers;

import enterprise.exceptions.InvalidTaxBracketException;
import enterprise.exceptions.PayrollCalculationException;

public class Contractor extends Employee {
    private int hoursWorked;
    private double hourlyRate;

    public Contractor(String idNumber, String name, String taxId, int hoursWorked,
                      double hourlyRate, double taxRate)
            throws InvalidTaxBracketException {
        super(idNumber, name, taxId, hoursWorked * hourlyRate, taxRate, false);
        this.hoursWorked = hoursWorked;
        this.hourlyRate = hourlyRate;
    }

    @Override
    public double computePay() throws PayrollCalculationException {
        if (hoursWorked < 0 || hourlyRate <= 0) {
            throw new PayrollCalculationException("Invalid hours or hourly rate for contractor.");
        }
        return baseSalary;
    }
}
