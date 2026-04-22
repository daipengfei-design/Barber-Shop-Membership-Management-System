package com.barbershop.service.impl;

import com.barbershop.config.WxMiniappConfig;
import com.barbershop.dto.WxLoginResult;
import com.barbershop.service.WxMiniappService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

/**
 * 微信小程序服务实现类
 */
@Service
public class WxMiniappServiceImpl implements WxMiniappService {
    
    @Autowired
    private WxMiniappConfig wxConfig;
    
    @Autowired
    private RestTemplate restTemplate;
    
    @Override
    public WxLoginResult login(String code) {
        try {
            // 构建请求URL
            String url = String.format(
                "%s?appid=%s&secret=%s&js_code=%s&grant_type=authorization_code",
                wxConfig.getLoginUrl(),
                wxConfig.getAppId(),
                wxConfig.getAppSecret(),
                code
            );
            
            // 发送HTTP请求
            String response = restTemplate.getForObject(url, String.class);
            
            // 解析响应
            ObjectMapper mapper = new ObjectMapper();
            WxLoginResult wxLoginResult = mapper.readValue(response, WxLoginResult.class);
            
            // 检查是否有错误
            if (wxLoginResult.getErrcode() != null && wxLoginResult.getErrcode() != 0) {
                throw new RuntimeException("微信登录失败: " + wxLoginResult.getErrmsg());
            }
            
            return wxLoginResult;
        } catch (Exception e) {
            throw new RuntimeException("调用微信登录API失败: " + e.getMessage(), e);
        }
    }
}