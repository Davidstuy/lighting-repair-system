package com.wenda.lighting.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wenda.lighting.entity.PartRequest;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

public interface PartRequestMapper extends BaseMapper<PartRequest> {

    @Update("UPDATE part_request SET status = 'APPROVED', approver_id = #{adminId}, approve_time = NOW() "
            + "WHERE id = #{id} AND status = 'PENDING' AND deleted = 0")
    int claimApprove(@Param("id") Long id, @Param("adminId") Long adminId);

    @Update("UPDATE part_request SET status = 'REJECTED', approver_id = #{adminId}, approve_time = NOW(), remark = #{remark} "
            + "WHERE id = #{id} AND status = 'PENDING' AND deleted = 0")
    int claimReject(@Param("id") Long id, @Param("adminId") Long adminId, @Param("remark") String remark);
}
