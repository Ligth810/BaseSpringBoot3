package com.example.mailManager.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.mailManager.bo.MailAccountBo;
import com.example.mailManager.bo.MailAccountQueryBo;
import com.example.mailManager.vo.MailAccountVo;
import java.util.List;

/**
 * 邮箱账号管理服务
 */
public interface MailAccountService {

    /**
     * 分页查询邮箱账号
     */
    Page<MailAccountVo> pageList(MailAccountQueryBo bo);

    /**
     * 根据ID查询邮箱账号
     */
    MailAccountVo getById(Long id);

    /**
     * 新增邮箱账号（授权码 SM4 加密存储）
     */
    boolean add(MailAccountBo bo);

    /**
     * 修改邮箱账号（密码留空表示不修改，变更后清除发送实例缓存）
     */
    boolean update(MailAccountBo bo);

    /**
     * 批量删除邮箱账号（默认账号被删后自动指定第一个启用账号为默认）
     */
    boolean deleteByIds(List<Long> ids);

    /**
     * 切换默认邮箱账号（事务内先清空其他账号默认标记）
     */
    boolean setDefault(Long id);

    /**
     * 账号连通性测试（发送测试邮件）
     *
     * @return 邮件 messageId
     */
    String testSend(Long id, String to);
}
