package com.barbershop.service;

import com.barbershop.dto.WxLoginResult;

/**
 * 微信小程序服务接口
 */
public interface WxMiniappService {
    
    /**
     * 通过code获取微信openid和session_key
     * @param code 微信登录code
     * @return 微信登录响应
     */
    WxLoginResult login(String code);
}