package com.rayandev.businesstrip.dtos.employeeDto;

import com.rayandev.businesstrip.entites.enums.EmployeeTypeEnum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CreateEmployeeRequestDto {
    @NotBlank
    @Pattern(regexp = "[0-9]{4}", message = "Employee number must contain exactly 4 digits")
    private String employeeNumber;
    @NotBlank(message = "First name is required")
    @Size(max = 100)
    private String firstName;
    @NotNull(message = "Employee Type is required")
    private EmployeeTypeEnum employeeType;
    @NotBlank(message = "Last name is required")
    @Size(max = 100)
    private String lastName;
    @NotBlank(message = "Phone number is required")
    @Pattern(
            regexp = "^05[0-9]{8}$",
            message = "Phone number must start with 05 and contain 10 digits"
    )
    private String phoneNumber;
}
