package com.example.inspectionmanagement.entity;

import com.example.inspectionmanagement.enums.ApprovalAction;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "approval_history")
public class ApprovalHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "approval_request_id", nullable = false)
    private ApprovalRequest approvalRequest;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "actor_id", nullable = false)
    private User actor;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ApprovalAction action;

    @Column(length = 2000)
    private String remarks;

    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public ApprovalRequest getApprovalRequest() { return approvalRequest; }
    public void setApprovalRequest(ApprovalRequest value) { this.approvalRequest = value; }
    public User getActor() { return actor; }
    public void setActor(User value) { this.actor = value; }
    public ApprovalAction getAction() { return action; }
    public void setAction(ApprovalAction value) { this.action = value; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String value) { this.remarks = value; }
    public LocalDateTime getCreatedAt() { return createdAt; }
}