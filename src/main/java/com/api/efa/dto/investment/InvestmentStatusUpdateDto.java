package com.api.efa.dto.investment;

import com.api.efa.util.InvestmentStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * DTO for updating the status of an investment request.
 */
@Data
public class InvestmentStatusUpdateDto {
    
    /**
     * The new status to set for the investment request.
     */
    @NotNull(message = "Status is required")
    private InvestmentStatus status;
    
    /**
     * Optional notes or comments about the status update.
     */
    private String reviewNotes;
    
    /**
     * The ID of the admin or user performing the status update.
     */
    @NotNull(message = "Updated by user ID is required")
    private String updatedBy;
}
