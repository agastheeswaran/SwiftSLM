package com.swiftvalidator.rules.management;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "rule_sets")
public class RuleSetEntity {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false)
    private String ruleSetCode;

    @Column(nullable = false)
    private String ruleSetVersion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RuleLifecycleStatus status;

    @Column(nullable = false)
    private String createdBy;

    private String approvedBy;
    private OffsetDateTime createdAt;
    private OffsetDateTime approvedAt;

    @Version
    private long version;
}
