package com.book.controller;

import com.book.common.R;
import com.book.dto.LoginDTO;
import com.book.dto.LoginResultDTO;
import com.book.service.UserService;
import org.springframework.web.bind.annotation.*;
import javax.annotation.Resource;

@RestController
@RequestMapping("/api")
public class AuthController {

    @Resource
    private UserService userService;

    @PostMapping("/login")
    public R<LoginResultDTO> login(@RequestBody LoginDTO dto) {
        String token = userService.login(dto.getUsername(), dto.getPassword());
        if (token == null) return R.fail("用户名或密码错误");
        String nickname = userService.getNickname(token);
        return R.ok(new LoginResultDTO(token, nickname));
    }

    @GetMapping("/user/info")
    public R<?> userInfo(@RequestHeader(value = "X-Token", required = false) String token) {
        if (token == null) return R.fail(401, "未登录");
        String nickname = userService.getNickname(token);
        if (nickname == null) return R.fail(401, "登录已过期");
        return R.ok(new LoginResultDTO(token, nickname));
    }
}
