package com.ebt.ebt_backendd.infrastructure.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component("featureFlags")
public class FeatureFlags {

	private final boolean adminWriteEnabled;

	public FeatureFlags(@Value("${feature.admin-write-enabled:true}") boolean adminWriteEnabled) {
		this.adminWriteEnabled = adminWriteEnabled;
	}

	public boolean isAdminWriteEnabled() {
		return adminWriteEnabled;
	}
}



