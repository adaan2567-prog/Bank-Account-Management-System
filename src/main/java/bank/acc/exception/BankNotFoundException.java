package bank.acc.exception;

public class BankNotFoundException extends RuntimeException{

	public BankNotFoundException(String message) {
		super(message);
	}
}
