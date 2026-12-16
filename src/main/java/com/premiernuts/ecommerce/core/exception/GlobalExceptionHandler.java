package com.premiernuts.ecommerce.core.exception;

import com.premiernuts.ecommerce.core.dto.ResponseData;
import com.premiernuts.ecommerce.core.utils.MessageHelper;
import com.premiernuts.ecommerce.core.utils.ResponseUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(PnException.class)
    public ResponseEntity<ResponseData<Object>> handlePnException(PnException e) {
        String code = e.getErrorCode();
        String msg = e.getErrorMessage();
        if (msg == null) {
            msg = MessageHelper.getMessage(code);
        }
        if (code != null && code.startsWith("401")) {
            return ResponseUtils.unauthorized(code, msg, null);
        }
        if (code != null && code.startsWith("403")) {
            return ResponseUtils.forbidden(code, msg);
        }
        if (code != null && code.startsWith("404")) {
            return ResponseUtils.notFound(code, msg);
        }
        if (code != null && code.startsWith("500")) {
            return ResponseUtils.internalError(code, msg);
        }
        return ResponseUtils.fail(code, msg);
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ResponseData<Object>> handleMaxUploadSize(MaxUploadSizeExceededException e) {
        log.warn("[EcommerceException] Upload size exceeded: {}", e.getMessage());
        return ResponseUtils.fail(
                ErrorCodes.VALIDATION.INVALID_FILE_FORMAT,
                "Kích thước file vượt quá giới hạn cho phép (tối đa 50MB)."
        );
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ResponseData<Object>> handleUnexpectedException(Exception e) {
        log.error("[EcommerceException] Unhandled error", e);
        return ResponseUtils.internalError(
                ErrorCodes.SYSTEM.INTERNAL_ERROR,
                MessageHelper.getMessage(ErrorCodes.SYSTEM.INTERNAL_ERROR)
        );
    }
}
