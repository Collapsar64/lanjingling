package org.example.springboot.utils;

import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.ObjectUtil;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import org.example.springboot.common.Constants;
import org.example.springboot.common.enums.RoleEnum;
import org.example.springboot.entity.Account;
import org.example.springboot.service.AdminService;
import org.example.springboot.service.EmployerService;
import org.example.springboot.service.SeekerService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;


import java.util.Date;

/**
 * Token工具类
 */
@Component
public class TokenUtils {

    private static final Logger log = LoggerFactory.getLogger(TokenUtils.class);

    private static AdminService staticAdminService;
    private static SeekerService staticSeekerService;
    private static EmployerService staticEmployerService;
    @Resource
    AdminService adminService;
    @Resource
    SeekerService seekerService;
    @Resource
    EmployerService employerService;
    @PostConstruct
    public void setUserService() {
        staticAdminService = adminService;
        staticSeekerService = seekerService;
        staticEmployerService = employerService;
    }

    /**
     * 生成token
     */
    public static String createToken(String data, String sign) {
        return JWT.create().withAudience(data) // 将 userId-role 保存到 token 里面,作为载荷
                .withExpiresAt(DateUtil.offsetHour(new Date(), 2)) // 2小时后token过期
                .sign(Algorithm.HMAC256(sign)); // 以 password 作为 token 的密钥
    }
    /**
     * 获取当前登录的用户角色
     */
    public static RoleEnum getCurrentRole() {
        try {
            HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
            String token = request.getHeader(Constants.TOKEN);
            if (ObjectUtil.isNotEmpty(token)) {
                String userRole = JWT.decode(token).getAudience().get(0);
                String userId = userRole.split("-")[0];  // 获取用户id
                String role = userRole.split("-")[1];    // 获取角色
                return RoleEnum.valueOf(role);
            }
        } catch (Exception e) {
            log.error("获取当前用户信息出错", e);
        }
        return null;  // 返回空的Role
    }

    /**
     * 获取当前登录的用户信息
     */
    public static Account getCurrentAccount() {
        try {
            HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest();
            String token = request.getHeader(Constants.TOKEN);
            if (ObjectUtil.isNotEmpty(token)) {
                String userRole = JWT.decode(token).getAudience().get(0);
                String userId = userRole.split("-")[0];  // 获取用户id
                String role = userRole.split("-")[1];    // 获取角色
                if (RoleEnum.ADMIN.name().equals(role)) {
                    return staticAdminService.getByAdminId(Integer.valueOf(userId));
                }else if (RoleEnum.SEEKER.name().equals(role)) {
                    return staticSeekerService.getBySeekerId(Integer.valueOf(userId));
                } else if(RoleEnum.EMPLOYER.name().equals(role)){
                    return staticEmployerService.getByEmployerId(Integer.valueOf(userId));
                }
            }
        } catch (Exception e) {
            log.error("获取当前用户信息出错", e);
        }
        return new Account();  // 返回空的账号对象
    }



}

