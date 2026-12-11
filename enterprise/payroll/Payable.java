package enterprise.payroll;

import enterprise.exceptions.PayrollCalculationException;

public interface Payable {
    double computePay() throws PayrollCalculationException;
}
