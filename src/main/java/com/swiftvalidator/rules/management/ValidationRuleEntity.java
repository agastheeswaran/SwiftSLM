package com.swiftvalidator.rules.management;

import com.swiftvalidator.common.MessageStandard;
import com.swiftvalidator.common.RuleCategory;
import com.swiftvalidator.common.RuleSeverity;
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
@Table(name = "validation_rules")
public class ValidationRuleEntity {

    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false)
    private String ruleCode;

    @Column(nullable = false)
    private String ruleName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private MessageStandard messageStandard;

    private String messageFamily;
    private String messageType;
    private String messageVersion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RuleCategory category;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RuleSeverity severity;

    @Column(nullable = false)
    private int executionOrder;

    @Column(nullable = false)
    private String ruleVersion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RuleLifecycleStatus status;

    @Column(nullable = false)
    private String createdBy;

    private String approvedBy;
    private OffsetDateTime createdAt;
    private OffsetDateTime approvedAt;

    @Column(nullable = false, columnDefinition = "text")
    private String ruleJson;

    @Version
    private long version;
}
