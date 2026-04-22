package com.barbershop.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.util.Date;

/**
 * 会员实体类
 * 对应数据库中的member表
 */
@Data
@TableName("member")
public class Member {

    /**
     * 会员ID
     */
    @TableId(value = "member_id", type = IdType.AUTO)
    private Long id;

    /**
     * 会员卡号
     */
    @TableField("member_no")
    private String memberNo;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 密码
     */
    private String password;

    /**
     * 微信OpenID
     */
    @TableField("open_id")
    private String openId;
    
    /**
     * 微信SessionKey
     */
    @TableField("session_key")
    private String sessionKey;

    /**
     * 昵称
     */
    private String nickname;

    /**
     * 真实姓名
     */
    @TableField("real_name")
    private String realName;

    /**
     * 性别：0-未知，1-男，2-女
     */
    private Integer gender;

    /**
     * 生日
     */
    private Date birthday;

    /**
     * 头像
     */
    private String avatar;

    /**
     * 地址
     */
    private String address;
    
    /**
     * 邮箱
     */
    private String email;
    
    /**
     * 卡类型：1-普通卡，2-储值卡，3-次卡
     */
    @TableField("card_type")
    private Integer cardType;

    /**
     * 余额
     */
    private BigDecimal balance;
    
    /**
     * 总消费金额
     */
    @TableField("total_consume")
    private BigDecimal totalConsume;
    
    /**
     * 备注信息
     */
    private String remark;

    /**
     * 当前积分
     */
    private Integer points;

    /**
     * 会员等级
     */
    @TableField("member_level")
    private Integer memberLevel;

    /**
     * 会员状态：0-禁用，1-正常
     */
    private Integer status;

    /**
     * 注册时间
     */
    private Date registerTime;

    /**
     * 最后消费时间
     */
    @TableField("last_consume_time")
    private Date lastConsumeTime;

    /**
     * 最后登录时间
     */
    @TableField("last_login_time")
    private Date lastLoginTime;

    /**
     * 创建时间
     */
    private Date createTime;

    /**
     * 更新时间
     */
    private Date updateTime;
}