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
public class UpdateEmployeeRequestDto {

    @NotBlank(message = "First name is required")
    @Size(max = 100)
    private String firstName;
    @NotBlank(message = "Employee Type is required")
    private EmployeeTypeEnum employeeType;
    @NotNull(message = "Last name is required")
    @Size(max = 100)
    private String lastName;
    @NotBlank(message = "Phone number is required")
    @Pattern(
            regexp = "^05[0-9]{8}$",
            message = "Phone number must start with 05 and contain 10 digits"
    )
    private String phoneNumber;
    @NotNull(message = "Active status is required")
    private Boolean isActive;
}
