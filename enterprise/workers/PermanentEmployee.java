package enterprise.workers;

import enterprise.exceptions.InvalidTaxBracketException;
import enterprise.exceptions.PayrollCalculationException;

public class PermanentEmployee extends Employee {
    private double bonusPercentage;
    private double allowance;

    public PermanentEmployee(String idNumber, String name, String taxId, Double baseSalary,
                             double taxRate, boolean isExecutive, double bonusPercentage, double allowance)
            throws InvalidTaxBracketException {
        super(idNumber, name, taxId, baseSalary, taxRate, isExecutive);
        this.bonusPercentage = bonusPercentage;
        this.allowance = allowance;
    }

    @Override
    public double computePay() throws PayrollCalculationException {
        if (baseSalary == null || baseSalary <= 0) {
            throw new PayrollCalculationException("Base salary must be positive for permanent employee.");
        }
        double bonus = (allowance > 0)
                ? calculateBonus(bonusPercentage, allowance)
                : calculateBonus(bonusPercentage);
        return baseSalary + bonus;
    }
}
