package com.carebridge.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "donations")
public class Donation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String donationNumber; // DON98231

    @Column(nullable = false, unique = true)
    private String transactionId; // TXN728192

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "campaign_id", nullable = false)
    private Campaign campaign;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "donor_id")
    private User donor;

    @Column(nullable = false)
    private BigDecimal amount;

    private String currency = "INR";
    private String paymentMethod = "CARD_UPI"; // MOCK_PAYMENT, CARD, UPI, NETBANKING
    private String paymentStatus = "SUCCESS"; // INITIATED, PROCESSING, SUCCESS, FAILED, REFUNDED

    private boolean isAnonymous = false;

    @Column(name = "donation_date", nullable = false, updatable = false)
    private LocalDateTime donationDate = LocalDateTime.now();

    public Donation() {}

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getDonationNumber() { return donationNumber; }
    public void setDonationNumber(String donationNumber) { this.donationNumber = donationNumber; }

    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }

    public Campaign getCampaign() { return campaign; }
    public void setCampaign(Campaign campaign) { this.campaign = campaign; }

    public User getDonor() { return donor; }
    public void setDonor(User donor) { this.donor = donor; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    public boolean isAnonymous() { return isAnonymous; }
    public void setAnonymous(boolean anonymous) { isAnonymous = anonymous; }

    public LocalDateTime getDonationDate() { return donationDate; }
    public void setDonationDate(LocalDateTime donationDate) { this.donationDate = donationDate; }
}
