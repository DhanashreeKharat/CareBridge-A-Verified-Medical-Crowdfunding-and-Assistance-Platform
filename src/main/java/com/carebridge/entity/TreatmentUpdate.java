package com.carebridge.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "treatment_updates")
public class TreatmentUpdate {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "campaign_id", nullable = false)
    private Campaign campaign;

    @Column(nullable = false)
    private String updateTitle;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String updateDescription;

    private boolean isHospitalVerified = true;

    @Column(name = "posted_at", nullable = false, updatable = false)
    private LocalDateTime postedAt = LocalDateTime.now();

    public TreatmentUpdate() {}

    public TreatmentUpdate(Campaign campaign, String updateTitle, String updateDescription, boolean isHospitalVerified) {
        this.campaign = campaign;
        this.updateTitle = updateTitle;
        this.updateDescription = updateDescription;
        this.isHospitalVerified = isHospitalVerified;
    }

    // Getters & Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Campaign getCampaign() { return campaign; }
    public void setCampaign(Campaign campaign) { this.campaign = campaign; }

    public String getUpdateTitle() { return updateTitle; }
    public void setUpdateTitle(String updateTitle) { this.updateTitle = updateTitle; }

    public String getUpdateDescription() { return updateDescription; }
    public void setUpdateDescription(String updateDescription) { this.updateDescription = updateDescription; }

    public boolean isHospitalVerified() { return isHospitalVerified; }
    public void setHospitalVerified(boolean hospitalVerified) { isHospitalVerified = hospitalVerified; }

    public LocalDateTime getPostedAt() { return postedAt; }
    public void setPostedAt(LocalDateTime postedAt) { this.postedAt = postedAt; }
}
