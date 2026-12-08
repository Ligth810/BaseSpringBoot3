package com.example.mailManager.factory;

import cn.hutool.extra.mail.MailAccount;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.common.core.exception.ServiceException;
import com.example.common.core.utils.SpringUtils;
import com.example.common.core.utils.StringUtils;
import com.example.common.core.utils.encrypt.SM4.Sm4Utils;
import com.example.mailManager.entity.MailAccountEntity;
import com.example.mailManager.mapper.MailAccountMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 邮件账号工厂
 * 根据账号ID构建（并缓存）Hutool MailAccount，支持默认账号与 spring.mail 配置回退
 */
@Component
public class MailSenderFactory {

    @Autowired
    private MailAccountMapper mailAccountMapper;

    /**
     * 账号ID -> MailAccount 实例缓存
     */
    private final Map<Long, MailAccount> cache = new ConcurrentHashMap<>();

    /**
     * 获取邮件账号
     *
     * @param accountId 邮箱账号ID，为空时使用当前默认账号
     * @return MailAccount
     */
    public MailAccount getMailAccount(Long accountId) {
        if (accountId == null) {
            return getDefaultMailAccount();
        }
        return cache.computeIfAbsent(accountId, this::loadAndBuild);
    }

    /**
     * 获取当前默认邮件账号
     * 库内无可用默认账号时，回退使用 spring.mail 单账号配置
     */
    public MailAccount getDefaultMailAccount() {
        MailAccountEntity entity = mailAccountMapper.selectOne(new LambdaQueryWrapper<MailAccountEntity>()
                .eq(MailAccountEntity::getIsDefault, 1)
                .eq(MailAccountEntity::getStatus, 0)
                .last("limit 1"));
        if (entity != null) {
            return buildMailAccount(entity);
        }
        try {
            return SpringUtils.getBean(MailAccount.class);
        } catch (Exception e) {
            throw new ServiceException("未找到可用邮箱账号，请先添加");
        }
    }

    /**
     * 根据账号ID查询实体并构建 MailAccount
     */
    private MailAccount loadAndBuild(Long accountId) {
        MailAccountEntity entity = mailAccountMapper.selectById(accountId);
        if (entity == null) {
            throw new ServiceException("邮箱账号不存在: " + accountId);
        }
        return buildMailAccount(entity);
    }

    /**
     * 实体转 Hutool MailAccount
     */
    public MailAccount buildMailAccount(MailAccountEntity entity) {
        MailAccount account = new MailAccount();
        account.setHost(entity.getHost());
        account.setPort(entity.getPort());
        account.setAuth(true);
        account.setFrom(entity.getFromAddress());
        account.setUser(entity.getUsername());
        account.setPass(decryptPassword(entity.getPassword()));
        account.setSocketFactoryPort(entity.getPort());
        account.setSslEnable(entity.getSslEnable() != null && entity.getSslEnable() == 1);
        account.setStarttlsEnable(entity.getStarttlsEnable() != null && entity.getStarttlsEnable() == 1);
        account.setTimeout(10000L);
        account.setConnectionTimeout(10000L);
        return account;
    }

    /**
     * SM4 解密授权码，解密失败时按原值返回（兼容手动插入的明文数据）
     */
    private String decryptPassword(String encrypted) {
        if (StringUtils.isBlank(encrypted)) {
            return encrypted;
        }
        try {
            return Sm4Utils.decrypt(encrypted);
        } catch (Exception e) {
            return encrypted;
        }
    }

    /**
     * 账号配置变更后清除对应缓存
     */
    public void evict(Long accountId) {
        if (accountId != null) {
            cache.remove(accountId);
        }
    }

    /**
     * 清除全部缓存
     */
    public void evictAll() {
        cache.clear();
    }
}
