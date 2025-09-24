package com.ebt.ebt_backendd.application.service;

import com.ebt.ebt_backendd.domain.model.Activity;
import com.ebt.ebt_backendd.domain.model.Company;
import com.ebt.ebt_backendd.domain.model.User;
import com.ebt.ebt_backendd.domain.repository.ActivityRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ActivityService {
    
    private final ActivityRepository activityRepository;
    
    public void logActivity(Activity.ActivityType activityType, String description, 
                          Company company, User user, String entityType, Long entityId) {
        try {
            Activity activity = Activity.builder()
                    .activityType(activityType)
                    .description(description)
                    .company(company)
                    .user(user)
                    .entityType(entityType)
                    .entityId(entityId)
                    .activityTime(LocalDateTime.now())
                    .build();
            
            activityRepository.save(activity);
            log.info("Activity logged: {} - {}", activityType, description);
        } catch (Exception e) {
            log.error("Failed to log activity: {}", e.getMessage(), e);
        }
    }
    
    public List<Activity> getRecentActivities(int limit) {
        return activityRepository.findRecentActivities(limit);
    }
    
    public List<Activity> getCompanyActivities(Long companyId, int limit) {
        return activityRepository.findByCompanyId(companyId, limit);
    }
    
    public List<Activity> getActivitiesByType(Activity.ActivityType activityType, int limit) {
        return activityRepository.findByActivityType(activityType, limit);
    }
    
    // Convenience methods for common activities
    public void logCompanyApplicationReceived(Company company, User user) {
        logActivity(Activity.ActivityType.COMPANY_APPLICATION_RECEIVED,
                "Yeni firma başvurusu: " + company.getName(),
                company, user, "COMPANY", company.getId());
    }
    
    public void logCompanyApplicationApproved(Company company, User user) {
        logActivity(Activity.ActivityType.COMPANY_APPLICATION_APPROVED,
                "Firma başvurusu onaylandı: " + company.getName(),
                company, user, "COMPANY", company.getId());
    }
    
    public void logCompanyApplicationRejected(Company company, User user) {
        logActivity(Activity.ActivityType.COMPANY_APPLICATION_REJECTED,
                "Firma başvurusu reddedildi: " + company.getName(),
                company, user, "COMPANY", company.getId());
    }
    
    public void logCapacityRequestCreated(Company company, User user, Long requestId) {
        logActivity(Activity.ActivityType.CAPACITY_REQUEST_CREATED,
                "Yeni kapasite isteği oluşturuldu",
                company, user, "CAPACITY_REQUEST", requestId);
    }
    
    public void logCapacityRequestApproved(Company company, User user, Long requestId) {
        logActivity(Activity.ActivityType.CAPACITY_REQUEST_APPROVED,
                "Kapasite isteği onaylandı",
                company, user, "CAPACITY_REQUEST", requestId);
    }
    
    public void logUserLogin(User user) {
        logActivity(Activity.ActivityType.USER_LOGIN,
                "Kullanıcı giriş yaptı: " + user.getUsername(),
                user.getCompany(), user, "USER", user.getId());
    }
}










