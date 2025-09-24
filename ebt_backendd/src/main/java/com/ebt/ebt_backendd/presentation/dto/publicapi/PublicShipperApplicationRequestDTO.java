package com.ebt.ebt_backendd.presentation.dto.publicapi;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PublicShipperApplicationRequestDTO {

	// Company fields
	@NotBlank
	@Size(min = 2, max = 100)
	private String companyName;

	@NotBlank
	@Size(min = 10, max = 500)
	private String companyDescription;

	@Size(max = 500)
	private String companyAddress;

	@Size(max = 20)
	private String companyPhone;

	@NotBlank
	@Email
	@Size(max = 100)
	private String companyEmail;

	// Initial admin user fields
	@Valid
	@NotNull
	private InitialUserDTO adminUser;

	@Data
	@Builder
	@NoArgsConstructor
	@AllArgsConstructor
	public static class InitialUserDTO {
		@NotBlank
		@Size(min = 3, max = 50)
		private String username;

		@NotBlank
		@Email
		@Size(max = 100)
		private String email;

		@NotBlank
		@Size(min = 8, max = 255)
		private String password;

		@NotBlank
		@Size(min = 2, max = 50)
		private String firstName;

		@NotBlank
		@Size(min = 2, max = 50)
		private String lastName;
	}
}


