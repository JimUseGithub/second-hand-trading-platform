package com.zxj.trade.client;

import com.zxj.api.trade.client.UserCertificationValidateFeignClient;
import com.zxj.common.core.domain.R;
import com.zxj.common.core.enums.ResultCode;
import com.zxj.common.security.exception.ServiceException;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/**
 * 调用 user-service：发布/上架前校验实名认证。
 * <p>
 * 通过 Nacos + OpenFeign 访问；对「未实名 / 审核未通过」统一映射为对前端友好的业务码，不传递 Feign 原始异常与第三方细节。
 * </p>
 */
@Component
@RequiredArgsConstructor
public class UserCertificationClient {

    private final UserCertificationValidateFeignClient certificationValidateFeignClient;

    public void assertCertified(String authorizationHeader) {
        final R<Void> body;
        try {
            body = certificationValidateFeignClient.validate(authorizationHeader);
        } catch (FeignException e) {
            // 不把 HTTP 状态、响应体、堆栈透出给上层 API
            throw new ServiceException(ResultCode.ERROR);
        }

        if (body == null) {
            throw new ServiceException(ResultCode.ERROR);
        }

        int code = body.getCode();
        if (code == ResultCode.SUCCESS.getCode()) {
            return;
        }

        if (code == ResultCode.FAILED_USER_NOT_CERTIFIED.getCode()
                || code == ResultCode.FAILED_USER_CERTIFICATION_REJECTED.getCode()) {
            throw new ServiceException(ResultCode.FAILED_USER_CERTIFICATION_BLOCKED);
        }

        ResultCode known = ResultCode.fromCodeOrNull(code);
        if (known != null) {
            throw new ServiceException(known);
        }
        throw new ServiceException(ResultCode.ERROR);
    }
}
