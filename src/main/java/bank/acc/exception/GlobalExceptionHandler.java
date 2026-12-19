package bank.acc.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import bank.acc.dto.ResponseStructure;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

	@ExceptionHandler(InvalidContactException.class)
	public ResponseEntity<ResponseStructure<String>> handleICE(InvalidContactException exception) {
		ResponseStructure<String> res = new ResponseStructure<>();
		res.setStatusCode(HttpStatus.NOT_ACCEPTABLE.value());
		res.setMessage(exception.getMessage());
		res.setData("failed");
		return new ResponseEntity<ResponseStructure<String>>(res, HttpStatus.NOT_ACCEPTABLE);
	}

	@ExceptionHandler(InvalidPincodeException.class)
	public ResponseEntity<ResponseStructure<String>> handleIPE(InvalidPincodeException excpetion) {
		ResponseStructure<String> res = new ResponseStructure<String>();
		res.setStatusCode(HttpStatus.NOT_ACCEPTABLE.value());
		res.setMessage(excpetion.getMessage());
		res.setData("failed");
		return new ResponseEntity<ResponseStructure<String>>(res, HttpStatus.NOT_ACCEPTABLE);
	}

	@ExceptionHandler(DuplicateException.class)
	public ResponseEntity<ResponseStructure<String>> handleDE(DuplicateException exception) {
		ResponseStructure<String> res = new ResponseStructure<String>();
		res.setStatusCode(HttpStatus.NOT_ACCEPTABLE.value());
		res.setMessage(exception.getMessage());
		res.setData("failed");
		return new ResponseEntity<ResponseStructure<String>>(res, HttpStatus.NOT_ACCEPTABLE);
	}

	@ExceptionHandler(BankNotFoundException.class)
	public ResponseEntity<ResponseStructure<String>> handleBNFE(BankNotFoundException exception) {
		ResponseStructure<String> res = new ResponseStructure<String>();
		res.setStatusCode(HttpStatus.NOT_FOUND.value());
		res.setMessage(exception.getMessage());
		res.setData("failed");
		return new ResponseEntity<ResponseStructure<String>>(res, HttpStatus.NOT_FOUND);
	}

	@ExceptionHandler(NoAccountFoundException.class)
	public ResponseEntity<ResponseStructure<String>> handleNAFE(NoAccountFoundException exception) {
		ResponseStructure<String> res = new ResponseStructure<String>();
		res.setStatusCode(HttpStatus.NOT_FOUND.value());
		res.setMessage(exception.getMessage());
		res.setData("failed");
		return new ResponseEntity<ResponseStructure<String>>(res, HttpStatus.NOT_FOUND);
	}

	@ExceptionHandler(AddressNotFoundException.class)
	public ResponseEntity<ResponseStructure<String>> handleANFE(AddressNotFoundException exception) {
		ResponseStructure<String> res = new ResponseStructure<String>();
		res.setStatusCode(HttpStatus.NOT_FOUND.value());
		res.setMessage(exception.getMessage());
		res.setData("failed");
		return new ResponseEntity<ResponseStructure<String>>(res, HttpStatus.NOT_FOUND);
	}

	@ExceptionHandler(InvalidInputException.class)
	public ResponseEntity<ResponseStructure<String>> handleIIE(InvalidInputException exception) {
		ResponseStructure<String> res = new ResponseStructure<String>();
		res.setStatusCode(HttpStatus.NOT_ACCEPTABLE.value());
		res.setMessage(exception.getMessage());
		res.setData("failed");
		return new ResponseEntity<ResponseStructure<String>>(res, HttpStatus.NOT_ACCEPTABLE);
	}

	@ExceptionHandler(NoRecordAvailableException.class)
	public ResponseEntity<ResponseStructure<String>> handleNRFE(NoRecordAvailableException exception) {
		ResponseStructure<String> res = new ResponseStructure<String>();
		res.setStatusCode(HttpStatus.NOT_FOUND.value());
		res.setMessage(exception.getMessage());
		res.setData("failed");
		return new ResponseEntity<ResponseStructure<String>>(res, HttpStatus.NOT_FOUND);
	}

	@ExceptionHandler(InsufficientBalanceException.class)
	public ResponseEntity<ResponseStructure<String>> handleIBE(InsufficientBalanceException exception) {
		ResponseStructure<String> res = new ResponseStructure<String>();
		res.setStatusCode(HttpStatus.NOT_ACCEPTABLE.value());
		res.setMessage(exception.getMessage());
		res.setData("failed");
		return new ResponseEntity<ResponseStructure<String>>(res, HttpStatus.NOT_ACCEPTABLE);
	}

	@ExceptionHandler(InvalidAmountException.class)
	public ResponseEntity<ResponseStructure<String>> handleIAE(InvalidAmountException exception) {
		ResponseStructure<String> res = new ResponseStructure<String>();
		res.setStatusCode(HttpStatus.NOT_ACCEPTABLE.value());
		res.setMessage(exception.getMessage());
		res.setData("failed");
		return new ResponseEntity<ResponseStructure<String>>(res, HttpStatus.NOT_ACCEPTABLE);
	}

	@ExceptionHandler(MinimumBalanceException.class)
	public ResponseEntity<ResponseStructure<String>> handleMBE(MinimumBalanceException excpetion) {
		ResponseStructure<String> res = new ResponseStructure<String>();
		res.setStatusCode(HttpStatus.NOT_ACCEPTABLE.value());
		res.setMessage(excpetion.getMessage());
		res.setData("failed");
		return new ResponseEntity<ResponseStructure<String>>(res, HttpStatus.NOT_ACCEPTABLE);
	}

	@ExceptionHandler(PropertyReferenceException.class)
	public ResponseEntity<ResponseStructure<String>> handlePRE(PropertyReferenceException exception) {
		ResponseStructure<String> res = new ResponseStructure<String>();
		res.setStatusCode(HttpStatus.NOT_ACCEPTABLE.value());
		res.setMessage("Invalid sort field: " + exception.getPropertyName());
		res.setData("failed");
		return new ResponseEntity<ResponseStructure<String>>(res, HttpStatus.NOT_ACCEPTABLE);
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<ResponseStructure<String>> handleIAEx(IllegalArgumentException exception) {
		ResponseStructure<String> res = new ResponseStructure<String>();
		res.setStatusCode(HttpStatus.NOT_ACCEPTABLE.value());
		res.setMessage(exception.getMessage());
		res.setData("failed");
		return new ResponseEntity<ResponseStructure<String>>(res, HttpStatus.NOT_ACCEPTABLE);
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<ResponseStructure<String>> handleDIVE(DataIntegrityViolationException exception) {
		ResponseStructure<String> res = new ResponseStructure<String>();
		res.setStatusCode(HttpStatus.CONFLICT.value());
		res.setMessage("Database constraint violation: duplicate or referenced record");
		res.setData("failed");
		return new ResponseEntity<ResponseStructure<String>>(res, HttpStatus.CONFLICT);
	}

}
