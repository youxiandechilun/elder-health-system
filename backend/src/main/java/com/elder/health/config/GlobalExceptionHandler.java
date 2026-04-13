package com.elder.health.config;

import com.elder.health.util.R;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    private static final String DEBUG_LOG_PATH = "g:\\网页文件\\elder-health-system (7)\\debug-0477b1.log";

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public R<?> handleValidation(MethodArgumentNotValidException e) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + ": " + f.getDefaultMessage())
                .reduce((a, b) -> a + "; " + b).orElse("参数校验失败");
        return R.fail(400, msg);
    }

    @ExceptionHandler(BindException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public R<?> handleBind(BindException e) {
        return R.fail(400, "参数绑定失败");
    }

    @ExceptionHandler(AccessDeniedException.class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public R<?> handleAccess(AccessDeniedException e) {
        return R.fail(403, "无权限访问");
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public R<?> handleAll(Exception e) {
        // #region agent log
        String top = (e.getStackTrace() != null && e.getStackTrace().length > 0)
                ? e.getStackTrace()[0].toString() : "no-stack";
        Throwable cause = e.getCause();
        Throwable root = e;
        while (root.getCause() != null && root.getCause() != root) {
            root = root.getCause();
        }
        String line = "{\"sessionId\":\"0477b1\",\"id\":\"geh_" + System.currentTimeMillis()
                + "\",\"timestamp\":" + System.currentTimeMillis()
                + ",\"location\":\"GlobalExceptionHandler.java:46\",\"message\":\"unhandled exception\","
                + "\"data\":{\"exception\":\"" + safe(e.getClass().getName()) + "\",\"msg\":\"" + safe(e.getMessage())
                + "\",\"cause\":\"" + safe(cause == null ? "" : cause.getClass().getName())
                + "\",\"causeMsg\":\"" + safe(cause == null ? "" : String.valueOf(cause.getMessage()))
                + "\",\"rootCause\":\"" + safe(root.getClass().getName())
                + "\",\"rootCauseMsg\":\"" + safe(String.valueOf(root.getMessage()))
                + "\",\"top\":\"" + safe(top) + "\"},\"runId\":\"pre-fix\",\"hypothesisId\":\"H5\"}";
        try {
            Files.writeString(Path.of(DEBUG_LOG_PATH), line + System.lineSeparator(),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException ignored) {
        }
        // #endregion
        log.error("系统异常", e);
        return R.fail("服务器内部错误：" + e.getClass().getSimpleName() + " | "
                + (e.getMessage() != null ? e.getMessage() : "未知错误") + " | cause="
                + (cause == null ? "" : cause.getClass().getSimpleName()) + " | causeMsg="
                + (cause == null ? "" : String.valueOf(cause.getMessage())) + " | rootCause="
                + root.getClass().getSimpleName() + " | rootCauseMsg=" + String.valueOf(root.getMessage())
                + " | top=" + top);
    }

    private String safe(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
