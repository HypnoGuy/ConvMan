package com.convman.convention;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;
import java.time.Instant;
import java.time.LocalDate;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

@Entity
@Table(
        name = "conventions",
        uniqueConstraints = @UniqueConstraint(name = "uq_conventions_code", columnNames = "code"),
        indexes = @Index(name = "idx_conventions_start_date", columnList = "start_date"))
@EntityListeners(AuditingEntityListener.class)
class Convention {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "code", nullable = false, unique = true, length = 6, columnDefinition = "char(6)")
    private String code;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "tickets_on_sale_date")
    private LocalDate ticketsOnSaleDate;

    @Column(name = "tickets_off_sale_date")
    private LocalDate ticketsOffSaleDate;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    public Convention() {
    }

    Convention(
            String code,
            LocalDate startDate,
            LocalDate endDate,
            LocalDate ticketsOnSaleDate,
            LocalDate ticketsOffSaleDate
    ) {
        this.code = code;
        this.startDate = startDate;
        this.endDate = endDate;
        this.ticketsOnSaleDate = ticketsOnSaleDate;
        this.ticketsOffSaleDate = ticketsOffSaleDate;
    }

    public Long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public LocalDate getTicketsOnSaleDate() {
        return ticketsOnSaleDate;
    }

    public void setTicketsOnSaleDate(LocalDate ticketsOnSaleDate) {
        this.ticketsOnSaleDate = ticketsOnSaleDate;
    }

    public LocalDate getTicketsOffSaleDate() {
        return ticketsOffSaleDate;
    }

    public void setTicketsOffSaleDate(LocalDate ticketsOffSaleDate) {
        this.ticketsOffSaleDate = ticketsOffSaleDate;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public Long getVersion() {
        return version;
    }
}
