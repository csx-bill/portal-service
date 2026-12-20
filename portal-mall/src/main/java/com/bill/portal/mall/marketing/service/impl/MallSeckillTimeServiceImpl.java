package com.bill.portal.mall.marketing.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bill.portal.common.core.exception.CheckedException;
import com.bill.portal.mall.marketing.entity.MallSeckillTime;
import com.bill.portal.mall.marketing.mapper.MallSeckillTimeMapper;
import com.bill.portal.mall.marketing.req.SeckillTimePageQuery;
import com.bill.portal.mall.marketing.req.SeckillTimeSaveReq;
import com.bill.portal.mall.marketing.service.IMallSeckillTimeService;
import com.bill.portal.mall.marketing.vo.SeckillTimeVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

/**
 * 秒杀时段配置 Service 实现
 * <p>
 * start_time / end_time 存整点小时；时段互不重叠（同一时间段只能有一个配置）。
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MallSeckillTimeServiceImpl extends ServiceImpl<MallSeckillTimeMapper, MallSeckillTime>
        implements IMallSeckillTimeService {

    @Override
    public IPage<SeckillTimeVo> page(Page<MallSeckillTime> page, SeckillTimePageQuery query) {
        LambdaQueryWrapper<MallSeckillTime> lqw = Wrappers.lambdaQuery();
        if (query.getStatus() != null) {
            lqw.eq(MallSeckillTime::getStatus, query.getStatus());
        }
        if (StringUtils.hasText(query.getName())) {
            lqw.like(MallSeckillTime::getName, query.getName());
        }
        lqw.orderByAsc(MallSeckillTime::getSort).orderByAsc(MallSeckillTime::getId);
        return super.page(page, lqw).convert(this::toVo);
    }

    @Override
    public SeckillTimeVo info(Long id) {
        MallSeckillTime time = super.getById(id);
        if (time == null) {
            throw new CheckedException("秒杀时段不存在");
        }
        return toVo(time);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long create(SeckillTimeSaveReq req) {
        int[] hours = parseTime(req.getTime());
        checkHours(hours[0], hours[1]);
        checkOverlap(hours[0], hours[1], null);

        MallSeckillTime time = new MallSeckillTime();
        applyReq(time, req, hours);
        super.save(time);
        return time.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void update(Long id, SeckillTimeSaveReq req) {
        MallSeckillTime time = super.getById(id);
        if (time == null) {
            throw new CheckedException("秒杀时段不存在");
        }
        int[] hours = parseTime(req.getTime());
        checkHours(hours[0], hours[1]);
        checkOverlap(hours[0], hours[1], id);
        applyReq(time, req, hours);
        super.updateById(time);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, Boolean status) {
        MallSeckillTime time = super.getById(id);
        if (time == null) {
            throw new CheckedException("秒杀时段不存在");
        }
        if (time.getStatus().equals(status)) {
            throw new CheckedException("时段状态无需变更");
        }
        MallSeckillTime update = new MallSeckillTime();
        update.setId(id);
        update.setStatus(status);
        super.updateById(update);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id) {
        MallSeckillTime time = super.getById(id);
        if (time == null) {
            throw new CheckedException("秒杀时段不存在");
        }
        super.removeById(id);
    }

    private void applyReq(MallSeckillTime time, SeckillTimeSaveReq req, int[] hours) {
        time.setName(req.getName());
        time.setStartTime(hours[0]);
        time.setEndTime(hours[1]);
        time.setImg(req.getImg());
        time.setSilderImgs(req.getSilderImgs());
        time.setSort(req.getSort());
        time.setStatus(req.getStatus());
    }

    private SeckillTimeVo toVo(MallSeckillTime time) {
        SeckillTimeVo vo = new SeckillTimeVo();
        org.springframework.beans.BeanUtils.copyProperties(time, vo);
        vo.setTime(String.format("%02d:00,%02d:00", time.getStartTime(), time.getEndTime()));
        return vo;
    }

    /** 解析 "HH:mm,HH:mm"，取开始 / 结束小时 */
    private int[] parseTime(String time) {
        try {
            String[] parts = time.split(",");
            if (parts.length != 2) {
                throw new IllegalArgumentException();
            }
            int start = Integer.parseInt(parts[0].trim().split(":")[0]);
            int end = Integer.parseInt(parts[1].trim().split(":")[0]);
            return new int[]{start, end};
        } catch (Exception e) {
            throw new CheckedException("时段格式不正确，应为 HH:mm,HH:mm");
        }
    }

    private void checkHours(int start, int end) {
        if (start < 0 || start > 23 || end < 0 || end > 23) {
            throw new CheckedException("时段小时须在 0-23 之间");
        }
        if (start >= end) {
            throw new CheckedException("开始时间必须小于结束时间");
        }
    }

    /** 与已有时段重叠校验，excludeId 为修改时排除自身 */
    private void checkOverlap(int start, int end, Long excludeId) {
        List<MallSeckillTime> all = super.list();
        for (MallSeckillTime other : all) {
            if (other.getId().equals(excludeId)) {
                continue;
            }
            boolean overlap = !(end <= other.getStartTime() || other.getEndTime() <= start);
            if (overlap) {
                throw new CheckedException("时段与「" + other.getName() + "」重叠，请调整时间");
            }
        }
    }
}
