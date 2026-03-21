package com.zxj.trade.client;

import com.zxj.common.core.contains.HttpConstants;
import com.zxj.common.core.domain.R;
import com.zxj.common.core.enums.ResultCode;
import com.zxj.common.security.exception.ServiceException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

/**
 * 调用 user-service：发布/上架前校验实名认证。
 */
@Component
@RequiredArgsConstructor
public class UserCertificationClient {

    private final RestTemplate restTemplate;

    @Value("${zxj.user.service.base-url:http://127.0.0.1:9202}")
    private String userServiceBaseUrl;

    public void assertCertified(String authorizationHeader) {
        String url = userServiceBaseUrl + "/inner/certification/validate";
        HttpHeaders headers = new HttpHeaders();
        headers.set(HttpConstants.AUTHENTICATION, authorizationHeader);
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        try {
            ResponseEntity<R<Boolean>> resp = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    entity,
                    new ParameterizedTypeReference<>() {
                    }
            );
            R<Boolean> body = resp.getBody();
            if (body == null || body.getCode() != ResultCode.SUCCESS.getCode()) {
                throw new ServiceException(ResultCode.FAILED_PARAMS_VALIDATE);
            }
            Boolean ok = body.getData();
            if (ok == null || !ok) {
                throw new ServiceException(ResultCode.FAILED_PARAMS_VALIDATE);
            }
        } catch (RestClientException e) {
            throw new ServiceException(ResultCode.ERROR);
        }
    }
}
