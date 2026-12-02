package com.wenda.lighting.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wenda.lighting.common.BizException;
import com.wenda.lighting.common.PasswordUtil;
import com.wenda.lighting.dto.WorkerCreateDto;
import com.wenda.lighting.dto.WorkerProfileDto;
import com.wenda.lighting.entity.Skill;
import com.wenda.lighting.entity.User;
import com.wenda.lighting.entity.WorkerProfile;
import com.wenda.lighting.entity.WorkerSkill;
import com.wenda.lighting.mapper.SkillMapper;
import com.wenda.lighting.mapper.UserMapper;
import com.wenda.lighting.mapper.WorkerProfileMapper;
import com.wenda.lighting.mapper.WorkerSkillMapper;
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
public class AdminWorkerService {

    private final UserMapper userMapper;
    private final WorkerProfileMapper workerProfileMapper;
    private final WorkerSkillMapper workerSkillMapper;
    private final SkillMapper skillMapper;

    public List<Skill> skills() {
        return skillMapper.selectList(new LambdaQueryWrapper<Skill>().orderByAsc(Skill::getSort));
    }

    public List<Map<String, Object>> list() {
        List<WorkerProfile> profiles = workerProfileMapper.selectList(
                new LambdaQueryWrapper<WorkerProfile>().orderByAsc(WorkerProfile::getUserId));
        List<Map<String, Object>> result = new ArrayList<>();
        for (WorkerProfile p : profiles) {
            User u = userMapper.selectById(p.getUserId());
            if (u == null) {
                continue;
            }
            Map<String, Object> item = new HashMap<>();
            item.put("userId", u.getId());
            item.put("name", u.getName());
            item.put("phone", u.getPhone());
            item.put("status", u.getStatus());
            item.put("onDuty", p.getOnDuty());
            item.put("residentAddress", p.getResidentAddress());
            item.put("lng", p.getLng());
            item.put("lat", p.getLat());
            item.put("ratingAvg", p.getRatingAvg());
            item.put("ratingCount", p.getRatingCount());
            item.put("totalOrders", p.getTotalOrders());
            item.put("avgResponseMinutes", p.getAvgResponseMinutes());
            item.put("skills", skillsOf(u.getId()));
            result.add(item);
        }
        return result;
    }

    @Transactional
    public Long create(WorkerCreateDto dto) {
        Long exists = userMapper.selectCount(new LambdaQueryWrapper<User>().eq(User::getPhone, dto.getPhone()));
        if (exists > 0) {
            throw new BizException(2040, "手机号已注册");
        }
        User u = new User();
        u.setPhone(dto.getPhone());
        u.setPassword(PasswordUtil.hash(dto.getPassword(), dto.getPhone()));
        u.setName(dto.getName());
        u.setRole(User.ROLE_WORKER);
        u.setStatus(1);
        userMapper.insert(u);

        WorkerProfile p = new WorkerProfile();
        p.setUserId(u.getId());
        p.setResidentAddress(dto.getResidentAddress());
        p.setLng(dto.getLng());
        p.setLat(dto.getLat());
        p.setOnDuty(1);
        p.setRatingAvg(new BigDecimal("5.00"));
        p.setRatingCount(0);
        p.setTotalOrders(0);
        p.setAvgResponseMinutes(30);
        workerProfileMapper.insert(p);

        replaceSkills(u.getId(), dto.getSkillIds());
        return u.getId();
    }

    @Transactional
    public void updateProfile(Long userId, WorkerProfileDto dto) {
        WorkerProfile p = requireProfile(userId);
        p.setResidentAddress(dto.getResidentAddress());
        p.setLng(dto.getLng());
        p.setLat(dto.getLat());
        workerProfileMapper.updateById(p);
        if (dto.getSkillIds() != null) {
            replaceSkills(userId, dto.getSkillIds());
        }
    }

    @Transactional
    public void setOnDuty(Long userId, int onDuty) {
        WorkerProfile p = requireProfile(userId);
        p.setOnDuty(onDuty == 1 ? 1 : 0);
        workerProfileMapper.updateById(p);
    }

    @Transactional
    public void setStatus(Long userId, int status) {
        User u = userMapper.selectById(userId);
        if (u == null || !User.ROLE_WORKER.equals(u.getRole())) {
            throw new BizException(2041, "师傅不存在");
        }
        u.setStatus(status == 1 ? 1 : 0);
        userMapper.updateById(u);
    }

    private List<Map<String, Object>> skillsOf(Long workerId) {
        List<Long> ids = workerSkillMapper.selectList(
                        new LambdaQueryWrapper<WorkerSkill>().eq(WorkerSkill::getWorkerId, workerId))
                .stream().map(WorkerSkill::getSkillId).toList();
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

    private void replaceSkills(Long workerId, List<Long> skillIds) {
        workerSkillMapper.delete(new LambdaQueryWrapper<WorkerSkill>().eq(WorkerSkill::getWorkerId, workerId));
        if (skillIds == null) {
            return;
        }
        for (Long skillId : skillIds) {
            if (skillMapper.selectById(skillId) == null) {
                throw new BizException(2042, "技能不存在:" + skillId);
            }
            WorkerSkill ws = new WorkerSkill();
            ws.setWorkerId(workerId);
            ws.setSkillId(skillId);
            workerSkillMapper.insert(ws);
        }
    }

    private WorkerProfile requireProfile(Long userId) {
        WorkerProfile p = workerProfileMapper.selectOne(
                new LambdaQueryWrapper<WorkerProfile>().eq(WorkerProfile::getUserId, userId));
        if (p == null) {
            throw new BizException(2041, "师傅档案不存在");
        }
        return p;
    }
}
