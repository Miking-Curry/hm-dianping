package com.hmdp.utils;


import com.hmdp.dto.UserDTO;
import com.hmdp.entity.User;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

//拦截器类(HandlerInterceptor 是 Spring MVC 框架提供的拦截器接口，主要用于在请求处理的前后添加自定义逻辑，比如身份验证、日志记录、性能监控等。)
public class LoginInterceptor implements HandlerInterceptor {


    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        //1.获取session
        HttpSession session = request.getSession();
        //2.获取session中的用户
        Object user = session.getAttribute("user");
        //3.判断用户是否存在
        if(user == null){
            //4.不存在，拦截,返回401状态码
            response.setStatus(401);
            return false;
        }
        //5.存在，转换成UserDTO保存用户信息到ThreadLocal'

        UserDTO userDTO = UserConvertor.toDTO((User) user);

        UserHolder.saveUser(userDTO);
        //6.放行
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        //移除用户
        UserHolder.removeUser();
    }
}
