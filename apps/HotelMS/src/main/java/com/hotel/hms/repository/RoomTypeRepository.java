package com.hotel.hms.repository;

import com.hotel.hms.entity.RoomType;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RoomTypeRepository extends JpaRepository<RoomType, Long> {
    List<RoomType> findAllByOrderByDisplayOrderAsc();
}
