package com.wenda.lighting.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wenda.lighting.common.BizException;
import com.wenda.lighting.dto.ServiceTypeDto;
import com.wenda.lighting.entity.ServiceType;
import com.wenda.lighting.entity.ServiceTypeSkill;
import com.wenda.lighting.entity.Skill;
import com.wenda.lighting.mapper.ServiceTypeMapper;
import com.wenda.lighting.mapper.ServiceTypeSkillMapper;
import com.wenda.lighting.mapper.SkillMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class AdminServiceTypeService {

    private final ServiceTypeMapper serviceTypeMapper;
    private final ServiceTypeSkillMapper serviceTypeSkillMapper;
    private final SkillMapper skillMapper;

    public List<Map<String, Object>> list() {
        List<ServiceType> types = serviceTypeMapper.selectList(
                new LambdaQueryWrapper<ServiceType>().orderByAsc(ServiceType::getId));
        List<Map<String, Object>> result = new ArrayList<>();
        for (ServiceType t : types) {
            Map<String, Object> item = new HashMap<>();
            item.put("id", t.getId());
            item.put("name", t.getName());
            item.put("visitFee", t.getVisitFee());
            item.put("status", t.getStatus());
            item.put("skills", skillsOf(t.getId()));
            result.add(item);
        }
        return result;
    }

    @Transactional
    public Long create(ServiceTypeDto dto) {
        requireNameUnique(dto.getName(), null);
        ServiceType t = new ServiceType();
        t.setName(dto.getName());
        t.setVisitFee(dto.getVisitFee() == null ? BigDecimal.ZERO : dto.getVisitFee());
        t.setStatus(1);
        serviceTypeMapper.insert(t);
        replaceSkills(t.getId(), dto.getSkillIds());
        return t.getId();
    }

    @Transactional
    public void update(Long id, ServiceTypeDto dto) {
        ServiceType t = requireType(id);
        requireNameUnique(dto.getName(), id);
        t.setName(dto.getName());
        if (dto.getVisitFee() != null) {
            t.setVisitFee(dto.getVisitFee());
        }
        serviceTypeMapper.updateById(t);
        if (dto.getSkillIds() != null) {
            replaceSkills(id, dto.getSkillIds());
        }
    }

    @Transactional
    public void setStatus(Long id, int status) {
        ServiceType t = requireType(id);
        t.setStatus(status == 1 ? 1 : 0);
        serviceTypeMapper.updateById(t);
    }

    @Transactional
    public void delete(Long id) {
        requireType(id);
        serviceTypeMapper.deleteById(id);
    }

    private void requireNameUnique(String name, Long excludeId) {
        LambdaQueryWrapper<ServiceType> wrapper = new LambdaQueryWrapper<ServiceType>()
                .eq(ServiceType::getName, name);
        if (excludeId != null) {
            wrapper.ne(ServiceType::getId, excludeId);
        }
        if (serviceTypeMapper.selectCount(wrapper) > 0) {
            throw new BizException(2045, "服务类型名称已存在");
        }
    }

    private List<Map<String, Object>> skillsOf(Long serviceTypeId) {
        List<Long> ids = serviceTypeSkillMapper.selectList(
                        new LambdaQueryWrapper<ServiceTypeSkill>()
                                .eq(ServiceTypeSkill::getServiceTypeId, serviceTypeId))
                .stream().map(ServiceTypeSkill::getSkillId).toList();
        List<Map<String, Object>> skills = new ArrayList<>();
        for (Long id : ids) {
            Skill s = skillMapper.selectById(id);
            if (s != null) {
                Map<String, Object> m = new HashMap<>();
                m.put("id", s.getId());
                m.put("name", s.getName());
                skills.add(m);
            }
        }
        return skills;
    }

    private void replaceSkills(Long serviceTypeId, List<Long> skillIds) {
        serviceTypeSkillMapper.delete(new LambdaQueryWrapper<ServiceTypeSkill>()
                .eq(ServiceTypeSkill::getServiceTypeId, serviceTypeId));
        if (skillIds == null) {
            return;
        }
        for (Long skillId : skillIds) {
            if (skillMapper.selectById(skillId) == null) {
                throw new BizException(2042, "技能不存在:" + skillId);
            }
            ServiceTypeSkill sts = new ServiceTypeSkill();
            sts.setServiceTypeId(serviceTypeId);
            sts.setSkillId(skillId);
            serviceTypeSkillMapper.insert(sts);
        }
    }

    private ServiceType requireType(Long id) {
        ServiceType t = serviceTypeMapper.selectById(id);
        if (t == null) {
            throw new BizException(2046, "服务类型不存在");
        }
        return t;
    }
}