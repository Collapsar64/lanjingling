package org.example.springboot.common.config;

import cn.hutool.core.util.ObjectUtil;
import com.auth0.jwt.JWT;
import com.auth0.jwt.JWTVerifier;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;

import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.example.springboot.common.Constants;
import org.example.springboot.common.enums.ResultCodeEnum;
import org.example.springboot.common.enums.RoleEnum;
import org.example.springboot.entity.Account;
import org.example.springboot.entity.Seeker;
import org.example.springboot.exception.CustomException;
import org.example.springboot.service.AdminService;
import org.example.springboot.service.EmployerService;
import org.example.springboot.service.SeekerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * jwt拦截器
 */
@Component
public class JwtInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(JwtInterceptor.class);

    @Resource
    private AdminService adminService;
    @Resource
    private SeekerService seekerService;
    @Resource
    private EmployerService employerService;
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // 1. 从http请求的header中获取token
        String token = request.getHeader(Constants.TOKEN);
        if (ObjectUtil.isEmpty(token)) {
            // 如果没拿到，从参数里再拿一次
            token = request.getParameter(Constants.TOKEN);
        }
        // 2. 开始执行认证
        if (ObjectUtil.isEmpty(token)) {
            throw new CustomException(ResultCodeEnum.TOKEN_INVALID_ERROR);
        }
        Account account = null;
        try {
            // 解析token获取存储的数据
            String accountRole = JWT.decode(token).getAudience().get(0);
            String accountId = accountRole.split("-")[0];
            String role = accountRole.split("-")[1];
            if (RoleEnum.ADMIN.name().equals(role)) {
                account = adminService.getByAdminId(Integer.valueOf(accountId));
            } else if (RoleEnum.SEEKER.name().equals(role)) {
                account = seekerService.getBySeekerId(Integer.valueOf(accountId));
            } else if (RoleEnum.EMPLOYER.name().equals(role)) {
                account = employerService.getByEmployerId(Integer.valueOf(accountId));
            }
        } catch (Exception e) {
            throw new CustomException(ResultCodeEnum.TOKEN_CHECK_ERROR);
        }
        if (ObjectUtil.isNull(account)) {
            throw new CustomException(ResultCodeEnum.USER_NOT_EXIST_ERROR);
        }
        try {
            // 用户密码加签验证 token
            JWTVerifier jwtVerifier = JWT.require(Algorithm.HMAC256(account.getPassword())).build();
            jwtVerifier.verify(token); // 验证token
        } catch (JWTVerificationException e) {
            throw new CustomException(ResultCodeEnum.TOKEN_CHECK_ERROR);
        }
        return true;
    }
}