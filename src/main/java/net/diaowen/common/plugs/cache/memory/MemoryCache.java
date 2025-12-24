package net.diaowen.common.plugs.cache.memory;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 内存缓存实现，用于替代Redis
 * 支持过期时间，但重启后数据会丢失
 */
public class MemoryCache {
    
    /**
     * 存储缓存数据
     */
    private final Map<String, CacheItem> cache = new ConcurrentHashMap<>();
    
    /**
     * 缓存项，包含值和过期时间
     */
    private static class CacheItem {
        private final Object value;
        private final long expireTime; // 过期时间戳，-1表示永不过期
        
        public CacheItem(Object value, long expireTime) {
            this.value = value;
            this.expireTime = expireTime;
        }
        
        public boolean isExpired() {
            if (expireTime == -1) {
                return false;
            }
            return System.currentTimeMillis() > expireTime;
        }
        
        public Object getValue() {
            return value;
        }
    }
    
    /**
     * 获取值
     */
    public Object get(String key) {
        if (key == null) {
            return null;
        }
        CacheItem item = cache.get(key);
        if (item == null) {
            return null;
        }
        if (item.isExpired()) {
            cache.remove(key);
            return null;
        }
        return item.getValue();
    }
    
    /**
     * 设置值（永不过期）
     */
    public boolean set(String key, Object value) {
        if (key == null) {
            return false;
        }
        cache.put(key, new CacheItem(value, -1));
        return true;
    }
    
    /**
     * 设置值并指定过期时间
     */
    public boolean set(String key, Object value, long time, TimeUnit timeUnit) {
        if (key == null) {
            return false;
        }
        long expireTime = time > 0 ? System.currentTimeMillis() + timeUnit.toMillis(time) : -1;
        cache.put(key, new CacheItem(value, expireTime));
        return true;
    }
    
    /**
     * 删除key
     */
    public void delete(String key) {
        if (key != null) {
            cache.remove(key);
        }
    }
    
    /**
     * 删除多个key
     */
    public void delete(String... keys) {
        if (keys != null) {
            for (String key : keys) {
                delete(key);
            }
        }
    }
    
    /**
     * 删除多个key
     */
    public void delete(Collection<String> keys) {
        if (keys != null) {
            keys.forEach(this::delete);
        }
    }
    
    /**
     * 判断key是否存在
     */
    public boolean hasKey(String key) {
        if (key == null) {
            return false;
        }
        CacheItem item = cache.get(key);
        if (item == null) {
            return false;
        }
        if (item.isExpired()) {
            cache.remove(key);
            return false;
        }
        return true;
    }
    
    /**
     * 设置过期时间
     */
    public boolean expire(String key, long time, TimeUnit timeUnit) {
        if (key == null) {
            return false;
        }
        CacheItem item = cache.get(key);
        if (item == null) {
            return false;
        }
        if (item.isExpired()) {
            cache.remove(key);
            return false;
        }
        long expireTime = time > 0 ? System.currentTimeMillis() + timeUnit.toMillis(time) : -1;
        cache.put(key, new CacheItem(item.getValue(), expireTime));
        return true;
    }
    
    /**
     * 获取过期时间
     */
    public long getExpire(String key, TimeUnit timeUnit) {
        if (key == null) {
            return 0;
        }
        CacheItem item = cache.get(key);
        if (item == null || item.isExpired()) {
            return 0;
        }
        if (item.expireTime == -1) {
            return -1;
        }
        long remaining = item.expireTime - System.currentTimeMillis();
        return timeUnit.convert(remaining, TimeUnit.MILLISECONDS);
    }
    
    /**
     * 清理过期数据（定期调用）
     */
    public void cleanExpired() {
        cache.entrySet().removeIf(entry -> entry.getValue().isExpired());
    }
    
    /**
     * 获取所有匹配的key
     */
    public Set<String> keys(String pattern) {
        cleanExpired();
        if (pattern == null || pattern.isEmpty()) {
            return new HashSet<>(cache.keySet());
        }
        // 简单的通配符匹配，支持*通配符
        String regex = pattern.replace("*", ".*");
        return cache.keySet().stream()
                .filter(key -> key.matches(regex))
                .collect(Collectors.toSet());
    }
    
    /**
     * 获取缓存大小
     */
    public int size() {
        cleanExpired();
        return cache.size();
    }
    
    /**
     * 清空所有缓存
     */
    public void clear() {
        cache.clear();
    }
}

