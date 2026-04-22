package com.barbershop.config;

import com.alibaba.fastjson2.JSONReader;
import com.alibaba.fastjson2.JSONWriter;
import com.alibaba.fastjson2.support.spring6.http.converter.FastJsonHttpMessageConverter;
import com.alibaba.fastjson2.support.config.FastJsonConfig;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * FastJSON配置类
 * 配置JSON序列化，确保中文字符不被转义为Unicode编码
 */
@Configuration
public class FastJsonMvcConfig implements WebMvcConfigurer {

    @Override
    public void configureMessageConverters(List<HttpMessageConverter<?>> converters) {
        // 1. 定义一个convert转换消息的对象
        FastJsonHttpMessageConverter fastConverter = new FastJsonHttpMessageConverter();
        
        // 2. 添加fastjson2的配置信息
        FastJsonConfig fastJsonConfig = new FastJsonConfig();
        
        // 3. 配置序列化特性
        fastJsonConfig.setWriterFeatures(
            // 输出空值字段
            JSONWriter.Feature.WriteNulls,
            // List字段如果为null,输出为[]
            JSONWriter.Feature.WriteNullListAsEmpty,
            // 数值字段如果为null,输出为0
            JSONWriter.Feature.WriteNullNumberAsZero,
            // 格式化输出
            JSONWriter.Feature.PrettyFormat
        );
        
        // 4. 配置反序列化特性
        fastJsonConfig.setReaderFeatures(
            JSONReader.Feature.FieldBased
        );
        
        // 5. 设置日期格式
        fastJsonConfig.setDateFormat("yyyy-MM-dd HH:mm:ss");
        
        // 6. 设置字符编码
        fastJsonConfig.setCharset(StandardCharsets.UTF_8);
        
        // 7. 在convert中添加配置信息
        fastConverter.setFastJsonConfig(fastJsonConfig);
        
        // 8. 将convert添加到converters中
        List<MediaType> supportedMediaTypes = new ArrayList<>();
        supportedMediaTypes.add(MediaType.APPLICATION_JSON);
        fastConverter.setSupportedMediaTypes(supportedMediaTypes);
        
        converters.add(fastConverter);
    }
}
