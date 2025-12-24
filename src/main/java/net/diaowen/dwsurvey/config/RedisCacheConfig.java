package net.diaowen.dwsurvey.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.cache.annotation.CachingConfigurerSupport;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
@EnableCaching
public class RedisCacheConfig extends CachingConfigurerSupport {

	private static final Logger logger = LoggerFactory.getLogger(RedisCacheConfig.class);

	@Autowired(required = false)
	private RedisConnectionFactory connectionFactory;

	@Bean(name = "redisTemplate")
	@ConditionalOnBean(RedisConnectionFactory.class)
	RedisTemplate<String, Object> redisTemplate() {
		if (connectionFactory == null) {
			logger.warn("RedisConnectionFactory未配置，Redis功能将不可用");
			return null;
		}
		try {
			RedisTemplate<String, Object> redisTemplate = new RedisTemplate<>();
			redisTemplate.setConnectionFactory(connectionFactory);
			redisTemplate.setKeySerializer(new StringRedisSerializer());
			redisTemplate.setValueSerializer(new GenericJackson2JsonRedisSerializer());
			redisTemplate.setHashKeySerializer(new StringRedisSerializer());
			redisTemplate.setHashValueSerializer(new GenericJackson2JsonRedisSerializer());
			redisTemplate.afterPropertiesSet();
			logger.info("RedisTemplate配置成功");
			return redisTemplate;
		} catch (Exception e) {
			logger.warn("RedisTemplate配置失败，将使用内存缓存: {}", e.getMessage());
			return null;
		}
	}

}
