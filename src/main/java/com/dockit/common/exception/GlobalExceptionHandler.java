package com.dockit.common.exception;

import com.dockit.common.result.R;
import com.dockit.common.result.ResultCode;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.resource.NoResourceFoundException;

import java.io.IOException;
import java.util.stream.Collectors;

@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    private boolean isBrowserRequest(HttpServletRequest request) {
        String accept = request.getHeader("Accept");
        return accept != null && accept.contains("text/html");
    }

    private void writeJson(HttpServletResponse response, int status, String message) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write(String.format("{\"errcode\":%d,\"message\":\"%s\",\"ok\":false}", status, message));
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public ModelAndView handleNotFound(NoResourceFoundException ex, HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (isBrowserRequest(request)) {
            response.setStatus(HttpStatus.NOT_FOUND.value());
            return new ModelAndView("error/404");
        }
        writeJson(response, 404, "资源不存在");
        return null;
    }

    @ExceptionHandler(BusinessException.class)
    @ResponseBody
    public R<?> handleBusiness(BusinessException ex, HttpServletRequest request) {
        log.warn("[业务异常] uri={}, code={}, msg={}", request.getRequestURI(), ex.getCode(), ex.getMessage());
        return R.fail(ex.getCode(), ex.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ResponseBody
    public R<?> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));
        return R.fail(ResultCode.BAD_REQUEST.getCode(), message);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ResponseBody
    public R<?> handleConstraintViolation(ConstraintViolationException ex) {
        String message = ex.getConstraintViolations().stream()
                .map(ConstraintViolation::getMessage)
                .collect(Collectors.joining("; "));
        return R.fail(ResultCode.BAD_REQUEST.getCode(), message);
    }

    @ExceptionHandler(AuthenticationException.class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    @ResponseBody
    public R<?> handleAuthentication(AuthenticationException ex) {
        return R.unauthorized(ex.getMessage());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ModelAndView handleAccessDenied(AccessDeniedException ex, HttpServletRequest request, HttpServletResponse response) throws IOException {
        if (isBrowserRequest(request)) {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            return new ModelAndView("error/403");
        }
        writeJson(response, 403, "无权限访问");
        return null;
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    @ResponseBody
    public R<?> handleMaxUploadSize(MaxUploadSizeExceededException ex) {
        return R.fail(ResultCode.FILE_SIZE_EXCEEDED);
    }

    @ExceptionHandler(Exception.class)
    public ModelAndView handleException(Exception ex, HttpServletRequest request, HttpServletResponse response) throws IOException {
        log.error("[未知异常] uri={}", request.getRequestURI(), ex);
        if (isBrowserRequest(request)) {
            response.setStatus(HttpStatus.INTERNAL_SERVER_ERROR.value());
            return new ModelAndView("error/500");
        }
        writeJson(response, 500, "服务器内部错误，请联系管理员");
        return null;
    }
}