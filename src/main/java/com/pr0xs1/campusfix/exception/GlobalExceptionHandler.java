package com.pr0xs1.campusfix.exception;

import com.pr0xs1.campusfix.pojo.Result;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(BusinessException.class)
    public Result handleBusinessException(BusinessException e) {
        return Result.error(e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public Result handleException(Exception e) {
        e.printStackTrace();
        return Result.error("服务器异常，请联系管理员");
    }
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public Result handleMissingParam(MissingServletRequestParameterException e) {
        return Result.error("缺少必要参数：" + e.getParameterName());
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public Result handleMethod(HttpRequestMethodNotSupportedException e) {
        return Result.error("请求方法不支持：" + e.getMethod());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public Result handleTypeMismatch(MethodArgumentTypeMismatchException e) {
        return Result.error("参数「" + e.getName() + "」格式不正确");
    }

    /**
     * 参数对象（如 BuildingQueryParam）绑定失败时抛的是 BindException，
     * 不是上面的 MethodArgumentTypeMismatchException，两者都要接
     */
    @ExceptionHandler(BindException.class)
    public Result handleBind(BindException e) {
        FieldError fieldError = e.getFieldError();
        String field = (fieldError == null) ? "" : fieldError.getField();
        return Result.error("参数「" + field + "」格式不正确");
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public Result handleUnreadable(HttpMessageNotReadableException e) {
        return Result.error("请求体格式错误，请检查 JSON");
    }

    /**
     * 文件超过容器上限（spring.servlet.multipart.max-file-size，当前 10MB）时，
     * multipart 解析阶段就抛异常了，根本进不到 FileController 的 5MB 校验，
     * 不单独接的话会落到下面的 Exception 兜底，返回「服务器异常」
     */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public Result handleMaxUpload(MaxUploadSizeExceededException e) {
        return Result.error("上传文件过大，单个文件不能超过 10MB");
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public Result handleNotFound(NoResourceFoundException e) {
        return Result.error("接口不存在：" + e.getResourcePath());
    }



}
