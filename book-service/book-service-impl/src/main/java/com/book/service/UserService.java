package com.book.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.book.entity.SysUser;
import com.book.mapper.SysUserMapper;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import javax.annotation.Resource;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class UserService extends ServiceImpl<SysUserMapper, SysUser> {

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    public String login(String username, String password) {
        String md5Pwd = DigestUtils.md5DigestAsHex(password.getBytes(StandardCharsets.UTF_8));
        SysUser user = getOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username)
                .eq(SysUser::getPassword, md5Pwd));
        if (user == null) return null;
        String token = UUID.randomUUID().toString().replace("-", "");
        redisTemplate.opsForValue().set("token:" + token, user, 2, TimeUnit.HOURS);
        return token;
    }

    public SysUser getUserByToken(String token) {
        return (SysUser) redisTemplate.opsForValue().get("token:" + token);
    }

    public String getNickname(String token) {
        SysUser user = getUserByToken(token);
        return user != null ? user.getNickname() : null;
    }
}
