package com.cinema.hall.services.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.cinema.hall.entity.Hall;
import com.cinema.hall.entity.Schedule;
import com.cinema.hall.entity.Seat;
import com.cinema.hall.mapper.HallMapper;
import com.cinema.hall.mapper.ScheduleMapper;
import com.cinema.hall.mapper.SeatMapper;
import com.cinema.hall.services.HallService;
import com.cinema.hall.services.SeatScheduleService;
import com.cinema.hall.services.SeatService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


/**
 * 影厅表(Hall)表服务实现类
 *
 * @author makejava
 * @since 2026-01-30 20:25:02
 */
@Slf4j
@Service("hallService")
public class HallServiceImpl extends ServiceImpl<HallMapper, Hall> implements HallService {

    @Autowired
    private HallMapper hallMapper;
    @Autowired
    private SeatService seatService;
    @Autowired
    private SeatMapper seatMapper;
    @Autowired
    private ScheduleMapper scheduleMapper;
    @Autowired
    private SeatScheduleService seatScheduleService;

    @Override
    public List<Hall> getCinemaHalls(Integer cinemaId) {
        return hallMapper.selectList(new LambdaQueryWrapper<Hall>().eq(Hall::getCinemaId, cinemaId));
    }

    @Override
    public void addHall(Integer cinemaId, Hall hall) {
        hall.setCinemaId(cinemaId);
        hall.setStatus(1);
        hallMapper.insert(hall);
        seatService.initSeat(hall.getId());
    }

    @Override
    public void updateHall(Hall hall) {
        hallMapper.update(hall, new LambdaQueryWrapper<Hall>().eq(Hall::getId, hall.getId()));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteHall(Integer hallId) {
        Integer totalSoldSeats = getTotalSoldSeats(hallId);
        if (totalSoldSeats > 0) {
            throw new RuntimeException(String.format("该影厅存在已售票（共%d张），无法删除", totalSoldSeats));
        }

        seatMapper.delete(new LambdaQueryWrapper<Seat>().eq(Seat::getHallId, hallId));
        scheduleMapper.delete(new LambdaQueryWrapper<Schedule>().eq(Schedule::getHallId, hallId));
        hallMapper.delete(new LambdaQueryWrapper<Hall>().eq(Hall::getId, hallId));
    }

    @Override
    public boolean checkCanDelete(Integer hallId) {
        return getTotalSoldSeats(hallId) == 0;
    }

    @Override
    public Integer getTotalSoldSeats(Integer hallId) {
        List<Schedule> schedules = scheduleMapper.selectList(
                new LambdaQueryWrapper<Schedule>().eq(Schedule::getHallId, hallId)
        );

        if (schedules == null || schedules.isEmpty()) {
            return 0;
        }

        int totalSoldSeats = 0;
        for (Schedule schedule : schedules) {
            Integer soldSeats = seatScheduleService.countSoldSeats(schedule.getId());
            log.debug("排片 {} 已售座位数: {}", schedule.getId(), soldSeats);
            totalSoldSeats += soldSeats;
        }

        log.info("影厅 {} 总已售座位数: {}", hallId, totalSoldSeats);
        return totalSoldSeats;
    }

}
