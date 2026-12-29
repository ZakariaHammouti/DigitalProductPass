package org.dpp.backend.adminlogs.postgres;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.dpp.backend.adminlogs.AdminActionType;

import java.time.Instant;

@Entity
@Table(name = "admin_action")
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class AdminActionEntity {
    @Id
    private String id;

    @Enumerated(EnumType.STRING)
    private AdminActionType type;

    private Instant createdAt;

    @ManyToOne
    private TargetUser targetUser;
}
