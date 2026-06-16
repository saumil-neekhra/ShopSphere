package com.shopsphere.admin.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

import lombok.Data;

@Entity
@Table(name = "admin_processed_messages")
@NoArgsConstructor
@AllArgsConstructor
@Data
public class ProcessedMessage {
    @Id
    private String messageId;
    private String queue;
    private LocalDateTime processedAt;
}
