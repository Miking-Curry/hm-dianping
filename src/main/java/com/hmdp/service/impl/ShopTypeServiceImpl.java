package com.hmdp.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSONUtil;
import com.hmdp.dto.Result;
import com.hmdp.entity.ShopType;
import com.hmdp.mapper.ShopTypeMapper;
import com.hmdp.service.IShopTypeService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hmdp.utils.CacheClient;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;

import java.util.List;

import static com.hmdp.utils.RedisConstants.CACHE_SHOP_TYPE_KEY;
import static com.hmdp.utils.RedisConstants.CACHE_SHOP_TYPE_TTL;

/**
 * <p>
 *  服务实现类
 * </p>
 *
* @author mike curry
 * @since 2024-12-22
 */
@Service
public class ShopTypeServiceImpl extends ServiceImpl<ShopTypeMapper, ShopType> implements IShopTypeService {

    @Resource
    private StringRedisTemplate stringRedisTemplate;

    /**
     * 将商品展示信息添加到redis中去
     * @return
     */
    @Override
    public Result show() throws InterruptedException {
        //1.从redis查询缓存
        String key = CACHE_SHOP_TYPE_KEY;
        String jsonStr = stringRedisTemplate.opsForValue().get(key);
        //2.判断是否存在
        if (StrUtil.isNotBlank(jsonStr)) {
            //3.存在，直接返回
            List<ShopType> typeList = JSONUtil.toList(jsonStr, ShopType.class);
            return Result.ok(typeList);
        }
        //4.不存在，根据id查询数据库
        List<ShopType> typeList = query().
                orderByAsc("sort").
                list();
        //5.不存在，返回错误
        if (typeList == null){
            return Result.fail("商品类型不存在！");
        }
        //6.存在，写入redis
        stringRedisTemplate.opsForValue().set(
                key,
                JSONUtil.toJsonStr(typeList),
                CACHE_SHOP_TYPE_TTL,
                java.util.concurrent.TimeUnit.MINUTES
                );
        //7.返回
        return Result.ok(typeList);
    }
}
