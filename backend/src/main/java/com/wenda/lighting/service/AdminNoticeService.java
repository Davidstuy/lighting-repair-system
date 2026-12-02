package com.wenda.lighting.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wenda.lighting.common.BizException;
import com.wenda.lighting.dto.NoticeDto;
import com.wenda.lighting.entity.Notice;
import com.wenda.lighting.mapper.NoticeMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminNoticeService {

    private final NoticeMapper noticeMapper;

    public List<Notice> list(Integer status) {
        LambdaQueryWrapper<Notice> wrapper = new LambdaQueryWrapper<Notice>()
                .orderByDesc(Notice::getCreateTime);
        if (status != null) {
            wrapper.eq(Notice::getStatus, status);
        }
        return noticeMapper.selectList(wrapper);
    }

    @Transactional
    public Long create(NoticeDto dto, Long publisherId) {
        Notice n = new Notice();
        n.setTitle(dto.getTitle());
        n.setContent(dto.getContent());
        n.setStatus(0);
        n.setPublisherId(publisherId);
        noticeMapper.insert(n);
        return n.getId();
    }

    @Transactional
    public void update(Long id, NoticeDto dto) {
        Notice n = requireNotice(id);
        n.setTitle(dto.getTitle());
        n.setContent(dto.getContent());
        noticeMapper.updateById(n);
    }

    @Transactional
    public void setStatus(Long id, int status) {
        Notice n = requireNotice(id);
        n.setStatus(status == 1 ? 1 : 0);
        noticeMapper.updateById(n);
    }

    @Transactional
    public void delete(Long id) {
        requireNotice(id);
        noticeMapper.deleteById(id);
    }

    private Notice requireNotice(Long id) {
        Notice n = noticeMapper.selectById(id);
        if (n == null) {
            throw new BizException(2044, "公告不存在");
        }
        return n;
    }
}