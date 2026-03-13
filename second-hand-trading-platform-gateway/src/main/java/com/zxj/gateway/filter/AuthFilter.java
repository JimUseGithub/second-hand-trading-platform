package com.zxj.gateway.filter;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson2.JSON;
import com.zxj.common.core.contains.CacheConstants;
import com.zxj.common.core.contains.HttpConstants;
import com.zxj.common.core.domain.R;
import com.zxj.common.core.domain.cache.LoginUserCache;
import com.zxj.common.core.enums.ResultCode;
import com.zxj.common.core.enums.UserIdentity;
import com.zxj.common.core.utils.JwtUtils;
import com.zxj.common.redis.service.RedisService;
import com.zxj.gateway.properties.IgnoreWhiteProperties;
import io.jsonwebtoken.Claims;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.context.config.annotation.RefreshScope;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.util.CollectionUtils;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.util.List;

/**
 * 定义全局拦截器, 实现网关鉴权
 *
 */
@Slf4j
@Component
@RequiredArgsConstructor
@RefreshScope
@Data
public class AuthFilter implements GlobalFilter, Ordered {

    // 排除过滤的 uri 白名单地址，在nacos自行添加
    private final IgnoreWhiteProperties ignoreWhite;

    @Value("${zxj.jwt.token.secret}")
    private String secret;

    private final RedisService redisService;


    /**
     * 全局拦截器, 核心逻辑
     */
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        //获取请求对象
        ServerHttpRequest request = exchange.getRequest();

        // 1. 白名单检验
        // 请求的接口地址 登录接口是否需要进行身份认证？ 否
        String url = request.getURI().getPath();
        // 跳过不需要验证的路径  接口白名单中的所有接口均不需要进行身份的认证
        if (matches(url, ignoreWhite.getWhites())) {
            // 判断如果当前的接口在白名单中则不需要进行身份认证  ignoreWhite.getWhites(): 拿到nacos上配置的接口地址的白名单
            // 放行
            log.debug("[白名单接口] {}, 放行", url);

            try {
                // 判断是否是登录接口, 如果是, 判断是否要删除缓存
                if (url.contains(HttpConstants.LOGIN_URL)) {
                    String token = this.getToken(request);
                    if (StrUtil.isNotEmpty(token)) {
                        // 登录了, 但是又重新登录, 删除缓存
                        Claims claims = JwtUtils.parseToken(token, secret);
                        if (claims != null) {
                            String userKey = JwtUtils.getUserKey(claims);
                            redisService.deleteObject(this.getCacheTokenKey(userKey));
                        }
                    }
                }
            } catch (Exception ignored) {
            }
            return chain.filter(exchange);
        }

        // 2. 令牌校验
        //执行到这  说明接口不再白名单中  接着进行身份认证逻辑   通过token进行身份认证  首先要把token获取出来
        //从http请求头中获取token
        String token = this.getToken(request);
        // 2.1 token为空
        if (StrUtil.isEmpty(token)) {
            //spring cloud gateway 基于webflux
            // 不能使用, 网关是基于webflux的, 不会被springMvc的异常处理机制捕获
            //throw new RuntimeException("令牌不能为空");
            return unauthorizedResponse(exchange, "令牌不能为空");
        }
        // 2.2 token不为空, 获取token中的信息
        Claims claims;
        try {
            //获取令牌中信息  解析payload中信息  存储着用户唯一标识信息
            claims = JwtUtils.parseToken(token, secret);
            if (claims == null) {
                return unauthorizedResponse(exchange, "令牌已过期或验证不正确！");
            }
        } catch (Exception e) {
            return unauthorizedResponse(exchange, "令牌已过期或验证不正确！");
        }

        // 2.3 走到这里, 说明 token 解析成功, 校验用户信息
        /*
            // 构建 jwt 时的payload
            Map<String, Object> claims = new HashMap<>();
            String userKey = UUID.fastUUID().toString();
            claims.put(JwtConstants.LOGIN_USER_ID, userId);
            claims.put(JwtConstants.LOGIN_USER_KEY, userKey);
         */
        // 2.3.1 判断 redis 中是否存在对应的 token, 判断登录状态是否过期
        String userKey = JwtUtils.getUserKey(claims);  //获取jwt中的key
        boolean isLogin = redisService.hasKey(this.getCacheTokenKey(userKey));
        if (!isLogin) {
            return unauthorizedResponse(exchange, "登录状态已过期");
        }
        // 2.3.2 判断jwt中的信息是否完整
        String userId = JwtUtils.getUserId(claims);
        if (StrUtil.isEmpty(userId)) {
            return unauthorizedResponse(exchange, "令牌验证失败");
        }

        // 2.4 token 是正确的 并且没有过期
        // 判断redis存储  关于用户身份认证的信息是否是对的
        // 判断当前请求 请求的是C端功能（只有C端用户可以请求）  还是B端功能  （只有管路员可以请求）
        LoginUserCache user = this.getLoginUserCache(userKey);
        if (url.contains(HttpConstants.SYSTEM_URL_PREFIX)
                && !UserIdentity.ADMIN.getValue().equals(user.getIdentity())) {
            // 如果请求的是B端功能  并且当前用户不是管理员用户  则返回未授权
            return unauthorizedResponse(exchange, "令牌验证失败");
        }
        if (url.contains(HttpConstants.FRIEND_URL_PREFIX)
                && !UserIdentity.ORDINARY.getValue().equals(user.getIdentity())) {
            // 如果请求的是C端功能  并且当前用户不是普通用户  则返回未授权
            return unauthorizedResponse(exchange, "令牌验证失败");
        }

