package com.shopsphere.common.message;

import com.shopsphere.common.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserRegisteredMessage implements Serializable {
    private String messageId;
    private Long userId;
    private String email;
    private Role role;
    private LocalDateTime registeredAt;
}
