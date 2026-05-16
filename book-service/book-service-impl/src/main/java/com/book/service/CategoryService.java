package com.book.service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.book.entity.Category;
import com.book.mapper.CategoryMapper;
import com.book.utils.RedisKey;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class CategoryService extends ServiceImpl<CategoryMapper, Category> {

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    public List<Category> listAll() {
        List<Category> cached = (List<Category>) redisTemplate.opsForValue().get(RedisKey.CATEGORY_LIST);
        if (cached != null) return cached;

        List<Category> list = list();
        redisTemplate.opsForValue().set(RedisKey.CATEGORY_LIST, list, 1, TimeUnit.HOURS);
        return list;
    }

    public boolean add(String name, Long parentId) {
        Category c = new Category();
        c.setName(name);
        c.setParentId(parentId);
        c.setSort(0);
        redisTemplate.delete(RedisKey.CATEGORY_LIST);
        return save(c);
    }
}
