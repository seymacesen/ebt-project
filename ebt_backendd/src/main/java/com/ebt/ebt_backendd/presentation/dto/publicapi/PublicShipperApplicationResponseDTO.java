package com.ebt.ebt_backendd.presentation.dto.publicapi;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PublicShipperApplicationResponseDTO {

	private Long companyId;
	private String companyName;
	private String companyEmail;
	private Long userId;
	private String username;
	private String userEmail;
	private String status; // e.g. "APPLICATION_RECEIVED"
}


