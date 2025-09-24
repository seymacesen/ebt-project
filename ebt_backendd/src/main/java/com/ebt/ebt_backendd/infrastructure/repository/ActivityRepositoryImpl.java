package com.ebt.ebt_backendd.infrastructure.repository;

import com.ebt.ebt_backendd.domain.model.Activity;
import com.ebt.ebt_backendd.domain.repository.ActivityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
@RequiredArgsConstructor
public class ActivityRepositoryImpl implements ActivityRepository {
    
    private final ActivityJpaRepository activityJpaRepository;
    
    @Override
    public Activity save(Activity activity) {
        return activityJpaRepository.save(activity);
    }
    
    @Override
    public List<Activity> findRecentActivities(int limit) {
        List<Activity> activities = activityJpaRepository.findRecentActivities(limit);
        return activities.stream().limit(limit).toList();
    }
    
    @Override
    public List<Activity> findByCompanyId(Long companyId, int limit) {
        List<Activity> activities = activityJpaRepository.findByCompanyId(companyId);
        return activities.stream().limit(limit).toList();
    }
    
    @Override
    public List<Activity> findByActivityType(Activity.ActivityType activityType, int limit) {
        List<Activity> activities = activityJpaRepository.findByActivityType(activityType);
        return activities.stream().limit(limit).toList();
    }
}










