package com.ebt.ebt_backendd.infrastructure.repository;

import com.ebt.ebt_backendd.domain.model.Activity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ActivityJpaRepository extends JpaRepository<Activity, Long> {
    
    @Query("SELECT a FROM Activity a ORDER BY a.activityTime DESC")
    List<Activity> findRecentActivities(@Param("limit") int limit);
    
    @Query("SELECT a FROM Activity a WHERE a.company.id = :companyId ORDER BY a.activityTime DESC")
    List<Activity> findByCompanyId(@Param("companyId") Long companyId);
    
    @Query("SELECT a FROM Activity a WHERE a.activityType = :activityType ORDER BY a.activityTime DESC")
    List<Activity> findByActivityType(@Param("activityType") Activity.ActivityType activityType);
}










