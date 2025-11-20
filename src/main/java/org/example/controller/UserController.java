package org.example.controller;

import org.example.pojo.Result;
import org.example.pojo.User;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;


@RestController
@RequestMapping("/user")
public class UserController {

    /**
     * 用户登录
     * @param user
     * @param httpSession
     * @return
     */
    @PostMapping("/login")
    public Result login(@RequestBody User user, HttpSession httpSession){
        Result result = new Result();

        if (user != null & "123".equals(user.getPassword())){
            result.setFlag(true);
            // 将用户存储到session对象中
            httpSession.setAttribute("user", user.getUsername());
        } else {
            // 用户为空
            result.setFlag(false);
            result.setMessage("登录失败");
        }

        return result;

    }

    /**
     * 获取用户名
     * @param session
     * @return
     */
    @GetMapping("/getUsername")
    public String getUserName(HttpSession session){
        String userName = (String) session.getAttribute("user");
        return userName;
    }

}
