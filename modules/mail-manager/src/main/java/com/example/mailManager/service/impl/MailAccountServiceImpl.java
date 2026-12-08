package com.example.mailManager.service.impl;

import cn.hutool.extra.mail.MailAccount;
import cn.hutool.extra.mail.MailException;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.common.core.exception.ServiceException;
import com.example.common.core.utils.BeanCopyUtils;
import com.example.common.core.utils.StringUtils;
import com.example.common.core.utils.encrypt.SM4.Sm4Utils;
import com.example.common.mail.utils.MailUtils;
import com.example.mailManager.bo.MailAccountBo;
import com.example.mailManager.bo.MailAccountQueryBo;
import com.example.mailManager.entity.MailAccountEntity;
import com.example.mailManager.factory.MailSenderFactory;
import com.example.mailManager.mapper.MailAccountMapper;
import com.example.mailManager.service.MailAccountService;
import com.example.mailManager.vo.MailAccountVo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Date;
import java.util.List;

@Service
public class MailAccountServiceImpl implements MailAccountService {

    @Autowired
    private MailAccountMapper mailAccountMapper;

    @Autowired
    private MailSenderFactory mailSenderFactory;

    @Override
    public Page<MailAccountVo> pageList(MailAccountQueryBo bo) {
        LambdaQueryWrapper<MailAccountEntity> lqw = new LambdaQueryWrapper<>();
        lqw.like(StringUtils.isNotBlank(bo.getAccountName()), MailAccountEntity::getAccountName, bo.getAccountName());
        lqw.eq(bo.getStatus() != null, MailAccountEntity::getStatus, bo.getStatus());
        lqw.orderByDesc(MailAccountEntity::getIsDefault).orderByDesc(MailAccountEntity::getCreateTime);
        return mailAccountMapper.selectVoPage(BeanCopyUtils.copy(bo, new com.example.common.mybatisPlus.page.PageParam()).build(), lqw, MailAccountVo.class);
    }

    @Override
    public MailAccountVo getById(Long id) {
        return mailAccountMapper.selectVoById(id, MailAccountVo.class);
    }

    @Override
    public boolean add(MailAccountBo bo) {
        if (StringUtils.isBlank(bo.getPassword())) {
            throw new ServiceException("新增账号时授权码不能为空");
        }
        MailAccountEntity entity = BeanCopyUtils.copy(bo, MailAccountEntity.class);
        entity.setId(null);
        entity.setPassword(encryptPassword(bo.getPassword()));
        // 第一个账号强制为默认账号
        Long count = mailAccountMapper.selectCount(null);
        if (count == null || count == 0) {
            entity.setIsDefault(1);
        } else if (entity.getIsDefault() != null && entity.getIsDefault() == 1) {
            clearDefault(null);
        } else {
            entity.setIsDefault(0);
        }
        entity.setStatus(entity.getStatus() == null ? 0 : entity.getStatus());
        entity.setCreateTime(new Date());
        return mailAccountMapper.insert(entity) > 0;
    }

    @Override
    public boolean update(MailAccountBo bo) {
        if (bo.getId() == null) {
            throw new ServiceException("账号ID不能为空");
        }
        MailAccountEntity old = mailAccountMapper.selectById(bo.getId());
        if (old == null) {
            throw new ServiceException("邮箱账号不存在");
        }
        MailAccountEntity entity = BeanCopyUtils.copy(bo, MailAccountEntity.class);
        // 密码留空表示不修改
        if (StringUtils.isBlank(bo.getPassword())) {
            entity.setPassword(old.getPassword());
        } else {
            entity.setPassword(encryptPassword(bo.getPassword()));
        }
        // 设为默认时清空其他账号的默认标记
        if (entity.getIsDefault() != null && entity.getIsDefault() == 1) {
            clearDefault(bo.getId());
        }
        entity.setUpdateTime(new Date());
        boolean result = mailAccountMapper.updateById(entity) > 0;
        mailSenderFactory.evict(bo.getId());
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteByIds(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new ServiceException("请选择要删除的账号");
        }
        // 删除前记录被删除的默认账号
        LambdaQueryWrapper<MailAccountEntity> lqw = new LambdaQueryWrapper<>();
        lqw.in(MailAccountEntity::getId, ids).eq(MailAccountEntity::getIsDefault, 1);
        boolean defaultDeleted = mailAccountMapper.selectCount(lqw) > 0;
        int rows = mailAccountMapper.deleteByIds(ids);
        ids.forEach(mailSenderFactory::evict);
        // 默认账号被删后，自动指定第一个启用账号为默认
        if (defaultDeleted) {
            MailAccountEntity firstEnabled = mailAccountMapper.selectOne(new LambdaQueryWrapper<MailAccountEntity>()
                    .eq(MailAccountEntity::getStatus, 0)
                    .orderByAsc(MailAccountEntity::getCreateTime)
                    .last("limit 1"));
            if (firstEnabled != null) {
                MailAccountEntity update = new MailAccountEntity();
                update.setId(firstEnabled.getId());
                update.setIsDefault(1);
                mailAccountMapper.updateById(update);
            }
        }
        return rows > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean setDefault(Long id) {
        MailAccountEntity entity = mailAccountMapper.selectById(id);
        if (entity == null) {
            throw new ServiceException("邮箱账号不存在");
        }
        clearDefault(id);
        MailAccountEntity update = new MailAccountEntity();
        update.setId(id);
        update.setIsDefault(1);
        mailAccountMapper.updateById(update);
        return true;
    }

    @Override
    public String testSend(Long id, String to) {
        MailAccountEntity entity = mailAccountMapper.selectById(id);
        if (entity == null) {
            throw new ServiceException("邮箱账号不存在");
        }
        if (StringUtils.isBlank(to)) {
            throw new ServiceException("测试收件邮箱不能为空");
        }
        MailAccount account = mailSenderFactory.buildMailAccount(entity);
        try {
            return MailUtils.send(account, to, "邮件连通性测试",
                    "这是一封来自【" + entity.getAccountName() + "】的测试邮件，收到即表示账号配置正确。", true);
        } catch (MailException e) {
            throw new ServiceException("测试邮件发送失败：" + e.getMessage());
        }
    }

    /**
     * 清空默认账号标记（excludeId 非空时排除该账号）
     */
    private void clearDefault(Long excludeId) {
        LambdaUpdateWrapper<MailAccountEntity> luw = Wrappers.lambdaUpdate();
        luw.set(MailAccountEntity::getIsDefault, 0);
        luw.ne(excludeId != null, MailAccountEntity::getId, excludeId);
        mailAccountMapper.update(null, luw);
    }

    private String encryptPassword(String plain) {
        try {
            return Sm4Utils.encrypt(plain);
        } catch (Exception e) {
            throw new ServiceException("授权码加密失败");
        }
    }
}
