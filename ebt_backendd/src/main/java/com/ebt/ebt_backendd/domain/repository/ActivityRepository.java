package com.ebt.ebt_backendd.domain.repository;

import com.ebt.ebt_backendd.domain.model.Activity;
import java.util.List;

public interface ActivityRepository {
    
    Activity save(Activity activity);
    
    List<Activity> findRecentActivities(int limit);
    
    List<Activity> findByCompanyId(Long companyId, int limit);
    
    List<Activity> findByActivityType(Activity.ActivityType activityType, int limit);
}










