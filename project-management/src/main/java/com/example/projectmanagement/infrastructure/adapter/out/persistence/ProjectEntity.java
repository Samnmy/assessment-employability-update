package com.example.projectmanagement.infrastructure.adapter.out.persistence;

import com.example.projectmanagement.domain.model.ProjectStatus;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "projects")
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProjectEntity {
    @Id
    private UUID id;
    private UUID ownerId;
    private String name;

    @Enumerated(EnumType.STRING)
    private ProjectStatus status;

    private boolean deleted;
}
