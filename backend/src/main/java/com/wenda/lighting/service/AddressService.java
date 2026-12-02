package com.wenda.lighting.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.wenda.lighting.common.BizException;
import com.wenda.lighting.dto.AddressDto;
import com.wenda.lighting.entity.Address;
import com.wenda.lighting.mapper.AddressMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AddressService {

    private final AddressMapper addressMapper;

    public List<Address> list(Long userId) {
        return addressMapper.selectList(new LambdaQueryWrapper<Address>()
                .eq(Address::getUserId, userId)
                .orderByDesc(Address::getIsDefault)
                .orderByDesc(Address::getId));
    }

    @Transactional
    public Long create(Long userId, AddressDto dto) {
        boolean first = addressMapper.selectCount(
                new LambdaQueryWrapper<Address>().eq(Address::getUserId, userId)) == 0;
        boolean makeDefault = first || Integer.valueOf(1).equals(dto.getIsDefault());
        if (makeDefault) {
            clearDefault(userId);
        }
        Address a = new Address();
        a.setUserId(userId);
        applyDto(a, dto);
        a.setIsDefault(makeDefault ? 1 : 0);
        addressMapper.insert(a);
        return a.getId();
    }

    @Transactional
    public void update(Long userId, Long id, AddressDto dto) {
        Address a = requireOwned(userId, id);
        applyDto(a, dto);
        if (Integer.valueOf(1).equals(dto.getIsDefault())) {
            clearDefault(userId);
            a.setIsDefault(1);
        }
        addressMapper.updateById(a);
    }

    @Transactional
    public void setDefault(Long userId, Long id) {
        Address a = requireOwned(userId, id);
        clearDefault(userId);
        a.setIsDefault(1);
        addressMapper.updateById(a);
    }

    @Transactional
    public void delete(Long userId, Long id) {
        Address a = requireOwned(userId, id);
        addressMapper.deleteById(id);
        if (Integer.valueOf(1).equals(a.getIsDefault())) {
            List<Address> rest = list(userId);
            if (!rest.isEmpty()) {
                Address next = rest.get(0);
                next.setIsDefault(1);
                addressMapper.updateById(next);
            }
        }
    }

    private void applyDto(Address a, AddressDto dto) {
        a.setContactName(dto.getContactName());
        a.setContactPhone(dto.getContactPhone());
        a.setDetail(dto.getDetail());
        a.setLng(dto.getLng());
        a.setLat(dto.getLat());
    }

    private void clearDefault(Long userId) {
        addressMapper.update(null, new LambdaUpdateWrapper<Address>()
                .eq(Address::getUserId, userId)
                .eq(Address::getIsDefault, 1)
                .set(Address::getIsDefault, 0));
    }

    private Address requireOwned(Long userId, Long id) {
        Address a = addressMapper.selectById(id);
        if (a == null || !a.getUserId().equals(userId)) {
            throw new BizException(2047, "地址不存在");
        }
        return a;
    }
}