        // 3. 发行
        return chain.filter(exchange);
    }

    /**
     * 查找指定url是否匹配指定匹配规则链表中的任意一个字符串
     *
     * @param url         指定url
     * @param patternList 需要检查的匹配规则链表
     * @return 是否匹配
     */
    private boolean matches(String url, List<String> patternList) {
        if (StrUtil.isEmpty(url) || CollectionUtils.isEmpty(patternList)) {
            return false;
        }
        //接口地址如果和白名单中其中一个地址匹配就返回true。 如果便利完白名单中所有的地址都没有匹配的返回false
        for (String pattern : patternList) {
            if (isMatch(pattern, url)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 判断url是否与规则匹配
     * 匹配规则中：
     * pattern 中可以写一些特殊字符
     * ? 表示单个任意字符;
     * * 表示一层路径内的任意字符串，不可跨层级;
     * ** 表示任意层路径;
     *
     * @param pattern 匹配规则
     * @param url     需要匹配的url
     * @return 是否匹配
     */
    private boolean isMatch(String pattern, String url) {
        AntPathMatcher matcher = new AntPathMatcher();
        return matcher.match(pattern, url);
    }

    /**
     * 获取缓存key
     */
    private String getCacheTokenKey(String token) {
        return CacheConstants.LOGIN_TOKEN_KEY + token;
    }

    /**
     * 从请求头中获取请求token
     */
    private String getToken(ServerHttpRequest request) {
        String token = request.getHeaders().getFirst(HttpConstants.AUTHENTICATION);
        // 如果前端设置了令牌前缀，则裁剪掉前缀
        if (StrUtil.isNotEmpty(token) && token.startsWith(HttpConstants.PREFIX)) {
            token = token.replaceFirst(HttpConstants.PREFIX, StrUtil.EMPTY);
        }
        return token;
    }

    /**
     * 依据用户key获取登录用户缓存
     * @param userKey 用户key
     * @return 登录用户缓存对象
     */
    private LoginUserCache getLoginUserCache(String userKey) {
        String cacheTokenKey = this.getCacheTokenKey(userKey);
        return redisService.getCacheObject(cacheTokenKey, LoginUserCache.class);
    }

    private Mono<Void> unauthorizedResponse(ServerWebExchange exchange, String msg) {
        log.error("[鉴权异常处理]请求路径:{}", exchange.getRequest().getPath());
        return this.webFluxResponseWriter(exchange.getResponse(), msg, ResultCode.FAILED_UNAUTHORIZED.getCode());
    }

    //拼装webflux模型响应
    private Mono<Void> webFluxResponseWriter(ServerHttpResponse response, String msg, int code) {
        // 设置响应状态码
        response.setStatusCode(HttpStatus.OK);
        // 设置headers - 响应类型
        response.getHeaders().add(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE);
        // 设置响应体
        R<?> result = R.fail(code, msg);
        DataBuffer dataBuffer = response.bufferFactory().wrap(JSON.toJSONString(result).getBytes());
        // 响应输出
        return response.writeWith(Mono.just(dataBuffer));
    }

    @Override
    public int getOrder() {
        return -200;  //值越小 过滤器就越先被执行
    }

    public static void main(String[] args) {
        //AuthFilter authFilter = new AuthFilter();
        //String pattern = "/sys/bc";
        //System.out.println(authFilter.isMatch(pattern, "/sys/bc"));   //true
        //System.out.println(authFilter.isMatch(pattern,"/sys/abc"));   //false

//        测试 ?  表示单个任意字符;
//        String pattern = "/sys/?bc";
//        System.out.println(authFilter.isMatch(pattern,"/sys/abc"));   //true
//
//        System.out.println(authFilter.isMatch(pattern,"/sys/cbc"));   //true
//
//        System.out.println(authFilter.isMatch(pattern,"/sys/acbc"));  //false
//
//
//        System.out.println(authFilter.isMatch(pattern,"/sdsa/abc"));   //false
//        System.out.println(authFilter.isMatch(pattern,"/sys/abcw"));   //false

//        测试*  表示一层路径内的任意字符串，不可跨层级;  一个 / 就是一个层级
//        String pattern = "/sys/*/bc";
//        System.out.println(authFilter.isMatch(pattern,"/sys/a/bc"));   //true
//
//        System.out.println(authFilter.isMatch(pattern,"/sys/sdasdsadsad/bc"));  //true
//
//
//        System.out.println(authFilter.isMatch(pattern,"/sys/a/b/bc"));   //false
//
//
//        System.out.println(authFilter.isMatch(pattern,"/b/bc"));   //false
//
//
//        System.out.println(authFilter.isMatch(pattern,"/sys/a"));  //false

//        测试**  表示任意层路径;
//        String pattern = "/sys/**/bc";
//        System.out.println(authFilter.isMatch(pattern, "/sys/a/bc"));  //true
//        System.out.println(authFilter.isMatch(pattern, "/sys/sdasdsadsad/bc"));  //true
//        System.out.println(authFilter.isMatch(pattern, "/sys/a/b/bc"));  //true
//        System.out.println(authFilter.isMatch(pattern, "/sys/a/b/s/23/432/fdsf///bc")); //true
//
//        System.out.println(authFilter.isMatch(pattern, "/a/b/s/23/432/fdsf///bc"));   //false
//        System.out.println(authFilter.isMatch(pattern, "/sys/a/b/s/23/432/fdsf///")); //false
    }
}
