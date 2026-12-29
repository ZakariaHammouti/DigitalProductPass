package org.dpp.backend.adminlogs.postgres;


import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class TargetUser {
    @Id
    private String id;
    private String username;
    private String company;
}
