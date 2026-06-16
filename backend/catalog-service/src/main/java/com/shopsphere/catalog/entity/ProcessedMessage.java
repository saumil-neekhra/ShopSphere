package com.shopsphere.catalog.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "catalog_processed_messages")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProcessedMessage {
    @Id
    private String messageId;
    private String queue;
    private LocalDateTime processedAt;
}
