package com.duous.api.global.error;

import java.util.List;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

	private static final String CODE_PROPERTY = "code";
	private static final String ERRORS_PROPERTY = "errors";

	@ExceptionHandler(BusinessException.class)
	public ProblemDetail handleBusinessException(BusinessException e) {
		return toProblemDetail(e.getErrorCode());
	}

	// 다시 던져야 Security 필터가 401·403으로 응답한다. 아래 Exception 핸들러에 잡히면 500이 된다.
	@ExceptionHandler({AccessDeniedException.class, AuthenticationException.class})
	public void rethrowSecurityException(RuntimeException e) {
		throw e;
	}

	@ExceptionHandler(Exception.class)
	public ProblemDetail handleUnexpectedException(Exception e) {
		log.error("Unexpected exception", e);
		return toProblemDetail(ErrorCode.INTERNAL_ERROR);
	}

	@Override
	protected ResponseEntity<Object> handleMethodArgumentNotValid(
			MethodArgumentNotValidException e, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
		ProblemDetail problem = toProblemDetail(ErrorCode.INVALID_INPUT);
		List<FieldError> errors = e.getBindingResult().getFieldErrors().stream()
				.map(error -> new FieldError(error.getField(), error.getDefaultMessage()))
				.toList();
		problem.setProperty(ERRORS_PROPERTY, errors);
		return handleExceptionInternal(e, problem, headers, status, request);
	}

	private ProblemDetail toProblemDetail(ErrorCode errorCode) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(errorCode.getStatus(), errorCode.getMessage());
		problem.setProperty(CODE_PROPERTY, errorCode.name());
		return problem;
	}

	private record FieldError(String field, String message) {
	}
}
